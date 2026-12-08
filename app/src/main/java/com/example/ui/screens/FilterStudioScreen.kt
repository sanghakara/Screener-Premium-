package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.SavedScreen
import com.example.model.TechnicalIndicatorConfig
import com.example.ui.components.FormulaStudioCard
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import com.example.viewmodel.ScreenerUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterStudioScreen(
    uiState: ScreenerUiState,
    countMatchesForScreen: (SavedScreen) -> Int,
    previewFormulaMatches: (String) -> Pair<Int?, String?>,
    onApplyFormula: (formula: String, label: String?) -> Unit,
    onClearFormula: () -> Unit,
    onOpenRuleEditor: (FilterRule?) -> Unit,
    onRemoveRule: (String) -> Unit,
    onToggleLogicMode: () -> Unit,
    onClearFilters: () -> Unit,
    onOpenSaveScreen: () -> Unit,
    onUpdateIndicatorConfig: (TechnicalIndicatorConfig) -> Unit,
    onApplySavedScreen: (SavedScreen) -> Unit,
    onDeleteSavedScreen: (String) -> Unit,
    onViewMatches: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val customScreens = uiState.savedScreens.filter { !it.isBuiltIn }
    val builtInScreens = uiState.savedScreens.filter { it.isBuiltIn }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "studio_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Filter Studio",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Tune custom technical lookbacks & build multi-factor rules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onViewMatches,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("studio_view_matches_button")
                    ) {
                        Text(
                            text = "${uiState.filteredStocks.size} Matches",
                            style = MonoTextStyles.MetricValue
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View matching stocks",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Section 0: Pro Custom Formula Query Builder
            item(key = "formula_studio_section") {
                FormulaStudioCard(
                    activeFormula = uiState.activeFormula,
                    previewFormulaMatches = previewFormulaMatches,
                    onApplyFormula = { formula, label ->
                        onApplyFormula(formula, label)
                        onViewMatches()
                    },
                    onClearFormula = onClearFormula
                )
            }

            // Section 1: Active Query Builder
            item(key = "active_query_section") {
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ACTIVE CRITERIA (${uiState.activeRules.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = uiState.activeScreenName ?: "Custom Query",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, marketColors.cyanAccent.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleLogicMode() }
                                    .testTag("studio_logic_toggle")
                            ) {
                                Text(
                                    text = uiState.logicMode.label,
                                    style = MonoTextStyles.MetricCompact,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }

                        if (uiState.activeRules.isEmpty()) {
                            Text(
                                text = "No filter rules yet. Add technical indicators (RSI, MACD, SMA Cross, Bollinger %B) or financial ratios (P/E, PEG, ROE, Dividend Yield) below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.activeRules.forEach { rule ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, marketColors.hairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onOpenRuleEditor(rule) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = rule.metric.displayName,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = rule.toCompactLabel(),
                                                    style = MonoTextStyles.MetricValue,
                                                    color = marketColors.warning
                                                )
                                            }
                                            Row {
                                                IconButton(onClick = { onOpenRuleEditor(rule) }) {
                                                    Icon(
                                                        Icons.Default.Edit,
                                                        contentDescription = "Edit ${rule.metric.displayName} rule",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(onClick = { onRemoveRule(rule.id) }) {
                                                    Icon(
                                                        Icons.Default.DeleteOutline,
                                                        contentDescription = "Delete ${rule.metric.displayName} rule",
                                                        tint = marketColors.bearish,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenRuleEditor(null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_add_rule_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Criterion")
                            }

                            if (uiState.activeRules.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = onOpenSaveScreen,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("studio_save_screen_button")
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save")
                                }
                                IconButton(
                                    onClick = onClearFilters,
                                    modifier = Modifier.testTag("studio_clear_button")
                                ) {
                                    Icon(
                                        Icons.Default.RestartAlt,
                                        contentDescription = "Reset all filters",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Custom Indicator Parameters Lab
            item(key = "indicator_params_lab") {
                val cfg = uiState.indicatorConfig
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = marketColors.cyanAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Custom Indicator Engine",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = "Recalculates all ${uiState.allStocks.size} stocks live from OHLCV history",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (cfg != TechnicalIndicatorConfig()) {
                                TextButton(onClick = { onUpdateIndicatorConfig(TechnicalIndicatorConfig()) }) {
                                    Text("Defaults")
                                }
                            }
                        }

                        HorizontalDivider(color = marketColors.hairline)

                        ParameterChoiceRow(
                            label = "RSI Lookback Period",
                            options = listOf(7 to "7d", 14 to "14d", 21 to "21d"),
                            selected = cfg.rsiPeriod,
                            onSelect = { onUpdateIndicatorConfig(cfg.copy(rsiPeriod = it)) }
                        )

                        ParameterChoiceRow(
                            label = "Fast SMA Window",
                            options = listOf(10 to "SMA 10", 20 to "SMA 20", 30 to "SMA 30"),
                            selected = cfg.fastSmaPeriod,
                            onSelect = { onUpdateIndicatorConfig(cfg.copy(fastSmaPeriod = it)) }
                        )

                        ParameterChoiceRow(
                            label = "Medium SMA Window",
                            options = listOf(50 to "SMA 50", 100 to "SMA 100"),
                            selected = cfg.mediumSmaPeriod,
                            onSelect = { onUpdateIndicatorConfig(cfg.copy(mediumSmaPeriod = it)) }
                        )

                        ParameterChoiceRow(
                            label = "Slow SMA Window",
                            options = listOf(150 to "SMA 150", 200 to "SMA 200"),
                            selected = cfg.slowSmaPeriod,
                            onSelect = { onUpdateIndicatorConfig(cfg.copy(slowSmaPeriod = it)) }
                        )

                        ParameterChoiceRow(
                            label = "Bollinger Band Multiplier",
                            options = listOf(1.5 to "1.5σ", 2.0 to "2.0σ", 2.5 to "2.5σ"),
                            selected = cfg.bollingerStdDev,
                            onSelect = { onUpdateIndicatorConfig(cfg.copy(bollingerStdDev = it)) }
                        )
                    }
                }
            }

            // Section 3: User-Saved Custom Screens
            if (customScreens.isNotEmpty()) {
                item(key = "custom_screens_header") {
                    Text(
                        text = "YOUR SAVED SCREENS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(customScreens, key = { it.id }) { screen ->
                    SavedScreenCard(
                        screen = screen,
                        matchCount = countMatchesForScreen(screen),
                        onApply = {
                            onApplySavedScreen(screen)
                            onViewMatches()
                        },
                        onDelete = { onDeleteSavedScreen(screen.id) }
                    )
                }
            }

            // Section 4: Institutional Preset Strategies
            item(key = "builtin_screens_header") {
                Text(
                    text = "STRATEGY TEMPLATES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(builtInScreens, key = { it.id }) { screen ->
                SavedScreenCard(
                    screen = screen,
                    matchCount = countMatchesForScreen(screen),
                    onApply = {
                        onApplySavedScreen(screen)
                        onViewMatches()
                    },
                    onDelete = null
                )
            }
        }
    }
}

@Composable
private fun <T> ParameterChoiceRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (value, text) ->
                val isSelected = value == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(value) },
                    label = {
                        Text(
                            text = text,
                            style = MonoTextStyles.MetricCompact
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedScreenCard(
    screen: SavedScreen,
    matchCount: Int,
    onApply: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val marketColors = LocalMarketColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, marketColors.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onApply)
            .testTag("saved_screen_${screen.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        Text(
                            text = screen.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(marketColors.bullishContainer)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$matchCount hits",
                                style = MonoTextStyles.MetricCompact,
                                color = marketColors.bullish
                            )
                        }
                    }
                    Text(
                        text = screen.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete ${screen.name}",
                                tint = marketColors.bearish
                            )
                        }
                    }
                    IconButton(onClick = onApply) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Run ${screen.name}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                screen.rules.forEach { rule ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = rule.toCompactLabel(),
                            style = MonoTextStyles.MetricCompact,
                            color = marketColors.warning
                        )
                    }
                }
                if (screen.logicMode == LogicMode.OR) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "OR LOGIC",
                            style = MonoTextStyles.MetricCompact,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}
