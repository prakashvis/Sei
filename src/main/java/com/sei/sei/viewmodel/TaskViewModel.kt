package com.sei.sei.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sei.sei.data.database.AppDatabase
import com.sei.sei.data.entity.Priority
import com.sei.sei.data.entity.Task
import com.sei.sei.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    val todayTasks: StateFlow<List<Task>>
    val upcomingTasks: StateFlow<List<Task>>
    val completedTasks: StateFlow<List<Task>>
    val searchResults: StateFlow<List<Task>>

    private val _taskCompletedEvent = MutableSharedFlow<Unit>()
    val taskCompletedEvent: SharedFlow<Unit> = _taskCompletedEvent.asSharedFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())

        todayTasks = repository.getTodayTasks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        upcomingTasks = repository.getUpcomingTasks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        completedTasks = repository.getCompletedTasks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        searchResults = _searchQuery
            .debounce(300)
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    flowOf(emptyList())
                } else {
                    repository.searchTasks(query)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getTaskById(id: Int): Flow<Task?> = repository.getTaskById(id)

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
        if (!active) {
            _searchQuery.value = ""
        }
    }

    fun addTask(
        title: String,
        description: String = "",
        priority: Priority = Priority.MEDIUM,
        dueDate: Long? = null,
        dueTime: Long? = null,
        hasReminder: Boolean = false
    ) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                priority = priority,
                dueDate = dueDate,
                dueTime = dueTime,
                hasReminder = hasReminder
            )
            repository.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun toggleComplete(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updated)
            if (updated.isCompleted) {
                _taskCompletedEvent.emit(Unit)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun deleteTaskById(id: Int) {
        viewModelScope.launch {
            repository.deleteTaskById(id)
        }
    }
}

