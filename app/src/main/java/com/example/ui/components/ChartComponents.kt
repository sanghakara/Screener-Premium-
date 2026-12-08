package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.model.OhlcBar
import com.example.model.TechnicalSignal
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun StockSparkline(
    bars: List<OhlcBar>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val strokeColor = if (isPositive) marketColors.bullish else marketColors.bearish
    val recent = bars.takeLast(32)

    Canvas(modifier = modifier) {
        if (recent.size < 2) return@Canvas
        val closes = recent.map { it.close }
        val minVal = closes.minOrNull() ?: return@Canvas
        val maxVal = closes.maxOrNull() ?: return@Canvas
        val range = (maxVal - minVal).takeIf { it > 1e-6 } ?: 1.0
        val padY = size.height * 0.12f
        val usableH = size.height - padY * 2f
        val stepX = size.width / (closes.size - 1).toFloat()

        val linePath = Path()
        val fillPath = Path()

        closes.forEachIndexed { idx, v ->
            val x = idx * stepX
            val normalized = ((v - minVal) / range).toFloat()
            val y = size.height - padY - normalized * usableH
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    strokeColor.copy(alpha = 0.24f),
                    strokeColor.copy(alpha = 0.0f)
                )
            )
        )
        drawPath(
            path = linePath,
            color = strokeColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun TechnicalSignalPill(
    signal: TechnicalSignal,
    score: Int,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val (bg, fg) = when (signal) {
        TechnicalSignal.STRONG_BUY, TechnicalSignal.BUY ->
            marketColors.bullishContainer to marketColors.bullish
        TechnicalSignal.NEUTRAL ->
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        TechnicalSignal.SELL, TechnicalSignal.STRONG_SELL ->
            marketColors.bearishContainer to marketColors.bearish
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = signal.label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
        Text(
            text = String.format(Locale.US, "%+d", score),
            style = MonoTextStyles.MetricCompact,
            color = fg.copy(alpha = 0.85f)
        )
    }
}

@Composable
fun RsiMiniGauge(
    rsi: Double,
    period: Int,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val clamped = rsi.coerceIn(0.0, 100.0).toFloat()
    val dotColor = when {
        rsi < 35.0 -> marketColors.bullish
        rsi > 70.0 -> marketColors.bearish
        else -> marketColors.warning
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "RSI($period)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Canvas(
            modifier = Modifier
                .width(56.dp)
                .height(8.dp)
        ) {
            val trackH = 3.dp.toPx()
            val cy = size.height / 2f
            drawRoundRect(
                color = marketColors.hairline,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH, trackH)
            )
            // Oversold 0..30 tint
            drawRect(
                color = marketColors.bullish.copy(alpha = 0.35f),
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width * 0.30f, trackH)
            )
            // Overbought 70..100 tint
            drawRect(
                color = marketColors.bearish.copy(alpha = 0.35f),
                topLeft = Offset(size.width * 0.70f, cy - trackH / 2f),
                size = Size(size.width * 0.30f, trackH)
            )
            val markerX = (clamped / 100f) * size.width
            drawCircle(
                color = dotColor,
                radius = 3.5.dp.toPx(),
                center = Offset(markerX, cy)
            )
        }
        Text(
            text = String.format(Locale.US, "%.1f", rsi),
            style = MonoTextStyles.MetricCompact,
            color = dotColor
        )
    }
}

