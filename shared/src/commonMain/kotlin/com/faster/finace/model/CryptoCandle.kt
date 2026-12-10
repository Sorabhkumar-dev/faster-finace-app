package com.faster.finace.model

import kotlinx.serialization.Serializable

@Serializable
data class CryptoCandle(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)
