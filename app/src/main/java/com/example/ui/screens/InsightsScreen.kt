package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EvaluatedAlert
import com.example.model.MarketBreadth
import com.example.model.SectorSummary
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import com.example.viewmodel.ScreenerUiState
import java.util.Locale

@Composable
fun InsightsScreen(
    uiState: ScreenerUiState,
    onSectorClick: (String) -> Unit,
    onStockClick: (String) -> Unit,
    onRunProFormula: (formula: String, label: String) -> Unit,
    onOpenCreateAlert: () -> Unit,
    onAcknowledgeAlert: (String) -> Unit,
    onDeleteAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "insights_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Pro Insights", style = MaterialTheme.typography.headlineMedium)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("ANALYTICS", style = MaterialTheme.typography.labelSmall, color = marketColors.warning)
                            }
                        }
                        Text(
                            text = "Market breadth, sector heatmap, & live condition alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenCreateAlert,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("insights_create_alert_button")
                    ) {
                        Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Alert")
                    }
                }
            }

            // Market Breadth Telemetry
            item(key = "breadth_card") {
                MarketBreadthCard(
                    breadth = uiState.marketBreadth,
                    onQuickScan = onRunProFormula
                )
            }

            // Sector Heatmap
            item(key = "sector_heatmap_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SECTOR PERFORMANCE HEATMAP (1M)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tap sector to screen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item(key = "sector_heatmap_grid") {
                val rows = uiState.sectorSummaries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { summary ->
                                SectorHeatTile(
                                    summary = summary,
                                    onClick = { onSectorClick(summary.sector) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Condition Alerts Center
            item(key = "alerts_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CONDITION ALERTS (${uiState.evaluatedAlerts.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.activeTriggeredAlertCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(marketColors.warningContainer)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${uiState.activeTriggeredAlertCount} TRIGGERED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = marketColors.warning
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.evaluatedAlerts.isEmpty()) {
                item(key = "alerts_empty") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.NotificationsNone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("No active alerts", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Set RSI, SMA, P/E, or Piotroski alerts to monitor setups automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onOpenCreateAlert) { Text("Create First Alert") }
                        }
                    }
                }
            } else {
                items(uiState.evaluatedAlerts, key = { it.alert.id }) { item ->
                    AlertRowCard(
                        evaluated = item,
                        onOpenStock = { onStockClick(item.alert.symbol) },
                        onAcknowledge = { onAcknowledgeAlert(item.alert.id) },
                        onDelete = { onDeleteAlert(item.alert.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketBreadthCard(
    breadth: MarketBreadth,
    onQuickScan: (formula: String, label: String) -> Unit
) {
    val marketColors = LocalMarketColors.current
    val total = breadth.totalCount.coerceAtLeast(1)
    val above50Ratio = breadth.aboveSma50Count.toFloat() / total
    val above200Ratio = breadth.aboveSma200Count.toFloat() / total

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, marketColors.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = marketColors.bullish, modifier = Modifier.size(18.dp))
                Text("Universe Market Breadth", style = MaterialTheme.typography.titleLarge)
            }

            // SMA Breadth Progress Bars
            BreadthBar(
                label = "Above SMA 50",
                count = breadth.aboveSma50Count,
                total = total,
                ratio = above50Ratio,
                color = marketColors.cyanAccent
            )
            BreadthBar(
                label = "Above SMA 200 (Secular Uptrend)",
                count = breadth.aboveSma200Count,
                total = total,
                ratio = above200Ratio,
                color = marketColors.bullish
            )

            HorizontalDivider(color = marketColors.hairline)

            // 4 Interactive Breadth Stat Pills (tap to run that scan!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BreadthTapStat(
                    label = "Piotroski ≥7",
                    value = "${breadth.highPiotroskiCount}",
                    accent = marketColors.bullish,
                    onClick = { onQuickScan("Piotroski >= 7", "Piotroski Elite (≥7)") },
                    modifier = Modifier.weight(1f)
                )
                BreadthTapStat(
                    label = "Undervalued",
                    value = "${breadth.undervaluedCount}",
                    accent = marketColors.cyanAccent,
                    onClick = { onQuickScan("MarginOfSafety > 5", "Intrinsic Value Discount") },
                    modifier = Modifier.weight(1f)
                )
                BreadthTapStat(
                    label = "RSI < 35",
                    value = "${breadth.oversoldCount}",
                    accent = marketColors.warning,
                    onClick = { onQuickScan("RSI < 35", "Oversold RSI (<35)") },
                    modifier = Modifier.weight(1f)
                )
                BreadthTapStat(
                    label = "Golden Cross",
                    value = "${breadth.goldenCrossCount}",
                    accent = marketColors.violetAccent,
                    onClick = { onQuickScan("SMA50 > SMA200", "Golden Cross Regime") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BreadthBar(
    label: String,
    count: Int,
    total: Int,
    ratio: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "$count/$total (${(ratio * 100).toInt()}%)",
                style = MonoTextStyles.MetricCompact,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun BreadthTapStat(
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MonoTextStyles.PriceCard, color = accent)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectorHeatTile(
    summary: SectorSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val positive = summary.avgReturn1MPct >= 0.0
    val accent = if (positive) marketColors.bullish else marketColors.bearish
    val tintBg = if (positive) {
        marketColors.bullishContainer.copy(alpha = 0.55f)
    } else {
        marketColors.bearishContainer.copy(alpha = 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tintBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("sector_heat_${summary.sector}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.sector,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${summary.count}",
                    style = MonoTextStyles.MetricCompact,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = String.format(Locale.US, "%+.1f%%", summary.avgReturn1MPct),
                style = MonoTextStyles.PriceCard,
                color = accent
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RSI ${String.format(Locale.US, "%.0f", summary.avgRsi)}",
                    style = MonoTextStyles.MetricCompact,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Text(
                    text = "Lead: ${summary.topLeaderSymbol}",
                    style = MonoTextStyles.MetricCompact,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AlertRowCard(
    evaluated: EvaluatedAlert,
    onOpenStock: () -> Unit,
    onAcknowledge: () -> Unit,
    onDelete: () -> Unit
) {
    val marketColors = LocalMarketColors.current
    val alert = evaluated.alert
    val isLiveTrigger = evaluated.isTriggered && !alert.isAcknowledged

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isLiveTrigger) marketColors.warning else marketColors.hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenStock)
            .testTag("alert_card_${alert.symbol}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (evaluated.isTriggered) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                contentDescription = null,
                tint = if (evaluated.isTriggered) marketColors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(alert.symbol, style = MaterialTheme.typography.titleMedium)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                if (evaluated.isTriggered) marketColors.warningContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (evaluated.isTriggered) "TRIGGERED" else "WATCHING",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (evaluated.isTriggered) marketColors.warning
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "${alert.metric.shortName} ${alert.operator.symbol} ${alert.targetValue}${alert.metric.unit}  •  Now: ${alert.metric.formatValue(evaluated.currentValue)}",
                    style = MonoTextStyles.MetricCompact,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (alert.note.isNotBlank()) {
                    Text(
                        text = alert.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isLiveTrigger) {
                IconButton(onClick = onAcknowledge) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Acknowledge alert",
                        tint = marketColors.bullish
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete alert",
                    tint = marketColors.bearish
                )
            }
        }
    }
}
