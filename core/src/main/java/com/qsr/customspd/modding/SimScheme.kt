package com.qsr.customspd.modding

import com.qsr.customspd.james.Sim

/**
 * O andar da sala de simulação (james/Sim.java). Não fica no dungeon.json: só entra no mapa da partida da sala, então as
 * partidas normais e os mods com mapa próprio não o conhecem.
 */
object SimScheme {
    @JvmStatic
    fun of(depth: Int, layout: String, bestiary: List<String>) = LevelScheme(
        depth = depth,
        type = LevelType.REGULAR,
        layout = layout,
        entrances = listOf(Sim.LEVEL),
        exits = listOf(Sim.LEVEL),
        chasm = Sim.LEVEL,
        passage = Sim.LEVEL,
        bestiary = bestiary,
        levelFeeling = "none",
    )
}
