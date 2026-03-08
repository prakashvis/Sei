package com.sei.sei.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sei.sei.data.entity.Priority
import com.sei.sei.data.entity.Task
import com.sei.sei.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TaskCard(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val cardColor = if (task.isCompleted) {
        if (isDark) CompletedCardDark else CompletedCardLight
    } else {
        when (task.priority) {
            Priority.HIGH -> if (isDark) CardHighPriorityDark else CardHighPriorityLight
            Priority.MEDIUM -> if (isDark) CardMediumPriorityDark else CardMediumPriorityLight
            Priority.LOW -> if (isDark) CardLowPriorityDark else CardLowPriorityLight
        }
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (task.isCompleted) 0.dp else 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedCheckbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange,
                checkedColor = when (task.priority) {
                    Priority.HIGH -> if (isDark) PriorityHighDark else PriorityHighLight
                    Priority.MEDIUM -> if (isDark) PriorityMediumDark else PriorityMediumLight
                    Priority.LOW -> if (isDark) PriorityLowDark else PriorityLowLight
                }
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isCompleted) {
                        if (isDark) CompletedTextDark else CompletedTextLight
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (task.isCompleted) {
                            if (isDark) CompletedTextDark else CompletedTextLight
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (task.dueDate != null && !task.isCompleted) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                        Text(
                            text = dateFormat.format(Date(task.dueDate)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (task.dueTime != null) {
                            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                            Text(
                                text = timeFormat.format(Date(task.dueTime)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!task.isCompleted) {
                PriorityBadge(priority = task.priority)
            }
        }
    }
}

@Preview
@Composable
private fun TaskCardPreview() {
    SeiTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskCard(
                task = Task(
                    id = 1,
                    title = "Design new UI",
                    description = "Create a modern interface",
                    priority = Priority.HIGH,
                    dueDate = System.currentTimeMillis()
                ),
                onCheckedChange = {},
                onClick = {}
            )
            TaskCard(
                task = Task(
                    id = 2,
                    title = "Completed task",
                    isCompleted = true,
                    priority = Priority.LOW
                ),
                onCheckedChange = {},
                onClick = {}
            )
        }
    }
}

