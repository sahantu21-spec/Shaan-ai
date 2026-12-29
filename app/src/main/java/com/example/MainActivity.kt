package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.TradingViewModel
import com.example.ui.components.CyberBackground
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LockScreen
import com.example.ui.theme.TradingSignalBotTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TradingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            TradingSignalBotTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                BackHandler(enabled = uiState.unlocked) {
                    viewModel.lock()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    CyberBackground()
                    Crossfade(
                        targetState = uiState.unlocked,
                        animationSpec = tween(durationMillis = 360),
                        label = "auth_crossfade"
                    ) { isUnlocked ->
                        if (isUnlocked) {
                            DashboardScreen(
                                state = uiState,
                                onLock = viewModel::lock,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onMarketSelect = viewModel::onMarketSelect,
                                onTimeframeSelect = viewModel::onTimeframeSelect,
                                onPayoutChange = viewModel::onPayoutChange,
                                onRawPricesChange = viewModel::onRawPricesChange,
                                onLoadSample = viewModel::loadSample,
                                onClearPrices = viewModel::clearPrices,
                                onCreateSignal = viewModel::createSignal,
                                onResetTimer = viewModel::resetTimer,
                                onSelectHistoryItem = viewModel::selectHistoryItem,
                                onClearHistory = viewModel::clearHistory
                            )
                        } else {
                            LockScreen(
                                passwordError = uiState.passwordError,
                                errorNonce = uiState.errorNonce,
                                onUnlock = viewModel::unlock,
                                onClearError = viewModel::clearPasswordError
                            )
                        }
                    }
                }
            }
        }
    }
}
