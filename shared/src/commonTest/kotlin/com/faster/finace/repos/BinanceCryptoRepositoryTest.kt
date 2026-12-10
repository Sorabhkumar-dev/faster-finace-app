package com.faster.finace.repos

import com.faster.finace.network.HttpClientFactory
import com.faster.finace.network.WebSocketClient
import com.faster.finace.network.WebSocketMessage
import com.faster.finace.network.WebSocketState
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FakeWebSocketClient(
    private val messages: List<WebSocketMessage>
) : WebSocketClient {
    override val connectionState: StateFlow<WebSocketState> = MutableStateFlow(WebSocketState.Connected)

    override fun connect(url: String): Flow<WebSocketMessage> = flowOf(*messages.toTypedArray())
    override suspend fun sendText(text: String) {}
    override suspend fun sendBinary(data: ByteArray) {}
    override suspend fun disconnect(code: Short, reason: String) {}
}

class BinanceCryptoRepositoryTest {

    private fun createTestHttpClient() = HttpClientFactory.create(MockEngine { respondOk() })

    @Test
    fun testInitialTop10SymbolsEmitted() = runTest {
        val fakeClient = FakeWebSocketClient(emptyList())
        val repository = BinanceCryptoRepositoryImpl(fakeClient, createTestHttpClient())

        val emission = repository.getTop10CryptoTickers().take(1).toList().first()
        assertEquals(10, emission.size)
        assertTrue(emission.any { it.symbol == "BTCUSDT" })
        assertTrue(emission.any { it.symbol == "ETHUSDT" })
        assertTrue(emission.any { it.symbol == "SOLUSDT" })
    }

    @Test
    fun testTickerJsonParsingAndTrendUpdate() = runTest {
        val btcTickerJson = """
            {
                "stream": "btcusdt@ticker",
                "data": {
                    "e": "24hrTicker",
                    "s": "BTCUSDT",
                    "c": "95420.50",
                    "p": "1200.00",
                    "P": "1.27",
                    "h": "96000.00",
                    "l": "94000.00",
                    "v": "15000.00"
                }
            }
        """.trimIndent()

        val fakeClient = FakeWebSocketClient(listOf(WebSocketMessage.Text(btcTickerJson)))
        val repository = BinanceCryptoRepositoryImpl(fakeClient, createTestHttpClient())

        val emissions = repository.getTop10CryptoTickers().take(2).toList()
        val updatedList = emissions.last()

        val btc = updatedList.first { it.symbol == "BTCUSDT" }
        assertEquals(95420.50, btc.price)
        assertEquals(1200.00, btc.priceChange)
        assertEquals(1.27, btc.priceChangePercent)
        assertEquals(96000.00, btc.highPrice)
        assertEquals(94000.00, btc.lowPrice)
    }
}
