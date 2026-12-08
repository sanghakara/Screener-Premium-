package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.FilterRule
import com.example.ui.components.AddTickerDialog
import com.example.ui.components.CreateAlertSheet
import com.example.ui.components.RuleEditorSheet
import com.example.ui.components.SaveScreenDialog
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.FilterStudioScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.ScreenerScreen
import com.example.ui.screens.StockDetailScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.VantageTheme
import com.example.viewmodel.ScreenerViewModel

private const val ROUTE_SCREENER = "screener"
private const val ROUTE_STUDIO = "studio"
private const val ROUTE_INSIGHTS = "insights"
private const val ROUTE_WATCHLIST = "watchlist"
private const val ROUTE_COMPARE = "compare"
private const val ROUTE_DETAIL = "detail/{symbol}"

private data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topNavItems = listOf(
    TopNavItem(ROUTE_SCREENER, R.string.nav_screener, Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
    TopNavItem(ROUTE_STUDIO, R.string.nav_studio, Icons.Filled.FilterAlt, Icons.Outlined.FilterAlt),
    TopNavItem(ROUTE_INSIGHTS, R.string.nav_insights, Icons.Filled.Insights, Icons.Outlined.Insights),
    TopNavItem(ROUTE_WATCHLIST, R.string.nav_watchlist, Icons.Filled.Star, Icons.Outlined.StarOutline)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            VantageApp()
        }
    }
}

