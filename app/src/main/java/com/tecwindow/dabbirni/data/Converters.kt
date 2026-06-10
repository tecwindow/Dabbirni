package com.tecwindow.dabbirni.data

import androidx.room.TypeConverter

/**
 * Stores the category raw-value list as a single delimited string. Category raw
 * values are fixed English keys ("Breakfast"/"Lunch"/"Dinner"), so a simple
 * newline delimiter is safe and avoids pulling in a JSON dependency.
 */
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(SEPARATOR)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        const val SEPARATOR = "\n"
    }
}
