package com.qsr.customspd.actors

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Quem grava a partida segura os turnos antes: nenhuma ação pode estar pela metade enquanto eles estão seguros. */
class HoldTurnsTest {

    private lateinit var turns: Thread
    private lateinit var screen: Thread
    @Volatile private var running = true

    // dois números que cada ação muda separados, como um item que sai do chão e entra na mochila
    @Volatile private var floor = 0
    @Volatile private var bag = 0
    @Volatile private var acting = false
    @Volatile private var actMs = 0L

    @Before
    fun start() {
        Actor.clear()
        Actor.keepActorThreadAlive = true
        Actor.add(object : Actor() {
            override fun act(): Boolean {
                acting = true
                floor++
                if (actMs > 0) Thread.sleep(actMs) else Thread.yield()
                bag++
                acting = false
                spend(TICK)
                return true
            }
        })
        turns = Thread { Actor.process() }.apply { isDaemon = true; start() }
        // faz o papel da tela, que acorda a linha dos turnos a cada quadro
        screen = Thread {
            while (running) {
                synchronized(turns) { (turns as Object).notify() }
                Thread.yield()
            }
        }.apply { isDaemon = true; start() }
    }

    @After
    fun stop() {
        running = false
        Actor.releaseTurns()
        Actor.keepActorThreadAlive = false
        turns.interrupt()
        turns.join(5000)
        screen.join(5000)
        Actor.clear()
    }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val end = System.nanoTime() + 5_000_000_000L
        while (!condition()) {
            assertTrue("não aconteceu: $what", System.nanoTime() < end)
            Thread.yield()
        }
    }

    @Test
    fun nothingChangesWhileHeld() {
        repeat(3000) {
            val before = bag
            assertTrue(Actor.holdTurns(2000))
            val f = floor
            assertEquals("ação pela metade", f, bag)
            Thread.yield()
            assertEquals("alguém agiu com os turnos seguros", f, floor)
            Actor.releaseTurns()
            if (it % 10 == 0) waitFor("o turno voltar a andar") { bag > before }
        }
    }

    @Test
    fun longActionIsReportedAndTheGameGoesOn() {
        actMs = 600
        waitFor("começar a ação longa") { acting && floor > bag }
        assertFalse("disse que parou com a ação pela metade", Actor.holdTurns(50))
        Actor.releaseTurns()
        actMs = 0
        val before = bag
        waitFor("o turno voltar a andar") { bag > before + 1 }
    }

    // a troca de cena interrompe a linha dos turnos: ela não pode voltar a agir por causa disso
    @Test
    fun interruptionDoesNotBreakTheHold() {
        repeat(200) {
            assertTrue(Actor.holdTurns(2000))
            val f = floor
            turns.interrupt()
            Thread.sleep(1)
            assertEquals(f, floor)
            assertEquals(f, bag)
            Actor.releaseTurns()
        }
        val before = bag
        waitFor("o turno voltar a andar") { bag > before }
    }
}
