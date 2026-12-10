package com.faster.finace.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.faster.finace.model.CryptoCandle

enum class ChartType {
    CANDLESTICK,
    LINE
}

@Composable
fun CryptoChart(
    candles: List<CryptoCandle>,
    isPositiveTrend: Boolean,
    chartType: ChartType = ChartType.CANDLESTICK,
    modifier: Modifier = Modifier
) {
    if (candles.isEmpty()) return

    val bullishColor = Color(0xFF26A69A)
    val bearishColor = Color(0xFFEF5350)
    val lineColor = if (isPositiveTrend) Color(0xFF26A69A) else Color(0xFFEF5350)

    if (chartType == ChartType.CANDLESTICK) {
        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height

            val minPrice = candles.minOf { it.low }
            val maxPrice = candles.maxOf { it.high }
            val priceRange = (maxPrice - minPrice).coerceAtLeast(0.0001)

            val paddingVertical = 30f
            val availableHeight = height - (paddingVertical * 2)

            val candleWidth = (width / candles.size.toFloat() * 0.7f).coerceIn(2f, 20f)
            val wickWidth = 1.5f.dp.toPx()

            fun priceToY(price: Double): Float {
                val normalized = ((price - minPrice) / priceRange).toFloat()
                return height - paddingVertical - (normalized * availableHeight)
            }

            // Draw subtle background grid lines
            val gridColor = Color.Gray.copy(alpha = 0.15f)
            for (i in 0..3) {
                val y = paddingVertical + (availableHeight / 3f) * i
                drawLine(gridColor, Offset(0f, y), Offset(width, y), 1f)
            }

            candles.forEachIndexed { index, candle ->
                val xCenter = (index.toFloat() + 0.5f) * (width / candles.size.toFloat())

                val highY = priceToY(candle.high)
                val lowY = priceToY(candle.low)
                val openY = priceToY(candle.open)
                val closeY = priceToY(candle.close)

                val isBullish = candle.close >= candle.open
                val color = if (isBullish) bullishColor else bearishColor

                // Draw Wick
                drawLine(
                    color = color,
                    start = Offset(xCenter, highY),
                    end = Offset(xCenter, lowY),
                    strokeWidth = wickWidth
                )

                // Draw Body
                val bodyTop = minOf(openY, closeY)
                val bodyBottom = maxOf(openY, closeY)
                val bodyHeight = (bodyBottom - bodyTop).coerceAtLeast(2f)

                drawRect(
                    color = color,
                    topLeft = Offset(xCenter - (candleWidth / 2f), bodyTop),
                    size = Size(candleWidth, bodyHeight)
                )
            }
        }
    } else {
        if (candles.size < 2) return

        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height

            val minPrice = candles.minOf { it.low }
            val maxPrice = candles.maxOf { it.high }
            val priceRange = (maxPrice - minPrice).coerceAtLeast(0.0001)

            val paddingVertical = 30f
            val availableHeight = height - (paddingVertical * 2)

            fun priceToY(price: Double): Float {
                val normalized = ((price - minPrice) / priceRange).toFloat()
                return height - paddingVertical - (normalized * availableHeight)
            }

            // Draw subtle background grid lines
            val gridColor = Color.Gray.copy(alpha = 0.15f)
            for (i in 0..3) {
                val y = paddingVertical + (availableHeight / 3f) * i
                drawLine(gridColor, Offset(0f, y), Offset(width, y), 1f)
            }

            val path = Path()
            val fillPath = Path()

            candles.forEachIndexed { index, candle ->
                val x = (index.toFloat() / (candles.size - 1)) * width
                val y = priceToY(candle.close)

                if (index == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }

            fillPath.lineTo(width, height)
            fillPath.close()

            // Draw Gradient Area Fill under the line
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.4f), lineColor.copy(alpha = 0.0f)),
                    startY = paddingVertical,
                    endY = height
                )
            )

            // Draw Line Stroke
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}
