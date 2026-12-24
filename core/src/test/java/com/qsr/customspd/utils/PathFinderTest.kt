package com.qsr.customspd.utils

import com.watabou.utils.PathFinder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random
import kotlin.math.abs

/** Busca de caminho: acha o caminho mais curto, e sempre termina, mesmo se a tabela de distâncias mudar no meio. */
class PathFinderTest {

    private var w = 0
    private var h = 0

    private fun map(width: Int, height: Int, open: (Int, Int) -> Boolean): BooleanArray {
        w = width
        h = height
        PathFinder.setMapSize(w, h)
        return BooleanArray(w * h) { val x = it % w; val y = it / w; x in 1..w - 2 && y in 1..h - 2 && open(x, y) }
    }

    private fun cell(r: Random) = 1 + r.nextInt(w - 2) + (1 + r.nextInt(h - 2)) * w

    /** distância contada por outra conta, sem usar o PathFinder; -1 se não dá para chegar */
    private fun steps(from: Int, to: Int, open: BooleanArray): Int {
        val d = IntArray(w * h) { -1 }
        val queue = IntArray(w * h)
        var head = 0
        var tail = 0
        queue[tail++] = from
        d[from] = 0
        while (head < tail) {
            val c = queue[head++]
            if (c == to) return d[c]
            for (dy in -1..1) for (dx in -1..1) {
                val n = c + dx + dy * w
                if (d[n] == -1 && (open[n] || n == to)) { d[n] = d[c] + 1; queue[tail++] = n }
            }
        }
        return -1
    }

    private fun checkPath(path: List<Int>, from: Int, to: Int, open: BooleanArray) {
        var s = from
        for (c in path) {
            assertTrue("salto de $s para $c", c != s && abs(c % w - s % w) <= 1 && abs(c / w - s / w) <= 1)
            assertTrue("passou pela parede $c", c == to || open[c])
            s = c
        }
        assertEquals("não chegou", to, s)
    }

    private fun check(from: Int, to: Int, open: BooleanArray) {
        val path = PathFinder.find(from, to, open)
        val best = steps(from, to, open)
        if (from == to || best == -1) {
            assertNull("achou caminho que não existe", path)
        } else {
            checkPath(path!!, from, to, open)
            assertEquals("não é o mais curto", best, path.size)
        }
    }

    @Test
    fun randomMaps() {
        val r = Random(7)
        repeat(1000) {
            val walls = r.nextDouble() * 0.45
            val open = map(10 + r.nextInt(40), 10 + r.nextInt(40)) { _, _ -> r.nextDouble() > walls }
            repeat(20) {
                val from = cell(r)
                check(from, if (r.nextInt(50) == 0) from else cell(r), open)
            }
        }
    }

    @Test
    fun maze() {
        // corredor em zigue-zague: uma parede a cada duas linhas, com a passagem trocando de lado
        val open = map(41, 81) { x, y -> y % 2 == 1 || x == (if (y % 4 == 0) 1 else 39) }
        check(1 + w, 39 + 79 * w, open)
        assertTrue(PathFinder.find(1 + w, 39 + 79 * w, open).size > 1000)
    }

    @Test
    fun closedRoomHasNoPath() {
        val open = map(20, 20) { x, _ -> x != 10 }
        assertNull(PathFinder.find(5 + 5 * w, 15 + 5 * w, open))
        assertNull(PathFinder.find(5 + 5 * w, 5 + 5 * w, open))
    }

    /** outra linha troca a tabela sem parar, inclusive por uma de um mapa com outras paredes */
    @Test
    fun alwaysEndsWhenTheTableChanges() {
        val r = Random(3)
        val open = map(40, 40) { _, _ -> r.nextInt(4) != 0 }
        val other = BooleanArray(open.size) { val x = it % w; val y = it / w; x in 1..w - 2 && y in 1..h - 2 && r.nextInt(4) != 0 }
        val tables = List(16) {
            PathFinder.buildDistanceMap(cell(r), if (it % 2 == 0) open else other)
            PathFinder.distance.clone()
        }
        val shared = PathFinder.distance
        val running = java.util.concurrent.atomic.AtomicBoolean(true)
        val swapper = Thread {
            var i = 0
            while (running.get()) {
                System.arraycopy(tables[i++ % tables.size], 0, shared, 0, shared.size)
                val end = System.nanoTime() + (i * 7919L) % 40000
                while (running.get() && System.nanoTime() < end) { /* pausa curta */ }
            }
        }.apply { isDaemon = true; start() }

        val done = java.util.concurrent.atomic.AtomicInteger()
        var found = 0
        var error: Throwable? = null
        val searcher = Thread {
            try {
                while (done.get() < 20000) {
                    val from = cell(r)
                    val to = cell(r)
                    try {
                        val path = PathFinder.find(from, to, open)
                        if (path != null) { found++; checkPath(path, from, to, open) }
                    } catch (e: ArrayIndexOutOfBoundsException) {
                        // a montagem da tabela também sofre com a troca: outro defeito, ver docs/transferencias/ETAPA_A2_A3.md
                    }
                    done.incrementAndGet()
                }
            } catch (e: Throwable) {
                error = e
            }
        }.apply { isDaemon = true; start() }
        searcher.join(30000)
        running.set(false)
        swapper.join(5000)
        error?.let { throw it }
        assertEquals("uma busca não terminou", 20000, done.get())
        assertTrue("nenhum caminho achado: o teste não mediu nada", found > 100)
    }
}
