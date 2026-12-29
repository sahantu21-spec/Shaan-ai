package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.TradingEngine
import com.example.model.Direction
import com.example.model.MarketGroup
import com.example.model.SignalResult
import com.example.ui.TradingUiState
import com.example.ui.components.CandleChart
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.CyberPanel
import com.example.ui.components.SignalEmblem
import com.example.ui.theme.Accent
import com.example.ui.theme.AccentAction
import com.example.ui.theme.AccentSoftBg
import com.example.ui.theme.CyberFieldShape
import com.example.ui.theme.ErrorBg
import com.example.ui.theme.ErrorBorder
import com.example.ui.theme.FieldBg
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.HeaderBg
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDim
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Line
import com.example.ui.theme.PanelBgSolid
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
fun DashboardScreen(
    state: TradingUiState,
    onLock: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMarketSelect: (String) -> Unit,
    onTimeframeSelect: (String) -> Unit,
    onPayoutChange: (String) -> Unit,
    onRawPricesChange: (String) -> Unit,
    onLoadSample: () -> Unit,
    onClearPrices: () -> Unit,
    onCreateSignal: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectHistoryItem: (SignalResult) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Subtle floating emblem watermark behind the dashboard
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 96.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            SignalEmblem(
                modifier = Modifier
                    .size(320.dp)
                    .alpha(0.07f),
                animate = false
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Sticky Top Header Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = HeaderBg,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1152.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            SignalEmblem(
                                modifier = Modifier.size(40.dp),
                                contentDesc = stringResource(R.string.emblem_cd)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Ink,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.selectedMarket} · ${state.timeframe}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Accent),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        CyberOutlinedButton(
                            text = stringResource(R.string.action_lock),
                            leadingIcon = Icons.Outlined.Lock,
                            onClick = onLock,
                            testTag = "lock_button"
                        )
                    }
                    HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }

            // Main Adaptive Content
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val isWide = maxWidth >= 840.dp
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 1152.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            SetupPanel(
                                state = state,
                                onSearchQueryChange = onSearchQueryChange,
                                onMarketSelect = onMarketSelect,
                                onTimeframeSelect = onTimeframeSelect,
                                onPayoutChange = onPayoutChange,
                                onRawPricesChange = onRawPricesChange,
                                onLoadSample = onLoadSample,
                                onClearPrices = onClearPrices,
                                onCreateSignal = onCreateSignal,
                                onResetTimer = onResetTimer,
                                modifier = Modifier.weight(5f)
                            )
                            Column(
                                modifier = Modifier.weight(7f),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                SignalOutputPanel(
                                    state = state,
                                    onRunSimulation = onCreateSignal,
                                    onLoadSample = onLoadSample
                                )
                                HistorySection(
                                    history = state.history,
                                    selectedId = state.currentResult?.id,
                                    onSelectRun = onSelectHistoryItem,
                                    onClearHistory = onClearHistory
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SetupPanel(
                                state = state,
                                onSearchQueryChange = onSearchQueryChange,
                                onMarketSelect = onMarketSelect,
                                onTimeframeSelect = onTimeframeSelect,
                                onPayoutChange = onPayoutChange,
                                onRawPricesChange = onRawPricesChange,
                                onLoadSample = onLoadSample,
                                onClearPrices = onClearPrices,
                                onCreateSignal = onCreateSignal,
                                onResetTimer = onResetTimer
                            )
                            SignalOutputPanel(
                                state = state,
                                onRunSimulation = onCreateSignal,
                                onLoadSample = onLoadSample
                            )
                            HistorySection(
                                history = state.history,
                                selectedId = state.currentResult?.id,
                                onSelectRun = onSelectHistoryItem,
                                onClearHistory = onClearHistory
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Footer disclaimer verbatim from HTML
                    Text(
                        text = stringResource(R.string.footer_disclaimer),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = InkMuted,
                            lineHeight = 18.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun SetupPanel(
    state: TradingUiState,
    onSearchQueryChange: (String) -> Unit,
    onMarketSelect: (String) -> Unit,
    onTimeframeSelect: (String) -> Unit,
    onPayoutChange: (String) -> Unit,
    onRawPricesChange: (String) -> Unit,
    onLoadSample: () -> Unit,
    onClearPrices: () -> Unit,
    onCreateSignal: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    CyberPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = stringResource(R.string.setup_title),
            style = MaterialTheme.typography.headlineSmall.copy(color = Ink)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.setup_subtitle),
            style = MaterialTheme.typography.bodySmall.copy(color = InkDim)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Market Search
        FieldLabel(text = stringResource(R.string.market_search_label))
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("market_search_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.market_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkMuted)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = Accent
                )
            },
            singleLine = true,
            shape = CyberFieldShape,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink),
            colors = cyberTextFieldColors()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Grouped Market Selector
        FieldLabel(text = stringResource(R.string.market_label))
        GroupedMarketDropdown(
            groups = state.filteredGroups,
            selectedMarket = state.selectedMarket,
            onMarketSelect = onMarketSelect
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Timeframe + Payout Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                FieldLabel(text = stringResource(R.string.timeframe_label))
                TimeframeDropdown(
                    selectedTimeframe = state.timeframe,
                    onTimeframeSelect = onTimeframeSelect
                )
            }
            Column(modifier = Modifier.weight(0.9f)) {
                FieldLabel(text = stringResource(R.string.payout_label))
                OutlinedTextField(
                    value = state.payoutInput,
                    onValueChange = onPayoutChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payout_input"),
                    singleLine = true,
                    shape = CyberFieldShape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        color = Ink
                    ),
                    colors = cyberTextFieldColors()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.break_even_preview, state.breakEvenText),
                    style = MaterialTheme.typography.labelSmall.copy(color = Accent)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Closing prices input
        FieldLabel(text = stringResource(R.string.prices_label))
        OutlinedTextField(
            value = state.rawPrices,
            onValueChange = onRawPricesChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp, max = 180.dp)
                .testTag("prices_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.prices_placeholder),
                    style = MaterialTheme.typography.bodySmall.copy(color = InkMuted)
                )
            },
            shape = CyberFieldShape,
            textStyle = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMonoFamily,
                color = Ink
            ),
            colors = cyberTextFieldColors()
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when {
                state.rawPrices.trim().isEmpty() -> stringResource(R.string.prices_sim_mode)
                state.parsedCount == 1 -> stringResource(R.string.prices_detected_one)
                else -> stringResource(R.string.prices_detected_many, state.parsedCount)
            },
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (state.parsedCount >= 101 || state.rawPrices.isBlank()) Accent else SignalWarn
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CyberOutlinedButton(
                text = stringResource(R.string.action_load_sample),
                leadingIcon = Icons.Outlined.Science,
                onClick = onLoadSample,
                modifier = Modifier.weight(1f),
                testTag = "load_sample_button"
            )
            CyberOutlinedButton(
                text = stringResource(R.string.action_clear),
                leadingIcon = Icons.Outlined.Clear,
                tint = InkDim,
                onClick = onClearPrices,
                modifier = Modifier.weight(0.8f),
                testTag = "clear_prices_button"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        CyberGradientButton(
            text = stringResource(R.string.action_create_signal),
            leadingIcon = Icons.Outlined.Bolt,
            onClick = onCreateSignal,
            modifier = Modifier.fillMaxWidth(),
            testTag = "create_signal_button"
        )

        // Cooldown Timer
        AnimatedVisibility(visible = state.timerTotalSec > 0 && state.secondsLeft > 0) {
            val progress = (state.secondsLeft.toFloat() / state.timerTotalSec.coerceAtLeast(1).toFloat())
                .coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .clip(CyberFieldShape)
                    .background(FieldBg)
                    .border(1.dp, FieldBorder, CyberFieldShape)
                    .padding(14.dp)
                    .testTag("cooldown_timer_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = Accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.timer_next_signal),
                            style = MaterialTheme.typography.bodySmall.copy(color = InkDim)
                        )
                    }
                    Text(
                        text = TradingEngine.formatCountdown(state.secondsLeft),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            color = Accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Line.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(Accent, AccentAction)))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CyberOutlinedButton(
                    text = stringResource(R.string.action_reset_timer),
                    leadingIcon = Icons.Outlined.Refresh,
                    tint = InkDim,
                    onClick = onResetTimer,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_timer_button"
                )
            }
        }
    }
}

