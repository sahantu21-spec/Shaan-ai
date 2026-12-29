package com.example.domain

import com.example.model.AnalysisOutcome
import com.example.model.CandlePoint
import com.example.model.Direction
import com.example.model.LiquiditySweepInfo
import com.example.model.MarketGroup
import com.example.model.SignalResult
import com.example.model.StrategyResult
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

object TradingEngine {

    private val currencyPairs = listOf(
        "EUR/USD", "GBP/USD", "USD/JPY", "USD/CHF",
        "AUD/USD", "USD/CAD", "NZD/USD", "EUR/GBP",
        "EUR/JPY", "GBP/JPY", "AUD/JPY", "EUR/AUD",
        "USD/BDT", "USD/INR", "USD/PKR", "USD/BRL"
    )

    val marketGroups: List<MarketGroup> = listOf(
        MarketGroup(
            label = "Currencies",
            items = currencyPairs.flatMap { pair -> listOf(pair, "$pair (OTC)") }
        ),
        MarketGroup(
            label = "Crypto",
            items = listOf("BTC/USD", "ETH/USD", "LTC/USD", "XRP/USD", "SOL/USD", "DOGE/USD")
        ),
        MarketGroup(
            label = "Commodities",
            items = listOf("Gold", "Silver", "US-Crude", "UK-Brent")
        ),
        MarketGroup(
            label = "Indices",
            items = listOf("Dow-Jones", "S&P-500", "NASDAQ-100", "Nikkei-225")
        )
    )

    val timeframes: List<String> = listOf(
        "1 minute",
        "2 minutes",
        "5 minutes",
        "15 minutes",
        "1 hour"
    )

    fun timeframeToSeconds(tf: String): Int {
        val number = tf.takeWhile { it.isDigit() }.toIntOrNull() ?: 1
        return if (tf.contains("hour", ignoreCase = true)) number * 3600 else number * 60
    }

    private fun normalizeQuery(input: String): String =
        input.lowercase().replace(Regex("[^a-z0-9]"), "")

    fun filterMarketGroups(query: String): List<MarketGroup> {
        val key = normalizeQuery(query)
        if (key.isEmpty()) return marketGroups
        return marketGroups
            .map { group ->
                group.copy(items = group.items.filter { normalizeQuery(it).contains(key) })
            }
            .filter { it.items.isNotEmpty() }
    }

