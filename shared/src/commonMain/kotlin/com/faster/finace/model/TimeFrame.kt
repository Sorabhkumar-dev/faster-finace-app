package com.faster.finace.model

enum class TimeFrame(
    val label: String,
    val interval: String,
    val limit: Int
) {
    ONE_DAY("1D", "5m", 288),
    FIVE_DAYS("5D", "15m", 480),
    ONE_WEEK("1W", "1h", 168),
    TWO_WEEKS("2W", "2h", 168),
    ONE_MONTH("1M", "4h", 180),
    TWO_MONTHS("2M", "12h", 120),
    THREE_MONTHS("3M", "1d", 90),
    SIX_MONTHS("6M", "1d", 180),
    YTD("YTD", "1d", 365),
    ONE_YEAR("1Y", "1w", 52)
}