@Composable
private fun SignalOutputPanel(
    state: TradingUiState,
    onRunSimulation: () -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier
) {
    CyberPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        when {
            state.errorMsg != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 12.dp)
                        .testTag("signal_error_state"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CyberFieldShape)
                            .background(ErrorBg)
                            .border(1.dp, ErrorBorder, CyberFieldShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = SignalDown,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.error_not_enough_title),
                        style = MaterialTheme.typography.headlineSmall.copy(color = Ink),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.errorMsg,
                        style = MaterialTheme.typography.bodyMedium.copy(color = InkDim),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    CyberGradientButton(
                        text = stringResource(R.string.action_load_140_sample),
                        leadingIcon = Icons.Outlined.Science,
                        onClick = onLoadSample,
                        testTag = "error_load_sample_button"
                    )
                }
            }

            state.currentResult == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 16.dp)
                        .testTag("signal_empty_state"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SignalEmblem(
                        modifier = Modifier.size(84.dp),
                        contentDesc = stringResource(R.string.emblem_cd)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.empty_ready_title),
                        style = MaterialTheme.typography.headlineSmall.copy(color = Ink),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_ready_subtitle),
                        style = MaterialTheme.typography.bodyMedium.copy(color = InkDim),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    CyberGradientButton(
                        text = stringResource(R.string.action_run_sim_now),
                        leadingIcon = Icons.Outlined.Bolt,
                        onClick = onRunSimulation,
                        testTag = "run_simulation_button"
                    )
                }
            }

            else -> {
                val res = state.currentResult
                val isUp = res.direction == Direction.UP
                val dirColor = if (isUp) SignalUp else SignalDown
                val dirBg = if (isUp) SignalUpBg else SignalDownBg
                val dirBorder = if (isUp) SignalUpBorder else SignalDownBorder

                // Meta badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (res.isSimulation) {
                        CyberBadge(
                            text = stringResource(R.string.source_simulation_banner),
                            textColor = SignalWarn,
                            backgroundColor = SignalWarnBg,
                            borderColor = SignalWarnBorder,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        CyberBadge(
                            text = stringResource(R.string.source_user_data),
                            textColor = Accent,
                            backgroundColor = AccentSoftBg,
                            borderColor = FieldBorder
                        )
                    }
                    CyberBadge(
                        text = stringResource(R.string.prices_count_label, res.priceCount),
                        textColor = InkDim,
                        backgroundColor = FieldBg,
                        borderColor = Line
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${res.market} · ${res.timeframe}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        color = InkDim
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Giant Glowing Signal Banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CyberFieldShape)
                        .background(dirBg)
                        .border(1.5.dp, dirBorder, CyberFieldShape)
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .testTag("signal_result_banner"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isUp) "▲ UP" else "▼ DOWN",
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = dirColor,
                            fontWeight = FontWeight.ExtraBold,
                            shadow = Shadow(
                                color = dirColor.copy(alpha = 0.65f),
                                offset = Offset(0f, 0f),
                                blurRadius = 26f
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UP ${res.upPct}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = SignalUp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelMedium.copy(color = InkMuted)
                        )
                        Text(
                            text = "DOWN ${res.downPct}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = SignalDown,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = res.message,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (res.aboveBreakEven) Ink else SignalWarn,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4-Metric Grid (2x2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = stringResource(R.string.stat_demo_trades),
                        value = "100",
                        sub = stringResource(R.string.stat_flat, res.flatCount),
                        valueColor = Ink,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = stringResource(R.string.stat_up_wins),
                        value = res.upWins.toString(),
                        sub = stringResource(R.string.stat_pct_moves, res.upPct),
                        valueColor = SignalUp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = stringResource(R.string.stat_down_wins),
                        value = res.downWins.toString(),
                        sub = stringResource(R.string.stat_pct_moves, res.downPct),
                        valueColor = SignalDown,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = stringResource(R.string.stat_break_even),
                        value = String.format(Locale.US, "%.1f%%", res.breakEven * 100.0),
                        sub = stringResource(R.string.stat_at_payout, res.payout),
                        valueColor = Accent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                CandleChart(
                    candles = res.candles,
                    isSimulation = res.isSimulation,
                    runId = res.id
                )

                Spacer(modifier = Modifier.height(16.dp))

                StrategyBreakdownSection(
                    strategies = res.strategies,
                    rsi14 = res.rsi14,
                    breakEven = res.breakEven,
                    liquiditySweep = res.liquiditySweep
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(CyberFieldShape)
            .background(FieldBg)
            .border(1.dp, FieldBorder, CyberFieldShape)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(color = InkDim),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                color = valueColor,
                fontWeight = FontWeight.ExtraBold
            ),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall.copy(color = InkMuted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            color = InkDim,
            fontWeight = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun GroupedMarketDropdown(
    groups: List<MarketGroup>,
    selectedMarket: String,
    onMarketSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(CyberFieldShape)
                .background(FieldBg)
                .border(1.dp, if (expanded) Accent else FieldBorder, CyberFieldShape)
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("market_dropdown"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (groups.isEmpty()) stringResource(R.string.market_empty) else selectedMarket,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (groups.isEmpty()) SignalWarn else Ink,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = Accent
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(PanelBgSolid)
                .border(1.dp, FieldBorder)
        ) {
            if (groups.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.market_empty),
                            style = MaterialTheme.typography.bodyMedium.copy(color = InkDim)
                        )
                    },
                    onClick = { expanded = false }
                )
            } else {
                groups.forEach { group ->
                    Text(
                        text = group.label.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Accent,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    group.items.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (item == selectedMarket) Accent else Ink,
                                        fontWeight = if (item == selectedMarket) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            },
                            onClick = {
                                onMarketSelect(item)
                                expanded = false
                            }
                        )
                    }
                    HorizontalDivider(color = Line.copy(alpha = 0.4f), thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun TimeframeDropdown(
    selectedTimeframe: String,
    onTimeframeSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(CyberFieldShape)
                .background(FieldBg)
                .border(1.dp, if (expanded) Accent else FieldBorder, CyberFieldShape)
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("timeframe_dropdown"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selectedTimeframe,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = Accent
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(PanelBgSolid)
                .border(1.dp, FieldBorder)
        ) {
            TradingEngine.timeframes.forEach { tf ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = tf,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (tf == selectedTimeframe) Accent else Ink,
                                fontWeight = if (tf == selectedTimeframe) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    },
                    onClick = {
                        onTimeframeSelect(tf)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun cyberTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Accent,
    unfocusedBorderColor = FieldBorder,
    focusedContainerColor = FieldBg,
    unfocusedContainerColor = FieldBg,
    cursorColor = Accent,
    focusedTextColor = Ink,
    unfocusedTextColor = Ink
)
