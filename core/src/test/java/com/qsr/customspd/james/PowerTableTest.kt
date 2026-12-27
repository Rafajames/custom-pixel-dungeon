package com.qsr.customspd.james

import com.qsr.customspd.Dungeon
import com.qsr.customspd.actors.hero.Hero
import com.qsr.customspd.actors.hero.HeroClass
import com.qsr.customspd.actors.hero.HeroSubClass
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.Properties

/**
 * A tabela dos poderes, com os valores aprovados em 24/12/2026: número, nome, custo e quem usa em que faixa.
 * O número vai na gravação da partida e nos atalhos, por isso não pode trocar de poder.
 * Quem mudar um custo de propósito muda aqui junto. O dano e os efeitos são medidos no teste do jogo (PowerCheck).
 */
class PowerTableTest {

    private val table = """
         0 20 Fire Fist
         1 30 Flurry
         2 30 Thunder Palm
         3 25 Tornado Kick
         4 40 Shockwave
         5 30 Shadow Step
         6 60 Ancestral Wave
         7 50 Emerald Blade
         8 70 Supreme Aura
         9 40 Summon Ally
        10 80 Army
        11 25 Ice Strike
        12 50 Meteor Shower
        13 45 Black Hole
        14 40 Ice Nova
        15 15 Guiding Light
        16 30 Holy Weapon
        17 20 Holy Ward
        18 20 Holy Intuition
        19 25 Shield of Light
        20 25 Sunray
        21 30 Cleanse
        22 45 Radiance
        23 30 Divine Strike
        24 35 Lay on Hands
        25 60 Storm
        26 30 Stone Skin
        27 35 Raise Dead
        28 25 Drain
        29 40 Bone Explosion
        30 30 Curse
        31  0 Piercing Shot
        32 40 Ghost Form
        33 40 Blood Pact
        34 60 Reap
        35  0 Ice Bolt
        36 45 Rain of Bolts
        37 60 Dragon Bolt
        38 25 Wall of Flames
        39 30 Touch of the Beyond
        40 40 Spectral Double
        41 30 Stone Wall
        42 40 Hallowed Ground
        43  0 Hunter's Mark
        44 40 Arcane Leap
        45 25 Counterattack
        46 45 Throw
        47 30 Vigil
        48 50 Crossbow Turret
        49  0 Wolf Form
        50  0 Bear Form
        51  0 Bird Form
        52 100 Bone Knight
        53 15 Swap Places
        54 100 Lava Spikes
        55 100 Ice Cone
        56 100 Whirlwind
        57 100 Thicket
        58 40 Frost Mist
        59 60 Spectral Fall
        60 30 Pact Chain
        61 45 Joint Assault
    """.trimIndent().lines().map { it.trim().split(Regex(" +"), 3) }

    /** as primeiras palavras da descrição de cada poder, na ordem dos números: descrição trocada de poder aparece aqui */
    private val texts = """
        A flaming punch on | Five quick strikes on | A lightning bolt that | Hurls an adjacent enemy |
        A wave around you: | Appear next to the | A beam of energy | A ranged slash that |
        More damage and speed | Summons a copy of | Summons two copies of | A strike that freezes |
        Meteors fall on the | Pulls enemies to one | Freezes the enemies around | A ranged shot of |
        Your weapon deals extra | You take less damage | Reveals whether an item | Creates a shield that |
        A ranged ray of | Removes harmful effects from | All visible enemies take | A sure and stronger |
        Heals you. | Lightning strikes every visible | Your skin hardens: less | Raises a skeleton to |
        Steals the life of | A servant explodes and | The enemy and those | A bolt that pierces |
        You become invisible and | Heals you, strengthens your | Reaps all visible enemies | A bolt that freezes |
        Bolts fall on an | A huge flaming shot | Raises a barrier of | Touches an adjacent enemy: |
        Creates a copy of | Raises stones that block | The ground around you | A bolt that marks |
        Jump 3 tiles away | Stand on guard for | Grabs an adjacent enemy | While you don't move: |
        Sets up a crossbow | Become a wolf: move | Become a bear, standing | Become a bird: fly |
        The Necromancer's special: souls | Trade places with one | Lava spikes rise from | A jet of frost |
        Wind waves roll in | Vines burst from the ground around a spot |
        A freezing mist spreads | A huge spectral katana | Your nearest ally hooks | Every ally you can
    """.trimIndent().replace("\n", " ").split("|").map { it.trim() }

    /** poderes que existem na tabela mas nenhum personagem usa hoje */
    private val unused = setOf(2, 6, 11, 13, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 26, 32, 42)

    private val owners = listOf(
        Triple(HeroClass.FIGHTER, HeroSubClass.NONE, "0/1/3/45/46/8"),
        Triple(HeroClass.ARCHER, HeroSubClass.NONE, "31/35/36/37/43/44"),
        Triple(HeroClass.SPECTRAL, HeroSubClass.NONE, "5/7/39/40/58/59"),
        Triple(HeroClass.SUMMONER, HeroSubClass.NONE, "9/4/60/33/61/"),
        Triple(HeroClass.SUMMONER, HeroSubClass.NECROMANCER, "9,27,52/4,28/30/33,29/34/"),
        Triple(HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, "9,53/4,10/60/33/61/"),
        Triple(HeroClass.DRUID, ElementalForm.SUBCLASS, "38/14/41/25/12/54,55,56,57"),
    )

