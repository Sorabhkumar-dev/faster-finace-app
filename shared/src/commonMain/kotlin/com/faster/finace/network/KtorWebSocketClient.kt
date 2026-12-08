package com.faster.finace.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.url
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readBytes
import io.ktor.websocket.readText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class KtorWebSocketClient(
    private val httpClient: HttpClient
) : WebSocketClient {

    private val _connectionState = MutableStateFlow<WebSocketState>(WebSocketState.Disconnected)
    override val connectionState: StateFlow<WebSocketState> = _connectionState.asStateFlow()

    private var session: DefaultClientWebSocketSession? = null
    private val sessionMutex = Mutex()

    override fun connect(url: String): Flow<WebSocketMessage> = channelFlow {
        _connectionState.value = WebSocketState.Connecting
        try {
            val currentSession = httpClient.webSocketSession {
                url(url)
            }

            sessionMutex.withLock {
                session = currentSession
            }
            _connectionState.value = WebSocketState.Connected

            for (frame in currentSession.incoming) {
                when (frame) {
                    is Frame.Text -> {
                        send(WebSocketMessage.Text(frame.readText()))
                    }
                    is Frame.Binary -> {
                        send(WebSocketMessage.Binary(frame.readBytes()))
                    }
                    is Frame.Close -> {
                        val reason = currentSession.closeReason.await()
                        send(
                            WebSocketMessage.Close(
                                code = reason?.code ?: CloseReason.Codes.NORMAL.code,
                                reason = reason?.message ?: "Closed by server"
                            )
                        )
                    }
                    else -> {
                        // Ping and Pong frames are automatically managed by Ktor
                    }
                }
            }
        } catch (e: Throwable) {
            _connectionState.value = WebSocketState.Error(e)
            throw e
        } finally {
            sessionMutex.withLock {
                session = null
            }
            if (_connectionState.value !is WebSocketState.Error) {
                _connectionState.value = WebSocketState.Disconnected
            }
        }
    }

    override suspend fun sendText(text: String) {
        val currentSession = sessionMutex.withLock { session }
            ?: throw IllegalStateException("WebSocket is not connected")
        currentSession.send(Frame.Text(text))
    }

    override suspend fun sendBinary(data: ByteArray) {
        val currentSession = sessionMutex.withLock { session }
            ?: throw IllegalStateException("WebSocket is not connected")
        currentSession.send(Frame.Binary(fin = true, data = data))
    }

    override suspend fun disconnect(code: Short, reason: String) {
        val activeSession = sessionMutex.withLock {
            val s = session
            session = null
            s
        }
        activeSession?.close(
            CloseReason(
                code = code,
                message = reason
            )
        )
        _connectionState.value = WebSocketState.Disconnected
    }
}
