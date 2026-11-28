package com.bschorno.remind_me

import android.content.Context
import android.content.ContextWrapper
import com.bschorno.remind_me.data.local.ToDoDao
import com.bschorno.remind_me.data.local.ToDoEntity
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoIcon
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.data.repository.ToDoRepositoryImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

class FakeToDoDao : ToDoDao {
    private val items = mutableMapOf<Long, ToDoEntity>()
    private val stateFlow = MutableStateFlow<List<ToDoEntity>>(emptyList())
    private var autoId = 1L

    private fun emitState() {
        stateFlow.value = items.values.sortedBy { it.id }
    }

    override fun getAllToDos(): Flow<List<ToDoEntity>> = stateFlow

    override fun getToDoById(id: Long): Flow<ToDoEntity?> = stateFlow.map { list -> list.find { it.id == id } }

    override suspend fun getToDoByIdDirect(id: Long): ToDoEntity? = items[id]

    override suspend fun getPendingToDosWithDueDates(): List<ToDoEntity> {
        return items.values.filter { !it.isCompleted && it.dueDateMillis != null }
    }

    override suspend fun insertToDo(entity: ToDoEntity): Long {
        val id = if (entity.id == 0L) autoId++ else entity.id
        val newEntity = entity.copy(id = id)
        items[id] = newEntity
        emitState()
        return id
    }

    override suspend fun updateToDo(entity: ToDoEntity) {
        items[entity.id] = entity
        emitState()
    }

    override suspend fun deleteToDo(entity: ToDoEntity) {
        items.remove(entity.id)
        emitState()
    }

    override suspend fun deleteToDoById(id: Long) {
        items.remove(id)
        emitState()
    }
}

class FakeTestContext : ContextWrapper(null) {
    override fun getSystemService(name: String): Any? = null
    override fun getApplicationContext(): Context = this
}

class ToDoRepositoryTest {

