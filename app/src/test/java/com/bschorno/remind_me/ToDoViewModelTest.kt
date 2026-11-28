package com.bschorno.remind_me

import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.data.repository.ToDoRepositoryImpl
import com.bschorno.remind_me.ui.viewmodel.ToDoFilterStatus
import com.bschorno.remind_me.ui.viewmodel.ToDoViewModel
import com.bschorno.remind_me.ui.viewmodel.UserMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ToDoViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeDao: FakeToDoDao
    private lateinit var repository: ToDoRepositoryImpl
    private lateinit var viewModel: ToDoViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakeToDoDao()
        repository = ToDoRepositoryImpl(fakeDao, FakeTestContext())
        viewModel = ToDoViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testSaveAndSelectToDo() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        val newItem = ToDoItem(
            title = "Buy groceries",
            description = "Milk, Bread, Eggs",
            category = "Shopping",
            priority = Priority.HIGH
        )

        viewModel.saveToDo(newItem)

        val state = viewModel.uiState.value
        assertEquals(1, state.toDos.size)
        assertEquals("Buy groceries", state.toDos[0].title)
        assertNotNull(state.selectedToDoId)
        assertEquals("Buy groceries", state.selectedToDo?.title)

        collectJob.cancel()
    }

    @Test
    fun testSearchFilter() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        viewModel.saveToDo(ToDoItem(title = "Task One", description = "Work task", category = "Work"))
        viewModel.saveToDo(ToDoItem(title = "Task Two", description = "Personal task", category = "Personal"))

        viewModel.setSearchQuery("Work")

        val state = viewModel.uiState.value
        assertEquals(1, state.filteredToDos.size)
        assertEquals("Task One", state.filteredToDos[0].title)

        collectJob.cancel()
    }

    @Test
    fun testCategoryFilter() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        viewModel.saveToDo(ToDoItem(title = "Grocery", category = "Shopping"))
        viewModel.saveToDo(ToDoItem(title = "Workout", category = "Health"))

        viewModel.setCategory("Health")

        val state = viewModel.uiState.value
        assertEquals(1, state.filteredToDos.size)
        assertEquals("Workout", state.filteredToDos[0].title)

        collectJob.cancel()
    }

    @Test
    fun testStatusFilter() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        val t1 = ToDoItem(title = "Pending Task", isCompleted = false)
        val t2 = ToDoItem(title = "Completed Task", isCompleted = true)
        viewModel.saveToDo(t1)
        viewModel.saveToDo(t2)

        viewModel.setFilterStatus(ToDoFilterStatus.PENDING)

        val pendingState = viewModel.uiState.value
        assertEquals(1, pendingState.filteredToDos.size)
        assertEquals("Pending Task", pendingState.filteredToDos[0].title)

        viewModel.setFilterStatus(ToDoFilterStatus.COMPLETED)

        val completedState = viewModel.uiState.value
        assertEquals(1, completedState.filteredToDos.size)
        assertEquals("Completed Task", completedState.filteredToDos[0].title)

        collectJob.cancel()
    }

    @Test
    fun testToggleCompleteRecurringTask() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        val now = System.currentTimeMillis()
        val item = ToDoItem(
            title = "Daily Meditation",
            dueDateMillis = now,
            recurrenceInterval = RecurrenceInterval.DAILY
        )
        viewModel.saveToDo(item)

        val savedItem = viewModel.uiState.value.toDos[0]
        viewModel.toggleComplete(savedItem)

        val updatedState = viewModel.uiState.value
        val updatedItem = updatedState.toDos[0]
        assertFalse(updatedItem.isCompleted)
        assertTrue(updatedItem.dueDateMillis!! > now)
        assertNotNull(updatedState.userMessage)
        assertEquals(UserMessage.TaskRescheduled(updatedItem.dueDateMillis), updatedState.userMessage)

        collectJob.cancel()
    }

    @Test
    fun testDeleteToDo() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        viewModel.saveToDo(ToDoItem(title = "Delete Me"))

        val savedId = viewModel.uiState.value.toDos[0].id
        viewModel.deleteToDo(savedId)

        val state = viewModel.uiState.value
        assertTrue(state.toDos.isEmpty())
        assertNull(state.selectedToDoId)

        collectJob.cancel()
    }

    @Test
    fun testOpenToDoFromExternalSelectsAndIsConsumedOnce() = runTest {
        val collectJob = backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        viewModel.saveToDo(ToDoItem(title = "From notification"))
        val savedId = viewModel.uiState.value.toDos[0].id
        viewModel.selectToDo(null)

        viewModel.openToDoFromExternal(savedId)

        assertEquals(savedId, viewModel.pendingOpenToDoId.value)
        assertEquals(savedId, viewModel.uiState.value.selectedToDoId)
        assertEquals("From notification", viewModel.uiState.value.selectedToDo?.title)

        viewModel.consumePendingOpenToDo()
        assertNull(viewModel.pendingOpenToDoId.value)
        assertEquals(savedId, viewModel.uiState.value.selectedToDoId)

        collectJob.cancel()
    }
}
