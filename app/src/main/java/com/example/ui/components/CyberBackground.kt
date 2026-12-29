package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.Accent
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.GlowRadialCenter
import com.example.ui.theme.GlowRadialEdge
import kotlin.math.hypot
import kotlin.random.Random

private class ParticleNode(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float
)

@Composable
fun CyberBackground(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_bg")
    val gridScroll by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grid_scroll"
    )
    val scanBeam by infiniteTransition.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_beam"
    )

    val particles = remember {
        val rng = Random(42)
        List(28) {
            ParticleNode(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                vx = (rng.nextFloat() - 0.5f) * 0.028f,
                vy = (rng.nextFloat() - 0.5f) * 0.022f,
                radius = 1.3f + rng.nextFloat() * 1.6f
            )
        }
    }
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    for (p in particles) {
                        p.x += p.vx * dt
                        p.y += p.vy * dt
                        if (p.x < 0f) p.x += 1f
                        if (p.x > 1f) p.x -= 1f
                        if (p.y < 0f) p.y += 1f
                        if (p.y > 1f) p.y -= 1f
                    }
                    frameTick = nanos
                }
                lastNanos = nanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Deep base canvas
        drawRect(color = CanvasBg)

        // Atmospheric radial glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GlowRadialCenter, Color.Transparent),
                center = Offset(w * 0.18f, h * 0.14f),
                radius = w.coerceAtLeast(h) * 0.65f
            ),
            radius = w.coerceAtLeast(h) * 0.65f,
            center = Offset(w * 0.18f, h * 0.14f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GlowRadialEdge, Color.Transparent),
                center = Offset(w * 0.88f, h * 0.82f),
                radius = w.coerceAtLeast(h) * 0.55f
            ),
            radius = w.coerceAtLeast(h) * 0.55f,
            center = Offset(w * 0.88f, h * 0.82f)
        )

        // Animated perspective scrolling floor grid
        val horizonY = h * 0.56f
        val floorH = h - horizonY
        val vanishX = w * 0.5f

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Accent.copy(alpha = 0.055f),
                    Accent.copy(alpha = 0.10f)
                ),
                startY = horizonY,
                endY = h
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, floorH)
        )

        // Vertical perspective rays
        val colCount = 12
        for (i in -colCount..colCount) {
            val spread = i.toFloat() / colCount.toFloat()
            val bottomX = vanishX + spread * w * 1.45f
            drawLine(
                color = Accent.copy(alpha = 0.10f * (1f - kotlin.math.abs(spread) * 0.45f)),
                start = Offset(vanishX + spread * w * 0.08f, horizonY),
                end = Offset(bottomX, h),
                strokeWidth = 1f
            )
        }

        // Scrolling horizontal perspective bars
        val rowCount = 11
        for (r in 0 until rowCount) {
            val rawT = (r + gridScroll) / rowCount.toFloat()
            val t = rawT * rawT
            val y = horizonY + t * floorH
            drawLine(
                color = Accent.copy(alpha = (0.04f + 0.13f * t)),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
        }

        // Touch frameTick to ensure redraw on particle updates
        if (frameTick >= 0L) {
            val linkDist = 115f * density
            for (i in particles.indices) {
                val a = particles[i]
                val ax = a.x * w
                val ay = a.y * h
                for (j in i + 1 until particles.size) {
                    val b = particles[j]
                    val bx = b.x * w
                    val by = b.y * h
                    val d = hypot(ax - bx, ay - by)
                    if (d < linkDist) {
                        val alpha = (1f - d / linkDist) * 0.18f
                        drawLine(
                            color = Accent.copy(alpha = alpha),
                            start = Offset(ax, ay),
                            end = Offset(bx, by),
                            strokeWidth = 1f
                        )
                    }
                }
            }
            for (p in particles) {
                drawCircle(
                    color = Accent.copy(alpha = 0.50f),
                    radius = p.radius * density * 0.85f,
                    center = Offset(p.x * w, p.y * h)
                )
            }
        }

        // Subtle CRT scanlines
        val lineStep = (4f * density).coerceAtLeast(3f)
        var sy = 0f
        while (sy < h) {
            drawLine(
                color = Color.Black.copy(alpha = 0.10f),
                start = Offset(0f, sy),
                end = Offset(w, sy),
                strokeWidth = 1f
            )
            sy += lineStep
        }

        // Moving horizontal cyan scan beam
        val beamY = h * scanBeam
        val beamH = h * 0.10f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Accent.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                startY = beamY - beamH * 0.5f,
                endY = beamY + beamH * 0.5f
            ),
            topLeft = Offset(0f, beamY - beamH * 0.5f),
            size = Size(w, beamH)
        )
    }
}
