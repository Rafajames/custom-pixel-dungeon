/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
@file:Suppress("UNCHECKED_CAST")

package com.qsr.customspd.actors.mobs

import com.qsr.customspd.Dungeon
import com.qsr.customspd.modding.JsonConfigRetriever.customMobExists
import com.watabou.noosa.Game
import com.watabou.utils.Random
import com.watabou.utils.Reflection
import java.util.*

object Bestiary {
    /**
     * Rotação de inimigos do andar. [classes] na ordem em que nascem; cada CustomMob (inimigo de mod)
     * pega o próximo nome de [customs], na mesma ordem.
     */
    class Rotation(@JvmField val classes: MutableList<Class<out Mob?>>, @JvmField val customs: MutableList<String>)

    fun getSpawnRotation(): Rotation {
        val level = Dungeon.layout.dungeon[Dungeon.levelName]!!
        val entries = ArrayList<Any>()
        for (name in level.bestiary) resolve(name)?.let { entries.add(it) }
        //inimigo raro (pode ser de mod: More Mobs usa "noob", "Novicescout"... e travava o jogo)
        val rare = level.rareMob
        if (Random.Float() < 0.025f && rare != null) resolve(rare)?.let { entries.add(it) }
        swapMobAlts(entries)
        //nome errado num mod não pode deixar o andar sem inimigos nem travar
        if (entries.isEmpty()) entries.add(Rat::class.java)
        Random.shuffle(entries)
        val classes = ArrayList<Class<out Mob?>>()
        val customs = ArrayList<String>()
        for (e in entries) {
            if (e is String) {
                classes.add(CustomMob::class.java)
                customs.add(e)
            } else {
                classes.add(e as Class<out Mob?>)
            }
        }
        return Rotation(classes, customs)
    }

    /** um inimigo qualquer do andar atual (armadilha de distorção, etc.) */
    fun randomMob(): Mob {
        val r = getSpawnRotation()
        return create(r.classes[0], r.customs) ?: Rat()
    }

    /** cria o inimigo da rotação; inimigo de mod pega o próximo nome da lista */
    fun create(cl: Class<out Mob?>?, customs: MutableList<String>?): Mob? {
        if (cl == null) return null
        if (cl == CustomMob::class.java) {
            val name = if (!customs.isNullOrEmpty()) customs.removeAt(0) else Random.element(getCustomMobs())
            return if (name == null) null else create(name)
        }
        return Reflection.newInstance(cl)
    }

    /** cria um inimigo pelo nome usado nos mapas e mods: classe do jogo ou inimigo de mod (json) */
    fun create(name: String?): Mob? = when (val r = if (name == null) null else resolve(name)) {
        is String -> try { CustomMob(r) } catch (e: Exception) { Game.reportException(e); null }
        is Class<*> -> Reflection.newInstance(r) as Mob?
        else -> null
    }

    fun getCustomMobs(): List<String> = Dungeon.layout.dungeon[Dungeon.levelName]!!.bestiary.filter {
        customMobExists(it)
    }

    /** nome -> nome do inimigo de mod (String) ou classe do jogo; null se o nome não existe */
    private fun resolve(name: String): Any? {
        if (customMobExists(name)) return name
        if (name == "Elemental") return Elemental.random()
        if (name == "Shaman") return Shaman.random()
        return try {
            val c = Class.forName("com.qsr.customspd.actors.mobs.$name")
            if (Mob::class.java.isAssignableFrom(c)) c else null
        } catch (e: Throwable) {
            null
        }
    }

    //switches out regular mobs for their alt versions when appropriate
    private fun swapMobAlts(rotation: MutableList<Any>) {
        for (i in rotation.indices) {
            //crânio de rato: mais inimigos raros
            if (Random.Float() < 1 / 50f * com.qsr.customspd.items.trinkets.RatSkull.exoticChanceMultiplier()) {
                var cl = rotation[i]
                if (cl == Rat::class.java) {
                    cl = Albino::class.java
                } else if (cl == Gnoll::class.java) {
                    cl = GnollExile::class.java
                } else if (cl == Crab::class.java) {
                    cl = HermitCrab::class.java
                } else if (cl == Slime::class.java) {
                    cl = CausticSlime::class.java
                } else if (cl == Thief::class.java) {
                    cl = Bandit::class.java
                } else if (cl == Necromancer::class.java) {
                    cl = SpectralNecromancer::class.java
                } else if (cl == Brute::class.java) {
                    cl = ArmoredBrute::class.java
                } else if (cl == DM200::class.java) {
                    cl = DM201::class.java
                } else if (cl == Monk::class.java) {
                    cl = Senior::class.java
                } else if (cl == Scorpio::class.java) {
                    cl = Acidic::class.java
                }
                rotation[i] = cl
            }
        }
    }
}
