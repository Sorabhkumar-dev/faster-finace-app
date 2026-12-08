package com.faster.finace.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faster.finace.model.CryptoTicker
import com.faster.finace.network.WebSocketState
import com.faster.finace.repos.BinanceCryptoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CryptoUiState(
    val tickers: List<CryptoTicker> = emptyList(),
    val connectionState: WebSocketState = WebSocketState.Disconnected
)

class CryptoViewModel(
    private val repository: BinanceCryptoRepository
) : ViewModel() {

    val uiState: StateFlow<CryptoUiState> = combine(
        repository.getTop10CryptoTickers(),
        repository.connectionState
    ) { tickers, connectionState ->
        CryptoUiState(
            tickers = tickers,
            connectionState = connectionState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CryptoUiState()
    )

    fun reconnect() {
        viewModelScope.launch {
            repository.disconnect()
        }
    }
}