@Composable
fun InteractivePriceChart(
    bars: List<OhlcBar>,
    smaFast: List<Double?>,
    smaMedium: List<Double?>,
    smaSlow: List<Double?>,
    bbUpper: List<Double?>,
    bbLower: List<Double?>,
    showSmaFast: Boolean,
    showSmaMedium: Boolean,
    showSmaSlow: Boolean,
    showBollinger: Boolean,
    scrubIndex: Int?,
    onScrubChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val crosshairColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)

    if (bars.size < 2) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Not enough price bars to chart",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val isPositive = bars.last().close >= bars.first().close
    val primaryLineColor = if (isPositive) marketColors.bullish else marketColors.bearish

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, marketColors.hairline, RoundedCornerShape(14.dp))
            .pointerInput(bars.size) {
                detectTapGestures(
                    onTap = { offset ->
                        val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val idx = (ratio * (bars.size - 1)).roundToInt().coerceIn(0, bars.size - 1)
                        onScrubChange(if (scrubIndex == idx) null else idx)
                    }
                )
            }
            .pointerInput(bars.size) {
                detectHorizontalDragGestures(
                    onDragEnd = { onScrubChange(null) },
                    onDragCancel = { onScrubChange(null) },
                    onHorizontalDrag = { change, _ ->
                        val ratio = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val idx = (ratio * (bars.size - 1)).roundToInt().coerceIn(0, bars.size - 1)
                        onScrubChange(idx)
                    }
                )
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp)
        ) {
            var minVal = bars.minOf { it.low }
            var maxVal = bars.maxOf { it.high }
            if (showBollinger) {
                bbLower.filterNotNull().minOrNull()?.let { if (it < minVal) minVal = it }
                bbUpper.filterNotNull().maxOrNull()?.let { if (it > maxVal) maxVal = it }
            }
            if (showSmaSlow) {
                smaSlow.filterNotNull().minOrNull()?.let { if (it < minVal) minVal = it }
                smaSlow.filterNotNull().maxOrNull()?.let { if (it > maxVal) maxVal = it }
            }
            val span = (maxVal - minVal).takeIf { it > 1e-6 } ?: 1.0
            val padMin = minVal - span * 0.04
            val padMax = maxVal + span * 0.04
            val padSpan = padMax - padMin

            fun xOf(index: Int): Float =
                (index.toFloat() / (bars.size - 1).toFloat()) * size.width

            fun yOf(value: Double): Float =
                size.height - (((value - padMin) / padSpan).toFloat() * size.height)

            // Horizontal grid lines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
            for (step in 0..3) {
                val y = size.height * (step / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            // Bollinger band shaded corridor
            if (showBollinger) {
                val upperPath = Path()
                val lowerPath = Path()
                val bandFill = Path()
                val validIndices = bars.indices.filter {
                    bbUpper.getOrNull(it) != null && bbLower.getOrNull(it) != null
                }
                if (validIndices.size >= 2) {
                    validIndices.forEachIndexed { pos, idx ->
                        val ux = xOf(idx)
                        val uy = yOf(bbUpper[idx]!!)
                        val ly = yOf(bbLower[idx]!!)
                        if (pos == 0) {
                            upperPath.moveTo(ux, uy)
                            lowerPath.moveTo(ux, ly)
                            bandFill.moveTo(ux, uy)
                        } else {
                            upperPath.lineTo(ux, uy)
                            lowerPath.lineTo(ux, ly)
                            bandFill.lineTo(ux, uy)
                        }
                    }
                    for (idx in validIndices.reversed()) {
                        bandFill.lineTo(xOf(idx), yOf(bbLower[idx]!!))
                    }
                    bandFill.close()
                    drawPath(bandFill, color = marketColors.violetAccent.copy(alpha = 0.11f))
                    drawPath(
                        upperPath,
                        color = marketColors.violetAccent.copy(alpha = 0.65f),
                        style = Stroke(width = 1.2.dp.toPx(), pathEffect = dashEffect)
                    )
                    drawPath(
                        lowerPath,
                        color = marketColors.violetAccent.copy(alpha = 0.65f),
                        style = Stroke(width = 1.2.dp.toPx(), pathEffect = dashEffect)
                    )
                }
            }

            // Main price curve + gradient
            val pricePath = Path()
            val areaPath = Path()
            bars.forEachIndexed { idx, bar ->
                val x = xOf(idx)
                val y = yOf(bar.close)
                if (idx == 0) {
                    pricePath.moveTo(x, y)
                    areaPath.moveTo(x, size.height)
                    areaPath.lineTo(x, y)
                } else {
                    pricePath.lineTo(x, y)
                    areaPath.lineTo(x, y)
                }
            }
            areaPath.lineTo(size.width, size.height)
            areaPath.close()

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryLineColor.copy(alpha = 0.22f),
                        primaryLineColor.copy(alpha = 0.0f)
                    )
                )
            )
            drawPath(
                path = pricePath,
                color = primaryLineColor,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Moving average overlays
            fun drawOverlay(series: List<Double?>, color: Color) {
                val p = Path()
                var started = false
                series.forEachIndexed { idx, value ->
                    if (value != null && idx < bars.size) {
                        val x = xOf(idx)
                        val y = yOf(value)
                        if (!started) {
                            p.moveTo(x, y)
                            started = true
                        } else {
                            p.lineTo(x, y)
                        }
                    }
                }
                if (started) {
                    drawPath(
                        path = p,
                        color = color,
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            if (showSmaFast) drawOverlay(smaFast, marketColors.cyanAccent)
            if (showSmaMedium) drawOverlay(smaMedium, marketColors.warning)
            if (showSmaSlow) drawOverlay(smaSlow, marketColors.violetAccent)

            // Crosshair scrub indicator
            if (scrubIndex != null && scrubIndex in bars.indices) {
                val sx = xOf(scrubIndex)
                val sy = yOf(bars[scrubIndex].close)
                drawLine(
                    color = crosshairColor,
                    start = Offset(sx, 0f),
                    end = Offset(sx, size.height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
                drawCircle(
                    color = primaryLineColor.copy(alpha = 0.28f),
                    radius = 9.dp.toPx(),
                    center = Offset(sx, sy)
                )
                drawCircle(
                    color = primaryLineColor,
                    radius = 4.5.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }
        }
    }
}

@Composable
fun OscillatorSubChart(
    modeIsRsi: Boolean,
    rsiSeries: List<Double?>,
    macdHistSeries: List<Double?>,
    scrubIndex: Int?,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, marketColors.hairline, RoundedCornerShape(12.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 6f), 0f)
            if (modeIsRsi) {
                val count = rsiSeries.size
                if (count < 2) return@Canvas
                val y70 = size.height * 0.30f
                val y30 = size.height * 0.70f

                drawRect(
                    color = marketColors.bearish.copy(alpha = 0.08f),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, y70)
                )
                drawRect(
                    color = marketColors.bullish.copy(alpha = 0.08f),
                    topLeft = Offset(0f, y30),
                    size = Size(size.width, size.height - y30)
                )
                drawLine(gridColor, Offset(0f, y70), Offset(size.width, y70), 1.dp.toPx(), pathEffect = dash)
                drawLine(gridColor, Offset(0f, y30), Offset(size.width, y30), 1.dp.toPx(), pathEffect = dash)

                val path = Path()
                var started = false
                rsiSeries.forEachIndexed { idx, v ->
                    if (v != null) {
                        val x = (idx.toFloat() / (count - 1).toFloat()) * size.width
                        val y = size.height - ((v.coerceIn(0.0, 100.0).toFloat() / 100f) * size.height)
                        if (!started) {
                            path.moveTo(x, y)
                            started = true
                        } else {
                            path.lineTo(x, y)
                        }
                    }
                }
                if (started) {
                    drawPath(
                        path = path,
                        color = marketColors.warning,
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                if (scrubIndex != null && scrubIndex in rsiSeries.indices) {
                    val sx = (scrubIndex.toFloat() / (count - 1).toFloat()) * size.width
                    drawLine(
                        color = marketColors.warning.copy(alpha = 0.5f),
                        start = Offset(sx, 0f),
                        end = Offset(sx, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }
            } else {
                val count = macdHistSeries.size
                if (count < 2) return@Canvas
                val maxAbs = max(
                    0.01,
                    macdHistSeries.filterNotNull().maxOfOrNull { abs(it) } ?: 1.0
                )
                val midY = size.height / 2f
                drawLine(gridColor, Offset(0f, midY), Offset(size.width, midY), 1.dp.toPx())

                val barW = max(2f, (size.width / count.toFloat()) * 0.65f)
                macdHistSeries.forEachIndexed { idx, v ->
                    if (v != null) {
                        val x = (idx.toFloat() / (count - 1).toFloat()) * size.width
                        val barH = ((abs(v) / maxAbs).toFloat() * (size.height * 0.44f))
                        val isPos = v >= 0.0
                        val top = if (isPos) midY - barH else midY
                        drawRect(
                            color = if (isPos) marketColors.bullish.copy(alpha = 0.8f)
                            else marketColors.bearish.copy(alpha = 0.8f),
                            topLeft = Offset(x - barW / 2f, top),
                            size = Size(barW, barH)
                        )
                    }
                }
            }
        }

        // Subtle corner labels
        if (modeIsRsi) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("70", style = MonoTextStyles.MetricCompact, color = marketColors.bearish.copy(alpha = 0.7f))
                Text("30", style = MonoTextStyles.MetricCompact, color = marketColors.bullish.copy(alpha = 0.7f))
            }
        }
    }
}
