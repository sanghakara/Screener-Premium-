package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AltmanZone
import com.example.model.QualityForensics
import com.example.model.RuleEvaluation
import com.example.model.StockAnalysis
import com.example.model.TechnicalIndicatorConfig
import com.example.ui.components.InteractivePriceChart
import com.example.ui.components.OscillatorSubChart
import com.example.ui.components.TechnicalSignalPill
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ChartTimeframe(val label: String, val bars: Int) {
    M1("1M", 22),
    M3("3M", 65),
    M6("6M", 130),
    Y1("1Y", 252)
}

@Composable
fun StockDetailScreen(
    stock: StockAnalysis,
    indicatorConfig: TechnicalIndicatorConfig,
    ruleEvaluations: List<RuleEvaluation>,
    isSelectedForCompare: Boolean,
    onBack: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleCompare: () -> Unit,
    onOpenCreateAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    var timeframe by remember { mutableStateOf(ChartTimeframe.M6) }
    var showSmaFast by remember { mutableStateOf(true) }
    var showSmaMedium by remember { mutableStateOf(true) }
    var showSmaSlow by remember { mutableStateOf(false) }
    var showBollinger by remember { mutableStateOf(false) }
    var subChartIsRsi by remember { mutableStateOf(true) }
    var scrubIndex by remember(timeframe) { mutableStateOf<Int?>(null) }

    val totalBars = stock.bars.size
    val sliceStart = (totalBars - timeframe.bars).coerceAtLeast(0)
    val visibleBars = remember(stock.bars, timeframe) {
        stock.bars.subList(sliceStart, totalBars)
    }
    val visibleSmaFast = remember(stock.technicals.smaFastSeries, sliceStart, totalBars) {
        stock.technicals.smaFastSeries.safeSlice(sliceStart, totalBars)
    }
    val visibleSmaMedium = remember(stock.technicals.smaMediumSeries, sliceStart, totalBars) {
        stock.technicals.smaMediumSeries.safeSlice(sliceStart, totalBars)
    }
    val visibleSmaSlow = remember(stock.technicals.smaSlowSeries, sliceStart, totalBars) {
        stock.technicals.smaSlowSeries.safeSlice(sliceStart, totalBars)
    }
    val visibleBbUpper = remember(stock.technicals.bollingerUpperSeries, sliceStart, totalBars) {
        stock.technicals.bollingerUpperSeries.safeSlice(sliceStart, totalBars)
    }
    val visibleBbLower = remember(stock.technicals.bollingerLowerSeries, sliceStart, totalBars) {
        stock.technicals.bollingerLowerSeries.safeSlice(sliceStart, totalBars)
    }
    val visibleRsi = remember(stock.technicals.rsiSeries, sliceStart, totalBars) {
        stock.technicals.rsiSeries.safeSlice(sliceStart, totalBars)
    }
    val visibleMacdHist = remember(stock.technicals.macdHistSeries, sliceStart, totalBars) {
        stock.technicals.macdHistSeries.safeSlice(sliceStart, totalBars)
    }

    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }
    val scrubbedBar = scrubIndex?.let { visibleBars.getOrNull(it) }
    val displayPrice = scrubbedBar?.close ?: stock.price
    val isPositive = stock.changePercent >= 0.0
    val changeColor = if (isPositive) marketColors.bullish else marketColors.bearish

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Nav Bar
            item(key = "detail_topbar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to screener"
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stock.symbol,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${stock.exchange} • ${stock.sector}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = stock.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleCompare,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_compare_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CompareArrows,
                                contentDescription = if (isSelectedForCompare) "Remove from compare" else "Add to compare",
                                tint = if (isSelectedForCompare) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onOpenCreateAlert,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_alert_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAlert,
                                contentDescription = "Set price or indicator alert",
                                tint = marketColors.cyanAccent
                            )
                        }
                        IconButton(
                            onClick = onToggleWatchlist,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_watchlist_button")
                        ) {
                            Icon(
                                imageVector = if (stock.isWatchlisted) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = if (stock.isWatchlisted) "Remove from watchlist" else "Add to watchlist",
                                tint = if (stock.isWatchlisted) marketColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Price & Signal Hero
            item(key = "detail_price_hero") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = String.format(Locale.US, "$%.2f", displayPrice),
                            style = MonoTextStyles.PriceLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (scrubbedBar != null) {
                            val scrubbedRsi = scrubIndex?.let { visibleRsi.getOrNull(it) }
                            val dateStr = dateFormatter.format(Date(scrubbedBar.timestampSec * 1000L))
                            Text(
                                text = buildString {
                                    append(dateStr)
                                    append("  •  H:")
                                    append(String.format(Locale.US, "%.2f", scrubbedBar.high))
                                    append(" L:")
                                    append(String.format(Locale.US, "%.2f", scrubbedBar.low))
                                    if (scrubbedRsi != null) {
                                        append("  •  RSI:")
                                        append(String.format(Locale.US, "%.1f", scrubbedRsi))
                                    }
                                },
                                style = MonoTextStyles.MetricCompact,
                                color = marketColors.cyanAccent
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%+.2f%% today", stock.changePercent),
                                    style = MonoTextStyles.MetricValue,
                                    color = changeColor
                                )
                                Text(
                                    text = "•  52W: $${String.format(Locale.US, "%.1f", stock.fiftyTwoWeekLow)} – $${String.format(Locale.US, "%.1f", stock.fiftyTwoWeekHigh)}",
                                    style = MonoTextStyles.MetricCompact,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    TechnicalSignalPill(
                        signal = stock.technicals.signal,
                        score = stock.technicals.compositeScore
                    )
                }
            }

            // Interactive Technical Chart Section
            item(key = "detail_chart_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Timeframe + Overlay Toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChartTimeframe.entries.forEach { tf ->
                                val selected = tf == timeframe
                                FilterChip(
                                    selected = selected,
                                    onClick = { timeframe = tf },
                                    label = { Text(tf.label, style = MonoTextStyles.MetricCompact) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                        Text(
                            text = "Drag chart to inspect",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    InteractivePriceChart(
                        bars = visibleBars,
                        smaFast = visibleSmaFast,
                        smaMedium = visibleSmaMedium,
                        smaSlow = visibleSmaSlow,
                        bbUpper = visibleBbUpper,
                        bbLower = visibleBbLower,
                        showSmaFast = showSmaFast,
                        showSmaMedium = showSmaMedium,
                        showSmaSlow = showSmaSlow,
                        showBollinger = showBollinger,
                        scrubIndex = scrubIndex,
                        onScrubChange = { scrubIndex = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )

                    // Overlay Toggle Legend Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OverlayToggleChip(
                            label = "SMA ${indicatorConfig.fastSmaPeriod}",
                            dotColor = marketColors.cyanAccent,
                            selected = showSmaFast,
                            onClick = { showSmaFast = !showSmaFast }
                        )
                        OverlayToggleChip(
                            label = "SMA ${indicatorConfig.mediumSmaPeriod}",
                            dotColor = marketColors.warning,
                            selected = showSmaMedium,
                            onClick = { showSmaMedium = !showSmaMedium }
                        )
                        OverlayToggleChip(
                            label = "SMA ${indicatorConfig.slowSmaPeriod}",
                            dotColor = marketColors.violetAccent,
                            selected = showSmaSlow,
                            onClick = { showSmaSlow = !showSmaSlow }
                        )
                        OverlayToggleChip(
                            label = "BB(${indicatorConfig.bollingerStdDev}σ)",
                            dotColor = marketColors.violetAccent,
                            selected = showBollinger,
                            onClick = { showBollinger = !showBollinger }
                        )
                    }

                    // Oscillator Sub-Chart Toggle + Canvas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = subChartIsRsi,
                                onClick = { subChartIsRsi = true },
                                label = { Text("RSI(${indicatorConfig.rsiPeriod})", style = MonoTextStyles.MetricCompact) }
                            )
                            FilterChip(
                                selected = !subChartIsRsi,
                                onClick = { subChartIsRsi = false },
                                label = { Text("MACD Hist", style = MonoTextStyles.MetricCompact) }
                            )
                        }
                        Text(
                            text = if (subChartIsRsi) {
                                "RSI: ${String.format(Locale.US, "%.1f", stock.technicals.rsi)}"
                            } else {
                                "MACD: ${String.format(Locale.US, "%+.2f", stock.technicals.macdHistogram)}"
                            },
                            style = MonoTextStyles.MetricValue,
                            color = if (subChartIsRsi) marketColors.warning
                            else if (stock.technicals.macdHistogram >= 0) marketColors.bullish
                            else marketColors.bearish
                        )
                    }

                    OscillatorSubChart(
                        modeIsRsi = subChartIsRsi,
                        rsiSeries = visibleRsi,
                        macdHistSeries = visibleMacdHist,
                        scrubIndex = scrubIndex,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp)
                    )
                }
            }

            // Active Screener Rule Match Breakdown
            if (ruleEvaluations.isNotEmpty()) {
                item(key = "rule_breakdown") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "ACTIVE SCREENER DIAGNOSTICS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            ruleEvaluations.forEach { eval ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (eval.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = if (eval.passed) "Passed" else "Failed",
                                            tint = if (eval.passed) marketColors.bullish else marketColors.bearish,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = eval.rule.toCompactLabel(),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Text(
                                        text = eval.rule.metric.formatValue(eval.actualValue),
                                        style = MonoTextStyles.MetricValue,
                                        color = if (eval.passed) marketColors.bullish else marketColors.bearish
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pro Quality Forensics Card (Piotroski, Altman Z, Intrinsic Valuation)
            if (stock.quality.piotroskiScore != null) {
                item(key = "quality_forensics_card") {
                    QualityForensicsCard(
                        price = stock.price,
                        quality = stock.quality
                    )
                }
            }

            // Technical Indicators Matrix
            item(key = "technical_matrix") {
                val t = stock.technicals
                MetricSectionCard(
                    title = "Technical Indicators",
                    items = listOf(
                        MetricCell("RSI (${indicatorConfig.rsiPeriod})", String.format(Locale.US, "%.1f", t.rsi), rsiAccent(t.rsi)),
                        MetricCell("MACD Hist", String.format(Locale.US, "%+.2f", t.macdHistogram), signedAccent(t.macdHistogram)),
                        MetricCell("SMA ${indicatorConfig.fastSmaPeriod}", String.format(Locale.US, "$%.2f (%+.1f%%)", t.smaFast, t.priceVsSmaFastPct), signedAccent(t.priceVsSmaFastPct)),
                        MetricCell("SMA ${indicatorConfig.mediumSmaPeriod}", String.format(Locale.US, "$%.2f (%+.1f%%)", t.smaMedium, t.priceVsSmaMediumPct), signedAccent(t.priceVsSmaMediumPct)),
                        MetricCell("SMA ${indicatorConfig.slowSmaPeriod}", String.format(Locale.US, "$%.2f (%+.1f%%)", t.smaSlow, t.priceVsSmaSlowPct), signedAccent(t.priceVsSmaSlowPct)),
                        MetricCell("Golden Cross", if (t.smaSpreadPct >= 0) "Bullish (+${String.format(Locale.US, "%.1f%%", t.smaSpreadPct)})" else "Bearish (${String.format(Locale.US, "%.1f%%", t.smaSpreadPct)})", signedAccent(t.smaSpreadPct)),
                        MetricCell("Bollinger %B", String.format(Locale.US, "%.1f%%", t.bollingerPercentB)),
                        MetricCell("Stoch %K / %D", String.format(Locale.US, "%.0f / %.0f", t.stochasticK, t.stochasticD)),
                        MetricCell("ATR (14) %", String.format(Locale.US, "%.2f%%", t.atrPercent)),
                        MetricCell("Rel Volume", String.format(Locale.US, "%.2fx", t.relativeVolume)),
                        MetricCell("1M Return", String.format(Locale.US, "%+.1f%%", t.return1MPct), signedAccent(t.return1MPct)),
                        MetricCell("3M Return", String.format(Locale.US, "%+.1f%%", t.return3MPct), signedAccent(t.return3MPct))
                    )
                )
            }

            // Financial Fundamentals Matrix
            item(key = "fundamentals_matrix") {
                MetricSectionCard(
                    title = "Financial Metrics & Valuation",
                    items = listOf(
                        MetricCell("Market Cap", formatCap(stock.marketCapBillions)),
                        MetricCell("P/E (TTM)", fmt(stock.peRatio, "x")),
                        MetricCell("Forward P/E", fmt(stock.forwardPe, "x")),
                        MetricCell("PEG Ratio", fmt(stock.pegRatio, "x")),
                        MetricCell("Price / Sales", fmt(stock.priceToSales, "x")),
                        MetricCell("EV / EBITDA", fmt(stock.evToEbitda, "x")),
                        MetricCell("ROE", fmt(stock.roePct, "%")),
                        MetricCell("ROCE", fmt(stock.quality.rocePct, "%")),
                        MetricCell("Earnings Yield", fmt(stock.quality.earningsYieldPct, "%")),
                        MetricCell("Net Margin", fmt(stock.profitMarginPct, "%")),
                        MetricCell("Op Margin", fmt(stock.operatingMarginPct, "%")),
                        MetricCell("Rev Growth", fmtSigned(stock.revenueGrowthPct, "%"), stock.revenueGrowthPct?.let { signedAccent(it) }),
                        MetricCell("EPS Growth", fmtSigned(stock.epsGrowthPct, "%"), stock.epsGrowthPct?.let { signedAccent(it) }),
                        MetricCell("Debt / Equity", fmt(stock.debtToEquity, "x")),
                        MetricCell("Dividend Yield", fmt(stock.dividendYieldPct, "%")),
                        MetricCell("FCF Yield", fmt(stock.fcfYieldPct, "%")),
                        MetricCell("Current Ratio", fmt(stock.currentRatio, "x")),
                        MetricCell("Beta (5Y)", fmt(stock.beta, ""))
                    )
                )
            }
        }
    }
}

