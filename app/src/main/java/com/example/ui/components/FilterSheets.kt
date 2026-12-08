package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FilterOperator
import com.example.model.FilterRule
import com.example.model.MetricCategory
import com.example.model.ScreenerMetric
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RuleEditorSheet(
    initialRule: FilterRule?,
    onDismiss: () -> Unit,
    onConfirm: (FilterRule) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val marketColors = LocalMarketColors.current

    var selectedCategory by remember(initialRule) {
        mutableStateOf(initialRule?.metric?.category ?: MetricCategory.TECHNICAL)
    }
    var selectedMetric by remember(initialRule) {
        mutableStateOf(initialRule?.metric ?: ScreenerMetric.RSI)
    }
    var selectedOperator by remember(initialRule) {
        mutableStateOf(initialRule?.operator ?: selectedMetric.defaultOperator)
    }
    var value1Text by remember(initialRule) {
        mutableStateOf(
            formatEditable(initialRule?.value1 ?: selectedMetric.defaultValue1)
        )
    }
    var value2Text by remember(initialRule) {
        mutableStateOf(
            formatEditable(initialRule?.value2 ?: selectedMetric.defaultValue2 ?: (selectedMetric.defaultValue1 + 20.0))
        )
    }

    val metricsInCategory = remember(selectedCategory) {
        ScreenerMetric.entries.filter { it.category == selectedCategory }
    }

    val parsedV1 = value1Text.toDoubleOrNull()
    val parsedV2 = value2Text.toDoubleOrNull()
    val isValid = parsedV1 != null && (selectedOperator != FilterOperator.BETWEEN || parsedV2 != null)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (initialRule == null) "Add Filter Criterion" else "Edit Filter Criterion",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Combine technical signals and financial ratios",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_rule_editor_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close rule editor")
                }
            }

            // Category Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(MetricCategory.entries) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedCategory = category
                            val first = ScreenerMetric.entries.first { it.category == category }
                            selectedMetric = first
                            selectedOperator = first.defaultOperator
                            value1Text = formatEditable(first.defaultValue1)
                            value2Text = formatEditable(first.defaultValue2 ?: (first.defaultValue1 + 20.0))
                        },
                        label = { Text(category.label) },
                        modifier = Modifier.testTag("category_chip_${category.name.lowercase(Locale.US)}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Metric Picker Grid
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                metricsInCategory.forEach { metric ->
                    val isSelected = metric == selectedMetric
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) marketColors.warning else marketColors.hairline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedMetric = metric
                                selectedOperator = metric.defaultOperator
                                value1Text = formatEditable(metric.defaultValue1)
                                value2Text = formatEditable(metric.defaultValue2 ?: (metric.defaultValue1 + 20.0))
                            }
                            .testTag("metric_option_${metric.name.lowercase(Locale.US)}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = marketColors.warning,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = metric.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Formula Explanation Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, marketColors.hairline)
            ) {
                Text(
                    text = selectedMetric.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            // Quick Presets for Selected Metric
            if (selectedMetric.presets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick Presets",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedMetric.presets) { preset ->
                            OutlinedButton(
                                onClick = {
                                    selectedOperator = preset.operator
                                    value1Text = formatEditable(preset.value1)
                                    preset.value2?.let { value2Text = formatEditable(it) }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, marketColors.hairline)
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MonoTextStyles.MetricCompact
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = marketColors.hairline)

            // Operator Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Condition",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterOperator.entries.forEach { op ->
                        val active = op == selectedOperator
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else marketColors.hairline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedOperator = op }
                                .testTag("operator_${op.name.lowercase(Locale.US)}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = op.symbol,
                                    style = MonoTextStyles.PriceCard,
                                    color = if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = op.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Numeric Threshold Input(s)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = value1Text,
                    onValueChange = { value1Text = it },
                    label = {
                        Text(
                            if (selectedOperator == FilterOperator.BETWEEN) "Min Value" else "Threshold"
                        )
                    },
                    suffix = if (selectedMetric.unit.isNotEmpty()) {
                        { Text(selectedMetric.unit, style = MonoTextStyles.MetricValue) }
                    } else null,
                    singleLine = true,
                    textStyle = MonoTextStyles.PriceCard,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rule_value1_input")
                )

                if (selectedOperator == FilterOperator.BETWEEN) {
                    OutlinedTextField(
                        value = value2Text,
                        onValueChange = { value2Text = it },
                        label = { Text("Max Value") },
                        suffix = if (selectedMetric.unit.isNotEmpty()) {
                            { Text(selectedMetric.unit, style = MonoTextStyles.MetricValue) }
                        } else null,
                        singleLine = true,
                        textStyle = MonoTextStyles.PriceCard,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rule_value2_input")
                    )
                }
            }

            Button(
                onClick = {
                    val v1 = parsedV1 ?: return@Button
                    val rule = FilterRule(
                        id = initialRule?.id ?: UUID.randomUUID().toString(),
                        metric = selectedMetric,
                        operator = selectedOperator,
                        value1 = v1,
                        value2 = if (selectedOperator == FilterOperator.BETWEEN) parsedV2 else null
                    )
                    onConfirm(rule)
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_rule_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (initialRule == null) "Apply Filter Rule" else "Update Filter Rule",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun SaveScreenDialog(
    ruleCount: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Custom Screen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Store your $ruleCount active filter criteria and indicator parameters for 1-tap reuse.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Screen Name") },
                    placeholder = { Text("e.g. Pullback Tech Leaders") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_screen_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notes (optional)") },
                    placeholder = { Text("RSI dip inside long-term uptrend") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_screen_desc_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, description) },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("confirm_save_screen_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddTickerDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onLookup: (String) -> Unit
) {
    var ticker by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Fetch Live Ticker") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Pull 1 year of live daily OHLCV candles from Yahoo Finance and compute RSI, SMA, MACD, and Bollinger Bands automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = ticker,
                    onValueChange = { ticker = it.uppercase(Locale.US).take(10) },
                    label = { Text("Ticker Symbol") },
                    placeholder = { Text("PLTR, SHOP, COIN, UBER...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    textStyle = MonoTextStyles.PriceCard,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_ticker_input")
                )
                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Downloading 1Y daily OHLCV series...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onLookup(ticker) },
                enabled = ticker.trim().isNotEmpty() && !isLoading,
                modifier = Modifier.testTag("confirm_add_ticker_button")
            ) {
                Text("Fetch & Screen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) { Text("Cancel") }
        }
    )
}

private fun formatEditable(value: Double): String {
    return if (value % 1.0 == 0.0) String.format(Locale.US, "%.0f", value)
    else String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
}
