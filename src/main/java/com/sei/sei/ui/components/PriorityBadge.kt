package com.sei.sei.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sei.sei.data.entity.Priority
import com.sei.sei.ui.theme.*

@Composable
fun PriorityBadge(
    priority: Priority,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, text) = when (priority) {
        Priority.HIGH -> Pair(PriorityHighLight, "High")
        Priority.MEDIUM -> Pair(PriorityMediumLight, "Med")
        Priority.LOW -> Pair(PriorityLowLight, "Low")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor.copy(alpha = 0.7f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = when (priority) {
                Priority.HIGH -> Color(0xFFC62828)
                Priority.MEDIUM -> Color(0xFFE65100)
                Priority.LOW -> Color(0xFF2E7D32)
            }
        )
    }
}

@Preview
@Composable
private fun PriorityBadgePreview() {
    SeiTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PriorityBadge(priority = Priority.HIGH)
            PriorityBadge(priority = Priority.MEDIUM)
            PriorityBadge(priority = Priority.LOW)
        }
    }
}

