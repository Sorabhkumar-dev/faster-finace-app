package com.faster.finace.repos

import com.faster.finace.model.CryptoCandle
import com.faster.finace.model.CryptoTicker
import com.faster.finace.model.PriceTrend
import com.faster.finace.network.WebSocketClient
import com.faster.finace.network.WebSocketMessage
import com.faster.finace.network.WebSocketState
import com.faster.finace.network.model.BinanceCombinedStreamDto
import com.faster.finace.network.model.BinanceKlineCombinedStreamDto
import com.faster.finace.network.model.CryptoDetailUpdate
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

class BinanceCryptoRepositoryImpl(
    private val webSocketClient: WebSocketClient,
    private val httpClient: HttpClient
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

    override suspend fun getHistoricalKlines(
        symbol: String,
        interval: String,
        limit: Int
    ): List<CryptoCandle> {
        return try {
            val url = "https://api.binance.com/api/v3/klines?symbol=${symbol.uppercase()}&interval=$interval&limit=$limit"
            val responseText = httpClient.get(url).bodyAsText()
            val rawList = json.decodeFromString<List<JsonArray>>(responseText)

            rawList.mapNotNull { item ->
                try {
                    val openTime = item[0].jsonPrimitive.long
                    val open = item[1].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val high = item[2].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val low = item[3].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val close = item[4].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val volume = item[5].jsonPrimitive.content.toDoubleOrNull() ?: 0.0

                    CryptoCandle(
                        timestamp = openTime,
                        open = open,
                        high = high,
                        low = low,
                        close = close,
                        volume = volume
                    )
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun streamCryptoDetail(symbol: String, interval: String): Flow<CryptoDetailUpdate> = flow {
        val sym = symbol.lowercase()
        val url = "wss://stream.binance.com:9443/stream?streams=$sym@ticker/$sym@kline_$interval"

        webSocketClient.connect(url).collect { message ->
            if (message is WebSocketMessage.Text) {
                try {
                    val dto = json.decodeFromString<BinanceKlineCombinedStreamDto>(message.content)
                    val data = dto.klineData
                    if (data != null) {
                        val kline = data.kline
                        val update = CryptoDetailUpdate(
                            currentPrice = data.currentPrice?.toDoubleOrNull() ?: kline?.close?.toDoubleOrNull(),
                            priceChange = data.priceChange?.toDoubleOrNull(),
                            priceChangePercent = data.priceChangePercent?.toDoubleOrNull(),
                            high24h = data.highPrice?.toDoubleOrNull(),
                            low24h = data.lowPrice?.toDoubleOrNull(),
                            volume24h = data.volume?.toDoubleOrNull(),
                            latestCandle = kline
                        )
                        emit(update)
                    }
                } catch (_: Exception) {
                    // Ignore malformed frames
                }
            }
        }
    }

    override suspend fun disconnect() {
        webSocketClient.disconnect()
    }
}
