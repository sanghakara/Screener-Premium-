package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.SavedScreen
import com.example.model.ScreenerMetric
import com.example.model.SortOption
import com.example.model.StockAnalysis
import com.example.model.TechnicalIndicatorConfig
import com.example.ui.components.RsiMiniGauge
import com.example.ui.components.StockSparkline
import com.example.ui.components.TechnicalSignalPill
import com.example.ui.theme.LocalMarketColors
import com.example.ui.theme.MonoTextStyles
import com.example.viewmodel.ScreenerUiState
import java.util.Locale

@Composable
fun ScreenerScreen(
    uiState: ScreenerUiState,
    onStockClick: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onOpenCompare: () -> Unit,
    onClearCompare: () -> Unit,
    onExportCsv: () -> Unit,
    onClearFormula: () -> Unit,
    onOpenRuleEditor: (FilterRule?) -> Unit,
    onRemoveRule: (String) -> Unit,
    onToggleLogicMode: () -> Unit,
    onClearFilters: () -> Unit,
    onOpenSaveScreen: () -> Unit,
    onOpenAddTicker: () -> Unit,
    onSyncLive: () -> Unit,
    onToggleTheme: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectSector: (String?) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onApplySavedScreen: (SavedScreen) -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Atmospheric Terminal Header Banner
            item(key = "header_hero") {
                MarketPulseHeroCard(
                    activeScreenName = uiState.activeScreenName,
                    matchCount = uiState.filteredStocks.size,
                    totalCount = uiState.allStocks.size,
                    liveSyncedCount = uiState.liveSyncedCount,
                    isSyncingLive = uiState.isSyncingLive,
                    isDarkTheme = uiState.isDarkTheme,
                    indicatorConfig = uiState.indicatorConfig,
                    onSyncLive = onSyncLive,
                    onExportCsv = onExportCsv,
                    onOpenAddTicker = onOpenAddTicker,
                    onToggleTheme = onToggleTheme,
                    onOpenStudio = onOpenStudio
                )
            }

            // Search + Sort Row
            item(key = "search_sort_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                "Search ticker, company, sector...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search stocks",
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = marketColors.hairline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("screener_search_input")
                    )

                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, marketColors.hairline),
                            modifier = Modifier
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { sortMenuExpanded = true }
                                .testTag("sort_selector_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.SwapVert,
                                    contentDescription = "Sort stocks",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = uiState.sortOption.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            color = if (option == uiState.sortOption)
                                                MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        onSelectSort(option)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Active Filter Rule Ribbon
            item(key = "filter_ribbon") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "add_filter_cta") {
                            AssistChip(
                                onClick = { onOpenRuleEditor(null) },
                                label = {
                                    Text(
                                        text = stringResource(R.string.action_add_filter),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    leadingIconContentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                                modifier = Modifier.testTag("add_filter_chip")
                            )
                        }

                        if (uiState.activeRules.size >= 2) {
                            item(key = "logic_toggle") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.dp, marketColors.cyanAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onToggleLogicMode() }
                                        .testTag("logic_mode_toggle")
                                ) {
                                    Text(
                                        text = if (uiState.logicMode == LogicMode.AND) "LOGIC: AND" else "LOGIC: OR",
                                        style = MonoTextStyles.MetricCompact,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        items(uiState.activeRules, key = { it.id }) { rule ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, marketColors.warning.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenRuleEditor(rule) }
                                    .testTag("active_rule_chip_${rule.metric.name.lowercase(Locale.US)}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = rule.toCompactLabel(),
                                        style = MonoTextStyles.MetricCompact,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { onRemoveRule(rule.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove ${rule.metric.shortName} filter",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.activeFormula.isNotBlank()) {
                            item(key = "active_formula_chip") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.dp, marketColors.cyanAccent.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenStudio() }
                                        .testTag("active_formula_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Code,
                                            contentDescription = null,
                                            tint = marketColors.cyanAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = uiState.activeFormula,
                                            style = MonoTextStyles.MetricCompact,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 180.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .clickable { onClearFormula() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Clear formula",
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.activeRules.isNotEmpty() || uiState.activeFormula.isNotBlank()) {
                            if (uiState.activeRules.isNotEmpty()) {
                                item(key = "save_screen_chip") {
                                    AssistChip(
                                        onClick = onOpenSaveScreen,
                                        label = { Text(stringResource(R.string.action_save_screen)) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.BookmarkAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        modifier = Modifier.testTag("save_screen_chip")
                                    )
                                }
                            }
                            item(key = "reset_chip") {
                                AssistChip(
                                    onClick = onClearFilters,
                                    label = { Text(stringResource(R.string.action_clear_filters)) },
                                    modifier = Modifier.testTag("clear_filters_chip")
                                )
                            }
                        }
                    }

                    // Sector Quick-Filter Chips
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "sector_all") {
                            FilterChip(
                                selected = uiState.selectedSector == null,
                                onClick = { onSelectSector(null) },
                                label = { Text("All Sectors") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                        items(uiState.sectors, key = { it }) { sector ->
                            FilterChip(
                                selected = uiState.selectedSector == sector,
                                onClick = { onSelectSector(sector) },
                                label = { Text(sector) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }

            // Quick Strategy Strip (1-tap presets when exploring)
            if (uiState.activeRules.isEmpty() && uiState.savedScreens.isNotEmpty()) {
                item(key = "preset_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "QUICK SCREENS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Customize in Studio →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable { onOpenStudio() }
                                    .padding(vertical = 4.dp)
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.savedScreens.take(6), key = { it.id }) { screen ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, marketColors.hairline),
                                    modifier = Modifier
                                        .width(210.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onApplySavedScreen(screen) }
                                        .testTag("quick_preset_${screen.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = screen.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = screen.rules.joinToString(" • ") { it.toCompactLabel() },
                                            style = MonoTextStyles.MetricCompact,
                                            color = marketColors.warning,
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

            // Empty State or Results
            if (!uiState.isLoading && uiState.filteredStocks.isEmpty()) {
                item(key = "empty_results") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, marketColors.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_screener_title),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = stringResource(R.string.empty_screener_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (uiState.activeRules.size >= 2 && uiState.logicMode == LogicMode.AND) {
                                    OutlinedButton(onClick = onToggleLogicMode) {
                                        Text("Switch to OR")
                                    }
                                }
                                Button(onClick = onClearFilters) {
                                    Text("Reset Filters")
                                }
                            }
                        }
                    }
                }
            } else {
                items(uiState.filteredStocks, key = { it.symbol }) { stock ->
                    StockResultCard(
                        stock = stock,
                        activeRules = uiState.activeRules,
                        rsiPeriod = uiState.indicatorConfig.rsiPeriod,
                        isSelectedForCompare = stock.symbol in uiState.compareSymbols,
                        onClick = { onStockClick(stock.symbol) },
                        onToggleWatchlist = { onToggleWatchlist(stock.symbol) },
                        onToggleCompare = { onToggleCompare(stock.symbol) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        // Floating Peer Compare Tray
        AnimatedVisibility(
            visible = uiState.compareSymbols.isNotEmpty(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PEER COMPARE (${uiState.compareSymbols.size}/4)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = uiState.compareSymbols.joinToString(" • "),
                            style = MonoTextStyles.MetricValue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(onClick = onClearCompare) {
                            Icon(Icons.Default.Close, contentDescription = "Clear compare list")
                        }
                        Button(
                            onClick = onOpenCompare,
                            enabled = uiState.compareSymbols.size >= 2,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_compare_button")
                        ) {
                            Text(
                                text = if (uiState.compareSymbols.size >= 2) "Compare" else "Pick +1"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketPulseHeroCard(
    activeScreenName: String?,
    matchCount: Int,
    totalCount: Int,
    liveSyncedCount: Int,
    isSyncingLive: Boolean,
    isDarkTheme: Boolean,
    indicatorConfig: TechnicalIndicatorConfig,
    onSyncLive: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenAddTicker: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenStudio: () -> Unit
) {
    val marketColors = LocalMarketColors.current
    val surfaceBg = MaterialTheme.colorScheme.surface

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = surfaceBg,
        border = BorderStroke(1.dp, marketColors.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle institutional wave art on dark backdrop
            Image(
                painter = painterResource(id = R.drawable.img_market_wave_1796755644637),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isDarkTheme) 0.36f else 0.10f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                surfaceBg.copy(alpha = 0.94f),
                                surfaceBg.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )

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
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "VANTAGE",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val isLive = liveSyncedCount > 0
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isLive) marketColors.bullishContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isLive) marketColors.bullish
                                            else marketColors.warning
                                        )
                                )
                                Text(
                                    text = if (isLive) "LIVE ($liveSyncedCount)" else "SNAPSHOT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLive) marketColors.bullish
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = activeScreenName ?: "Multi-Factor Equity Screener",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onExportCsv,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("export_csv_button")
                        ) {
                            Icon(
                                Icons.Default.FileDownload,
                                contentDescription = stringResource(R.string.action_export_csv),
                                tint = marketColors.cyanAccent
                            )
                        }
                        IconButton(
                            onClick = onOpenAddTicker,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_ticker_button")
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = stringResource(R.string.action_add_ticker),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onSyncLive,
                            enabled = !isSyncingLive,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sync_live_button")
                        ) {
                            if (isSyncingLive) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.action_sync_live),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle light or dark theme",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Bottom Telemetry Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$matchCount",
                            style = MonoTextStyles.PriceLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "/ $totalCount EQUITIES MATCH",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenStudio() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.Tune,
                                contentDescription = "Configure indicator parameters",
                                tint = marketColors.cyanAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "RSI(${indicatorConfig.rsiPeriod}) • SMA(${indicatorConfig.mediumSmaPeriod}/${indicatorConfig.slowSmaPeriod})",
                                style = MonoTextStyles.MetricCompact,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StockResultCard(
    stock: StockAnalysis,
    activeRules: List<FilterRule>,
    rsiPeriod: Int,
    isSelectedForCompare: Boolean = false,
    onClick: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleCompare: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val marketColors = LocalMarketColors.current
    val isPositive = stock.changePercent >= 0.0
    val changeColor = if (isPositive) marketColors.bullish else marketColors.bearish
    val changeBg = if (isPositive) marketColors.bullishContainer else marketColors.bearishContainer

    // Dynamically pick 4 key metrics: prioritize metrics from active rules!
    val displayedMetrics = remember(activeRules) {
        val fromRules = activeRules.map { it.metric }.distinct()
        val defaults = listOf(
            ScreenerMetric.PE_RATIO,
            ScreenerMetric.ROE_PCT,
            ScreenerMetric.MARKET_CAP_B,
            ScreenerMetric.PRICE_VS_SMA_SLOW_PCT
        )
        (fromRules + defaults).distinct().take(4)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, marketColors.hairline),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("stock_card_${stock.symbol}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: Identity + Sparkline + Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stock.symbol,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = stock.sector,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = stock.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                StockSparkline(
                    bars = stock.bars,
                    isPositive = stock.technicals.return1MPct >= 0.0,
                    modifier = Modifier
                        .width(68.dp)
                        .height(34.dp)
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = String.format(Locale.US, "$%.2f", stock.price),
                        style = MonoTextStyles.PriceCard,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(changeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%+.2f%%", stock.changePercent),
                            style = MonoTextStyles.MetricCompact,
                            color = changeColor
                        )
                    }
                }

                IconButton(
                    onClick = onToggleWatchlist,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("watchlist_toggle_${stock.symbol}")
                ) {
                    Icon(
                        imageVector = if (stock.isWatchlisted) Icons.Default.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (stock.isWatchlisted) "Remove ${stock.symbol} from watchlist"
                        else "Add ${stock.symbol} to watchlist",
                        tint = if (stock.isWatchlisted) marketColors.warning
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Row 2: Technical Signal + Piotroski F-Score + RSI Gauge + Compare toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TechnicalSignalPill(
                        signal = stock.technicals.signal,
                        score = stock.technicals.compositeScore
                    )
                    stock.quality.piotroskiScore?.let { fScore ->
                        val fColor = when {
                            fScore >= 7 -> marketColors.bullish
                            fScore >= 5 -> marketColors.cyanAccent
                            else -> marketColors.bearish
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "F $fScore/9",
                                style = MonoTextStyles.MetricCompact,
                                color = fColor
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RsiMiniGauge(
                        rsi = stock.technicals.rsi,
                        period = rsiPeriod
                    )
                    if (onToggleCompare != null) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (isSelectedForCompare) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelectedForCompare) MaterialTheme.colorScheme.primary else marketColors.hairline
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .clickable(onClick = onToggleCompare)
                                .testTag("compare_toggle_${stock.symbol}")
                        ) {
                            Icon(
                                Icons.Default.CompareArrows,
                                contentDescription = if (isSelectedForCompare) "Remove ${stock.symbol} from compare"
                                else "Add ${stock.symbol} to compare",
                                tint = if (isSelectedForCompare) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }

            // Row 3: Dynamic 4-Metric Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val activeMetricSet = remember(activeRules) { activeRules.map { it.metric }.toSet() }
                displayedMetrics.forEach { metric ->
                    val isHighlighted = metric in activeMetricSet
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = metric.shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isHighlighted) marketColors.warning
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = metric.formatValue(metric.extract(stock)),
                            style = MonoTextStyles.MetricValue,
                            color = if (isHighlighted) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
