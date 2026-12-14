package io.nekohasekai.sfa.compose

import androidx.compose.animation.core.Animatable
import io.nekohasekai.sfa.compose.util.UiMotion
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Composable
fun LineChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    gridColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    animate: Boolean = true,
) {
    val animationProgress = remember { Animatable(if (animate) 0f else 1f) }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) }
    val linePath = remember { Path() }
    val fillPath = remember { Path() }

    LaunchedEffect(data) {
        if (animate) {
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = UiMotion.normalTween(),
            )
        }
    }

    Canvas(
        modifier =
        modifier
            .fillMaxWidth()
            .height(80.dp),
    ) {
        val width = size.width
        val height = size.height
        val maxValue = max(data.maxOrNull() ?: 1f, 1f) * 1.2f // Add 20% padding
        val pointCount = data.size

        // Draw horizontal grid lines
        val gridLineCount = 3
        val gridStroke = 1.dp.toPx()
        for (i in 0..gridLineCount) {
            val y = height * i / gridLineCount
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = gridStroke,
                pathEffect = dashEffect,
            )
        }

        if (pointCount > 1) {
            val spacing = width / (pointCount - 1).toFloat()
            val progress = if (animate) animationProgress.value else 1f
            val visibleLastIndex = ((pointCount - 1) * progress).toInt().coerceIn(0, pointCount - 1)

            fun pointY(value: Float): Float {
                val normalizedValue = (value / maxValue).coerceIn(0f, 1f)
                return height * (1 - normalizedValue)
            }

            linePath.reset()
            val firstY = pointY(data[0])
            linePath.moveTo(0f, firstY)
            for (i in 1..visibleLastIndex) {
                linePath.lineTo(i * spacing, pointY(data[i]))
            }

            drawPath(
                path = linePath,
                color = lineColor,
                style =
                Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            fillPath.reset()
            fillPath.addPath(linePath)
            val lastX = visibleLastIndex * spacing
            fillPath.lineTo(lastX, height)
            fillPath.lineTo(0f, height)
            fillPath.lineTo(0f, firstY)

            drawPath(
                path = fillPath,
                color = lineColor.copy(alpha = 0.1f),
            )
        }
    }
}
