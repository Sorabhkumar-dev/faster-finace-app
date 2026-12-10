package com.faster.finace.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BinanceKlineCombinedStreamDto(
    @SerialName("stream") val stream: String? = null,
    @SerialName("data") val klineData: BinanceKlineEventDto? = null,
    @SerialName("s") val directSymbol: String? = null
)

@Serializable
data class BinanceKlineEventDto(
    @SerialName("e") val eventType: String? = null,
    @SerialName("E") val eventTime: Long? = null,
    @SerialName("s") val symbol: String? = null,
    @SerialName("k") val kline: BinanceKlineDetailsDto? = null,
    // For ticker payloads in stream:
    @SerialName("c") val currentPrice: String? = null,
    @SerialName("p") val priceChange: String? = null,
    @SerialName("P") val priceChangePercent: String? = null,
    @SerialName("h") val highPrice: String? = null,
    @SerialName("l") val lowPrice: String? = null,
    @SerialName("v") val volume: String? = null
)

@Serializable
data class BinanceKlineDetailsDto(
    @SerialName("t") val openTime: Long? = null,
    @SerialName("T") val closeTime: Long? = null,
    @SerialName("s") val symbol: String? = null,
    @SerialName("i") val interval: String? = null,
    @SerialName("o") val open: String? = null,
    @SerialName("c") val close: String? = null,
    @SerialName("h") val high: String? = null,
    @SerialName("l") val low: String? = null,
    @SerialName("v") val volume: String? = null,
    @SerialName("x") val isClosed: Boolean? = null
)

data class CryptoDetailUpdate(
    val currentPrice: Double? = null,
    val priceChange: Double? = null,
    val priceChangePercent: Double? = null,
    val high24h: Double? = null,
    val low24h: Double? = null,
    val volume24h: Double? = null,
    val latestCandle: BinanceKlineDetailsDto? = null
)
