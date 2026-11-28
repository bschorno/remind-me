package com.bschorno.remind_me.data.repository

import android.content.Context
import com.bschorno.remind_me.data.local.ToDoDao
import com.bschorno.remind_me.data.local.ToDoEntity
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.notification.AlarmScheduler
import com.bschorno.remind_me.notification.NotificationHelper
import com.bschorno.remind_me.notification.planReminderRestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ToDoRepositoryImpl(
    private val toDoDao: ToDoDao,
    private val context: Context
) : ToDoRepository {

    override fun getToDos(): Flow<List<ToDoItem>> {
        return toDoDao.getAllToDos().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getToDoById(id: Long): Flow<ToDoItem?> {
        return toDoDao.getToDoById(id).map { it?.toDomainModel() }
    }

    override suspend fun getToDoByIdDirect(id: Long): ToDoItem? {
        return toDoDao.getToDoByIdDirect(id)?.toDomainModel()
    }

    override suspend fun insertToDo(item: ToDoItem): Long {
        val entity = ToDoEntity.fromDomainModel(item)
        val id = toDoDao.insertToDo(entity)
        val newItem = item.copy(id = id)
        if (newItem.notificationEnabled && newItem.dueDateMillis != null && !newItem.isCompleted) {
            AlarmScheduler.scheduleAlarm(context, newItem)
        }
        return id
    }

    override suspend fun updateToDo(item: ToDoItem) {
        toDoDao.updateToDo(ToDoEntity.fromDomainModel(item))
        if (item.notificationEnabled && item.dueDateMillis != null && !item.isCompleted) {
            AlarmScheduler.scheduleAlarm(context, item)
        } else {
            AlarmScheduler.cancelAlarm(context, item.id)
        }
    }

    override suspend fun deleteToDo(item: ToDoItem) {
        AlarmScheduler.cancelAlarm(context, item.id)
        NotificationHelper.cancelNotification(context, item.id)
        toDoDao.deleteToDo(ToDoEntity.fromDomainModel(item))
    }

    override suspend fun deleteToDoById(id: Long) {
        AlarmScheduler.cancelAlarm(context, id)
        NotificationHelper.cancelNotification(context, id)
        toDoDao.deleteToDoById(id)
    }

    override suspend fun completeToDo(id: Long): ToDoItem? {
        val currentItem = toDoDao.getToDoByIdDirect(id)?.toDomainModel() ?: return null
        val now = System.currentTimeMillis()

        val updatedItem = if (currentItem.recurrenceInterval != RecurrenceInterval.NONE) {
            // Recurring task: reset due date to next recurring interval
            val baseTime = currentItem.dueDateMillis ?: now
            val nextDueDate = currentItem.recurrenceInterval.calculateNextDueDate(baseTime)
            currentItem.copy(
                dueDateMillis = nextDueDate,
                isCompleted = false,
                completedAtMillis = now
            )
        } else {
            // Non-recurring task: mark completed
            currentItem.copy(
                isCompleted = true,
                completedAtMillis = now
            )
        }

        toDoDao.updateToDo(ToDoEntity.fromDomainModel(updatedItem))
        NotificationHelper.cancelNotification(context, id)

        if (updatedItem.isCompleted || updatedItem.dueDateMillis == null || !updatedItem.notificationEnabled) {
            AlarmScheduler.cancelAlarm(context, id)
        } else {
            AlarmScheduler.scheduleAlarm(context, updatedItem)
        }

        return updatedItem
    }

    override suspend fun toggleToDoCompletion(id: Long): ToDoItem? {
        val currentItem = toDoDao.getToDoByIdDirect(id)?.toDomainModel() ?: return null
        return if (currentItem.isCompleted) {
            val updated = currentItem.copy(
                isCompleted = false,
                completedAtMillis = null
            )
            updateToDo(updated)
            updated
        } else {
            completeToDo(id)
        }
    }

    override suspend fun rescheduleAllNotifications() {
        val pending = toDoDao.getPendingToDosWithDueDates().map { it.toDomainModel() }
        val plan = planReminderRestore(pending, System.currentTimeMillis())

        plan.toSchedule.forEach { item ->
            AlarmScheduler.scheduleAlarm(context, item)
        }
        // These came due while no alarm existed (device off), so they would otherwise
        // never fire. Skip any still on screen (e.g. after an app update) to avoid re-alerting.
        plan.overdue.forEach { item ->
            if (!NotificationHelper.isNotificationActive(context, item.id)) {
                NotificationHelper.showNotification(
                    context, item.id, item.title, item.description, isOverdue = true
                )
            }
        }
    }
}
