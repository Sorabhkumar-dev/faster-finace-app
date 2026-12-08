package com.faster.finace.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BinanceCombinedStreamDto(
    @SerialName("stream") val stream: String? = null,
    @SerialName("data") val data: BinanceTickerDto? = null
)

@Serializable
data class BinanceTickerDto(
    @SerialName("e") val eventType: String? = null,
    @SerialName("s") val symbol: String? = null,
    @SerialName("c") val currentPrice: String? = null,
    @SerialName("p") val priceChange: String? = null,
    @SerialName("P") val priceChangePercent: String? = null,
    @SerialName("h") val highPrice: String? = null,
    @SerialName("l") val lowPrice: String? = null,
    @SerialName("v") val volume: String? = null
)
