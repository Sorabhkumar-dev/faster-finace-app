package com.faster.finace.di

import com.faster.finace.network.HttpClientFactory
import com.faster.finace.network.KtorWebSocketClient
import com.faster.finace.network.WebSocketClient
import io.ktor.client.HttpClient
import org.koin.dsl.module

val networkModule = module {
    single<HttpClient> { HttpClientFactory.create() }
    single<WebSocketClient> { KtorWebSocketClient(get()) }
}
