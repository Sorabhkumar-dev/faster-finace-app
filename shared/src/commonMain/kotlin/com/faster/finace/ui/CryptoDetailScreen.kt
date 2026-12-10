package com.faster.finace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faster.finace.model.TimeFrame
import com.faster.finace.network.WebSocketState
import com.faster.finace.ui.components.ChartType
import com.faster.finace.ui.components.CryptoChart
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CryptoDetailScreen(
    symbol: String,
    name: String,
    onBackClick: () -> Unit,
    viewModel: CryptoDetailViewModel = koinViewModel()
) {
    LaunchedEffect(symbol, name) {
        viewModel.loadCryptoDetail(symbol, name)
    }

    val uiState by viewModel.uiState.collectAsState()
    val isPositiveTrend = uiState.priceChangePercent >= 0.0
    var selectedChartType by remember { mutableStateOf(ChartType.CANDLESTICK) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Navigation Header
        DetailTopBar(
            name = if (uiState.name.isNotEmpty()) uiState.name else name,
            symbol = if (uiState.symbol.isNotEmpty()) uiState.symbol else symbol,
            connectionState = uiState.connectionState,
            onBackClick = onBackClick,
            onReconnect = { viewModel.reconnect() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Price & Change Overview
            PriceHeaderSection(
                currentPrice = uiState.currentPrice,
                priceChange = uiState.priceChange,
                priceChangePercent = uiState.priceChangePercent,
                timeFrameLabel = uiState.selectedTimeFrame.label
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Chart Type Selector Bar (Candlestick vs Line)
            ChartTypeToggleBar(
                selectedType = selectedChartType,
                onTypeSelected = { selectedChartType = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Chart Container
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoadingChart) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Loading candlestick data...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (uiState.candles.isEmpty()) {
                        Text(
                            text = "No historical chart data available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        CryptoChart(
                            candles = uiState.candles,
                            isPositiveTrend = isPositiveTrend,
                            chartType = selectedChartType,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TimeFrame Selector Row
            TimeFrameSelector(
                selectedTimeFrame = uiState.selectedTimeFrame,
                onTimeFrameSelected = { viewModel.selectTimeFrame(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Latest Candle OHLC Summary (when available)
            uiState.candles.lastOrNull()?.let { candle ->
                OhlcSummaryCard(candle = candle)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Market Statistics Grid
            Text(
                text = "Market Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            MarketStatsGrid(
                high24h = uiState.high24h,
                low24h = uiState.low24h,
                volume24h = uiState.volume24h,
                candleCount = uiState.candles.size
            )
        }
    }
}

@Composable
private fun ChartTypeToggleBar(
    selectedType: ChartType,
    onTypeSelected: (ChartType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Chart View",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ChartType.entries.forEach { type ->
                val isSelected = type == selectedType
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onTypeSelected(type) }
                ) {
                    Text(
                        text = if (type == ChartType.CANDLESTICK) "Candlestick 🕯️" else "Line 📈",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OhlcSummaryCard(candle: com.faster.finace.model.CryptoCandle) {
    val isGreen = candle.close >= candle.open
    val candleColor = if (isGreen) Color(0xFF26A69A) else Color(0xFFEF5350)

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Latest Candle (OHLC)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isGreen) "Bullish 🟢" else "Bearish 🔴",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = candleColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OhlcItem(title = "Open", value = formatPrice(candle.open))
                OhlcItem(title = "High", value = formatPrice(candle.high))
                OhlcItem(title = "Low", value = formatPrice(candle.low))
                OhlcItem(title = "Close", value = formatPrice(candle.close))
            }
        }
    }
}

@Composable
private fun OhlcItem(title: String, value: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DetailTopBar(
    name: String,
    symbol: String,
    connectionState: WebSocketState,
    onBackClick: () -> Unit,
    onReconnect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live connection indicator pill
        Surface(
            shape = RoundedCornerShape(50),
            color = when (connectionState) {
                WebSocketState.Connected -> Color(0xFF4CAF50).copy(alpha = 0.15f)
                WebSocketState.Connecting -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.errorContainer
            },
            modifier = Modifier.clickable {
                if (connectionState !is WebSocketState.Connected) onReconnect()
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (connectionState) {
                                WebSocketState.Connected -> Color(0xFF4CAF50)
                                WebSocketState.Connecting -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.error
                            }
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when (connectionState) {
                        WebSocketState.Connected -> "LIVE"
                        WebSocketState.Connecting -> "Connecting..."
                        else -> "Tap to Retry"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = when (connectionState) {
                        WebSocketState.Connected -> Color(0xFF4CAF50)
                        WebSocketState.Connecting -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }
        }
    }
}

@Composable
private fun PriceHeaderSection(
    currentPrice: Double,
    priceChange: Double,
    priceChangePercent: Double,
    timeFrameLabel: String
) {
    val isPositive = priceChangePercent >= 0.0
    val changeColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFF44336)
    val formattedPrice = if (currentPrice > 0.0) formatPrice(currentPrice) else "$--"
    val formattedChange = (if (isPositive) "+" else "") + formatTwoDecimals(priceChange)
    val formattedPercent = (if (isPositive) "+" else "") + formatTwoDecimals(priceChangePercent) + "%"

    Column {
        Text(
            text = formattedPrice,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = changeColor.copy(alpha = 0.15f),
                contentColor = changeColor
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPositive) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$formattedChange ($formattedPercent)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "($timeFrameLabel)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimeFrameSelector(
    selectedTimeFrame: TimeFrame,
    onTimeFrameSelected: (TimeFrame) -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimeFrame.entries.forEach { timeFrame ->
            val isSelected = timeFrame == selectedTimeFrame

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { onTimeFrameSelected(timeFrame) }
            ) {
                Text(
                    text = timeFrame.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MarketStatsGrid(
    high24h: Double,
    low24h: Double,
    volume24h: Double,
    candleCount: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "24h High",
                value = if (high24h > 0.0) formatPrice(high24h) else "--",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "24h Low",
                value = if (low24h > 0.0) formatPrice(low24h) else "--",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "24h Volume",
                value = if (volume24h > 0.0) formatVolume(volume24h) else "--",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Chart Entries",
                value = "$candleCount candles",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatPrice(price: Double): String {
    return when {
        price >= 1000.0 -> "$" + formatTwoDecimals(price)
        price >= 1.0 -> "$" + formatTwoDecimals(price)
        else -> "$" + formatFourDecimals(price)
    }
}

private fun formatVolume(volume: Double): String {
    return when {
        volume >= 1_000_000_000.0 -> formatTwoDecimals(volume / 1_000_000_000.0) + "B"
        volume >= 1_000_000.0 -> formatTwoDecimals(volume / 1_000_000.0) + "M"
        volume >= 1_000.0 -> formatTwoDecimals(volume / 1_000.0) + "K"
        else -> formatTwoDecimals(volume)
    }
}

private fun formatTwoDecimals(value: Double): String {
    val rounded = (value * 100.0).let { if (it >= 0) (it + 0.5).toLong() else (it - 0.5).toLong() } / 100.0
    return rounded.toString()
}

private fun formatFourDecimals(value: Double): String {
    val rounded = (value * 10000.0).let { if (it >= 0) (it + 0.5).toLong() else (it - 0.5).toLong() } / 10000.0
    return rounded.toString()
}
