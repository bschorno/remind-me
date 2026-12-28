package com.bschorno.remind_me.data.repository

import com.bschorno.remind_me.data.model.ToDoItem
import kotlinx.coroutines.flow.Flow

interface ToDoRepository {
    fun getToDos(): Flow<List<ToDoItem>>
    fun getToDoById(id: Long): Flow<ToDoItem?>
    suspend fun getToDoByIdDirect(id: Long): ToDoItem?
    suspend fun insertToDo(item: ToDoItem): Long
    suspend fun updateToDo(item: ToDoItem)
    suspend fun deleteToDo(item: ToDoItem)
    suspend fun deleteToDoById(id: Long)
    suspend fun completeToDo(id: Long): ToDoItem?
    suspend fun toggleToDoCompletion(id: Long): ToDoItem?
    /** Re-notify at [untilMillis] without moving the due date. No-op for completed items. */
    suspend fun snoozeToDo(id: Long, untilMillis: Long): ToDoItem?
    /** After a reminder fired: arm the next daily repeat if the task has one (see [ToDoItem.repeatReminderDaily]). */
    suspend fun rearmDailyReminder(id: Long)
    /**
     * Re-registers alarms for all pending future reminders.
     * @param notifyOverdue also post notifications for reminders whose due time already
     *   passed. Use after a reboot (they were missed while the device was off), not on
     *   ordinary app starts, where it would re-show notifications the user dismissed.
     */
    suspend fun rescheduleAllNotifications(notifyOverdue: Boolean)
}
