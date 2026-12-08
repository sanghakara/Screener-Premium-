package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.VantageDatabase
import com.example.data.repository.ScreenerRepository
import com.example.data.repository.ScreenerRepository.Companion.toAnalysis
import com.example.domain.FormulaParseResult
import com.example.domain.QueryFormulaParser
import com.example.domain.ScreenerEngine
import com.example.model.EvaluatedAlert
import com.example.model.FilterOperator
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.MarketBreadth
import com.example.model.RuleEvaluation
import com.example.model.SavedScreen
import com.example.model.ScreenerMetric
import com.example.model.SectorSummary
import com.example.model.SortOption
import com.example.model.StockAlert
import com.example.model.StockAnalysis
import com.example.model.TechnicalIndicatorConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ScreenerUiState(
    val isLoading: Boolean = true,
    val isSyncingLive: Boolean = false,
    val isAddingTicker: Boolean = false,
    val isDarkTheme: Boolean = true,
    val allStocks: List<StockAnalysis> = emptyList(),
    val filteredStocks: List<StockAnalysis> = emptyList(),
    val watchlistedStocks: List<StockAnalysis> = emptyList(),
    val compareSymbols: List<String> = emptyList(),
    val compareStocks: List<StockAnalysis> = emptyList(),
    val sectors: List<String> = emptyList(),
    val sectorSummaries: List<SectorSummary> = emptyList(),
    val marketBreadth: MarketBreadth = MarketBreadth(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    val activeRules: List<FilterRule> = emptyList(),
    val activeFormula: String = "",
    val formulaError: String? = null,
    val logicMode: LogicMode = LogicMode.AND,
    val selectedSector: String? = null,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.MARKET_CAP_DESC,
    val indicatorConfig: TechnicalIndicatorConfig = TechnicalIndicatorConfig(),
    val savedScreens: List<SavedScreen> = emptyList(),
    val evaluatedAlerts: List<EvaluatedAlert> = emptyList(),
    val activeTriggeredAlertCount: Int = 0,
    val activeScreenName: String? = null,
    val liveSyncedCount: Int = 0,
    val lastSyncedMillis: Long = 0L,
    val statusBanner: String? = null
)

private data class FilterQueryState(
    val activeRules: List<FilterRule> = emptyList(),
    val activeFormula: String = "",
    val logicMode: LogicMode = LogicMode.AND,
    val selectedSector: String? = null,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.MARKET_CAP_DESC,
    val indicatorConfig: TechnicalIndicatorConfig = TechnicalIndicatorConfig(),
    val activeScreenName: String? = null,
    val compareSymbols: List<String> = emptyList()
)

private data class OperationStatus(
    val isSyncingLive: Boolean = false,
    val isAddingTicker: Boolean = false,
    val isDarkTheme: Boolean = true,
    val statusBanner: String? = null
)

class ScreenerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScreenerRepository = ScreenerRepository(
        dao = VantageDatabase.getInstance(application).screenerDao()
    )

    private val filterState = MutableStateFlow(FilterQueryState())
    private val opStatus = MutableStateFlow(OperationStatus())

    val uiState: StateFlow<ScreenerUiState> = combine(
        repository.observeRawStocks(),
        repository.observeSavedScreens(),
        repository.observeAlerts(),
        filterState,
        opStatus
    ) { rawEntities, savedScreens, alerts, query, status ->
        val analyzed = rawEntities.map { it.toAnalysis(query.indicatorConfig) }
        val bySymbol = analyzed.associateBy { it.symbol }

        val parsedFormula = if (query.activeFormula.isNotBlank()) {
            QueryFormulaParser.parse(query.activeFormula)
        } else null
        val formulaAst = (parsedFormula as? FormulaParseResult.Valid)?.ast
        val formulaError = (parsedFormula as? FormulaParseResult.Error)?.message

        val filtered = ScreenerEngine.filterAndSort(
            stocks = analyzed,
            rules = query.activeRules,
            logicMode = query.logicMode,
            sectorFilter = query.selectedSector,
            searchQuery = query.searchQuery,
            sortOption = query.sortOption,
            customFormulaAst = formulaAst
        )
        val watchlisted = analyzed.filter { it.isWatchlisted }
            .sortedByDescending { it.marketCapBillions }
        val compareStocks = query.compareSymbols.mapNotNull { bySymbol[it] }
        val sectors = analyzed.map { it.sector }.distinct().sorted()
        val sectorSummaries = ScreenerEngine.computeSectorSummaries(analyzed)
        val marketBreadth = ScreenerEngine.computeMarketBreadth(analyzed)
        val evaluatedAlerts = ScreenerEngine.evaluateAlerts(alerts, bySymbol)
        val activeTriggeredCount = evaluatedAlerts.count { it.isTriggered && !it.alert.isAcknowledged }
        val liveCount = analyzed.count { it.isLiveSynced }
        val latestSync = analyzed.maxOfOrNull { it.lastSyncedMillis } ?: 0L

        ScreenerUiState(
            isLoading = rawEntities.isEmpty(),
            isSyncingLive = status.isSyncingLive,
            isAddingTicker = status.isAddingTicker,
            isDarkTheme = status.isDarkTheme,
            allStocks = analyzed,
            filteredStocks = filtered,
            watchlistedStocks = watchlisted,
            compareSymbols = query.compareSymbols,
            compareStocks = compareStocks,
            sectors = sectors,
            sectorSummaries = sectorSummaries,
            marketBreadth = marketBreadth,
            activeRules = query.activeRules,
            activeFormula = query.activeFormula,
            formulaError = formulaError,
            logicMode = query.logicMode,
            selectedSector = query.selectedSector,
            searchQuery = query.searchQuery,
            sortOption = query.sortOption,
            indicatorConfig = query.indicatorConfig,
            savedScreens = savedScreens,
            evaluatedAlerts = evaluatedAlerts,
            activeTriggeredAlertCount = activeTriggeredCount,
            activeScreenName = query.activeScreenName,
            liveSyncedCount = liveCount,
            lastSyncedMillis = latestSync,
            statusBanner = status.statusBanner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScreenerUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            syncLiveQuotes(silent = true)
        }
    }

    fun syncLiveQuotes(silent: Boolean = false) {
        if (opStatus.value.isSyncingLive) return
        viewModelScope.launch {
            opStatus.update { it.copy(isSyncingLive = true, statusBanner = if (silent) it.statusBanner else null) }
            val report = repository.syncLiveMarketData()
            val message = when {
                report.syncedCount > 0 && !silent ->
                    "Synced live 1Y OHLCV & quotes for ${report.syncedCount}/${report.totalCount} equities"
                report.syncedCount == 0 && !silent ->
                    "Offline or rate-limited — using cached OHLCV & technical snapshots"
                else -> null
            }
            opStatus.update { it.copy(isSyncingLive = false, statusBanner = message) }
        }
    }

    fun addLiveTicker(symbol: String, onSuccess: (String) -> Unit = {}) {
        if (opStatus.value.isAddingTicker) return
        viewModelScope.launch {
            opStatus.update { it.copy(isAddingTicker = true, statusBanner = null) }
            val result = repository.fetchAndAddTicker(symbol)
            result.onSuccess { addedSymbol ->
                opStatus.update {
                    it.copy(
                        isAddingTicker = false,
                        statusBanner = "Loaded live 1Y candles & technicals for $addedSymbol"
                    )
                }
                onSuccess(addedSymbol)
            }.onFailure { err ->
                opStatus.update {
                    it.copy(
                        isAddingTicker = false,
                        statusBanner = err.message ?: "Could not fetch ticker \"$symbol\""
                    )
                }
            }
        }
    }

    fun dismissBanner() {
        opStatus.update { it.copy(statusBanner = null) }
    }

    fun toggleTheme() {
        opStatus.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun selectSector(sector: String?) {
        filterState.update {
            val next = if (it.selectedSector == sector) null else sector
            it.copy(selectedSector = next, activeScreenName = null)
        }
    }

    fun filterToSector(sector: String) {
        filterState.update {
            it.copy(selectedSector = sector, activeScreenName = "$sector Sector")
        }
    }

    fun updateSortOption(option: SortOption) {
        filterState.update { it.copy(sortOption = option) }
    }

    fun toggleLogicMode() {
        filterState.update {
            val next = if (it.logicMode == LogicMode.AND) LogicMode.OR else LogicMode.AND
            it.copy(logicMode = next, activeScreenName = null)
        }
    }

    fun applyFormula(formula: String, label: String? = null) {
        val trimmed = formula.trim()
        filterState.update {
            it.copy(
                activeFormula = trimmed,
                activeScreenName = label ?: if (trimmed.isNotEmpty()) "Custom Formula" else it.activeScreenName
            )
        }
        if (trimmed.isNotEmpty() && label != null) {
            opStatus.update { it.copy(statusBanner = "Applied formula: $label") }
        }
    }

    fun clearFormula() {
        filterState.update {
            it.copy(activeFormula = "", activeScreenName = null)
        }
    }

    fun addOrUpdateRule(rule: FilterRule) {
        filterState.update { state ->
            val exists = state.activeRules.any { it.id == rule.id }
            val updated = if (exists) {
                state.activeRules.map { if (it.id == rule.id) rule else it }
            } else {
                state.activeRules + rule
            }
            state.copy(activeRules = updated, activeScreenName = null)
        }
    }

    fun removeRule(ruleId: String) {
        filterState.update { state ->
            state.copy(
                activeRules = state.activeRules.filterNot { it.id == ruleId },
                activeScreenName = null
            )
        }
    }

    fun clearFilters() {
        filterState.update {
            it.copy(
                activeRules = emptyList(),
                activeFormula = "",
                selectedSector = null,
                searchQuery = "",
                activeScreenName = null
            )
        }
    }

    fun updateIndicatorConfig(config: TechnicalIndicatorConfig) {
        filterState.update { it.copy(indicatorConfig = config) }
    }

    fun applySavedScreen(screen: SavedScreen) {
        filterState.update {
            it.copy(
                activeRules = screen.rules,
                activeFormula = "",
                logicMode = screen.logicMode,
                selectedSector = screen.sectorFilter,
                indicatorConfig = screen.indicatorConfig,
                activeScreenName = screen.name
            )
        }
        opStatus.update { it.copy(statusBanner = "Applied screen: ${screen.name}") }
    }

    fun saveCurrentScreen(name: String, description: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val current = filterState.value
        val screen = SavedScreen(
            id = "custom_${UUID.randomUUID()}",
            name = cleanName,
            description = description.trim().ifEmpty {
                "${current.activeRules.size} rules • ${current.logicMode.name} logic"
            },
            logicMode = current.logicMode,
            sectorFilter = current.selectedSector,
            rules = current.activeRules,
            indicatorConfig = current.indicatorConfig,
            isBuiltIn = false,
            updatedAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveCustomScreen(screen)
            filterState.update { it.copy(activeScreenName = cleanName) }
            opStatus.update { it.copy(statusBanner = "Saved custom screen \"$cleanName\"") }
        }
    }

    fun deleteSavedScreen(screenId: String) {
        viewModelScope.launch {
            repository.deleteCustomScreen(screenId)
            opStatus.update { it.copy(statusBanner = "Deleted saved screen") }
        }
    }

    fun toggleWatchlist(symbol: String) {
        val current = uiState.value.allStocks.firstOrNull { it.symbol == symbol } ?: return
        viewModelScope.launch {
            repository.toggleWatchlist(symbol, !current.isWatchlisted)
        }
    }

    fun toggleCompareSymbol(symbol: String) {
        filterState.update { state ->
            val current = state.compareSymbols
            val next = if (symbol in current) {
                current - symbol
            } else if (current.size >= 4) {
                opStatus.update { it.copy(statusBanner = "Compare up to 4 stocks side-by-side") }
                current
            } else {
                current + symbol
            }
            state.copy(compareSymbols = next)
        }
    }

    fun clearCompare() {
        filterState.update { it.copy(compareSymbols = emptyList()) }
    }

    fun createAlert(
        symbol: String,
        metric: ScreenerMetric,
        operator: FilterOperator,
        targetValue: Double,
        note: String
    ) {
        val alert = StockAlert(
            id = "alert_${UUID.randomUUID()}",
            symbol = symbol,
            metric = metric,
            operator = operator,
            targetValue = targetValue,
            note = note.trim().ifEmpty { "${metric.shortName} ${operator.symbol} $targetValue" },
            createdAtMillis = System.currentTimeMillis(),
            isAcknowledged = false
        )
        viewModelScope.launch {
            repository.upsertAlert(alert)
            opStatus.update { it.copy(statusBanner = "Alert created for $symbol (${metric.shortName})") }
        }
    }

    fun acknowledgeAlert(alertId: String) {
        viewModelScope.launch {
            repository.acknowledgeAlert(alertId, true)
        }
    }

    fun deleteAlert(alertId: String) {
        viewModelScope.launch {
            repository.deleteAlert(alertId)
            opStatus.update { it.copy(statusBanner = "Removed alert") }
        }
    }

    fun buildCsvExport(): String {
        val stocks = uiState.value.filteredStocks.ifEmpty { uiState.value.allStocks }
        return ScreenerEngine.exportToCsv(stocks)
    }

    fun evaluateRulesForStock(stock: StockAnalysis): List<RuleEvaluation> {
        return ScreenerEngine.evaluateAllRules(stock, uiState.value.activeRules)
    }

    fun countMatchesForScreen(screen: SavedScreen): Int {
        val stocks = uiState.value.allStocks
        return stocks.count {
            ScreenerEngine.matches(
                stock = it,
                rules = screen.rules,
                logicMode = screen.logicMode,
                sectorFilter = screen.sectorFilter,
                searchQuery = ""
            )
        }
    }

    fun previewFormulaMatches(formula: String): Pair<Int?, String?> {
        if (formula.isBlank()) return null to null
        return when (val parsed = QueryFormulaParser.parse(formula)) {
            is FormulaParseResult.Valid -> {
                val count = uiState.value.allStocks.count { parsed.ast.evaluate(it) }
                count to null
            }
            is FormulaParseResult.Error -> null to parsed.message
        }
    }
}
