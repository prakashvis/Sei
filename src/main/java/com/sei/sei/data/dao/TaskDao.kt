package com.sei.sei.data.dao

import androidx.room.*
import com.sei.sei.data.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTaskById(id: Int): Flow<Task?>

    @Query("""
        SELECT * FROM tasks 
        WHERE isCompleted = 0 
        AND dueDate IS NOT NULL 
        AND dueDate >= :startOfDay 
        AND dueDate < :endOfDay 
        ORDER BY dueTime ASC, priority DESC, createdAt DESC
    """)
    fun getTasksDueToday(startOfDay: Long, endOfDay: Long): Flow<List<Task>>

    @Query("""
        SELECT * FROM tasks 
        WHERE isCompleted = 0 
        AND (dueDate IS NULL OR dueDate >= :startOfTomorrow)
        ORDER BY dueDate ASC, priority DESC, createdAt DESC
    """)
    fun getUpcomingTasks(startOfTomorrow: Long): Flow<List<Task>>

    @Query("""
        SELECT * FROM tasks 
        WHERE isCompleted = 1 
        ORDER BY createdAt DESC
    """)
    fun getCompletedTasks(): Flow<List<Task>>

    @Query("""
        SELECT * FROM tasks 
        WHERE (title LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%')
        ORDER BY isCompleted ASC, createdAt DESC
    """)
    fun searchTasks(query: String): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)
}

