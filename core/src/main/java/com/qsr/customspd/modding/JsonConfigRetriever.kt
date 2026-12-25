package com.qsr.customspd.modding

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.files.FileHandle
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.Json.Default.parseToJsonElement
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
object JsonConfigRetriever {
    /**
     * ficha (json) de um inimigo. Os inimigos que já fazem parte do jogo usam a ficha do jogo, mesmo com o mod
     * de onde vieram ligado: a cópia do mod não acompanha os ajustes de força, e as do More Mobs v3 têm erro de
     * escrita (o inimigo simplesmente não nascia).
     */
    private fun mobFile(name: String): FileHandle {
        val own = Gdx.files.internal("mobs/$name.json")
        return if (own.exists()) own else ModManager.getAssetFileHandle(ModManager.getModdedAssetFilePath("mobs/$name.json"))
    }

    fun customMobExists(name: String) = mobFile(name).exists()

    fun retrieveMobScheme(name: String): CustomMobScheme = Json.decodeFromString(mobFile(name).readString())

    fun retrieveSpriteSizes(): Map<String, List<Int>> =
        Json.decodeFromString(
            ModManager.getAllModdedAssetFilePaths("config/sprite_sizes.json").reversed().fold(
                parseToJsonElement(ModManager.getAssetFileHandle("config/sprite_sizes.json").readString()),
                ::mergeSpriteSizes
            ).toString()
        )

    fun retrieveDungeonLayout(): DungeonLayout {
        val base = parseToJsonElement(ModManager.getAssetFileHandle("dungeon/dungeon.json").readString())
        val merged = ModManager.getAllModdedAssetFilePaths("dungeon/dungeon.json").reversed()
            .fold(base, ::mergeDungeonLayouts)
        return Json.decodeFromString(withTown(base as JsonObject, merged as JsonObject).toString())
    }

