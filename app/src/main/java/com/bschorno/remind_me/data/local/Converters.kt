package com.bschorno.remind_me.data.local

import androidx.room.TypeConverter
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval

class Converters {
    @TypeConverter
    fun fromRecurrenceInterval(value: RecurrenceInterval?): String = value?.name ?: RecurrenceInterval.NONE.name

    @TypeConverter
    fun toRecurrenceInterval(value: String?): RecurrenceInterval = try {
        value?.let { RecurrenceInterval.valueOf(it) } ?: RecurrenceInterval.NONE
    } catch (e: Exception) {
        RecurrenceInterval.NONE
    }

    @TypeConverter
    fun fromPriority(value: Priority?): String = value?.name ?: Priority.MEDIUM.name

    @TypeConverter
    fun toPriority(value: String?): Priority = try {
        value?.let { Priority.valueOf(it) } ?: Priority.MEDIUM
    } catch (e: Exception) {
        Priority.MEDIUM
    }
}
