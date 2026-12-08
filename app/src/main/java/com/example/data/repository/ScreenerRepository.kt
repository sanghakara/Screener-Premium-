package com.example.data.repository

import com.example.data.local.AlertCodec
import com.example.data.local.MarketUniverseSeed
import com.example.data.local.OhlcCodec
import com.example.data.local.ScreenCodec
import com.example.data.local.ScreenerDao
import com.example.data.local.StockAlertEntity
import com.example.data.local.StockEntity
import com.example.data.network.MarketDataClient
import com.example.data.network.YahooChartResult
import com.example.data.network.YahooFinanceApi
import com.example.domain.FundamentalScorer
import com.example.domain.TechnicalIndicatorCalculator
import com.example.model.FilterOperator
import com.example.model.OhlcBar
import com.example.model.SavedScreen
import com.example.model.ScreenerMetric
import com.example.model.StockAlert
import com.example.model.StockAnalysis
import com.example.model.TechnicalIndicatorConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.Locale

data class SyncReport(
    val syncedCount: Int,
    val totalCount: Int,
    val errorMessage: String? = null
)

class ScreenerRepository(
    private val dao: ScreenerDao,
    private val api: YahooFinanceApi = MarketDataClient.api
) {
    fun observeStocks(config: TechnicalIndicatorConfig): Flow<List<StockAnalysis>> {
        return dao.observeAllStocks().map { entities ->
            entities.map { entity -> entity.toAnalysis(config) }
        }
    }

    fun observeRawStocks(): Flow<List<StockEntity>> = dao.observeAllStocks()

    fun observeSavedScreens(): Flow<List<SavedScreen>> {
        return dao.observeSavedScreens().map { list ->
            list.map { ScreenCodec.toDomain(it) }
        }
    }

    fun observeAlerts(): Flow<List<StockAlert>> {
        return dao.observeAlerts().map { list ->
            list.mapNotNull { AlertCodec.toDomain(it) }
        }
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countStocks() == 0) {
            dao.upsertStocks(MarketUniverseSeed.createSeedStocks())
        }
        if (dao.countSavedScreens() == 0) {
            dao.upsertSavedScreens(MarketUniverseSeed.createBuiltInScreens())
        }
        if (dao.countAlerts() == 0) {
            val now = System.currentTimeMillis()
            dao.upsertAlerts(
                listOf(
                    StockAlertEntity(
                        id = "seed_alert_amd_rsi",
                        symbol = "AMD",
                        metricName = ScreenerMetric.RSI.name,
                        operatorName = FilterOperator.LESS_THAN.name,
                        targetValue = 45.0,
                        note = "Oversold reversal entry watch",
                        createdAtMillis = now
                    ),
                    StockAlertEntity(
                        id = "seed_alert_nvda_trend",
                        symbol = "NVDA",
                        metricName = ScreenerMetric.PRICE_VS_SMA_MEDIUM_PCT.name,
                        operatorName = FilterOperator.GREATER_THAN.name,
                        targetValue = 0.0,
                        note = "Sustaining breakout above SMA 50",
                        createdAtMillis = now - 1000L
                    ),
                    StockAlertEntity(
                        id = "seed_alert_msft_pe",
                        symbol = "MSFT",
                        metricName = ScreenerMetric.PE_RATIO.name,
                        operatorName = FilterOperator.LESS_THAN.name,
                        targetValue = 30.0,
                        note = "Valuation dip target",
                        createdAtMillis = now - 2000L
                    )
                )
            )
        }
    }

    suspend fun upsertAlert(alert: StockAlert) = withContext(Dispatchers.IO) {
        dao.upsertAlert(AlertCodec.toEntity(alert))
    }

    suspend fun acknowledgeAlert(id: String, acknowledged: Boolean) = withContext(Dispatchers.IO) {
        dao.setAlertAcknowledged(id, acknowledged)
    }

    suspend fun deleteAlert(id: String) = withContext(Dispatchers.IO) {
        dao.deleteAlert(id)
    }

    suspend fun toggleWatchlist(symbol: String, watchlisted: Boolean) = withContext(Dispatchers.IO) {
        dao.setWatchlisted(symbol, watchlisted)
    }

    suspend fun saveCustomScreen(screen: SavedScreen) = withContext(Dispatchers.IO) {
        dao.upsertSavedScreen(ScreenCodec.toEntity(screen))
    }

    suspend fun deleteCustomScreen(screenId: String) = withContext(Dispatchers.IO) {
        dao.deleteSavedScreen(screenId)
    }

    suspend fun syncLiveMarketData(maxConcurrent: Int = 6): SyncReport = withContext(Dispatchers.IO) {
        val currentStocks = dao.observeAllStocks().first()
        if (currentStocks.isEmpty()) return@withContext SyncReport(0, 0)

        val semaphore = Semaphore(maxConcurrent)
        var synced = 0
        var lastError: String? = null

        val updated = coroutineScope {
            currentStocks.map { stock ->
                async {
                    semaphore.withPermit {
                        runCatching {
                            val response = api.getChart(symbol = stock.symbol, range = "1y", interval = "1d")
                            val result = response.chart?.result?.firstOrNull()
                            if (result != null) {
                                mergeLiveResult(stock, result)
                            } else {
                                null
                            }
                        }.onFailure { err ->
                            lastError = err.localizedMessage
                        }.getOrNull()
                    }
                }
            }.awaitAll().filterNotNull()
        }

        if (updated.isNotEmpty()) {
            dao.upsertStocks(updated)
            synced = updated.size
        }

        SyncReport(
            syncedCount = synced,
            totalCount = currentStocks.size,
            errorMessage = if (synced == 0) lastError ?: "Live feed unavailable; showing cached snapshots" else null
        )
    }

    suspend fun fetchAndAddTicker(rawSymbol: String): Result<String> = withContext(Dispatchers.IO) {
        val clean = rawSymbol.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9.-]"), "")
        if (clean.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid ticker symbol."))
        }

        runCatching {
            val response = api.getChart(symbol = clean, range = "1y", interval = "1d")
            val result = response.chart?.result?.firstOrNull()
                ?: throw IllegalStateException(
                    response.chart?.error?.description ?: "Ticker \"$clean\" was not found on Yahoo Finance."
                )
            val existing = dao.getStockBySymbol(clean)
            val entity = if (existing != null) {
                mergeLiveResult(existing, result) ?: existing
            } else {
                buildNewStockFromChart(clean, result)
            }
            dao.upsertStock(entity)
            entity.symbol
        }
    }

    private fun mergeLiveResult(existing: StockEntity, result: YahooChartResult): StockEntity? {
        val bars = parseBars(result)
        if (bars.size < 5) return null
        val meta = result.meta
        val lastBar = bars.last()
        val prevClose = bars.getOrNull(bars.size - 2)?.close
            ?: meta?.previousClose
            ?: meta?.chartPreviousClose
            ?: lastBar.close
        val livePrice = meta?.regularMarketPrice?.takeIf { it > 0.0 } ?: lastBar.close
        val changePct = if (prevClose > 0.0) ((livePrice - prevClose) / prevClose) * 100.0 else existing.changePercent
        val high52W = meta?.fiftyTwoWeekHigh?.takeIf { it > 0.0 } ?: bars.maxOf { it.high }
        val low52W = meta?.fiftyTwoWeekLow?.takeIf { it > 0.0 } ?: bars.minOf { it.low }
        val latestVol = meta?.regularMarketVolume?.takeIf { it > 0L } ?: lastBar.volume
        val avgVol = bars.takeLast(20).map { it.volume }.average().toLong().coerceAtLeast(1L)

        // Proportionally adjust valuation multiples that scale with price if live price moved
        val priceScale = if (existing.price > 0.0) livePrice / existing.price else 1.0
        val adjustedPe = existing.peRatio?.let { it * priceScale }
        val adjustedFwdPe = existing.forwardPe?.let { it * priceScale }
        val adjustedCap = (existing.marketCapBillions * priceScale).coerceAtLeast(0.1)

        return existing.copy(
            price = livePrice,
            changePercent = changePct,
            volume = latestVol,
            avgVolume = avgVol,
            marketCapBillions = adjustedCap,
            peRatio = adjustedPe,
            forwardPe = adjustedFwdPe,
            fiftyTwoWeekHigh = high52W,
            fiftyTwoWeekLow = low52W,
            isLiveSynced = true,
            lastSyncedMillis = System.currentTimeMillis(),
            ohlcvCsv = OhlcCodec.encode(bars)
        )
    }

    private fun buildNewStockFromChart(symbol: String, result: YahooChartResult): StockEntity {
        val bars = parseBars(result)
        if (bars.isEmpty()) {
            throw IllegalStateException("No historical trading data returned for $symbol.")
        }
        val meta = result.meta
        val lastBar = bars.last()
        val prevClose = bars.getOrNull(bars.size - 2)?.close ?: meta?.previousClose ?: lastBar.close
        val livePrice = meta?.regularMarketPrice?.takeIf { it > 0.0 } ?: lastBar.close
        val changePct = if (prevClose > 0.0) ((livePrice - prevClose) / prevClose) * 100.0 else 0.0
        val high52W = meta?.fiftyTwoWeekHigh?.takeIf { it > 0.0 } ?: bars.maxOf { it.high }
        val low52W = meta?.fiftyTwoWeekLow?.takeIf { it > 0.0 } ?: bars.minOf { it.low }
        val latestVol = meta?.regularMarketVolume?.takeIf { it > 0L } ?: lastBar.volume
        val avgVol = bars.takeLast(20).map { it.volume }.average().toLong().coerceAtLeast(1L)
        val displayName = meta?.shortName?.takeIf { it.isNotBlank() }
            ?: meta?.longName?.takeIf { it.isNotBlank() }
            ?: symbol

        return StockEntity(
            symbol = symbol,
            name = displayName,
            sector = "Custom Lookup",
            exchange = meta?.exchangeName ?: "US",
            price = livePrice,
            changePercent = changePct,
            volume = latestVol,
            avgVolume = avgVol,
            marketCapBillions = 0.0,
            peRatio = null,
            forwardPe = null,
            pegRatio = null,
            priceToSales = null,
            priceToBook = null,
            evToEbitda = null,
            eps = null,
            roePct = null,
            roaPct = null,
            profitMarginPct = null,
            operatingMarginPct = null,
            revenueGrowthPct = null,
            epsGrowthPct = null,
            debtToEquity = null,
            currentRatio = null,
            dividendYieldPct = null,
            fcfYieldPct = null,
            beta = null,
            fiftyTwoWeekHigh = high52W,
            fiftyTwoWeekLow = low52W,
            isWatchlisted = true,
            isLiveSynced = true,
            lastSyncedMillis = System.currentTimeMillis(),
            ohlcvCsv = OhlcCodec.encode(bars)
        )
    }

    private fun parseBars(result: YahooChartResult): List<OhlcBar> {
        val timestamps = result.timestamp ?: return emptyList()
        val quote = result.indicators?.quote?.firstOrNull() ?: return emptyList()
        val opens = quote.open.orEmpty()
        val highs = quote.high.orEmpty()
        val lows = quote.low.orEmpty()
        val closes = quote.close.orEmpty()
        val volumes = quote.volume.orEmpty()

        val bars = ArrayList<OhlcBar>(timestamps.size)
        for (i in timestamps.indices) {
            val c = closes.getOrNull(i) ?: continue
            if (c <= 0.0 || c.isNaN()) continue
            val o = opens.getOrNull(i)?.takeIf { it > 0.0 } ?: c
            val h = highs.getOrNull(i)?.takeIf { it > 0.0 } ?: maxOf(o, c)
            val l = lows.getOrNull(i)?.takeIf { it > 0.0 } ?: minOf(o, c)
            val v = volumes.getOrNull(i)?.takeIf { it >= 0L } ?: 0L
            bars.add(OhlcBar(timestamps[i], o, h, l, c, v))
        }
        return bars
    }

    companion object {
        fun StockEntity.toAnalysis(config: TechnicalIndicatorConfig): StockAnalysis {
            val bars = OhlcCodec.decode(ohlcvCsv)
            val technicals = TechnicalIndicatorCalculator.calculate(
                bars = bars,
                currentPrice = price,
                fiftyTwoWeekHigh = fiftyTwoWeekHigh,
                config = config
            )
            val quality = FundamentalScorer.evaluate(
                price = price,
                eps = eps,
                peRatio = peRatio,
                priceToBook = priceToBook,
                roePct = roePct,
                roaPct = roaPct,
                profitMarginPct = profitMarginPct,
                operatingMarginPct = operatingMarginPct,
                revenueGrowthPct = revenueGrowthPct,
                epsGrowthPct = epsGrowthPct,
                debtToEquity = debtToEquity,
                currentRatio = currentRatio,
                fcfYieldPct = fcfYieldPct,
                marketCapBillions = marketCapBillions
            )
            return StockAnalysis(
                symbol = symbol,
                name = name,
                sector = sector,
                exchange = exchange,
                price = price,
                changePercent = changePercent,
                volume = volume,
                avgVolume = avgVolume,
                marketCapBillions = marketCapBillions,
                peRatio = peRatio,
                forwardPe = forwardPe,
                pegRatio = pegRatio,
                priceToSales = priceToSales,
                priceToBook = priceToBook,
                evToEbitda = evToEbitda,
                eps = eps,
                roePct = roePct,
                roaPct = roaPct,
                profitMarginPct = profitMarginPct,
                operatingMarginPct = operatingMarginPct,
                revenueGrowthPct = revenueGrowthPct,
                epsGrowthPct = epsGrowthPct,
                debtToEquity = debtToEquity,
                currentRatio = currentRatio,
                dividendYieldPct = dividendYieldPct,
                fcfYieldPct = fcfYieldPct,
                beta = beta,
                fiftyTwoWeekHigh = fiftyTwoWeekHigh,
                fiftyTwoWeekLow = fiftyTwoWeekLow,
                isWatchlisted = isWatchlisted,
                isLiveSynced = isLiveSynced,
                lastSyncedMillis = lastSyncedMillis,
                bars = bars,
                technicals = technicals,
                quality = quality
            )
        }
    }
}
