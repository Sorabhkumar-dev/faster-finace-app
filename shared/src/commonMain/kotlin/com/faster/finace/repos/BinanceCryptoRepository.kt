package com.faster.finace.repos

import com.faster.finace.model.CryptoCandle
import com.faster.finace.model.CryptoTicker
import com.faster.finace.network.WebSocketState
import com.faster.finace.network.model.CryptoDetailUpdate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BinanceCryptoRepository {
    val connectionState: StateFlow<WebSocketState>
    fun getTop10CryptoTickers(): Flow<List<CryptoTicker>>
    suspend fun getHistoricalKlines(symbol: String, interval: String, limit: Int): List<CryptoCandle>
    fun streamCryptoDetail(symbol: String, interval: String): Flow<CryptoDetailUpdate>
    suspend fun disconnect()
}
