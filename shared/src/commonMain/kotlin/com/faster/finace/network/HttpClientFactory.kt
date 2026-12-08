package com.faster.finace.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.websocket.WebSockets

object HttpClientFactory {
    fun create(
        engine: HttpClientEngine? = null,
        pingIntervalMillis: Long = 15_000L
    ): HttpClient {
        val config: HttpClientConfig<*>.() -> Unit = {
            install(WebSockets) {
                this.pingIntervalMillis = pingIntervalMillis
            }
        }
        return if (engine != null) {
            HttpClient(engine, config)
        } else {
            HttpClient(config)
        }
    }
}
