package com.bschorno.remind_me.ui.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.data.repository.ToDoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

enum class ToDoFilterStatus(@StringRes val labelRes: Int) {
    ALL(R.string.filter_all),
    PENDING(R.string.filter_pending),
    COMPLETED(R.string.filter_completed)
}

enum class ToDoSortOrder(@StringRes val labelRes: Int) {
    DUE_DATE(R.string.sort_due_date),
    PRIORITY(R.string.sort_priority),
    TITLE(R.string.sort_title),
    CREATED_AT(R.string.sort_created_at)
}

/**
 * Snackbar messages, as typed values: the ViewModel has no Context, so the UI resolves them
 * to localized text (see MainAdaptiveContent).
 */
sealed interface UserMessage {
    data object TaskCreated : UserMessage
    data object TaskUpdated : UserMessage
    /** A recurring task was completed and moved to [nextDueMillis] (null if it has none). */
    data class TaskRescheduled(val nextDueMillis: Long?) : UserMessage
    data object TaskCompleted : UserMessage
    data object TaskMarkedActive : UserMessage
    data object TaskDeleted : UserMessage
}

data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val filterStatus: ToDoFilterStatus = ToDoFilterStatus.ALL,
    val sortOrder: ToDoSortOrder = ToDoSortOrder.DUE_DATE
)

data class DialogState(
    val isAddEditOpen: Boolean = false,
    val editingToDo: ToDoItem? = null,
    val userMessage: UserMessage? = null
)

data class ToDoUiState(
    val toDos: List<ToDoItem> = emptyList(),
    val filteredToDos: List<ToDoItem> = emptyList(),
    val selectedToDoId: Long? = null,
    val selectedToDo: ToDoItem? = null,
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val filterStatus: ToDoFilterStatus = ToDoFilterStatus.ALL,
    val sortOrder: ToDoSortOrder = ToDoSortOrder.DUE_DATE,
    val categories: List<String> = emptyList(),
    val isAddEditOpen: Boolean = false,
    val editingToDo: ToDoItem? = null,
    val userMessage: UserMessage? = null
)

