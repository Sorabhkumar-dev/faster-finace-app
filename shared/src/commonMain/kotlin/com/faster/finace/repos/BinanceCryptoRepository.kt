package com.faster.finace.repos

import com.faster.finace.model.CryptoTicker
import com.faster.finace.network.WebSocketState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BinanceCryptoRepository {
    val connectionState: StateFlow<WebSocketState>
    fun getTop10CryptoTickers(): Flow<List<CryptoTicker>>
    suspend fun disconnect()
}
