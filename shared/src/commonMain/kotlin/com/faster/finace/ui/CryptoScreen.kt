package com.faster.finace.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.faster.finace.Components.CryptoHeader
import com.faster.finace.model.CryptoTicker
import com.faster.finace.network.WebSocketState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CryptoScreen(
    viewModel: CryptoViewModel = koinViewModel(),
    onCryptoClick: (CryptoTicker) -> Unit = {}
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

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (uiState.connectionState) {
                WebSocketState.Connected -> items(
                    items = uiState.tickers,
                    key = { it.symbol }
                ) { ticker ->
                    CryptoCard(
                        ticker = ticker,
                        onClick = { onCryptoClick(ticker) }
                    )
                }

                WebSocketState.Connecting, WebSocketState.Disconnected -> items(7) {
                    CryptoCardShimmer()
                }

                is WebSocketState.Error -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        CryptoErrorState(
                            modifier = Modifier.fillMaxWidth(),
                            onRetry = {
//                                viewModel.retryLoading()
                            }
                        )
                    }
                }
            }

        }

    }
}

@Composable
private fun CryptoCardShimmer() {
    val transition = rememberInfiniteTransition(label = "shimmer")

    val shimmerTranslate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        start = Offset(shimmerTranslate, 0f),
        end = Offset(shimmerTranslate + 300f, 0f)
    )

    @Composable
    fun ShimmerBox(
        modifier: Modifier,
        shape: Shape = RoundedCornerShape(6.dp)
    ) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(shimmerBrush)
        )
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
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
                    // Crypto icon
                    ShimmerBox(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Name and symbol
                    Column {
                        ShimmerBox(
                            modifier = Modifier
                                .width(110.dp)
                                .height(18.dp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        ShimmerBox(
                            modifier = Modifier
                                .width(55.dp)
                                .height(12.dp)
                        )
                    }
                }

                // Price and percentage
                Column(horizontalAlignment = Alignment.End) {
                    ShimmerBox(
                        modifier = Modifier
                            .width(100.dp)
                            .height(22.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ShimmerBox(
                        modifier = Modifier
                            .width(65.dp)
                            .height(20.dp),
                        shape = RoundedCornerShape(50)
                    )
                }
            }

            // 24h high and low
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShimmerBox(
                    modifier = Modifier
                        .width(125.dp)
                        .height(14.dp)
                )

                ShimmerBox(
                    modifier = Modifier
                        .width(125.dp)
                        .height(14.dp)
                )
            }
        }
    }
}

@Composable
private fun CryptoCard(
    ticker: CryptoTicker,
    onClick: () -> Unit = {}
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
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
private fun CryptoErrorState(
    modifier: Modifier,
    message: String = "Unable to load cryptocurrency data",
    onRetry: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.errorContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 10.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Try Again")
            }
        }
    }
}


@Composable
private fun ChangePercentBadge(priceChangePercent: Double) {
    val isPositive = priceChangePercent >= 0.0
    val badgeColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFF44336)
    val text = if (isPositive) "+${formatTwoDecimals(priceChangePercent)}%" else "${
        formatTwoDecimals(priceChangePercent)
    }%"

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = badgeColor.copy(alpha = 0.15f),
        contentColor = badgeColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isPositive) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                "price trend icon"
            )

            Spacer(modifier = Modifier.width(2.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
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

private fun formatTwoDecimals(value: Double): String {
    val rounded =
        (value * 100.0).let { if (it >= 0) (it + 0.5).toLong() else (it - 0.5).toLong() } / 100.0
    return rounded.toString()
}

private fun formatFourDecimals(value: Double): String {
    val rounded =
        (value * 10000.0).let { if (it >= 0) (it + 0.5).toLong() else (it - 0.5).toLong() } / 10000.0
    return rounded.toString()
}
