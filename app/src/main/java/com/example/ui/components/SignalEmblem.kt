package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.Accent
import com.example.ui.theme.AccentAction
import com.example.ui.theme.ArrowCyan
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.SignalDown
import com.example.ui.theme.SignalUp

private data class EmblemCandle(
    val x: Float,
    val wickTop: Float,
    val wickBottom: Float,
    val bodyTop: Float,
    val bodyBottom: Float,
    val isUp: Boolean
)

private val emblemCandles = listOf(
    EmblemCandle(24f, 62f, 82f, 68f, 77f, false),
    EmblemCandle(32f, 56f, 79f, 60f, 73f, true),
    EmblemCandle(40f, 50f, 74f, 56f, 66f, true),
    EmblemCandle(48f, 54f, 72f, 59f, 68f, false),
    EmblemCandle(56f, 44f, 68f, 49f, 61f, true),
    EmblemCandle(64f, 41f, 63f, 45f, 55f, true),
    EmblemCandle(72f, 45f, 61f, 48f, 56f, false),
    EmblemCandle(80f, 34f, 57f, 38f, 50f, true),
    EmblemCandle(88f, 26f, 50f, 30f, 43f, true)
)

@Composable
fun SignalEmblem(
    modifier: Modifier = Modifier,
    contentDesc: String? = null,
    animate: Boolean = true,
    glowAlpha: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "emblem")
    val outerAngle by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "outer_angle"
        )
    } else {
        transition.animateFloat(0f, 0f, infiniteRepeatable(tween(1000)), label = "outer_static")
    }
    val innerAngle by if (animate) {
        transition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "inner_angle"
        )
    } else {
        transition.animateFloat(0f, 0f, infiniteRepeatable(tween(1000)), label = "inner_static")
    }
    val pulse by if (animate) {
        transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        transition.animateFloat(1f, 1f, infiniteRepeatable(tween(1000)), label = "pulse_static")
    }

    val semanticsMod = if (contentDesc != null) {
        Modifier.semantics { contentDescription = contentDesc }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(semanticsMod)) {
        val dim = size.minDimension
        if (dim <= 0f) return@Canvas
        val scale = dim / 112f
        val ox = (size.width - dim) * 0.5f
        val oy = (size.height - dim) * 0.5f
        val center = Offset(ox + 56f * scale, oy + 56f * scale)

        // Pulsing outer cyan glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Accent.copy(alpha = 0.28f * pulse * glowAlpha),
                    AccentAction.copy(alpha = 0.12f * pulse * glowAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = 56f * scale
            ),
            radius = 56f * scale,
            center = center
        )

        // Deep core disc
        drawCircle(
            color = CanvasBg.copy(alpha = 0.90f),
            radius = 44f * scale,
            center = center
        )

        // Rotating outer dashed ring
        rotate(degrees = outerAngle, pivot = center) {
            drawCircle(
                color = Accent.copy(alpha = 0.65f),
                radius = 51f * scale,
                center = center,
                style = Stroke(
                    width = 1.5f * scale,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f * scale, 6f * scale), 0f)
                )
            )
        }

        // Counter-rotating inner dotted ring
        rotate(degrees = innerAngle, pivot = center) {
            drawCircle(
                color = ArrowCyan.copy(alpha = 0.45f),
                radius = 47f * scale,
                center = center,
                style = Stroke(
                    width = 1.1f * scale,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f * scale, 6f * scale), 0f)
                )
            )
        }

        // Solid ring border
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(Accent, AccentAction, SignalUp.copy(alpha = 0.7f), Accent),
                center = center
            ),
            radius = 43.5f * scale,
            center = center,
            style = Stroke(width = 1.8f * scale)
        )

        // Subtle inner radar grid
        val gridMin = 22f * scale
        val gridMax = 90f * scale
        listOf(38f, 56f, 74f).forEach { g ->
            drawLine(
                color = Accent.copy(alpha = 0.14f),
                start = Offset(ox + gridMin, oy + g * scale),
                end = Offset(ox + gridMax, oy + g * scale),
                strokeWidth = 0.8f * scale
            )
            drawLine(
                color = Accent.copy(alpha = 0.14f),
                start = Offset(ox + g * scale, oy + gridMin),
                end = Offset(ox + g * scale, oy + gridMax),
                strokeWidth = 0.8f * scale
            )
        }

        // Rising area fill under trend
        val areaPath = Path().apply {
            moveTo(ox + 22f * scale, oy + 82f * scale)
            lineTo(ox + 34f * scale, oy + 71f * scale)
            lineTo(ox + 48f * scale, oy + 65f * scale)
            lineTo(ox + 64f * scale, oy + 52f * scale)
            lineTo(ox + 80f * scale, oy + 41f * scale)
            lineTo(ox + 90f * scale, oy + 29f * scale)
            lineTo(ox + 90f * scale, oy + 84f * scale)
            close()
        }
        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    SignalUp.copy(alpha = 0.24f),
                    Accent.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                startY = oy + 28f * scale,
                endY = oy + 84f * scale
            )
        )

        // 9 Candlesticks
        for (c in emblemCandles) {
            val col = if (c.isUp) SignalUp else SignalDown
            drawLine(
                color = col.copy(alpha = 0.9f),
                start = Offset(ox + c.x * scale, oy + c.wickTop * scale),
                end = Offset(ox + c.x * scale, oy + c.wickBottom * scale),
                strokeWidth = 1.2f * scale,
                cap = StrokeCap.Round
            )
            val bodyW = 4.6f * scale
            val bodyH = (c.bodyBottom - c.bodyTop) * scale
            drawRoundRect(
                color = col,
                topLeft = Offset(ox + c.x * scale - bodyW * 0.5f, oy + c.bodyTop * scale),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(1.2f * scale, 1.2f * scale)
            )
        }

        // Rising cyan trend arrow
        val arrowPath = Path().apply {
            moveTo(ox + 22f * scale, oy + 77f * scale)
            lineTo(ox + 42f * scale, oy + 63f * scale)
            lineTo(ox + 56f * scale, oy + 57f * scale)
            lineTo(ox + 74f * scale, oy + 42f * scale)
            lineTo(ox + 89f * scale, oy + 24f * scale)
        }
        drawPath(
            path = arrowPath,
            color = ArrowCyan,
            style = Stroke(width = 2.4f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val tipPath = Path().apply {
            moveTo(ox + 81f * scale, oy + 24f * scale)
            lineTo(ox + 90f * scale, oy + 23f * scale)
            lineTo(ox + 89f * scale, oy + 32f * scale)
        }
        drawPath(
            path = tipPath,
            color = ArrowCyan,
            style = Stroke(width = 2.4f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Small glowing crest dot at top apex
        drawCircle(
            color = ArrowCyan.copy(alpha = 0.9f),
            radius = 2.6f * scale,
            center = Offset(ox + 90f * scale, oy + 23f * scale)
        )
    }
}
