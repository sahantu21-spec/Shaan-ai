package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Direction
import com.example.model.SignalResult
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.CyberPanel
import com.example.ui.theme.Accent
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

@Composable
fun HistorySection(
    history: List<SignalResult>,
    selectedId: String?,
    onSelectRun: (SignalResult) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return

    CyberPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.history_title, history.size),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Ink,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            CyberOutlinedButton(
                text = stringResource(R.string.action_clear_history),
                leadingIcon = Icons.Outlined.DeleteOutline,
                tint = SignalDown,
                borderColor = SignalDownBorder.copy(alpha = 0.6f),
                onClick = onClearHistory,
                testTag = "clear_history_button"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CyberFieldShape)
                .background(FieldBg)
                .border(1.dp, FieldBorder, CyberFieldShape)
        ) {
            history.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = Line.copy(alpha = 0.5f), thickness = 1.dp)
                }
                val isSelected = item.id == selectedId
                val isUp = item.direction == Direction.UP
                val interactionSource = remember { MutableInteractionSource() }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .background(if (isSelected) Accent.copy(alpha = 0.10f) else FieldBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = Accent),
                            onClick = { onSelectRun(item) }
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("history_row_$index"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Text(
                            text = item.market,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isSelected) Accent else Ink,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val sourceLabel = stringResource(
                            if (item.isSimulation) R.string.source_simulation_short
                            else R.string.source_pasted_short
                        )
                        Text(
                            text = "${item.timeframe} · $sourceLabel",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkDim),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${item.upWins} / ${item.downWins}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = InkDim
                            )
                        )
                        CyberBadge(
                            text = if (isUp) "UP" else "DOWN",
                            textColor = if (isUp) SignalUp else SignalDown,
                            backgroundColor = if (isUp) SignalUpBg else SignalDownBg,
                            borderColor = if (isUp) SignalUpBorder else SignalDownBorder,
                            leadingIcon = if (isUp) {
                                Icons.AutoMirrored.Outlined.TrendingUp
                            } else {
                                Icons.AutoMirrored.Outlined.TrendingDown
                            }
                        )
                    }
                }
            }
        }
    }
}