class ToDoViewModel(
    private val repository: ToDoRepository
) : ViewModel() {

    private val _selectedToDoId = MutableStateFlow<Long?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _filterStatus = MutableStateFlow(ToDoFilterStatus.ALL)
    private val _sortOrder = MutableStateFlow(ToDoSortOrder.DUE_DATE)
    private val _isAddEditOpen = MutableStateFlow(false)
    private val _editingToDo = MutableStateFlow<ToDoItem?>(null)
    private val _userMessage = MutableStateFlow<UserMessage?>(null)

    private val _filterState = combine(
        _searchQuery,
        _selectedCategory,
        _filterStatus,
        _sortOrder
    ) { query, category, status, sort ->
        FilterState(query, category, status, sort)
    }

    private val _dialogState = combine(
        _isAddEditOpen,
        _editingToDo,
        _userMessage
    ) { isOpen, editing, msg ->
        DialogState(isOpen, editing, msg)
    }

    val uiState: StateFlow<ToDoUiState> = combine(
        repository.getToDos(),
        _filterState,
        _selectedToDoId,
        _dialogState
    ) { toDos, filterState, selectedId, dialogState ->

        val allCategories = toDos.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()

        var filtered = toDos.filter { item ->
            val matchesQuery = filterState.searchQuery.isBlank() ||
                    item.title.contains(filterState.searchQuery, ignoreCase = true) ||
                    item.description.contains(filterState.searchQuery, ignoreCase = true)

            val matchesCategory = filterState.selectedCategory == null ||
                    item.category.equals(filterState.selectedCategory, ignoreCase = true)

            val matchesStatus = when (filterState.filterStatus) {
                ToDoFilterStatus.ALL -> true
                ToDoFilterStatus.PENDING -> !item.isCompleted
                ToDoFilterStatus.COMPLETED -> item.isCompleted
            }

            matchesQuery && matchesCategory && matchesStatus
        }

        filtered = when (filterState.sortOrder) {
            ToDoSortOrder.DUE_DATE -> filtered.sortedWith(
                compareBy<ToDoItem> { it.isCompleted }
                    .thenByWithNullsLast { it.dueDateMillis }
                    .thenBy { it.priority.level }
            )
            ToDoSortOrder.PRIORITY -> filtered.sortedWith(
                compareBy<ToDoItem> { it.isCompleted }
                    .thenByDescending { it.priority.level }
                    .thenByWithNullsLast { it.dueDateMillis }
            )
            ToDoSortOrder.TITLE -> filtered.sortedWith(
                compareBy<ToDoItem> { it.isCompleted }
                    .thenBy { it.title.lowercase(Locale.getDefault()) }
            )
            ToDoSortOrder.CREATED_AT -> filtered.sortedWith(
                compareBy<ToDoItem> { it.isCompleted }
                    .thenByDescending { it.createdAtMillis }
            )
        }

        val selectedItem = toDos.find { it.id == selectedId }

        ToDoUiState(
            toDos = toDos,
            filteredToDos = filtered,
            selectedToDoId = selectedId,
            selectedToDo = selectedItem,
            searchQuery = filterState.searchQuery,
            selectedCategory = filterState.selectedCategory,
            filterStatus = filterState.filterStatus,
            sortOrder = filterState.sortOrder,
            categories = allCategories,
            isAddEditOpen = dialogState.isAddEditOpen,
            editingToDo = dialogState.editingToDo,
            userMessage = dialogState.userMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ToDoUiState()
    )

    private val _pendingOpenToDoId = MutableStateFlow<Long?>(null)

    /** One-shot request (e.g. from a notification tap) to show a To-Do in the detail pane. */
    val pendingOpenToDoId: StateFlow<Long?> = _pendingOpenToDoId

    fun selectToDo(id: Long?) {
        _selectedToDoId.value = id
    }

    fun openToDoFromExternal(id: Long) {
        _selectedToDoId.value = id
        _pendingOpenToDoId.value = id
    }

    fun consumePendingOpenToDo() {
        _pendingOpenToDoId.value = null
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun setFilterStatus(status: ToDoFilterStatus) {
        _filterStatus.value = status
    }

    fun setSortOrder(sortOrder: ToDoSortOrder) {
        _sortOrder.value = sortOrder
    }

    fun openAddToDo() {
        _editingToDo.value = null
        _isAddEditOpen.value = true
    }

    fun openEditToDo(item: ToDoItem) {
        _editingToDo.value = item
        _isAddEditOpen.value = true
    }

    fun closeAddEdit() {
        _isAddEditOpen.value = false
        _editingToDo.value = null
    }

    fun saveToDo(item: ToDoItem) {
        viewModelScope.launch {
            if (item.id == 0L) {
                val newId = repository.insertToDo(item)
                _selectedToDoId.value = newId
                _userMessage.value = UserMessage.TaskCreated
            } else {
                repository.updateToDo(item)
                _userMessage.value = UserMessage.TaskUpdated
            }
            closeAddEdit()
        }
    }

    fun toggleComplete(item: ToDoItem) {
        viewModelScope.launch {
            val updated = repository.toggleToDoCompletion(item.id)
            if (updated != null) {
                if (item.recurrenceInterval != RecurrenceInterval.NONE && !item.isCompleted) {
                    _userMessage.value = UserMessage.TaskRescheduled(updated.dueDateMillis)
                } else if (updated.isCompleted) {
                    _userMessage.value = UserMessage.TaskCompleted
                } else {
                    _userMessage.value = UserMessage.TaskMarkedActive
                }
            }
        }
    }

    fun deleteToDo(id: Long) {
        viewModelScope.launch {
            repository.deleteToDoById(id)
            if (_selectedToDoId.value == id) {
                _selectedToDoId.value = null
            }
            _userMessage.value = UserMessage.TaskDeleted
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}

private inline fun <T, R : Comparable<R>> Comparator<T>.thenByWithNullsLast(
    crossinline selector: (T) -> R?
): Comparator<T> {
    return this.thenComparing { a, b ->
        val v1 = selector(a)
        val v2 = selector(b)
        when {
            v1 == null && v2 == null -> 0
            v1 == null -> 1
            v2 == null -> -1
            else -> v1.compareTo(v2)
        }
    }
}

class ToDoViewModelFactory(
    private val repository: ToDoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ToDoViewModel::class.java)) {
            return ToDoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
