package com.sei.sei.navigation

import android.media.MediaPlayer
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sei.sei.R
import com.sei.sei.data.entity.Priority
import com.sei.sei.notification.ReminderScheduler
import com.sei.sei.ui.screens.AddEditScreen
import com.sei.sei.ui.screens.HomeScreen
import com.sei.sei.ui.screens.TaskDetailScreen
import com.sei.sei.viewmodel.TaskViewModel

object Routes {
    const val HOME = "home"
    const val ADD_EDIT = "add_edit"
    const val TASK_DETAIL = "task_detail"
}

@Composable
fun SeiNavGraph(
    viewModel: TaskViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Sound player for completion
    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.completion_ting)?.apply {
            setVolume(0.7f, 0.7f)
        }
    }

    // Listen for task completion events
    LaunchedEffect(Unit) {
        viewModel.taskCompletedEvent.collect {
            try {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        mp.seekTo(0)
                    }
                    mp.start()
                }
            } catch (_: Exception) {
                // Ignore playback errors
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(Routes.HOME) {
            val todayTasks by viewModel.todayTasks.collectAsStateWithLifecycle()
            val upcomingTasks by viewModel.upcomingTasks.collectAsStateWithLifecycle()
            val completedTasks by viewModel.completedTasks.collectAsStateWithLifecycle()
            val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()

            HomeScreen(
                todayTasks = todayTasks,
                upcomingTasks = upcomingTasks,
                completedTasks = completedTasks,
                searchResults = searchResults,
                searchQuery = searchQuery,
                isSearchActive = isSearchActive,
                onSearchQueryChange = viewModel::setSearchQuery,
                onSearchActiveChange = viewModel::setSearchActive,
                onTaskClick = { task ->
                    navController.navigate("${Routes.TASK_DETAIL}/${task.id}")
                },
                onTaskCheckedChange = { task, _ ->
                    viewModel.toggleComplete(task)
                },
                onTaskDelete = { task ->
                    viewModel.deleteTask(task)
                },
                onTaskEdit = { task ->
                    navController.navigate("${Routes.ADD_EDIT}?taskId=${task.id}")
                },
                onAddTask = {
                    navController.navigate(Routes.ADD_EDIT)
                }
            )
        }

        composable(
            route = "${Routes.ADD_EDIT}?taskId={taskId}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1
            val task by viewModel.getTaskById(taskId).collectAsStateWithLifecycle(initialValue = null)

            AddEditScreen(
                task = if (taskId != -1) task else null,
                onSave = { title, description, priority, dueDate, dueTime, hasReminder ->
                    if (taskId != -1 && task != null) {
                        val updatedTask = task!!.copy(
                            title = title,
                            description = description,
                            priority = priority,
                            dueDate = dueDate,
                            dueTime = dueTime,
                            hasReminder = hasReminder
                        )
                        viewModel.updateTask(updatedTask)

                        // Handle reminder
                        if (hasReminder && dueDate != null) {
                            val triggerTime = calculateTriggerTime(dueDate, dueTime)
                            if (triggerTime > System.currentTimeMillis()) {
                                ReminderScheduler.scheduleReminder(
                                    context, taskId, title, description, triggerTime
                                )
                            }
                        } else {
                            ReminderScheduler.cancelReminder(context, taskId)
                        }
                    } else {
                        viewModel.addTask(title, description, priority, dueDate, dueTime, hasReminder)
                        // Note: For new tasks, we'd need the ID. For simplicity, reminders for
                        // new tasks can be handled via a more sophisticated approach.
                    }
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${Routes.TASK_DETAIL}/{taskId}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: return@composable
            val task by viewModel.getTaskById(taskId).collectAsStateWithLifecycle(initialValue = null)

            TaskDetailScreen(
                task = task,
                onToggleComplete = { viewModel.toggleComplete(it) },
                onEdit = { t ->
                    navController.navigate("${Routes.ADD_EDIT}?taskId=${t.id}")
                },
                onDelete = { t ->
                    viewModel.deleteTask(t)
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

private fun calculateTriggerTime(dueDate: Long, dueTime: Long?): Long {
    return if (dueTime != null) {
        val dateCal = java.util.Calendar.getInstance().apply { timeInMillis = dueDate }
        val timeCal = java.util.Calendar.getInstance().apply { timeInMillis = dueTime }
        dateCal.set(java.util.Calendar.HOUR_OF_DAY, timeCal.get(java.util.Calendar.HOUR_OF_DAY))
        dateCal.set(java.util.Calendar.MINUTE, timeCal.get(java.util.Calendar.MINUTE))
        dateCal.set(java.util.Calendar.SECOND, 0)
        dateCal.timeInMillis
    } else {
        // Default to 9 AM on the due date
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = dueDate
            set(java.util.Calendar.HOUR_OF_DAY, 9)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
        }
        cal.timeInMillis
    }
}

