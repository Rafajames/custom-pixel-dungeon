package com.qsr.customspd.james

import com.qsr.customspd.items.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RarityTest {

    private fun item(rarity: Int, known: Boolean = true) = object : Item() {}.apply { this.rarity = rarity; gradeKnown = known }

    @Test
    fun rollStaysInRangeWithExpectedSpread() {
        val counts = IntArray(4)
        repeat(20000) { counts[Rarity.roll()]++ }
        // tabela: 60% comum, 25% raro, 11% épico, 4% lendário
        assertTrue("comum ${counts[0]}", counts[0] in 11400..12600)
        assertTrue("raro ${counts[1]}", counts[1] in 4500..5500)
        assertTrue("épico ${counts[2]}", counts[2] in 1800..2600)
        assertTrue("lendário ${counts[3]}", counts[3] in 550..1050)
    }

    // armas e armaduras (grau único da Forja): +15%, +30%, +50%; as mágicas usam +35/+75/+150% (teste automático)
    @Test
    fun gearBonusPerTier() {
        assertEquals(100, Rarity.apply(item(0), 100))
        assertEquals(115, Rarity.apply(item(1), 100))
        assertEquals(130, Rarity.apply(item(2), 100))
        assertEquals(150, Rarity.apply(item(3), 100))
    }

    // o grau só aparece depois de revelado (uso, pergaminho ou segunda avaliação)
    @Test
    fun hiddenGradeStaysOutOfTheTitle() {
        assertEquals("Espada", Rarity.title(item(3, known = false), "Espada"))
    }

    @Test
    fun titlesByGrade() {
        assertEquals("Espada", Rarity.title(item(0), "Espada"))
        assertEquals("Espada [Rare]", Rarity.title(item(1), "Espada"))
        assertEquals("Blade of Kings (Espada)", Rarity.title(item(3), "Espada"))
    }
}
