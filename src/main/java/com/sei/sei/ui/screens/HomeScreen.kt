package com.sei.sei.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sei.sei.data.entity.Task
import com.sei.sei.ui.components.EmptyState
import com.sei.sei.ui.components.SwipeableTaskCard
import com.sei.sei.ui.theme.SeiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    todayTasks: List<Task>,
    upcomingTasks: List<Task>,
    completedTasks: List<Task>,
    searchResults: List<Task>,
    searchQuery: String,
    isSearchActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskCheckedChange: (Task, Boolean) -> Unit,
    onTaskDelete: (Task) -> Unit,
    onTaskEdit: (Task) -> Unit,
    onAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            if (isSearchActive) {
                SearchBar(
                    inputField = {
                        SearchBarDefaults.InputField(
                            query = searchQuery,
                            onQueryChange = onSearchQueryChange,
                            onSearch = {},
                            expanded = false,
                            onExpandedChange = {},
                            placeholder = { Text("Search tasks...") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            },
                            trailingIcon = {
                                IconButton(onClick = { onSearchActiveChange(false) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close search")
                                }
                            }
                        )
                    },
                    expanded = false,
                    onExpandedChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {}
            } else {
                TopAppBar(
                    title = {
                        Text(
                            "Sei",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = { onSearchActiveChange(true) }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTask,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.large
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add task",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (isSearchActive && searchQuery.isNotBlank()) {
            // Search results
            if (searchResults.isEmpty()) {
                EmptyState(
                    title = "No results found",
                    subtitle = "Try a different search term",
                    modifier = Modifier.padding(paddingValues)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = searchResults,
                        key = { it.id }
                    ) { task ->
                        SwipeableTaskCard(
                            task = task,
                            onCheckedChange = { onTaskCheckedChange(task, it) },
                            onClick = { onTaskClick(task) },
                            onDelete = { onTaskDelete(task) },
                            onEdit = { onTaskEdit(task) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        } else {
            // Main task list
            val allEmpty = todayTasks.isEmpty() && upcomingTasks.isEmpty() && completedTasks.isEmpty()

            if (allEmpty) {
                EmptyState(
                    title = "No tasks yet",
                    subtitle = "Tap + to add your first task",
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Today section
                    if (todayTasks.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Today")
                        }
                        items(
                            items = todayTasks,
                            key = { "today_${it.id}" }
                        ) { task ->
                            SwipeableTaskCard(
                                task = task,
                                onCheckedChange = { onTaskCheckedChange(task, it) },
                                onClick = { onTaskClick(task) },
                                onDelete = { onTaskDelete(task) },
                                onEdit = { onTaskEdit(task) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    // Upcoming section
                    if (upcomingTasks.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Upcoming",
                                modifier = Modifier.padding(top = if (todayTasks.isNotEmpty()) 8.dp else 0.dp)
                            )
                        }
                        items(
                            items = upcomingTasks,
                            key = { "upcoming_${it.id}" }
                        ) { task ->
                            SwipeableTaskCard(
                                task = task,
                                onCheckedChange = { onTaskCheckedChange(task, it) },
                                onClick = { onTaskClick(task) },
                                onDelete = { onTaskDelete(task) },
                                onEdit = { onTaskEdit(task) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    // Completed section
                    if (completedTasks.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Completed",
                                modifier = Modifier.padding(
                                    top = if (todayTasks.isNotEmpty() || upcomingTasks.isNotEmpty()) 8.dp else 0.dp
                                )
                            )
                        }
                        items(
                            items = completedTasks,
                            key = { "completed_${it.id}" }
                        ) { task ->
                            SwipeableTaskCard(
                                task = task,
                                onCheckedChange = { onTaskCheckedChange(task, it) },
                                onClick = { onTaskClick(task) },
                                onDelete = { onTaskDelete(task) },
                                onEdit = { onTaskEdit(task) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    // Bottom spacer for FAB
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@Preview
@Composable
private fun HomeScreenPreview() {
    SeiTheme {
        HomeScreen(
            todayTasks = emptyList(),
            upcomingTasks = emptyList(),
            completedTasks = emptyList(),
            searchResults = emptyList(),
            searchQuery = "",
            isSearchActive = false,
            onSearchQueryChange = {},
            onSearchActiveChange = {},
            onTaskClick = {},
            onTaskCheckedChange = { _, _ -> },
            onTaskDelete = {},
            onTaskEdit = {},
            onAddTask = {}
        )
    }
}

