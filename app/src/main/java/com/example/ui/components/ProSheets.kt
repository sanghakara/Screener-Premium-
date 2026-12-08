package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.QueryFormulaParser
import com.example.model.FilterOperator
import com.example.model.ScreenerMetric
import com.example.model.StockAnalysis
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import java.util.Locale

@Composable
fun FormulaStudioCard(
    activeFormula: String,
    previewFormulaMatches: (String) -> Pair<Int?, String?>,
    onApplyFormula: (formula: String, label: String?) -> Unit,
    onClearFormula: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    var draft by remember(activeFormula) { mutableStateOf(activeFormula) }
    val (previewCount, parseError) = remember(draft) { previewFormulaMatches(draft) }
    val quickTokens = remember {
        listOf(
            "PE", "ROE", "ROCE", "RSI", "Price", "SMA50", "SMA200", "MACD",
            "Piotroski", "AltmanZ", "MarginOfSafety", "DivYield", "RevGrowth",
            "AND", "OR", ">", "<", ">=", "/"
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (activeFormula.isNotBlank()) marketColors.cyanAccent.copy(alpha = 0.65f)
            else marketColors.hairline
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                    Icon(
                        Icons.Default.Code,
                        contentDescription = null,
                        tint = marketColors.cyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Custom Formula Query",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = marketColors.warning
                                )
                            }
                        }
                        Text(
                            text = "Write equations comparing any technical or financial metrics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = {
                    Text(
                        "e.g. Price > SMA50 AND Piotroski >= 7 AND (PE / RevGrowth) < 2",
                        style = MonoTextStyles.MetricCompact
                    )
                },
                textStyle = MonoTextStyles.MetricValue,
                minLines = 2,
                maxLines = 4,
                isError = parseError != null && draft.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("formula_query_input")
            )

            // Live Syntax Feedback
            if (draft.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (parseError != null) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = marketColors.bearish,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = parseError,
                            style = MaterialTheme.typography.bodySmall,
                            color = marketColors.bearish
                        )
                    } else if (previewCount != null) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = marketColors.bullish,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Valid equation • $previewCount matching equities",
                            style = MonoTextStyles.MetricCompact,
                            color = marketColors.bullish
                        )
                    }
                }
            }

            // Tap-to-insert Variable & Operator Tokens
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickTokens) { token ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, marketColors.hairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val sep = if (draft.isEmpty() || draft.endsWith(" ")) "" else " "
                                draft = "$draft$sep$token "
                            }
                    ) {
                        Text(
                            text = token,
                            style = MonoTextStyles.MetricCompact,
                            color = if (token in setOf("AND", "OR", ">", "<", ">=", "/"))
                                marketColors.warning
                            else marketColors.cyanAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onApplyFormula(draft, null) },
                    enabled = draft.isNotBlank() && parseError == null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("run_formula_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = previewCount?.let { "Run Formula ($it)" } ?: "Run Formula"
                    )
                }
                if (draft.isNotBlank() || activeFormula.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            draft = ""
                            onClearFormula()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("clear_formula_button")
                    ) {
                        Text("Clear")
                    }
                }
            }

            // 1-Tap Institutional Formula Templates
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "PRO FORMULA TEMPLATES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QueryFormulaParser.proTemplates, key = { it.id }) { tpl ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, marketColors.hairline),
                            modifier = Modifier
                                .width(225.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    draft = tpl.formula
                                    onApplyFormula(tpl.formula, tpl.name)
                                }
                                .testTag("formula_tpl_${tpl.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tpl.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tpl.formula,
                                    style = MonoTextStyles.MetricCompact,
                                    color = marketColors.cyanAccent,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAlertSheet(
    stocks: List<StockAnalysis>,
    preselectedSymbol: String?,
    onDismiss: () -> Unit,
    onCreate: (symbol: String, metric: ScreenerMetric, operator: FilterOperator, target: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val marketColors = LocalMarketColors.current

    val alertMetrics = remember {
        listOf(
            ScreenerMetric.RSI,
            ScreenerMetric.PRICE_VS_SMA_MEDIUM_PCT,
            ScreenerMetric.PRICE_VS_SMA_SLOW_PCT,
            ScreenerMetric.MACD_HISTOGRAM,
            ScreenerMetric.PE_RATIO,
            ScreenerMetric.PIOTROSKI_F_SCORE,
            ScreenerMetric.MARGIN_OF_SAFETY_PCT,
            ScreenerMetric.DIVIDEND_YIELD_PCT,
            ScreenerMetric.RELATIVE_VOLUME
        )
    }

    var selectedSymbol by remember(preselectedSymbol) {
        mutableStateOf(preselectedSymbol ?: stocks.firstOrNull()?.symbol ?: "NVDA")
    }
    var selectedMetric by remember { mutableStateOf(ScreenerMetric.RSI) }
    var selectedOp by remember { mutableStateOf(FilterOperator.LESS_THAN) }
    var targetText by remember { mutableStateOf("35") }
    var noteText by remember { mutableStateOf("") }

    val selectedStock = stocks.firstOrNull { it.symbol == selectedSymbol }
    val currentVal = selectedStock?.let { selectedMetric.extract(it) }
    val parsedTarget = targetText.toDoubleOrNull()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Icon(
                        Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = marketColors.warning
                    )
                    Text("Create Technical / Metric Alert", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close alert dialog")
                }
            }

            if (preselectedSymbol == null && stocks.isNotEmpty()) {
                Text("Select Equity", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stocks.take(20), key = { it.symbol }) { stock ->
                        FilterChip(
                            selected = stock.symbol == selectedSymbol,
                            onClick = { selectedSymbol = stock.symbol },
                            label = { Text(stock.symbol, style = MonoTextStyles.MetricCompact) }
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$selectedSymbol • ${selectedStock?.name ?: ""}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = selectedMetric.formatValue(currentVal),
                            style = MonoTextStyles.MetricValue,
                            color = marketColors.cyanAccent
                        )
                    }
                }
            }

            Text("Trigger Metric", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(alertMetrics) { metric ->
                    FilterChip(
                        selected = metric == selectedMetric,
                        onClick = {
                            selectedMetric = metric
                            selectedOp = if (metric.defaultOperator == FilterOperator.BETWEEN) FilterOperator.GREATER_THAN else metric.defaultOperator
                            targetText = if (metric.defaultValue1 % 1.0 == 0.0) {
                                String.format(Locale.US, "%.0f", metric.defaultValue1)
                            } else {
                                String.format(Locale.US, "%.1f", metric.defaultValue1)
                            }
                        },
                        label = { Text(metric.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(FilterOperator.GREATER_THAN, FilterOperator.LESS_THAN).forEach { op ->
                    val active = op == selectedOp
                    FilterChip(
                        selected = active,
                        onClick = { selectedOp = op },
                        label = { Text("${op.symbol} ${op.displayName}") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text("Target ${selectedMetric.displayName}") },
                supportingText = {
                    Text("Current $selectedSymbol value: ${selectedMetric.formatValue(currentVal)}")
                },
                singleLine = true,
                textStyle = MonoTextStyles.PriceCard,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alert_target_input")
            )

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Alert Note (optional)") },
                placeholder = { Text("e.g. Swing entry trigger") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val target = parsedTarget ?: return@Button
                    onCreate(selectedSymbol, selectedMetric, selectedOp, target, noteText)
                },
                enabled = parsedTarget != null,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_create_alert_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Activate Alert")
            }
        }
    }
}
