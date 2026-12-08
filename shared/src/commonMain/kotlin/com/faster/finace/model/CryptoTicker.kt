package com.faster.finace.model

enum class PriceTrend {
    UP, DOWN, UNCHANGED
}

data class CryptoTicker(
    val symbol: String,
    val name: String,
    val price: Double,
    val priceChange: Double,
    val priceChangePercent: Double,
    val highPrice: Double,
    val lowPrice: Double,
    val volume: Double,
    val trend: PriceTrend = PriceTrend.UNCHANGED
) {
    val displaySymbol: String
        get() = symbol.replace("USDT", "")
}
