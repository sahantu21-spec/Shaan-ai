package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.TradingEngine
import com.example.model.CandlePoint
import com.example.model.Direction
import com.example.ui.theme.Accent
import com.example.ui.theme.ChartBg
import com.example.ui.theme.CyberFieldShape
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDim
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Line
import com.example.ui.theme.SignalDown
import com.example.ui.theme.SignalUp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun CandleChart(
    candles: List<CandlePoint>,
    isSimulation: Boolean,
    runId: String,
    modifier: Modifier = Modifier
) {
    if (candles.isEmpty()) return

    var selectedIndex by remember(runId) { mutableStateOf<Int?>(null) }
    val entranceProgress = remember(runId) { Animatable(0f) }
    val sweepProgress = remember(runId) { Animatable(0f) }

    LaunchedEffect(runId) {
        entranceProgress.snapTo(0f)
        sweepProgress.snapTo(0f)
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(runId) {
        sweepProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = LinearEasing)
        )
    }

    val minLow = remember(candles) { candles.minOf { it.low } }
    val maxHigh = remember(candles) { candles.maxOf { it.high } }
    val rawRange = (maxHigh - minLow).takeIf { it > 0.0 } ?: 1.0
    val pad = rawRange * 0.14
    val chartMin = minLow - pad
    val chartMax = maxHigh + pad
    val chartRange = (chartMax - chartMin).coerceAtLeast(1e-9)

    val textMeasurer = rememberTextMeasurer()
    val chartCd = stringResource(R.string.chart_cd)
    val activeCandle = selectedIndex?.let { candles.getOrNull(it) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CyberFieldShape)
            .background(ChartBg)
            .border(1.dp, FieldBorder, CyberFieldShape)
            .padding(12.dp)
            .testTag("candle_chart")
    ) {
        // Header readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (activeCandle != null) {
                val diff = activeCandle.close - activeCandle.open
                val diffSign = if (diff >= 0) "+" else ""
                val diffColor = if (diff >= 0) SignalUp else SignalDown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "#${activeCandle.index}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "O ${TradingEngine.formatPrice(activeCandle.open)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = InkDim),
                        maxLines = 1
                    )
                    Text(
                        text = "C ${TradingEngine.formatPrice(activeCandle.close)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Ink),
                        maxLines = 1
                    )
                    Text(
                        text = "$diffSign${TradingEngine.formatPrice(diff)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = diffColor,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
                if (activeCandle.sweep != null) {
                    val isUpSweep = activeCandle.sweep == Direction.UP
                    CyberBadge(
                        text = if (isUpSweep) "Sweep UP" else "Sweep DOWN",
                        textColor = if (isUpSweep) SignalUp else SignalDown,
                        backgroundColor = (if (isUpSweep) SignalUp else SignalDown).copy(alpha = 0.14f),
                        borderColor = (if (isUpSweep) SignalUp else SignalDown).copy(alpha = 0.5f)
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.chart_last_candles, candles.size) +
                        " · " +
                        stringResource(
                            if (isSimulation) R.string.chart_simulated_wicks
                            else R.string.chart_close_to_close
                        ),
                    style = MaterialTheme.typography.labelSmall.copy(color = InkDim),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LegendDot(color = SignalUp, label = "UP")
                    LegendDot(color = SignalDown, label = "DOWN")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val labelStyle = remember {
            TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = InkDim.copy(alpha = 0.85f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .semantics { contentDescription = chartCd }
                .pointerInput(candles, runId) {
                    detectTapGestures(
                        onTap = { offset ->
                            val plotRightPadding = 74.dp.toPx()
                            val plotWidth = (size.width - plotRightPadding).coerceAtLeast(1f)
                            val relX = offset.x.coerceIn(0f, plotWidth)
                            val idx = ((relX / plotWidth) * candles.size)
                                .toInt()
                                .coerceIn(0, candles.lastIndex)
                            selectedIndex = if (selectedIndex == idx) null else idx
                        }
                    )
                }
                .pointerInput(candles, runId) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, _ ->
                            val plotRightPadding = 74.dp.toPx()
                            val plotWidth = (size.width - plotRightPadding).coerceAtLeast(1f)
                            val relX = change.position.x.coerceIn(0f, plotWidth)
                            selectedIndex = ((relX / plotWidth) * candles.size)
                                .toInt()
                                .coerceIn(0, candles.lastIndex)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                val topPad = 12.dp.toPx()
                val bottomPad = 14.dp.toPx()
                val rightLabelWidth = 70.dp.toPx()
                val plotW = (w - rightLabelWidth - 8.dp.toPx()).coerceAtLeast(1f)
                val plotH = (h - topPad - bottomPad).coerceAtLeast(1f)

                fun priceToY(p: Double): Float {
                    val norm = ((p - chartMin) / chartRange).toFloat().coerceIn(0f, 1f)
                    return topPad + (1f - norm) * plotH
                }

                // Horizontal dashed grid + right-aligned price labels
                val gridLines = 4
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                for (i in 0..gridLines) {
                    val ratio = i.toFloat() / gridLines.toFloat()
                    val y = topPad + ratio * plotH
                    val priceVal = chartMax - ratio * chartRange
                    drawLine(
                        color = Line.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(plotW, y),
                        strokeWidth = 1f,
                        pathEffect = dashEffect
                    )
                    val measured = textMeasurer.measure(
                        text = TradingEngine.formatPrice(priceVal),
                        style = labelStyle
                    )
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(
                            x = plotW + 8.dp.toPx(),
                            y = (y - measured.size.height * 0.5f).coerceIn(0f, h - measured.size.height)
                        )
                    )
                }

                val step = plotW / candles.size.toFloat()
                val bodyWidth = (step * 0.62f).coerceIn(3.dp.toPx(), 12.dp.toPx())
                val midY = topPad + plotH * 0.5f
                val progress = entranceProgress.value

                candles.forEachIndexed { idx, c ->
                    val cx = idx * step + step * 0.5f
                    val isUp = c.close >= c.open
                    val col = if (isUp) SignalUp else SignalDown

                    val rawHighY = priceToY(c.high)
                    val rawLowY = priceToY(c.low)
                    val rawOpenY = priceToY(c.open)
                    val rawCloseY = priceToY(c.close)

                    val highY = midY + (rawHighY - midY) * progress
                    val lowY = midY + (rawLowY - midY) * progress
                    val openY = midY + (rawOpenY - midY) * progress
                    val closeY = midY + (rawCloseY - midY) * progress

                    val isLast = idx == candles.lastIndex
                    val isSelected = idx == selectedIndex

                    // Latest candle aura
                    if (isLast || isSelected) {
                        drawRect(
                            color = (if (isSelected) Accent else col).copy(alpha = if (isSelected) 0.14f else 0.08f),
                            topLeft = Offset(cx - step * 0.5f, topPad),
                            size = Size(step, plotH)
                        )
                    }

                    // Wick
                    drawLine(
                        color = col.copy(alpha = 0.85f),
                        start = Offset(cx, highY),
                        end = Offset(cx, lowY),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Body
                    val topY = min(openY, closeY)
                    val bodyH = max(abs(closeY - openY), 2.dp.toPx())
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(cx - bodyWidth * 0.5f, topY),
                        size = Size(bodyWidth, bodyH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )

                    // Liquidity sweep dot
                    if (c.sweep != null) {
                        val isSweepUp = c.sweep == Direction.UP
                        val dotColor = if (isSweepUp) SignalUp else SignalDown
                        val dotY = if (isSweepUp) {
                            (lowY + 8.dp.toPx()).coerceAtMost(h - 4.dp.toPx())
                        } else {
                            (highY - 8.dp.toPx()).coerceAtLeast(4.dp.toPx())
                        }
                        drawCircle(
                            color = dotColor.copy(alpha = 0.28f),
                            radius = 6.dp.toPx(),
                            center = Offset(cx, dotY)
                        )
                        drawCircle(
                            color = dotColor,
                            radius = 3.dp.toPx(),
                            center = Offset(cx, dotY)
                        )
                    }

                    // Selected candle highlight ring
                    if (isSelected) {
                        val selMidY = (openY + closeY) * 0.5f
                        drawCircle(
                            color = Accent,
                            radius = 5.dp.toPx(),
                            center = Offset(cx, selMidY),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }

                // Vertical crosshair when inspecting
                selectedIndex?.let { selIdx ->
                    val cx = selIdx * step + step * 0.5f
                    drawLine(
                        color = Accent.copy(alpha = 0.7f),
                        start = Offset(cx, topPad),
                        end = Offset(cx, topPad + plotH),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                    )
                }

                // Horizontal cyan sweep beam animation on new run
                val beamT = sweepProgress.value
                if (beamT in 0.01f..0.99f) {
                    val beamX = beamT * plotW
                    val beamW = 48.dp.toPx()
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Accent.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            startX = beamX - beamW,
                            endX = beamX + beamW
                        ),
                        topLeft = Offset((beamX - beamW).coerceAtLeast(0f), topPad),
                        size = Size(beamW * 2f, plotH)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = InkDim,
                fontSize = 10.sp
            )
        )
    }
}
