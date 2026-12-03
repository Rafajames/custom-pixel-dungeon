package com.qsr.customspd.james

import com.qsr.customspd.items.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RarityTest {

    private fun item(rarity: Int) = object : Item() {}.apply { this.rarity = rarity }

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

    @Test
    fun damageBonusPerTier() {
        assertEquals(100, Rarity.apply(item(0), 100))
        assertEquals(115, Rarity.apply(item(1), 100))
        assertEquals(130, Rarity.apply(item(2), 100))
        assertEquals(150, Rarity.apply(item(3), 100))
    }

    @Test
    fun commonItemsHaveNoTag() {
        assertEquals("Cajado", Rarity.title(item(0), "Cajado"))
        assertEquals("Cajado [Lendário]", Rarity.title(item(3), "Cajado"))
    }
}
