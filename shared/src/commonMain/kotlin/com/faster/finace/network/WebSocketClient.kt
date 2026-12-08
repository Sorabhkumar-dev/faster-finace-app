package com.faster.finace.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WebSocketClient {
    val connectionState: StateFlow<WebSocketState>

    fun connect(url: String): Flow<WebSocketMessage>
    suspend fun sendText(text: String)
    suspend fun sendBinary(data: ByteArray)
    suspend fun disconnect(code: Short = 1000, reason: String = "Normal closure")
}
