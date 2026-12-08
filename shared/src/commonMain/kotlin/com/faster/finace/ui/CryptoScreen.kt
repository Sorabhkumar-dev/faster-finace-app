package com.faster.finace.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faster.finace.model.CryptoTicker
import com.faster.finace.model.PriceTrend
import com.faster.finace.network.WebSocketState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CryptoScreen(
    viewModel: CryptoViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        CryptoHeader(
            connectionState = uiState.connectionState,
            onReconnect = { viewModel.reconnect() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.tickers.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Connecting to Binance WebSocket...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.tickers,
                    key = { it.symbol }
                ) { ticker ->
                    CryptoCard(ticker = ticker)
                }
            }
        }
    }
}

@Composable
private fun CryptoHeader(
    connectionState: WebSocketState,
    onReconnect: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Binance Live Markets",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Top 10 Cryptocurrencies",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        ConnectionBadge(
            connectionState = connectionState,
            onReconnect = onReconnect
        )
    }
}

@Composable
private fun ConnectionBadge(
    connectionState: WebSocketState,
    onReconnect: () -> Unit
) {
    val statusText = when (connectionState) {
        is WebSocketState.Connected -> "LIVE"
        is WebSocketState.Connecting -> "CONNECTING"
        is WebSocketState.Disconnected -> "DISCONNECTED"
        is WebSocketState.Error -> "ERROR"
    }

    val badgeColor = when (connectionState) {
        is WebSocketState.Connected -> Color(0xFF4CAF50)
        is WebSocketState.Connecting -> Color(0xFFFF9800)
        is WebSocketState.Disconnected, is WebSocketState.Error -> Color(0xFFF44336)
    }

    Surface(
        onClick = { if (connectionState !is WebSocketState.Connected) onReconnect() },
        enabled = connectionState !is WebSocketState.Connected,
        shape = RoundedCornerShape(20.dp),
        color = badgeColor.copy(alpha = 0.15f),
        contentColor = badgeColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CryptoCard(ticker: CryptoTicker) {
    val flashColor = when (ticker.trend) {
        PriceTrend.UP -> Color(0xFF4CAF50).copy(alpha = 0.12f)
        PriceTrend.DOWN -> Color(0xFFF44336).copy(alpha = 0.12f)
        PriceTrend.UNCHANGED -> MaterialTheme.colorScheme.surface
    }

    val animatedBgColor by animateColorAsState(
        targetValue = flashColor,
        animationSpec = tween(durationMillis = 600),
        label = "flashAnimation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = animatedBgColor),
//        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ticker.displaySymbol.take(3),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = ticker.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = ticker.displaySymbol,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (ticker.price > 0.0) formatPrice(ticker.price) else "--",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    ChangePercentBadge(priceChangePercent = ticker.priceChangePercent)
                }
            }

            if (ticker.highPrice > 0.0 || ticker.lowPrice > 0.0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "24h High: ${formatPrice(ticker.highPrice)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "24h Low: ${formatPrice(ticker.lowPrice)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChangePercentBadge(priceChangePercent: Double) {
    val isPositive = priceChangePercent >= 0.0
    val badgeColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFF44336)
    val text = if (isPositive) "+${formatTwoDecimals(priceChangePercent)}%" else "${formatTwoDecimals(priceChangePercent)}%"

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = badgeColor.copy(alpha = 0.15f),
        contentColor = badgeColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatPrice(price: Double): String {
    return when {
        price >= 1000.0 -> "$" + formatTwoDecimals(price)
        price >= 1.0 -> "$" + formatTwoDecimals(price)
        else -> "$" + formatFourDecimals(price)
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