    private lateinit var fakeDao: FakeToDoDao
    private lateinit var testContext: Context
    private lateinit var repository: ToDoRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeToDoDao()
        testContext = FakeTestContext()
        repository = ToDoRepositoryImpl(fakeDao, testContext)
    }

    @Test
    fun testInsertAndGetToDo() = runTest {
        val item = ToDoItem(
            title = "Test Task",
            description = "Description",
            priority = Priority.HIGH,
            icon = ToDoIcon.WORK
        )

        val id = repository.insertToDo(item)
        assertTrue(id > 0)

        val retrieved = repository.getToDoByIdDirect(id)
        assertNotNull(retrieved)
        assertEquals("Test Task", retrieved?.title)
        assertEquals(Priority.HIGH, retrieved?.priority)
        assertEquals(ToDoIcon.WORK, retrieved?.icon)
    }

    @Test
    fun testCompleteNonRecurringToDo() = runTest {
        val item = ToDoItem(
            title = "One-time task",
            recurrenceInterval = RecurrenceInterval.NONE
        )
        val id = repository.insertToDo(item)

        val completedItem = repository.completeToDo(id)
        assertNotNull(completedItem)
        assertTrue(completedItem!!.isCompleted)
        assertNotNull(completedItem.completedAtMillis)
    }

    @Test
    fun testCompleteRecurringToDoResetsDueDateAndKeepsUncompleted() = runTest {
        val initialDue = System.currentTimeMillis() + 60000 // 1 min in future
        val item = ToDoItem(
            title = "Daily Workout",
            dueDateMillis = initialDue,
            recurrenceInterval = RecurrenceInterval.DAILY
        )
        val id = repository.insertToDo(item)

        val completedItem = repository.completeToDo(id)
        assertNotNull(completedItem)
        assertFalse(completedItem!!.isCompleted)
        assertTrue(completedItem.dueDateMillis!! > initialDue)
        assertNotNull(completedItem.completedAtMillis)

        val dbItem = repository.getToDoByIdDirect(id)
        assertEquals(completedItem.dueDateMillis, dbItem?.dueDateMillis)
        assertFalse(dbItem!!.isCompleted)
    }

    @Test
    fun testCompletingBeforeDueCountsFromCompletionDay() = runTest {
        // Due far in the future (at 9:00), but completed today: next is today + 2 weeks.
        val farFutureDue = Calendar.getInstance().apply {
            clear()
            set(2099, Calendar.JANUARY, 31, 9, 0)
        }.timeInMillis
        val id = repository.insertToDo(
            ToDoItem(
                title = "Clean coffee machine",
                dueDateMillis = farFutureDue,
                recurrenceInterval = RecurrenceInterval.WEEKLY,
                recurrenceEvery = 2
            )
        )

        val next = repository.completeToDo(id)!!

        val expected = Calendar.getInstance().apply {
            timeInMillis = next.completedAtMillis!!
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.WEEK_OF_YEAR, 2)
        }.timeInMillis
        assertEquals(expected, next.dueDateMillis)
        assertEquals(2, repository.getToDoByIdDirect(id)?.recurrenceEvery)
    }

    @Test
    fun testSnoozeKeepsDueDateAndCompletionClearsIt() = runTest {
        val due = System.currentTimeMillis() - 60_000 // overdue: its reminder just fired
        val id = repository.insertToDo(
            ToDoItem(title = "Call mom", dueDateMillis = due, recurrenceInterval = RecurrenceInterval.NONE)
        )
        val until = System.currentTimeMillis() + 15 * 60_000

        val snoozed = repository.snoozeToDo(id, until)!!
        assertEquals(due, snoozed.dueDateMillis)
        assertEquals(until, snoozed.reminderAtMillis)
        assertEquals(until, repository.getToDoByIdDirect(id)?.snoozedUntilMillis)

        val completed = repository.completeToDo(id)!!
        assertTrue(completed.isCompleted)
        assertNull(completed.snoozedUntilMillis)
    }

    @Test
    fun testSnoozingCompletedToDoIsIgnored() = runTest {
        val id = repository.insertToDo(ToDoItem(title = "Done already", dueDateMillis = 1L))
        repository.completeToDo(id)

        assertNull(repository.snoozeToDo(id, System.currentTimeMillis() + 60_000))
        assertNull(repository.getToDoByIdDirect(id)?.snoozedUntilMillis)
    }

    @Test
    fun testCompletingSnoozedRecurringToDoClearsSnooze() = runTest {
        val id = repository.insertToDo(
            ToDoItem(
                title = "Daily pills",
                dueDateMillis = System.currentTimeMillis() - 60_000,
                recurrenceInterval = RecurrenceInterval.DAILY
            )
        )
        repository.snoozeToDo(id, System.currentTimeMillis() + 60_000)

        val next = repository.completeToDo(id)!!
        assertFalse(next.isCompleted)
        assertNull(next.snoozedUntilMillis)
        assertEquals(next.dueDateMillis, next.reminderAtMillis)
    }

    @Test
    fun testToggleToDoCompletion() = runTest {
        val item = ToDoItem(
            title = "Toggle test",
            recurrenceInterval = RecurrenceInterval.NONE
        )
        val id = repository.insertToDo(item)

        val state1 = repository.toggleToDoCompletion(id)
        assertTrue(state1!!.isCompleted)

        val state2 = repository.toggleToDoCompletion(id)
        assertFalse(state2!!.isCompleted)
        assertNull(state2.completedAtMillis)
    }

    @Test
    fun testDeleteToDo() = runTest {
        val item = ToDoItem(title = "Task to delete")
        val id = repository.insertToDo(item)

        val retrievedBefore = repository.getToDoByIdDirect(id)
        assertNotNull(retrievedBefore)

        repository.deleteToDoById(id)

        val retrievedAfter = repository.getToDoByIdDirect(id)
        assertNull(retrievedAfter)

        val allToDos = repository.getToDos().first()
        assertTrue(allToDos.isEmpty())
    }
}