    /** a aldeia é sempre o começo do jogo, mesmo quando um mod traz o próprio mapa */
    fun withTown(base: JsonObject, layout: JsonObject): JsonObject {
        val dungeon = layout["dungeon"]!!.jsonObject
        val start = layout["start"]!!.jsonPrimitive.content
        //mod com uma "Town" própria (diferente da aldeia) que não é o começo: não mexe.
        //Mods com "merge": true herdam a aldeia do jogo mas trazem "start": "1"; nesse caso a
        //aldeia continua sendo o começo
        val baseTown = base["dungeon"]!!.jsonObject["Town"]
        if (start != "Town" && dungeon.containsKey("Town") && dungeon["Town"] != baseTown) return layout
        var town = (dungeon["Town"] ?: base["dungeon"]!!.jsonObject["Town"]!!).jsonObject
        val first = if (start == "Town") town["exits"]!!.jsonArray[0].jsonPrimitive.content else start
        val level = dungeon[first]?.jsonObject ?: return layout
        if (start != "Town") {
            town = JsonObject(town + mapOf(
                "exits" to JsonArray(listOf(JsonPrimitive(first))),
                "chasm" to JsonPrimitive(first)
            ))
        }
        val old = level["entrances"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
        val entrances = when {
            "Town" in old -> old
            "surface" in old -> old.map { if (it == "surface") "Town" else it }
            else -> old + "Town"
        }
        val newLevel = JsonObject(level + ("entrances" to JsonArray(entrances.map { JsonPrimitive(it) })))
        return JsonObject(layout + mapOf(
            "start" to JsonPrimitive("Town"),
            "dungeon" to JsonObject(dungeon + mapOf("Town" to town, first to newLevel))
        ))
    }

    fun retrieveHeroConfig(type: String): HeroConfig =
        Json.decodeFromString(
            ModManager.getAllModdedAssetFilePaths("heroes/$type.json").reversed().fold(
                parseToJsonElement(ModManager.getAssetFileHandle("heroes/$type.json").readString()),
                ::mergeHeroConfigs
            ).toString()
        )

    private fun mergeDungeonLayouts(base: JsonElement, mod: String): JsonElement = mergeDungeonLayouts(
        base as JsonObject,
        parseToJsonElement(ModManager.getAssetFileHandle(mod).readString()) as JsonObject
    )

    fun mergeDungeonLayouts(base: JsonObject, mod: JsonObject): JsonObject = buildJsonObject {
        if (mod["merge"] != JsonPrimitive(true)) return mod
        for (entry in base.entries) {
            if (!mod.containsKey(entry.key)) {
                put(entry.key, entry.value)
            } else {
                when (entry.key) {
                    "dungeon" -> put(entry.key, buildJsonObject {
                        for (level in entry.value.jsonObject.entries) {
                            if (!mod[entry.key]!!.jsonObject.containsKey(level.key)) {
                                put(level.key, level.value)
                            } else {
                                put(level.key, mergeLevel(level.value.jsonObject, mod[entry.key]!!.jsonObject[level.key]!!.jsonObject))
                            }
                        }
                        for (level in mod[entry.key]!!.jsonObject.entries) {
                            if (!entry.value.jsonObject.containsKey(level.key)) {
                                put(level.key, mod[entry.key]!!.jsonObject[level.key]!!)
                            }
                        }
                    })

                    else -> put(entry.key, mod[entry.key]!!)
                }
            }
        }
        for (entry in mod.entries) {
            if (!base.containsKey(entry.key)) {
                put(entry.key, entry.value)
            }
        }
    }

    /** campos que formam o caminho dos andares: num mod que mescla, ficam sempre os do jogo */
    private val PATH_KEYS = setOf("depth", "type", "layout", "custom_layout", "entrances", "exits", "chasm", "passage", "boss")

    /**
     * Mod com "merge": true que traz um andar que o jogo já tem (More Mobs, Exotic Dungeon...) só troca
     * inimigos e outros detalhes; o caminho continua o do jogo. Antes o andar inteiro era trocado e, como
     * esses mods foram feitos para o mapa antigo de 26 andares, o "4" ia direto para o "5": o jogo
     * encolhia para 27 andares e o amuleto aparecia no andar 27.
     */
    private fun mergeLevel(base: JsonObject, mod: JsonObject): JsonObject =
        JsonObject(base + mod.filterKeys { it !in PATH_KEYS })

    private fun mergeHeroConfigs(base: JsonElement, mod: String): JsonElement = mergeHeroConfigs(
        base as JsonObject,
        parseToJsonElement(ModManager.getAssetFileHandle(mod).readString()) as JsonObject
    )

    private fun mergeHeroConfigs(base: JsonObject, mod: JsonObject): JsonObject = buildJsonObject {
        if (mod["merge"] != JsonPrimitive(true)) return mod
        for (entry in base.entries) {
            if (!mod.containsKey(entry.key)) {
                put(entry.key, entry.value)
            } else {
                when (entry.value) {
                    is JsonArray -> put(entry.key, buildJsonArray {
                        for (item in entry.value.jsonArray) {
                            add(item)
                        }
                        for (item in mod[entry.key]!!.jsonArray) {
                            add(item)
                        }
                    })

                    else -> put(entry.key, mod[entry.key]!!)
                }
            }
        }
        for (entry in mod.entries) {
            if (!base.containsKey(entry.key)) {
                put(entry.key, entry.value)
            }
        }
    }

    private fun mergeSpriteSizes(base: JsonElement, mod: String): JsonElement = mergeSpriteSizes(
        base as JsonObject,
        parseToJsonElement(ModManager.getAssetFileHandle(mod).readString()) as JsonObject
    )

    private fun mergeSpriteSizes(base: JsonObject, mod: JsonObject): JsonObject = buildJsonObject {
        for (entry in base.entries) {
            if (!mod.containsKey(entry.key))
                put(entry.key, entry.value)
            else
                put(entry.key, mod[entry.key]!!)
        }
    }
}