    fun parsePrices(raw: String): List<Double> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        return trimmed
            .split(Regex("[\\s,;]+"))
            .mapNotNull { it.toDoubleOrNull() }
            .filter { it > 0.0 && it.isFinite() }
    }

    fun generateSimulatedPrices(count: Int = 300, start: Double = 100.0): List<Double> {
        val prices = ArrayList<Double>(count)
        prices.add(start)
        for (i in 1 until count) {
            prices.add(prices[i - 1] + (Random.nextDouble() - 0.5))
        }
        return prices
    }

    fun generateSamplePricesWithSweep(count: Int = 140): List<Double> {
        val prices = ArrayList<Double>(count)
        prices.add(1.0842)
        for (i in 1 until count) {
            val wave = sin(i * 0.22) * 45e-5
            val noise = (Random.nextDouble() - 0.5) * 9e-4
            val next = max(0.5, roundTo5(prices[i - 1] + wave + noise))
            prices.add(next)
        }
        val windowPrices = prices.subList(count - 22, count - 2)
        val low = windowPrices.minOrNull() ?: prices[count - 3]
        prices[count - 2] = roundTo5(low - 35e-5)
        prices[count - 1] = roundTo5(low + 45e-5)
        return prices
    }

    private fun roundTo5(value: Double): Double = (value * 100000.0).roundToInt() / 100000.0

    fun ema(values: List<Double>, period: Int): Double {
        if (values.isEmpty()) return 0.0
        val k = 2.0 / (period + 1.0)
        var acc = values[0]
        for (value in values) {
            acc = value * k + acc * (1.0 - k)
        }
        return acc
    }

    fun calculateRsi14(values: List<Double>): Double {
        if (values.size < 2) return 50.0
        var gains = 0.0
        var losses = 0.0
        val start = max(1, values.size - 14)
        for (i in start until values.size) {
            val diff = values[i] - values[i - 1]
            if (diff > 0.0) gains += diff else losses -= diff
        }
        return if (gains + losses > 0.0) (100.0 * gains / (gains + losses)) else 50.0
    }

    private data class StrategyDef(
        val id: String,
        val name: String,
        val description: String,
        val signalFn: (List<Double>) -> Int
    )

    private val strategies: List<StrategyDef> = listOf(
        StrategyDef(
            id = "ema",
            name = "Trend (EMA 9/21)",
            description = "Compares 9-candle and 21-candle exponential moving averages.",
            signalFn = { p ->
                val slice = if (p.size > 60) p.subList(p.size - 60, p.size) else p
                sign(ema(slice, 9) - ema(slice, 21)).toInt()
            }
        ),
        StrategyDef(
            id = "rsi",
            name = "Reversal (RSI 14)",
            description = "UP when RSI < 35 (oversold), DOWN when RSI > 65 (overbought).",
            signalFn = { p ->
                val rsi = calculateRsi14(p)
                when {
                    rsi < 35.0 -> 1
                    rsi > 65.0 -> -1
                    else -> 0
                }
            }
        ),
        StrategyDef(
            id = "momentum",
            name = "Momentum (3 candles)",
            description = "Follows direction over the last 3 closing prices.",
            signalFn = { p ->
                if (p.size < 4) 0 else sign(p[p.size - 1] - p[p.size - 4]).toInt()
            }
        )
    )

    private data class BacktestMetrics(
        val wins: Int,
        val trades: Int,
        val winRate: Double
    )

    private fun backtestStrategy(
        prices: List<Double>,
        signalFn: (List<Double>) -> Int,
        start: Int,
        end: Int
    ): BacktestMetrics {
        var wins = 0
        var trades = 0
        for (i in start until end) {
            val from = max(0, i - 60)
            val signal = signalFn(prices.subList(from, i + 1))
            if (signal == 0) continue
            trades++
            if (sign(prices[i + 1] - prices[i]).toInt() == signal) {
                wins++
            }
        }
        return BacktestMetrics(
            wins = wins,
            trades = trades,
            winRate = if (trades > 0) wins.toDouble() / trades.toDouble() else 0.0
        )
    }

    private fun liquiditySweepAt(prices: List<Double>, index: Int): Int {
        if (index < 21 || index >= prices.size) return 0
        val range = prices.subList(index - 21, index - 1)
        val hi = range.maxOrNull() ?: return 0
        val lo = range.minOrNull() ?: return 0
        val prev = prices[index - 1]
        val curr = prices[index]
        return when {
            prev < lo && curr > lo -> 1
            prev > hi && curr < hi -> -1
            else -> 0
        }
    }

    fun analyzeMarketData(
        rawPrices: String,
        market: String,
        timeframe: String,
        payoutInput: Int
    ): AnalysisOutcome {
        val payout = payoutInput.coerceIn(1, 100)
        val trimmed = rawPrices.trim()
        val isSimulation = trimmed.isEmpty()
        val prices = if (isSimulation) {
            generateSimulatedPrices(count = 300, start = 100.0)
        } else {
            parsePrices(trimmed)
        }

        if (prices.size < 101) {
            return AnalysisOutcome(
                error = "Only ${prices.size} prices found. Paste at least 101.",
                result = null
            )
        }

        var upWins = 0
        var downWins = 0
        for (i in (prices.size - 101) until (prices.size - 1)) {
            when {
                prices[i + 1] > prices[i] -> upWins++
                prices[i + 1] < prices[i] -> downWins++
            }
        }
        val flatCount = 100 - upWins - downWins
        val wins = max(upWins, downWins)
        val breakEven = 1.0 / (1.0 + payout / 100.0)
        val directionSign = sign((upWins - downWins).toDouble()).toInt().takeIf { it != 0 }
            ?: if (prices[prices.size - 1] >= prices[prices.size - 2]) 1 else -1
        val direction = if (directionSign > 0) Direction.UP else Direction.DOWN

        val directionalTotal = upWins + downWins
        val upPct = if (directionalTotal > 0) ((100.0 * upWins) / directionalTotal).roundToInt() else 50
        val downPct = if (directionalTotal > 0) ((100.0 * downWins) / directionalTotal).roundToInt() else 50
        val aboveBreakEven = (wins / 100.0) > breakEven
        val message = if (aboveBreakEven) {
            "Past trades only, not a guarantee."
        } else {
            "Weak signal: below break-even, high risk of loss."
        }

        val startIdx = max(21, prices.size - 101)
        val endIdx = prices.size - 1
        val strategyResults = strategies.map { strat ->
            val rawSig = strat.signalFn(prices)
            val current = when {
                rawSig > 0 -> Direction.UP
                rawSig < 0 -> Direction.DOWN
                else -> Direction.WAIT
            }
            val bt = backtestStrategy(prices, strat.signalFn, startIdx, endIdx)
            StrategyResult(
                id = strat.id,
                name = strat.name,
                description = strat.description,
                current = current,
                wins = bt.wins,
                trades = bt.trades,
                winRate = bt.winRate
            )
        }

        val liquiditySweep: LiquiditySweepInfo? = if (!isSimulation) {
            var matched = 0
            var total = 0
            for (i in startIdx until endIdx) {
                val g = liquiditySweepAt(prices, i)
                if (g == 0) continue
                total++
                if (sign(prices[i + 1] - prices[i]).toInt() == g) matched++
            }
            val latestRaw = liquiditySweepAt(prices, prices.size - 1)
            LiquiditySweepInfo(
                latest = when {
                    latestRaw > 0 -> Direction.UP
                    latestRaw < 0 -> Direction.DOWN
                    else -> Direction.WAIT
                },
                latestLabelBn = when {
                    latestRaw > 0 -> "UP"
                    latestRaw < 0 -> "DOWN"
                    else -> "এখন নেই"
                },
                matched = matched,
                total = total
            )
        } else {
            null
        }

        val tailOffset = prices.size - 41
        val tail = prices.subList(tailOffset, prices.size)
        val candles = ArrayList<CandlePoint>(tail.size - 1)
        for (idx in 0 until tail.size - 1) {
            val open = tail[idx]
            val close = tail[idx + 1]
            val wickUp = if (isSimulation) Random.nextDouble() * 0.35 else 0.0
            val wickDown = if (isSimulation) Random.nextDouble() * 0.35 else 0.0
            val fullIdx = tailOffset + idx + 1
            val sw = if (!isSimulation) liquiditySweepAt(prices, fullIdx) else 0
            candles.add(
                CandlePoint(
                    index = idx + 1,
                    open = open,
                    close = close,
                    high = max(open, close) + wickUp,
                    low = min(open, close) - wickDown,
                    sweep = when {
                        sw > 0 -> Direction.UP
                        sw < 0 -> Direction.DOWN
                        else -> null
                    }
                )
            )
        }

        val now = System.currentTimeMillis()
        val idSuffix = Random.nextInt(10000, 99999)
        return AnalysisOutcome(
            error = null,
            result = SignalResult(
                id = "$now-$idSuffix",
                timestamp = now,
                market = market,
                timeframe = timeframe,
                payout = payout,
                isSimulation = isSimulation,
                priceCount = prices.size,
                direction = direction,
                upWins = upWins,
                downWins = downWins,
                flatCount = flatCount,
                upPct = upPct,
                downPct = downPct,
                breakEven = breakEven,
                aboveBreakEven = aboveBreakEven,
                message = message,
                lastClose = prices[prices.size - 1],
                prevClose = prices[prices.size - 2],
                rsi14 = calculateRsi14(prices),
                strategies = strategyResults,
                liquiditySweep = liquiditySweep,
                candles = candles
            )
        )
    }

    fun formatPrice(value: Double): String {
        if (!value.isFinite()) return "—"
        val a = abs(value)
        return when {
            a >= 1000.0 -> String.format(java.util.Locale.US, "%.2f", value)
            a >= 10.0 -> String.format(java.util.Locale.US, "%.3f", value)
            else -> String.format(java.util.Locale.US, "%.5f", value)
        }
    }

    fun formatCountdown(totalSeconds: Int): String {
        val s = max(0, totalSeconds)
        val mins = s / 60
        val secs = s % 60
        return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
    }

    fun breakEvenPercentString(payoutRaw: String): String {
        val p = (payoutRaw.toIntOrNull() ?: 80).coerceIn(1, 100)
        val be = 100.0 / (1.0 + p / 100.0)
        return String.format(java.util.Locale.US, "%.1f", be)
    }
}
