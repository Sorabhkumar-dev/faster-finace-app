package com.faster.finace.network

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.plugins.pluginOrNull
import io.ktor.client.plugins.websocket.WebSockets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class WebSocketClientTest {

    @Test
    fun testInitialStateIsDisconnected() {
        val client = KtorWebSocketClient(HttpClientFactory.create(MockEngine { respondOk() }))
        assertEquals(WebSocketState.Disconnected, client.connectionState.value)
    }

    @Test
    fun testWebSocketMessageTextEquality() {
        val msg1 = WebSocketMessage.Text("Hello")
        val msg2 = WebSocketMessage.Text("Hello")
        val msg3 = WebSocketMessage.Text("World")

        assertEquals(msg1, msg2)
        assertNotEquals(msg1, msg3)
        assertEquals("Hello", msg1.content)
    }

    @Test
    fun testWebSocketMessageBinaryEquality() {
        val bytes1 = byteArrayOf(1, 2, 3)
        val bytes2 = byteArrayOf(1, 2, 3)
        val bytes3 = byteArrayOf(4, 5, 6)

        val msg1 = WebSocketMessage.Binary(bytes1)
        val msg2 = WebSocketMessage.Binary(bytes2)
        val msg3 = WebSocketMessage.Binary(bytes3)

        assertEquals(msg1, msg2)
        assertEquals(msg1.hashCode(), msg2.hashCode())
        assertNotEquals(msg1, msg3)
    }

    @Test
    fun testHttpClientFactoryCreation() {
        val mockEngine = MockEngine { respondOk() }
        val client = HttpClientFactory.create(engine = mockEngine)
        assertNotNull(client.pluginOrNull(WebSockets))
    }
}
