package com.example.model

import com.squareup.moshi.JsonClass

enum class Direction {
    UP,
    DOWN,
    WAIT
}

data class MarketGroup(
    val label: String,
    val items: List<String>
)

@JsonClass(generateAdapter = true)
data class StrategyResult(
    val id: String,
    val name: String,
    val description: String,
    val current: Direction,
    val wins: Int,
    val trades: Int,
    val winRate: Double
)

@JsonClass(generateAdapter = true)
data class LiquiditySweepInfo(
    val latest: Direction,
    val latestLabelBn: String,
    val matched: Int,
    val total: Int
)

@JsonClass(generateAdapter = true)
data class CandlePoint(
    val index: Int,
    val open: Double,
    val close: Double,
    val high: Double,
    val low: Double,
    val sweep: Direction? = null
)

@JsonClass(generateAdapter = true)
data class SignalResult(
    val id: String,
    val timestamp: Long,
    val market: String,
    val timeframe: String,
    val payout: Int,
    val isSimulation: Boolean,
    val priceCount: Int,
    val direction: Direction,
    val upWins: Int,
    val downWins: Int,
    val flatCount: Int,
    val upPct: Int,
    val downPct: Int,
    val breakEven: Double,
    val aboveBreakEven: Boolean,
    val message: String,
    val lastClose: Double,
    val prevClose: Double,
    val rsi14: Double,
    val strategies: List<StrategyResult>,
    val liquiditySweep: LiquiditySweepInfo? = null,
    val candles: List<CandlePoint>
)

data class AnalysisOutcome(
    val error: String? = null,
    val result: SignalResult? = null
)
