package com.example.studytaskmanager.data

import androidx.room.TypeConverter

/** Type converters so Room can persist the Priority enum as a String column. */
class Converters {
    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)
}
