package com.bschorno.remind_me.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoIcon
import com.bschorno.remind_me.data.model.ToDoItem

@Entity(tableName = "todo_items")
data class ToDoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val dueDateMillis: Long?,
    val recurrenceInterval: String,
    @ColumnInfo(defaultValue = "1")
    val recurrenceEvery: Int = 1,
    val iconName: String,
    val category: String,
    val priority: String,
    val isCompleted: Boolean,
    val completedAtMillis: Long?,
    val createdAtMillis: Long,
    val notificationEnabled: Boolean,
    val snoozedUntilMillis: Long? = null,
    @ColumnInfo(defaultValue = "0")
    val repeatReminderDaily: Boolean = false
) {
    fun toDomainModel(): ToDoItem {
        return ToDoItem(
            id = id,
            title = title,
            description = description,
            dueDateMillis = dueDateMillis,
            recurrenceEvery = recurrenceEvery.coerceAtLeast(1),
            recurrenceInterval = try {
                RecurrenceInterval.valueOf(recurrenceInterval)
            } catch (e: Exception) {
                RecurrenceInterval.NONE
            },
            icon = ToDoIcon.fromName(iconName),
            category = category,
            priority = Priority.fromName(priority),
            isCompleted = isCompleted,
            completedAtMillis = completedAtMillis,
            createdAtMillis = createdAtMillis,
            notificationEnabled = notificationEnabled,
            snoozedUntilMillis = snoozedUntilMillis,
            repeatReminderDaily = repeatReminderDaily
        )
    }

    companion object {
        fun fromDomainModel(item: ToDoItem): ToDoEntity {
            return ToDoEntity(
                id = item.id,
                title = item.title,
                description = item.description,
                dueDateMillis = item.dueDateMillis,
                recurrenceInterval = item.recurrenceInterval.name,
                recurrenceEvery = item.recurrenceEvery,
                iconName = item.icon.iconName,
                category = item.category,
                priority = item.priority.name,
                isCompleted = item.isCompleted,
                completedAtMillis = item.completedAtMillis,
                createdAtMillis = item.createdAtMillis,
                notificationEnabled = item.notificationEnabled,
                snoozedUntilMillis = item.snoozedUntilMillis,
                repeatReminderDaily = item.repeatReminderDaily
            )
        }
    }
}