    @Before
    fun hero() {
        Dungeon.hero = Hero()
    }

    @After
    fun clean() {
        Dungeon.hero = null
    }

    private fun play(cls: HeroClass, sub: HeroSubClass, level: Int = 1): Hero = Dungeon.hero!!.apply {
        heroClass = cls
        subClass = sub
        lvl = level
    }

    @Test
    fun numberNameAndCost() {
        assertEquals(62, table.size)
        assertEquals(table.size, Fists.NAMES.size)
        assertEquals(table.size, Fists.COSTS.size)
        table.forEachIndexed { i, (number, cost, name) ->
            assertEquals(i, number.toInt())
            assertEquals("nome do poder $i", name, Fists.NAMES[i])
            assertEquals("custo de $name ($i)", cost.toInt(), Fists.COSTS[i])
            assertTrue("descrição de $name ($i): ${Fists.INFO[i]}", Fists.INFO[i].startsWith(texts[i]))
        }
    }

    // decisão do James (23/12): "O mínimo de tudo deve ser 1"
    @Test
    fun everyPowerSpendsAtLeastOne() {
        play(HeroClass.FIGHTER, HeroSubClass.NONE)
        // Invocar Aliado e Erguer Mortos custam 1,5 vez a tabela (James, 26/12: invocações demais)
        val summons = mapOf(9 to 60, 27 to 53)
        table.forEachIndexed { i, (_, cost, name) -> assertEquals(name, if (i in MetaForm.POWERS) 100 else summons[i] ?: maxOf(1, cost.toInt()), Fists.cost(i)) }
        // o Artífice paga 20% menos, nunca menos de 1
        play(HeroClass.ARCHER, HeroSubClass.HUNTER)
        assertEquals(40, Fists.cost(Besteiro.TORRE))
        assertEquals(1, Fists.cost(31))
    }

    @Test
    fun everyPowerHasNameAndTextInBothLanguages() {
        assertEquals(table.size, Fists.INFO.size)
        assertEquals("nomes repetidos", table.size, Fists.NAMES.toSet().size)
        assertEquals("textos repetidos", table.size, Fists.INFO.toSet().size)
        // o Gradle roda os testes dentro de core/
        val file = File("src/main/assets/messages/custom/custom_pt.properties")
        assertTrue("não achei ${file.absolutePath}", file.exists())
        val pt = Properties().apply { file.reader(Charsets.UTF_8).use { load(it) } }
        for (text in Fists.NAMES + Fists.INFO) {
            assertTrue("texto vazio", text.isNotBlank())
            assertFalse("sem português: $text", pt.getProperty(text).isNullOrBlank())
        }
    }

    @Test
    fun ownersAndTiers() {
        val used = HashSet<Int>()
        for ((cls, sub, tiers) in owners) {
            play(cls, sub)
            val now = Fists.tiersOf(cls)!!.joinToString("/") { it.joinToString(",") }
            assertEquals("poderes de $cls $sub", tiers, now)
            used += Fists.powersOf(cls)!!.toList()
        }
        used += listOf(Besteiro.VIGILIA, Besteiro.TORRE) + MetaForm.POWERS.toList()
        assertEquals("os três do fim: Sentinela, Artífice e Metamorfa", setOf(47, 48, 49, 50, 51), used.filter { it in 47..51 }.toSet())
        assertEquals("poder sem uso entregue a alguém", emptySet<Int>(), used intersect unused)
        assertEquals("poder que ninguém mais usa", (0..61).toSet() - unused, used)
        // os personagens do Shattered não têm poderes
        for (cls in listOf(HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS)) assertNull("$cls", Fists.powersOf(cls))
    }

    @Test
    fun everyPowerUnlocksAtItsLevel() {
        for ((cls, sub, tiers) in owners) {
            tiers.split("/").forEachIndexed { t, list ->
                val level = ArcaneBow.level(t + 1)
                for (p in list.split(",").filter { it.isNotEmpty() }.map { it.toInt() }) {
                    play(cls, sub, level)
                    assertTrue("$cls $sub: ${Fists.NAMES[p]} deveria abrir no nível $level", Fists.unlocked(p))
                    play(cls, sub, level - 1)
                    assertFalse("$cls $sub: ${Fists.NAMES[p]} abriu antes do nível $level", level > 1 && Fists.unlocked(p))
                }
            }
        }
        // Druida sem subclasse ou Metamorfa: nenhum poder por nível
        play(HeroClass.DRUID, HeroSubClass.NONE, 50)
        assertFalse(Fists.unlocked(38))
        play(HeroClass.DRUID, MetaForm.SUBCLASS, 50)
        assertFalse(Fists.unlocked(38))
        // Vigília é só da Sentinela e a Torre é só do Artífice
        play(HeroClass.ARCHER, HeroSubClass.MARKSMAN, 50)
        assertTrue(Fists.unlocked(Besteiro.VIGILIA))
        assertFalse(Fists.unlocked(Besteiro.TORRE))
        play(HeroClass.ARCHER, HeroSubClass.HUNTER, 50)
        assertTrue(Fists.unlocked(Besteiro.TORRE))
        assertFalse(Fists.unlocked(Besteiro.VIGILIA))
    }
}
