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
    suspend fun rescheduleAllNotifications()
}
