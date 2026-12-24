package com.qsr.customspd.james

import com.qsr.customspd.Dungeon
import com.qsr.customspd.actors.hero.Hero
import com.qsr.customspd.actors.hero.HeroClass
import com.qsr.customspd.actors.hero.HeroSubClass
import com.qsr.customspd.actors.hero.Talent
import com.watabou.utils.Bundle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Todo talento próprio de um personagem novo aparece na árvore, uma vez só. O limite de 4 por faixa já escondeu dois. */
class TalentTierTest {

    private fun hero(cls: HeroClass, sub: HeroSubClass) = Hero().apply {
        Dungeon.hero = this
        heroClass = cls
        subClass = sub
        lvl = 45
        HT = 100
        HP = 100
        talents.clear()
        Talent.initClassTalents(this)
        Talent.initSubclassTalents(this)
    }

    @After
    fun clean() {
        Dungeon.hero = null
    }

    @Test
    fun everyOwnTalentShowsOnce() {
        for (cls in listOf(HeroClass.FIGHTER, HeroClass.ARCHER, HeroClass.SPECTRAL, HeroClass.SUMMONER, HeroClass.DRUID)) {
            for (sub in listOf(HeroSubClass.NONE) + cls.subClasses()) {
                val shown = hero(cls, sub).talents.flatMap { it.keys }
                for (t in ClassTalents.of(cls)) assertEquals("$t em $cls $sub", 1, shown.count { it == t })
            }
        }
    }

    @Test
    fun theTwoHiddenTalentsWorkAndAreSaved() {
        for ((cls, talent) in listOf(HeroClass.SPECTRAL to Talent.SP_VENGEFUL, HeroClass.SUMMONER to Talent.SU_MASTERY)) {
            val h = hero(cls, HeroSubClass.NONE)
            assertTrue("$talent não está na faixa 3", h.talents[2].containsKey(talent))
            h.HP = 30
            assertEquals(1000, Fists.boost(1000))
            h.talents[2][talent] = 2
            assertEquals(if (cls == HeroClass.SPECTRAL) 1500 else 1300, Fists.boost(1000))
            h.HP = 100
            assertEquals(if (cls == HeroClass.SPECTRAL) 1000 else 1300, Fists.boost(1000))

            val saved = Bundle()
            Talent.storeTalentsInBundle(saved, h)
            val back = Hero().apply { heroClass = cls; talents.clear() }
            Talent.restoreTalentsFromBundle(saved, back)
            assertEquals(2, back.pointsInTalent(talent))
        }
    }
}
