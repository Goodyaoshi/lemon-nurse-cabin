package io.github.goodyaoshi.lemonnursecabin.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** options 与 scoring_points 以 JSON 字符串存入 Room，对外保持 List<String>。 */
class Converters {
    private val json = Json

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(value) }.getOrDefault(emptyList())
}