@Composable
fun VantageApp(viewModel: ScreenerViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showRuleEditor by remember { mutableStateOf(false) }
    var editingRule by remember { mutableStateOf<FilterRule?>(null) }
    var showSaveScreenDialog by remember { mutableStateOf(false) }
    var showAddTickerDialog by remember { mutableStateOf(false) }
    var alertDialogSymbol by remember { mutableStateOf<String?>(null) }
    var showCreateAlertSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute in setOf(ROUTE_SCREENER, ROUTE_STUDIO, ROUTE_INSIGHTS, ROUTE_WATCHLIST)

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun shareScreenerCsv() {
        val csv = viewModel.buildCsvExport()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Vantage Screener Export (${uiState.filteredStocks.size} equities)")
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        context.startActivity(Intent.createChooser(intent, "Export Screener CSV"))
    }

    VantageTheme(darkTheme = uiState.isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (isTopLevel && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            topNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        NavIconWithAlertBadge(
                                            item = item,
                                            selected = selected,
                                            alertCount = if (item.route == ROUTE_INSIGHTS) uiState.activeTriggeredAlertCount else 0
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevel && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            topNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        NavIconWithAlertBadge(
                                            item = item,
                                            selected = selected,
                                            alertCount = if (item.route == ROUTE_INSIGHTS) uiState.activeTriggeredAlertCount else 0
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    modifier = Modifier.testTag("rail_${item.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_SCREENER,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(ROUTE_SCREENER) {
                                ScreenerScreen(
                                    uiState = uiState,
                                    onStockClick = { symbol -> navController.navigate("detail/$symbol") },
                                    onToggleWatchlist = viewModel::toggleWatchlist,
                                    onToggleCompare = viewModel::toggleCompareSymbol,
                                    onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                                    onClearCompare = viewModel::clearCompare,
                                    onExportCsv = ::shareScreenerCsv,
                                    onClearFormula = viewModel::clearFormula,
                                    onOpenRuleEditor = { rule ->
                                        editingRule = rule
                                        showRuleEditor = true
                                    },
                                    onRemoveRule = viewModel::removeRule,
                                    onToggleLogicMode = viewModel::toggleLogicMode,
                                    onClearFilters = viewModel::clearFilters,
                                    onOpenSaveScreen = { showSaveScreenDialog = true },
                                    onOpenAddTicker = { showAddTickerDialog = true },
                                    onSyncLive = { viewModel.syncLiveQuotes(silent = false) },
                                    onToggleTheme = viewModel::toggleTheme,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectSector = viewModel::selectSector,
                                    onSelectSort = viewModel::updateSortOption,
                                    onApplySavedScreen = viewModel::applySavedScreen,
                                    onOpenStudio = { navigateTopLevel(ROUTE_STUDIO) }
                                )
                            }

                            composable(ROUTE_STUDIO) {
                                FilterStudioScreen(
                                    uiState = uiState,
                                    countMatchesForScreen = viewModel::countMatchesForScreen,
                                    previewFormulaMatches = viewModel::previewFormulaMatches,
                                    onApplyFormula = viewModel::applyFormula,
                                    onClearFormula = viewModel::clearFormula,
                                    onOpenRuleEditor = { rule ->
                                        editingRule = rule
                                        showRuleEditor = true
                                    },
                                    onRemoveRule = viewModel::removeRule,
                                    onToggleLogicMode = viewModel::toggleLogicMode,
                                    onClearFilters = viewModel::clearFilters,
                                    onOpenSaveScreen = { showSaveScreenDialog = true },
                                    onUpdateIndicatorConfig = viewModel::updateIndicatorConfig,
                                    onApplySavedScreen = viewModel::applySavedScreen,
                                    onDeleteSavedScreen = viewModel::deleteSavedScreen,
                                    onViewMatches = { navigateTopLevel(ROUTE_SCREENER) }
                                )
                            }

                            composable(ROUTE_INSIGHTS) {
                                InsightsScreen(
                                    uiState = uiState,
                                    onSectorClick = { sector ->
                                        viewModel.filterToSector(sector)
                                        navigateTopLevel(ROUTE_SCREENER)
                                    },
                                    onStockClick = { symbol -> navController.navigate("detail/$symbol") },
                                    onRunProFormula = { formula, label ->
                                        viewModel.applyFormula(formula, label)
                                        navigateTopLevel(ROUTE_SCREENER)
                                    },
                                    onOpenCreateAlert = {
                                        alertDialogSymbol = null
                                        showCreateAlertSheet = true
                                    },
                                    onAcknowledgeAlert = viewModel::acknowledgeAlert,
                                    onDeleteAlert = viewModel::deleteAlert
                                )
                            }

                            composable(ROUTE_WATCHLIST) {
                                WatchlistScreen(
                                    uiState = uiState,
                                    onStockClick = { symbol -> navController.navigate("detail/$symbol") },
                                    onToggleWatchlist = viewModel::toggleWatchlist,
                                    onToggleCompare = viewModel::toggleCompareSymbol,
                                    onOpenAddTicker = { showAddTickerDialog = true },
                                    onExploreScreener = { navigateTopLevel(ROUTE_SCREENER) }
                                )
                            }

                            composable(ROUTE_COMPARE) {
                                CompareScreen(
                                    stocks = uiState.compareStocks,
                                    onBack = { navController.popBackStack() },
                                    onRemoveStock = viewModel::toggleCompareSymbol,
                                    onOpenStock = { symbol -> navController.navigate("detail/$symbol") },
                                    onClearAll = viewModel::clearCompare
                                )
                            }

                            composable(
                                route = ROUTE_DETAIL,
                                arguments = listOf(navArgument("symbol") { type = NavType.StringType })
                            ) { entry ->
                                val symbol = entry.arguments?.getString("symbol").orEmpty()
                                val stock = uiState.allStocks.firstOrNull { it.symbol == symbol }
                                if (stock != null) {
                                    StockDetailScreen(
                                        stock = stock,
                                        indicatorConfig = uiState.indicatorConfig,
                                        ruleEvaluations = viewModel.evaluateRulesForStock(stock),
                                        isSelectedForCompare = stock.symbol in uiState.compareSymbols,
                                        onBack = { navController.popBackStack() },
                                        onToggleWatchlist = { viewModel.toggleWatchlist(stock.symbol) },
                                        onToggleCompare = { viewModel.toggleCompareSymbol(stock.symbol) },
                                        onOpenCreateAlert = {
                                            alertDialogSymbol = stock.symbol
                                            showCreateAlertSheet = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showRuleEditor) {
                RuleEditorSheet(
                    initialRule = editingRule,
                    onDismiss = {
                        showRuleEditor = false
                        editingRule = null
                    },
                    onConfirm = { rule ->
                        viewModel.addOrUpdateRule(rule)
                        showRuleEditor = false
                        editingRule = null
                    }
                )
            }

            if (showSaveScreenDialog) {
                SaveScreenDialog(
                    ruleCount = uiState.activeRules.size,
                    onDismiss = { showSaveScreenDialog = false },
                    onSave = { name, desc ->
                        viewModel.saveCurrentScreen(name, desc)
                        showSaveScreenDialog = false
                    }
                )
            }

            if (showAddTickerDialog) {
                AddTickerDialog(
                    isLoading = uiState.isAddingTicker,
                    onDismiss = { showAddTickerDialog = false },
                    onLookup = { symbol ->
                        viewModel.addLiveTicker(symbol) { addedSymbol ->
                            showAddTickerDialog = false
                            navController.navigate("detail/$addedSymbol")
                        }
                    }
                )
            }

            if (showCreateAlertSheet) {
                CreateAlertSheet(
                    stocks = uiState.allStocks,
                    preselectedSymbol = alertDialogSymbol,
                    onDismiss = { showCreateAlertSheet = false },
                    onCreate = { symbol, metric, op, target, note ->
                        viewModel.createAlert(symbol, metric, op, target, note)
                        showCreateAlertSheet = false
                    }
                )
            }
        }
    }
}

@Composable
private fun NavIconWithAlertBadge(
    item: TopNavItem,
    selected: Boolean,
    alertCount: Int
) {
    if (alertCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(alertCount.toString()) }
            }
        ) {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = stringResource(item.labelRes)
            )
        }
    } else {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = stringResource(item.labelRes)
        )
    }
}
