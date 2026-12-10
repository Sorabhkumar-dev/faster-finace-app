package com.faster.finace.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faster.finace.model.CryptoCandle
import com.faster.finace.model.TimeFrame
import com.faster.finace.network.WebSocketState
import com.faster.finace.repos.BinanceCryptoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CryptoDetailState(
    val symbol: String = "",
    val name: String = "",
    val currentPrice: Double = 0.0,
    val priceChange: Double = 0.0,
    val priceChangePercent: Double = 0.0,
    val high24h: Double = 0.0,
    val low24h: Double = 0.0,
    val volume24h: Double = 0.0,
    val selectedTimeFrame: TimeFrame = TimeFrame.ONE_DAY,
    val candles: List<CryptoCandle> = emptyList(),
    val isLoadingChart: Boolean = true,
    val connectionState: WebSocketState = WebSocketState.Disconnected,
    val error: String? = null
)

class CryptoDetailViewModel(
    private val repository: BinanceCryptoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CryptoDetailState())
    val uiState: StateFlow<CryptoDetailState> = _uiState.asStateFlow()

    private var streamJob: Job? = null
    private var connectionStateJob: Job? = null

    fun loadCryptoDetail(symbol: String, name: String) {
        if (_uiState.value.symbol == symbol && _uiState.value.candles.isNotEmpty()) return

        _uiState.update {
            it.copy(
                symbol = symbol,
                name = name,
                isLoadingChart = true
            )
        }

        observeConnectionState()
        fetchDataForTimeFrame(_uiState.value.selectedTimeFrame)
    }

    fun selectTimeFrame(timeFrame: TimeFrame) {
        if (_uiState.value.selectedTimeFrame == timeFrame && !uiState.value.isLoadingChart) return

        _uiState.update {
            it.copy(
                selectedTimeFrame = timeFrame,
                isLoadingChart = true
            )
        }

        fetchDataForTimeFrame(timeFrame)
    }

    private fun observeConnectionState() {
        connectionStateJob?.cancel()
        connectionStateJob = viewModelScope.launch {
            repository.connectionState.collect { state ->
                _uiState.update { it.copy(connectionState = state) }
            }
        }
    }

    private fun fetchDataForTimeFrame(timeFrame: TimeFrame) {
        streamJob?.cancel()

        viewModelScope.launch {
            val symbol = _uiState.value.symbol
            if (symbol.isEmpty()) return@launch

            val klines = repository.getHistoricalKlines(
                symbol = symbol,
                interval = timeFrame.interval,
                limit = timeFrame.limit
            )

            val latestClose = klines.lastOrNull()?.close ?: 0.0
            val firstOpen = klines.firstOrNull()?.open ?: latestClose
            val calcPriceChange = if (latestClose > 0.0 && firstOpen > 0.0) latestClose - firstOpen else 0.0
            val calcPriceChangePercent = if (firstOpen > 0.0) (calcPriceChange / firstOpen) * 100.0 else 0.0

            _uiState.update { state ->
                state.copy(
                    candles = klines,
                    isLoadingChart = false,
                    currentPrice = if (state.currentPrice == 0.0) latestClose else state.currentPrice,
                    priceChange = if (state.priceChange == 0.0) calcPriceChange else state.priceChange,
                    priceChangePercent = if (state.priceChangePercent == 0.0) calcPriceChangePercent else state.priceChangePercent
                )
            }

            streamJob = launch {
                repository.streamCryptoDetail(symbol, timeFrame.interval).collect { update ->
                    _uiState.update { currentState ->
                        val updatedCandles = currentState.candles.toMutableList()

                        update.latestCandle?.let { k ->
                            val openTime = k.openTime ?: 0L
                            val open = k.open?.toDoubleOrNull() ?: 0.0
                            val high = k.high?.toDoubleOrNull() ?: 0.0
                            val low = k.low?.toDoubleOrNull() ?: 0.0
                            val close = k.close?.toDoubleOrNull() ?: 0.0
                            val volume = k.volume?.toDoubleOrNull() ?: 0.0

                            val existingIndex = updatedCandles.indexOfFirst { it.timestamp == openTime }
                            val newCandle = CryptoCandle(openTime, open, high, low, close, volume)

                            if (existingIndex >= 0) {
                                updatedCandles[existingIndex] = newCandle
                            } else if (openTime > 0L) {
                                updatedCandles.add(newCandle)
                            }
                        }

                        val newPrice = update.currentPrice ?: currentState.currentPrice
                        val newChange = update.priceChange ?: currentState.priceChange
                        val newChangePercent = update.priceChangePercent ?: currentState.priceChangePercent

                        currentState.copy(
                            currentPrice = if (newPrice > 0.0) newPrice else currentState.currentPrice,
                            priceChange = newChange,
                            priceChangePercent = newChangePercent,
                            high24h = update.high24h ?: currentState.high24h,
                            low24h = update.low24h ?: currentState.low24h,
                            volume24h = update.volume24h ?: currentState.volume24h,
                            candles = updatedCandles
                        )
                    }
                }
            }
        }
    }

    fun reconnect() {
        fetchDataForTimeFrame(_uiState.value.selectedTimeFrame)
    }

    override fun onCleared() {
        super.onCleared()
        streamJob?.cancel()
        connectionStateJob?.cancel()
        viewModelScope.launch {
            repository.disconnect()
        }
    }
}
