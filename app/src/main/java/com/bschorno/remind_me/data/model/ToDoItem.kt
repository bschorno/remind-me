package com.bschorno.remind_me.data.model

data class ToDoItem(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateMillis: Long? = null,
    val recurrenceInterval: RecurrenceInterval = RecurrenceInterval.NONE,
    val icon: ToDoIcon = ToDoIcon.CHECK,
    val category: String = "General",
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val notificationEnabled: Boolean = true
)
