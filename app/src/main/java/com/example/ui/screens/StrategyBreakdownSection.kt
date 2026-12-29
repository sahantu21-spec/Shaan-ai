package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Direction
import com.example.model.LiquiditySweepInfo
import com.example.model.StrategyResult
import com.example.ui.components.CyberBadge
import com.example.ui.theme.Accent
import com.example.ui.theme.AccentSoftBg
import com.example.ui.theme.CyberFieldShape
import com.example.ui.theme.FieldBg
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDim
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Line
import com.example.ui.theme.SignalDown
import com.example.ui.theme.SignalDownBg
import com.example.ui.theme.SignalDownBorder
import com.example.ui.theme.SignalUp
import com.example.ui.theme.SignalUpBg
import com.example.ui.theme.SignalUpBorder
import com.example.ui.theme.SignalWarn
import com.example.ui.theme.SignalWarnBg
import com.example.ui.theme.SignalWarnBorder
import java.util.Locale

@Composable
fun StrategyBreakdownSection(
    strategies: List<StrategyResult>,
    rsi14: Double,
    breakEven: Double,
    liquiditySweep: LiquiditySweepInfo?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.strategies_title),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Ink,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            CyberBadge(
                text = stringResource(R.string.rsi_label, String.format(Locale.US, "%.1f", rsi14)),
                textColor = Accent,
                backgroundColor = AccentSoftBg,
                borderColor = FieldBorder
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CyberFieldShape)
                .background(FieldBg)
                .border(1.dp, FieldBorder, CyberFieldShape)
        ) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Accent.copy(alpha = 0.06f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.col_strategy),
                    style = MaterialTheme.typography.labelSmall.copy(color = InkDim),
                    modifier = Modifier.weight(1.6f)
                )
                Text(
                    text = stringResource(R.string.col_reading),
                    style = MaterialTheme.typography.labelSmall.copy(color = InkDim),
                    modifier = Modifier.width(84.dp)
                )
                Text(
                    text = stringResource(R.string.col_hit_rate),
                    style = MaterialTheme.typography.labelSmall.copy(color = InkDim)
                )
            }

            strategies.forEachIndexed { index, strat ->
                HorizontalDivider(color = Line.copy(alpha = 0.55f), thickness = 1.dp)
                val isAboveBe = strat.trades > 0 && strat.winRate > breakEven
                val hitColor = when {
                    strat.trades == 0 -> InkDim
                    isAboveBe -> SignalUp
                    else -> SignalDown
                }
                val (badgeText, badgeColor, badgeBg, badgeBorder, badgeIcon) = when (strat.current) {
                    Direction.UP -> Tuple5(
                        "UP", SignalUp, SignalUpBg, SignalUpBorder,
                        Icons.AutoMirrored.Outlined.TrendingUp
                    )
                    Direction.DOWN -> Tuple5(
                        "DOWN", SignalDown, SignalDownBg, SignalDownBorder,
                        Icons.AutoMirrored.Outlined.TrendingDown
                    )
                    Direction.WAIT -> Tuple5(
                        "WAIT", SignalWarn, SignalWarnBg, SignalWarnBorder,
                        Icons.Outlined.Remove
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.6f).padding(end = 8.dp)) {
                        Text(
                            text = strat.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Ink,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strat.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = InkDim),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    CyberBadge(
                        text = badgeText,
                        textColor = badgeColor,
                        backgroundColor = badgeBg,
                        borderColor = badgeBorder,
                        leadingIcon = badgeIcon,
                        modifier = Modifier.width(84.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (strat.trades > 0) {
                                String.format(Locale.US, "%.1f%%", strat.winRate * 100.0)
                            } else {
                                "—"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = hitColor,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${strat.wins}/${strat.trades}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = InkDim
                            )
                        )
                    }
                }
            }
        }

        if (liquiditySweep != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val (swColor, swBg, swBorder) = when (liquiditySweep.latest) {
                Direction.UP -> Triple(SignalUp, SignalUpBg, SignalUpBorder)
                Direction.DOWN -> Triple(SignalDown, SignalDownBg, SignalDownBorder)
                Direction.WAIT -> Triple(SignalWarn, SignalWarnBg, SignalWarnBorder)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CyberFieldShape)
                    .background(FieldBg)
                    .border(1.dp, swBorder.copy(alpha = 0.65f), CyberFieldShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sweep_title),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Ink,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    CyberBadge(
                        text = liquiditySweep.latestLabelBn,
                        textColor = swColor,
                        backgroundColor = swBg,
                        borderColor = swBorder
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (liquiditySweep.total > 0) {
                        stringResource(
                            R.string.sweep_matched,
                            liquiditySweep.total,
                            liquiditySweep.matched
                        )
                    } else {
                        stringResource(R.string.sweep_empty)
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = InkDim),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val a: A,
    val b: B,
    val c: C,
    val d: D,
    val e: E
)
