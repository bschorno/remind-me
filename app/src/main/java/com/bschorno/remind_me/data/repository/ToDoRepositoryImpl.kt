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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ToDoRepositoryImpl(
    private val toDoDao: ToDoDao,
    private val context: Context
) : ToDoRepository {

    /**
     * Serializes "write the DB, then (re)arm or cancel the alarm" sequences.
     * rescheduleAllNotifications() runs on every process start, possibly concurrently with
     * a "Mark Complete" tap or an edit; without this, it could re-arm an alarm from a stale
     * read after the item was just completed or moved. Not reentrant: public methods that
     * delegate to other public methods (toggleToDoCompletion) must not take it themselves.
     */
    private val alarmLock = Mutex()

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

    override suspend fun insertToDo(item: ToDoItem): Long = alarmLock.withLock {
        val entity = ToDoEntity.fromDomainModel(item)
        val id = toDoDao.insertToDo(entity)
        val newItem = item.copy(id = id)
        if (newItem.notificationEnabled && newItem.dueDateMillis != null && !newItem.isCompleted) {
            AlarmScheduler.scheduleAlarm(context, newItem)
        }
        id
    }

    override suspend fun updateToDo(item: ToDoItem) = alarmLock.withLock {
        toDoDao.updateToDo(ToDoEntity.fromDomainModel(item))
        if (item.notificationEnabled && item.dueDateMillis != null && !item.isCompleted) {
            AlarmScheduler.scheduleAlarm(context, item)
        } else {
            AlarmScheduler.cancelAlarm(context, item.id)
        }
    }

    override suspend fun deleteToDo(item: ToDoItem) = alarmLock.withLock {
        AlarmScheduler.cancelAlarm(context, item.id)
        NotificationHelper.cancelNotification(context, item.id)
        toDoDao.deleteToDo(ToDoEntity.fromDomainModel(item))
    }

    override suspend fun deleteToDoById(id: Long) = alarmLock.withLock {
        AlarmScheduler.cancelAlarm(context, id)
        NotificationHelper.cancelNotification(context, id)
        toDoDao.deleteToDoById(id)
    }

    override suspend fun completeToDo(id: Long): ToDoItem? = alarmLock.withLock {
        val currentItem = toDoDao.getToDoByIdDirect(id)?.toDomainModel() ?: return@withLock null
        val now = System.currentTimeMillis()

        val updatedItem = if (currentItem.recurrenceInterval != RecurrenceInterval.NONE) {
            // Recurring task: the next occurrence counts from today (the completion day), not
            // from the old due date, so completing early or late restarts the period.
            val nextDueDate = currentItem.recurrenceInterval.nextDueDateAfterCompletion(
                completedAtMillis = now,
                dueDateMillis = currentItem.dueDateMillis,
                every = currentItem.recurrenceEvery
            )
            currentItem.copy(
                dueDateMillis = nextDueDate,
                snoozedUntilMillis = null,
                isCompleted = false,
                completedAtMillis = now
            )
        } else {
            // Non-recurring task: mark completed
            currentItem.copy(
                isCompleted = true,
                completedAtMillis = now,
                snoozedUntilMillis = null
            )
        }

        toDoDao.updateToDo(ToDoEntity.fromDomainModel(updatedItem))
        NotificationHelper.cancelNotification(context, id)

        if (updatedItem.isCompleted || updatedItem.dueDateMillis == null || !updatedItem.notificationEnabled) {
            AlarmScheduler.cancelAlarm(context, id)
        } else {
            AlarmScheduler.scheduleAlarm(context, updatedItem)
        }

        updatedItem
    }

    override suspend fun snoozeToDo(id: Long, untilMillis: Long): ToDoItem? = alarmLock.withLock {
        val currentItem = toDoDao.getToDoByIdDirect(id)?.toDomainModel() ?: return@withLock null
        // Completed meanwhile (e.g. in the app): nothing to remind about any more.
        if (currentItem.isCompleted) return@withLock null

        val snoozed = currentItem.copy(snoozedUntilMillis = untilMillis)
        toDoDao.updateToDo(ToDoEntity.fromDomainModel(snoozed))
        NotificationHelper.cancelNotification(context, id)
        // Persisted rather than only armed, so it survives edits, reboots and force-stops,
        // which all rebuild alarms from the database.
        AlarmScheduler.scheduleAlarm(context, snoozed)
        snoozed
    }

    override suspend fun rearmDailyReminder(id: Long) = alarmLock.withLock {
        val item = toDoDao.getToDoByIdDirect(id)?.toDomainModel() ?: return@withLock
        // scheduleAlarm picks the first repeat after now, or cancels when the task was
        // completed, muted or undated meanwhile.
        if (item.repeatReminderDaily) AlarmScheduler.scheduleAlarm(context, item)
    }

    // Takes no lock itself: it delegates to updateToDo/completeToDo, which do.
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

    override suspend fun rescheduleAllNotifications(notifyOverdue: Boolean) = alarmLock.withLock {
        val pending = toDoDao.getPendingToDosWithDueDates().map { it.toDomainModel() }
        val plan = planReminderRestore(pending, System.currentTimeMillis())

        // Re-arming is idempotent (same PendingIntent per item), so this is safe to run
        // on every process start, not only when alarms were actually lost.
        plan.toSchedule.forEach { item ->
            AlarmScheduler.scheduleAlarm(context, item)
        }
        if (!notifyOverdue) return@withLock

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
