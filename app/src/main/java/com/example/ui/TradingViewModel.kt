package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PracticeHistoryDatabase
import com.example.data.PracticeHistoryRepository
import com.example.domain.TradingEngine
import com.example.model.MarketGroup
import com.example.model.SignalResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class TradingUiState(
    val unlocked: Boolean = false,
    val passwordError: Boolean = false,
    val errorNonce: Int = 0,
    val searchQuery: String = "",
    val filteredGroups: List<MarketGroup> = TradingEngine.marketGroups,
    val selectedMarket: String = TradingEngine.marketGroups.first().items.first(),
    val timeframe: String = TradingEngine.timeframes.first(),
    val payoutInput: String = "80",
    val breakEvenText: String = TradingEngine.breakEvenPercentString("80"),
    val rawPrices: String = "",
    val parsedCount: Int = 0,
    val errorMsg: String? = null,
    val currentResult: SignalResult? = null,
    val history: List<SignalResult> = emptyList(),
    val timerTotalSec: Int = 0,
    val secondsLeft: Int = 0
)

class TradingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PracticeHistoryRepository by lazy {
        val db = PracticeHistoryDatabase.getInstance(application)
        PracticeHistoryRepository(db.practiceRunDao())
    }

    private val _uiState = MutableStateFlow(TradingUiState())
    val uiState: StateFlow<TradingUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.recentRuns.collect { runs ->
                _uiState.update { it.copy(history = runs) }
            }
        }
    }

    fun unlock(password: String) {
        if (password.trim() == ENTRY_PASSCODE) {
            _uiState.update {
                it.copy(
                    unlocked = true,
                    passwordError = false
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    passwordError = true,
                    errorNonce = it.errorNonce + 1
                )
            }
        }
    }

    fun clearPasswordError() {
        _uiState.update { if (it.passwordError) it.copy(passwordError = false) else it }
    }

    fun lock() {
        _uiState.update {
            it.copy(
                unlocked = false,
                passwordError = false
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        val filtered = TradingEngine.filterMarketGroups(query)
        _uiState.update { current ->
            val allVisible = filtered.flatMap { it.items }
            val nextSelected = when {
                allVisible.contains(current.selectedMarket) -> current.selectedMarket
                allVisible.isNotEmpty() -> allVisible.first()
                else -> current.selectedMarket
            }
            current.copy(
                searchQuery = query,
                filteredGroups = filtered,
                selectedMarket = nextSelected
            )
        }
    }

    fun onMarketSelect(market: String) {
        _uiState.update { it.copy(selectedMarket = market) }
    }

    fun onTimeframeSelect(timeframe: String) {
        _uiState.update { it.copy(timeframe = timeframe) }
    }

    fun onPayoutChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(3)
        val clamped = digitsOnly.toIntOrNull()?.coerceAtMost(100)?.toString() ?: digitsOnly
        _uiState.update {
            it.copy(
                payoutInput = clamped,
                breakEvenText = TradingEngine.breakEvenPercentString(clamped)
            )
        }
    }

    fun onRawPricesChange(raw: String) {
        val count = TradingEngine.parsePrices(raw).size
        _uiState.update {
            it.copy(
                rawPrices = raw,
                parsedCount = count,
                errorMsg = null
            )
        }
    }

    fun loadSample() {
        val sample = TradingEngine.generateSamplePricesWithSweep(count = 140)
        val formatted = sample.joinToString(", ") { String.format(Locale.US, "%.5f", it) }
        _uiState.update {
            it.copy(
                rawPrices = formatted,
                parsedCount = sample.size,
                errorMsg = null
            )
        }
    }

    fun clearPrices() {
        _uiState.update {
            it.copy(
                rawPrices = "",
                parsedCount = 0,
                errorMsg = null
            )
        }
    }

    fun createSignal() {
        val state = _uiState.value
        val payout = (state.payoutInput.toIntOrNull() ?: 80).coerceIn(1, 100)
        val outcome = TradingEngine.analyzeMarketData(
            rawPrices = state.rawPrices,
            market = state.selectedMarket,
            timeframe = state.timeframe,
            payoutInput = payout
        )

        if (outcome.error != null || outcome.result == null) {
            _uiState.update {
                it.copy(
                    errorMsg = outcome.error,
                    currentResult = null
                )
            }
            return
        }

        val result = outcome.result
        _uiState.update {
            it.copy(
                errorMsg = null,
                currentResult = result
            )
        }

        viewModelScope.launch {
            repository.saveRun(result)
        }

        startCooldown(TradingEngine.timeframeToSeconds(state.timeframe))
    }

    private fun startCooldown(totalSeconds: Int) {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                timerTotalSec = totalSeconds,
                secondsLeft = totalSeconds
            )
        }
        timerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _uiState.update { it.copy(secondsLeft = remaining) }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(
                timerTotalSec = 0,
                secondsLeft = 0
            )
        }
    }

    fun selectHistoryItem(item: SignalResult) {
        _uiState.update {
            it.copy(
                currentResult = item,
                errorMsg = null
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val ENTRY_PASSCODE = "301502"
    }
}