@Composable
private fun QualityForensicsCard(
    price: Double,
    quality: QualityForensics
) {
    val marketColors = LocalMarketColors.current
    var expandedChecklist by remember { mutableStateOf(false) }

    val fScore = quality.piotroskiScore ?: 0
    val fColor = when {
        fScore >= 7 -> marketColors.bullish
        fScore >= 5 -> marketColors.cyanAccent
        else -> marketColors.bearish
    }
    val zColor = when (quality.altmanZone) {
        AltmanZone.SAFE -> marketColors.bullish
        AltmanZone.GREY -> marketColors.warning
        AltmanZone.DISTRESS -> marketColors.bearish
        AltmanZone.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val mos = quality.marginOfSafetyPct
    val mosColor = when {
        mos == null -> MaterialTheme.colorScheme.onSurfaceVariant
        mos >= 5.0 -> marketColors.bullish
        mos <= -10.0 -> marketColors.bearish
        else -> marketColors.warning
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Institutional Forensics", style = MaterialTheme.typography.titleLarge)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("PRO", style = MaterialTheme.typography.labelSmall, color = marketColors.warning)
                    }
                }
                TextButton(onClick = { expandedChecklist = !expandedChecklist }) {
                    Text(if (expandedChecklist) "Hide 9-Pt" else "9-Pt Audit")
                    Icon(
                        imageVector = if (expandedChecklist) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("PIOTROSKI F", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$fScore / 9", style = MonoTextStyles.PriceCard, color = fColor)
                        Text(
                            text = when {
                                fScore >= 7 -> "Strong"
                                fScore >= 5 -> "Solid"
                                else -> "Fragile"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = fColor
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("ALTMAN Z", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = quality.altmanZScore?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                            style = MonoTextStyles.PriceCard,
                            color = zColor
                        )
                        Text(quality.altmanZone.label, style = MaterialTheme.typography.bodySmall, color = zColor)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("FAIR VALUE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = quality.intrinsicValue?.let { String.format(Locale.US, "$%.0f", it) } ?: "—",
                            style = MonoTextStyles.PriceCard,
                            color = mosColor
                        )
                        Text(
                            text = mos?.let { String.format(Locale.US, "%+.1f%% MoS", it) } ?: "N/A",
                            style = MonoTextStyles.MetricCompact,
                            color = mosColor
                        )
                    }
                }
            }

            if (expandedChecklist && quality.piotroskiCriteria.isNotEmpty()) {
                HorizontalDivider(color = marketColors.hairline)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quality.piotroskiCriteria.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (item.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = if (item.passed) marketColors.bullish else marketColors.bearish,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(item.label, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = item.detail,
                                style = MonoTextStyles.MetricCompact,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayToggleChip(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        },
        label = {
            Text(
                text = label,
                style = MonoTextStyles.MetricCompact
            )
        }
    )
}

private data class MetricCell(
    val label: String,
    val value: String,
    val accent: Color? = null
)

@Composable
private fun MetricSectionCard(
    title: String,
    items: List<MetricCell>
) {
    val marketColors = LocalMarketColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, marketColors.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
            HorizontalDivider(color = marketColors.hairline)

            val rows = items.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cell ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = cell.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = cell.value,
                                        style = MonoTextStyles.MetricValue,
                                        color = cell.accent ?: MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun signedAccent(v: Double): Color {
    val mc = LocalMarketColors.current
    return if (v >= 0.0) mc.bullish else mc.bearish
}

@Composable
private fun rsiAccent(rsi: Double): Color {
    val mc = LocalMarketColors.current
    return when {
        rsi < 35.0 -> mc.bullish
        rsi > 70.0 -> mc.bearish
        else -> mc.warning
    }
}

private fun <T> List<T>.safeSlice(start: Int, end: Int): List<T> {
    if (isEmpty() || start >= size) return emptyList()
    return subList(start.coerceAtLeast(0), end.coerceAtMost(size))
}

private fun formatCap(billions: Double): String {
    if (billions <= 0.0) return "—"
    return if (billions >= 1000.0) String.format(Locale.US, "$%.2fT", billions / 1000.0)
    else String.format(Locale.US, "$%.1fB", billions)
}

private fun fmt(value: Double?, suffix: String): String {
    if (value == null || value.isNaN()) return "—"
    return String.format(Locale.US, "%.2f%s", value, suffix)
}

private fun fmtSigned(value: Double?, suffix: String): String {
    if (value == null || value.isNaN()) return "—"
    return String.format(Locale.US, "%+.1f%s", value, suffix)
}
