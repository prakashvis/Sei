package com.sei.sei.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sei.sei.ui.theme.SeiTheme

@Composable
fun AnimatedCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedColor: Color = MaterialTheme.colorScheme.outline
) {
    val hapticFeedback = LocalHapticFeedback.current

    val transition = updateTransition(targetState = checked, label = "checkbox")

    val progress by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 400, easing = FastOutSlowInEasing)
            } else {
                tween(durationMillis = 200, easing = FastOutLinearInEasing)
            }
        },
        label = "checkProgress"
    ) { isChecked -> if (isChecked) 1f else 0f }

    val boxColor by animateColorAsState(
        targetValue = if (checked) checkedColor else uncheckedColor,
        animationSpec = tween(300),
        label = "boxColor"
    )

    val scale by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                keyframes {
                    durationMillis = 400
                    1f at 0
                    1.2f at 150
                    0.9f at 250
                    1f at 400
                }
            } else {
                tween(200)
            }
        },
        label = "scale"
    ) { if (it) 1f else 1f }

    Canvas(
        modifier = modifier
            .size(28.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!checked) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onCheckedChange(!checked)
            }
    ) {
        val canvasSize = size.minDimension * scale
        val cornerRadius = canvasSize * 0.25f
        val strokeWidth = canvasSize * 0.08f

        // Draw rounded rectangle border
        drawRoundRect(
            color = boxColor,
            topLeft = Offset(
                (size.width - canvasSize) / 2 + strokeWidth,
                (size.height - canvasSize) / 2 + strokeWidth
            ),
            size = Size(canvasSize - strokeWidth * 2, canvasSize - strokeWidth * 2),
            cornerRadius = CornerRadius(cornerRadius),
            style = if (checked) {
                Stroke(width = 0f) // Will be filled
            } else {
                Stroke(width = strokeWidth)
            }
        )

        // Fill when checked
        if (progress > 0f) {
            drawRoundRect(
                color = boxColor.copy(alpha = progress),
                topLeft = Offset(
                    (size.width - canvasSize) / 2 + strokeWidth,
                    (size.height - canvasSize) / 2 + strokeWidth
                ),
                size = Size(canvasSize - strokeWidth * 2, canvasSize - strokeWidth * 2),
                cornerRadius = CornerRadius(cornerRadius)
            )
        }

        // Draw checkmark
        if (progress > 0f) {
            val checkPath = Path().apply {
                val startX = size.width * 0.28f
                val startY = size.height * 0.52f
                val midX = size.width * 0.42f
                val midY = size.height * 0.68f
                val endX = size.width * 0.72f
                val endY = size.height * 0.35f

                moveTo(startX, startY)
                if (progress <= 0.5f) {
                    val p = progress * 2
                    lineTo(
                        startX + (midX - startX) * p,
                        startY + (midY - startY) * p
                    )
                } else {
                    lineTo(midX, midY)
                    val p = (progress - 0.5f) * 2
                    lineTo(
                        midX + (endX - midX) * p,
                        midY + (endY - midY) * p
                    )
                }
            }
            drawPath(
                path = checkPath,
                color = Color.White,
                style = Stroke(
                    width = strokeWidth * 1.5f,
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Preview
@Composable
private fun AnimatedCheckboxPreview() {
    SeiTheme {
        var checked by remember { mutableStateOf(false) }
        AnimatedCheckbox(checked = checked, onCheckedChange = { checked = it })
    }
}

