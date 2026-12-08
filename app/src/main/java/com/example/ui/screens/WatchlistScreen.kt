package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TechnicalSignal
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import com.example.viewmodel.ScreenerUiState
import java.util.Locale

@Composable
fun WatchlistScreen(
    uiState: ScreenerUiState,
    onStockClick: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onOpenAddTicker: () -> Unit,
    onExploreScreener: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val stocks = uiState.watchlistedStocks

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "watchlist_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Watchlist",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${stocks.size} tracked equities",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAddTicker,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("watchlist_add_ticker_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Fetch Ticker")
                    }
                }
            }

            if (stocks.isNotEmpty()) {
                item(key = "watchlist_telemetry") {
                    val avgRsi = stocks.map { it.technicals.rsi }.average()
                    val bullishCount = stocks.count {
                        it.technicals.signal == TechnicalSignal.BUY ||
                            it.technicals.signal == TechnicalSignal.STRONG_BUY
                    }
                    val peValues = stocks.mapNotNull { it.peRatio }
                    val avgPe = if (peValues.isNotEmpty()) peValues.average() else null

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TelemetryStat(
                                label = "BULLISH SIGNALS",
                                value = "$bullishCount / ${stocks.size}",
                                valueColor = marketColors.bullish,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryStat(
                                label = "AVG RSI(${uiState.indicatorConfig.rsiPeriod})",
                                value = String.format(Locale.US, "%.1f", avgRsi),
                                valueColor = marketColors.warning,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryStat(
                                label = "AVG P/E",
                                value = avgPe?.let { String.format(Locale.US, "%.1fx", it) } ?: "—",
                                valueColor = marketColors.cyanAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                items(stocks, key = { it.symbol }) { stock ->
                    StockResultCard(
                        stock = stock,
                        activeRules = uiState.activeRules,
                        rsiPeriod = uiState.indicatorConfig.rsiPeriod,
                        isSelectedForCompare = stock.symbol in uiState.compareSymbols,
                        onClick = { onStockClick(stock.symbol) },
                        onToggleWatchlist = { onToggleWatchlist(stock.symbol) },
                        onToggleCompare = { onToggleCompare(stock.symbol) }
                    )
                }
            } else {
                item(key = "watchlist_empty") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = marketColors.warning,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_watchlist_title),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = stringResource(R.string.empty_watchlist_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(onClick = onExploreScreener) {
                                Text("Explore Screener")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MonoTextStyles.PriceCard,
            color = valueColor
        )
    }
}
