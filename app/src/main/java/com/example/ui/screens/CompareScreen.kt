package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.StockAnalysis
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import java.util.Locale

private data class CompareMetricRow(
    val label: String,
    val higherIsBetter: Boolean,
    val extractor: (StockAnalysis) -> Double?,
    val formatter: (Double?) -> String
)

@Composable
fun CompareScreen(
    stocks: List<StockAnalysis>,
    onBack: () -> Unit,
    onRemoveStock: (String) -> Unit,
    onOpenStock: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val palette = listOf(
        marketColors.bullish,
        marketColors.cyanAccent,
        marketColors.warning,
        marketColors.violetAccent
    )

    var lookbackBars by remember { mutableIntStateOf(65) } // 3M default
    val timeframes = listOf(22 to "1M", 65 to "3M", 130 to "6M", 220 to "1Y")

    val metricRows = remember {
        listOf(
            CompareMetricRow("Share Price", true, { it.price }, { it?.let { v -> String.format(Locale.US, "$%.2f", v) } ?: "—" }),
            CompareMetricRow("1M Return", true, { it.technicals.return1MPct }, ::fmtPctSigned),
            CompareMetricRow("3M Return", true, { it.technicals.return3MPct }, ::fmtPctSigned),
            CompareMetricRow("Tech Score", true, { it.technicals.compositeScore.toDouble() }, { it?.let { v -> String.format(Locale.US, "%+.0f", v) } ?: "—" }),
            CompareMetricRow("RSI", false, { it.technicals.rsi }, { it?.let { v -> String.format(Locale.US, "%.1f", v) } ?: "—" }),
            CompareMetricRow("Piotroski F-Score", true, { it.quality.piotroskiScore?.toDouble() }, { it?.let { v -> String.format(Locale.US, "%.0f/9", v) } ?: "—" }),
            CompareMetricRow("Altman Z-Score", true, { it.quality.altmanZScore }, { it?.let { v -> String.format(Locale.US, "%.2f", v) } ?: "—" }),
            CompareMetricRow("Margin of Safety", true, { it.quality.marginOfSafetyPct }, ::fmtPctSigned),
            CompareMetricRow("P/E Ratio", false, { it.peRatio }, ::fmtX),
            CompareMetricRow("Forward P/E", false, { it.forwardPe }, ::fmtX),
            CompareMetricRow("PEG Ratio", false, { it.pegRatio }, ::fmtX),
            CompareMetricRow("ROE %", true, { it.roePct }, ::fmtPct),
            CompareMetricRow("ROCE %", true, { it.quality.rocePct }, ::fmtPct),
            CompareMetricRow("Net Margin %", true, { it.profitMarginPct }, ::fmtPct),
            CompareMetricRow("Rev Growth %", true, { it.revenueGrowthPct }, ::fmtPctSigned),
            CompareMetricRow("Dividend Yield", true, { it.dividendYieldPct }, ::fmtPct),
            CompareMetricRow("FCF Yield %", true, { it.fcfYieldPct }, ::fmtPct),
            CompareMetricRow("Debt / Equity", false, { it.debtToEquity }, ::fmtX),
            CompareMetricRow("Beta (5Y)", false, { it.beta }, { it?.let { v -> String.format(Locale.US, "%.2f", v) } ?: "—" })
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            item(key = "compare_topbar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("compare_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("Peer Comparison", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Relative performance & winner-highlighted matrix",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (stocks.isNotEmpty()) {
                        TextButton(onClick = {
                            onClearAll()
                            onBack()
                        }) {
                            Text("Clear")
                        }
                    }
                }
            }

            if (stocks.size < 2) {
                item(key = "compare_need_more") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Select at least 2 equities to compare", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Use the Compare button on stock cards in the Screener or Detail view to add up to 4 peers.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                // Legend + Timeframe
                item(key = "compare_chart_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Rebased Return (%)", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    timeframes.forEach { (bars, label) ->
                                        FilterChip(
                                            selected = lookbackBars == bars,
                                            onClick = { lookbackBars = bars },
                                            label = { Text(label, style = MonoTextStyles.MetricCompact) }
                                        )
                                    }
                                }
                            }

                            NormalizedCompareChart(
                                stocks = stocks,
                                lookbackBars = lookbackBars,
                                colors = palette,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )

                            // Legend Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                stocks.forEachIndexed { idx, stock ->
                                    val color = palette[idx % palette.size]
                                    val slice = stock.bars.takeLast(lookbackBars)
                                    val retPct = if (slice.size >= 2 && slice.first().close > 0) {
                                        ((slice.last().close - slice.first().close) / slice.first().close) * 100.0
                                    } else 0.0

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onOpenStock(stock.symbol) }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(color)
                                                    )
                                                    Text(stock.symbol, style = MaterialTheme.typography.titleSmall)
                                                }
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Remove ${stock.symbol}",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clickable { onRemoveStock(stock.symbol) }
                                                )
                                            }
                                            Text(
                                                text = String.format(Locale.US, "%+.1f%%", retPct),
                                                style = MonoTextStyles.MetricCompact,
                                                color = color
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Side-by-Side Winner Matrix
                item(key = "compare_matrix_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Header row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "METRIC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.25f)
                                )
                                stocks.forEachIndexed { idx, s ->
                                    Text(
                                        text = s.symbol,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette[idx % palette.size],
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            HorizontalDivider(color = marketColors.hairline)

                            metricRows.forEach { row ->
                                val values = stocks.map { row.extractor(it) }
                                val validValues = values.filterNotNull().filter { !it.isNaN() && !it.isInfinite() }
                                val bestVal = if (validValues.size >= 2) {
                                    if (row.higherIsBetter) validValues.maxOrNull() else validValues.minOrNull()
                                } else null

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1.25f)
                                    )
                                    values.forEach { value ->
                                        val isWinner = bestVal != null && value != null &&
                                            kotlin.math.abs(value - bestVal) < 1e-6
                                        Text(
                                            text = row.formatter(value),
                                            style = MonoTextStyles.MetricCompact,
                                            color = if (isWinner) marketColors.bullish
                                            else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                HorizontalDivider(color = marketColors.hairline.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NormalizedCompareChart(
    stocks: List<StockAnalysis>,
    lookbackBars: Int,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    val seriesList = remember(stocks, lookbackBars) {
        stocks.map { stock ->
            val slice = stock.bars.takeLast(lookbackBars)
            val base = slice.firstOrNull()?.close?.takeIf { it > 0.0 } ?: 1.0
            slice.map { ((it.close - base) / base) * 100.0 }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f))
            .border(1.dp, marketColors.hairline, RoundedCornerShape(12.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp)
        ) {
            val allVals = seriesList.flatten()
            if (allVals.size < 2) return@Canvas
            val minV = minOf(0.0, allVals.minOrNull() ?: -5.0)
            val maxV = maxOf(0.0, allVals.maxOrNull() ?: 5.0)
            val span = (maxV - minV).takeIf { it > 1e-3 } ?: 1.0

            fun yOf(pct: Double): Float =
                size.height - (((pct - minV) / span).toFloat() * size.height)

            // Zero baseline
            val zeroY = yOf(0.0)
            drawLine(
                color = gridColor,
                start = Offset(0f, zeroY),
                end = Offset(size.width, zeroY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )

            seriesList.forEachIndexed { sIdx, values ->
                if (values.size < 2) return@forEachIndexed
                val path = Path()
                values.forEachIndexed { idx, pct ->
                    val x = (idx.toFloat() / (values.size - 1).toFloat()) * size.width
                    val y = yOf(pct)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = colors[sIdx % colors.size],
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

private fun fmtPct(v: Double?): String =
    if (v == null || v.isNaN()) "—" else String.format(Locale.US, "%.1f%%", v)

private fun fmtPctSigned(v: Double?): String =
    if (v == null || v.isNaN()) "—" else String.format(Locale.US, "%+.1f%%", v)

private fun fmtX(v: Double?): String =
    if (v == null || v.isNaN()) "—" else String.format(Locale.US, "%.2fx", v)
