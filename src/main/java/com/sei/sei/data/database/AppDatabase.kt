package com.sei.sei.data.database

import android.content.Context
import androidx.room.*
import com.sei.sei.data.dao.TaskDao
import com.sei.sei.data.entity.Priority
import com.sei.sei.data.entity.Task

class PriorityConverter {
    @TypeConverter
    fun fromPriority(priority: Priority): Int = priority.ordinal

    @TypeConverter
    fun toPriority(value: Int): Priority = Priority.entries[value]
}

@Database(entities = [Task::class], version = 1, exportSchema = false)
@TypeConverters(PriorityConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sei_tasks_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

