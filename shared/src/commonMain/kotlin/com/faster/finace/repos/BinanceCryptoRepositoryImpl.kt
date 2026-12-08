package com.faster.finace.repos

import com.faster.finace.model.CryptoTicker
import com.faster.finace.model.PriceTrend
import com.faster.finace.network.KtorWebSocketClient
import com.faster.finace.network.WebSocketClient
import com.faster.finace.network.WebSocketMessage
import com.faster.finace.network.WebSocketState
import com.faster.finace.network.model.BinanceCombinedStreamDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

class BinanceCryptoRepositoryImpl(
    private val webSocketClient: WebSocketClient
) : BinanceCryptoRepository {

    override val connectionState: StateFlow<WebSocketState> = webSocketClient.connectionState

    private val json = Json { ignoreUnknownKeys = true }

    private val top10Symbols = listOf(
        "BTCUSDT" to "Bitcoin",
        "ETHUSDT" to "Ethereum",
        "BNBUSDT" to "BNB",
        "SOLUSDT" to "Solana",
        "XRPUSDT" to "XRP",
        "ADAUSDT" to "Cardano",
        "DOGEUSDT" to "Dogecoin",
        "AVAXUSDT" to "Avalanche",
        "DOTUSDT" to "Polkadot",
        "LINKUSDT" to "Chainlink"
    )

    private val binanceStreamUrl: String
        get() {
            val streams = top10Symbols.joinToString("/") { "${it.first.lowercase()}@ticker" }
            return "wss://stream.binance.com:9443/stream?streams=$streams"
        }

    override fun getTop10CryptoTickers(): Flow<List<CryptoTicker>> = flow {
        val tickerMap = top10Symbols.associate { (symbol, name) ->
            symbol to CryptoTicker(
                symbol = symbol,
                name = name,
                price = 0.0,
                priceChange = 0.0,
                priceChangePercent = 0.0,
                highPrice = 0.0,
                lowPrice = 0.0,
                volume = 0.0,
                trend = PriceTrend.UNCHANGED
            )
        }.toMutableMap()

        emit(tickerMap.values.toList())

        webSocketClient.connect(binanceStreamUrl).collect { message ->
            if (message is WebSocketMessage.Text) {
                try {
                    val combinedDto = json.decodeFromString<BinanceCombinedStreamDto>(message.content)
                    val data = combinedDto.data
                    val symbol = data?.symbol

                    if (symbol != null && tickerMap.containsKey(symbol)) {
                        val currentTicker = tickerMap[symbol]!!
                        val newPrice = data.currentPrice?.toDoubleOrNull() ?: currentTicker.price

                        val trend = when {
                            currentTicker.price > 0.0 && newPrice > currentTicker.price -> PriceTrend.UP
                            currentTicker.price > 0.0 && newPrice < currentTicker.price -> PriceTrend.DOWN
                            else -> PriceTrend.UNCHANGED
                        }

                        val updatedTicker = currentTicker.copy(
                            price = newPrice,
                            priceChange = data.priceChange?.toDoubleOrNull() ?: currentTicker.priceChange,
                            priceChangePercent = data.priceChangePercent?.toDoubleOrNull() ?: currentTicker.priceChangePercent,
                            highPrice = data.highPrice?.toDoubleOrNull() ?: currentTicker.highPrice,
                            lowPrice = data.lowPrice?.toDoubleOrNull() ?: currentTicker.lowPrice,
                            volume = data.volume?.toDoubleOrNull() ?: currentTicker.volume,
                            trend = trend
                        )

                        tickerMap[symbol] = updatedTicker
                        emit(top10Symbols.mapNotNull { (sym, _) -> tickerMap[sym] })
                    }
                } catch (_: Exception) {
                    // Ignore non-json or unexpected frames gracefully
                }
            }
        }
    }

    override suspend fun disconnect() {
        webSocketClient.disconnect()
    }
}
