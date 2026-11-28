package com.bschorno.remind_me.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ToDoDao {
    @Query("SELECT * FROM todo_items ORDER BY isCompleted ASC, CASE WHEN dueDateMillis IS NULL THEN 1 ELSE 0 END, dueDateMillis ASC, createdAtMillis DESC")
    fun getAllToDos(): Flow<List<ToDoEntity>>

    @Query("SELECT * FROM todo_items WHERE id = :id")
    fun getToDoById(id: Long): Flow<ToDoEntity?>

    @Query("SELECT * FROM todo_items WHERE id = :id")
    suspend fun getToDoByIdDirect(id: Long): ToDoEntity?

    @Query("SELECT * FROM todo_items WHERE isCompleted = 0 AND dueDateMillis IS NOT NULL")
    suspend fun getPendingToDosWithDueDates(): List<ToDoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToDo(entity: ToDoEntity): Long

    @Update
    suspend fun updateToDo(entity: ToDoEntity)

    @Delete
    suspend fun deleteToDo(entity: ToDoEntity)

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun deleteToDoById(id: Long)
}
