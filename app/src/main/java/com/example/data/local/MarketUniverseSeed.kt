package com.example.data.local

import com.example.model.FilterOperator
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.OhlcBar
import com.example.model.SavedScreen
import com.example.model.ScreenerMetric
import com.example.model.TechnicalIndicatorConfig
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object MarketUniverseSeed {

    private enum class TrendRegime {
        STRONG_UPTREND,
        PULLBACK_IN_UPTREND,
        OVERSOLD_REVERSAL,
        CONSOLIDATION_BREAKOUT,
        STEADY_DEFENSIVE,
        SOFT_DOWNTREND
    }

    private data class SeedSpec(
        val symbol: String,
        val name: String,
        val sector: String,
        val exchange: String,
        val price: Double,
        val marketCapB: Double,
        val pe: Double?,
        val fwdPe: Double?,
        val peg: Double?,
        val ps: Double?,
        val pb: Double?,
        val evEbitda: Double?,
        val eps: Double?,
        val roe: Double?,
        val roa: Double?,
        val profitMgn: Double?,
        val opMgn: Double?,
        val revGrowth: Double?,
        val epsGrowth: Double?,
        val debtToEq: Double?,
        val currentRatio: Double?,
        val divYield: Double?,
        val fcfYield: Double?,
        val beta: Double?,
        val avgVolM: Double,
        val regime: TrendRegime,
        val watchlisted: Boolean = false
    )

    private val universeSpecs = listOf(
        SeedSpec("NVDA", "NVIDIA Corp.", "Technology", "NASDAQ", 138.40, 3380.0, 51.2, 33.8, 1.18, 29.4, 52.1, 44.5, 2.70, 118.4, 54.2, 55.0, 62.1, 93.6, 108.2, 0.17, 4.10, 0.03, 1.9, 1.66, 245.0, TrendRegime.STRONG_UPTREND, true),
        SeedSpec("AAPL", "Apple Inc.", "Technology", "NASDAQ", 232.85, 3520.0, 34.9, 29.1, 2.35, 8.9, 54.8, 26.2, 6.67, 157.4, 29.1, 24.0, 31.5, 6.1, 9.8, 1.87, 0.92, 0.43, 3.1, 1.24, 48.0, TrendRegime.CONSOLIDATION_BREAKOUT, true),
        SeedSpec("MSFT", "Microsoft Corp.", "Technology", "NASDAQ", 426.50, 3170.0, 35.1, 30.2, 2.15, 12.6, 11.4, 24.3, 12.15, 36.1, 18.6, 35.4, 44.6, 16.0, 14.2, 0.35, 1.30, 0.78, 2.4, 0.90, 21.0, TrendRegime.PULLBACK_IN_UPTREND, true),
        SeedSpec("GOOGL", "Alphabet Inc.", "Communication", "NASDAQ", 174.20, 2140.0, 23.1, 19.8, 1.28, 6.3, 6.9, 16.8, 7.54, 31.8, 22.4, 27.7, 32.1, 15.1, 31.4, 0.09, 1.95, 0.46, 3.4, 1.04, 25.0, TrendRegime.PULLBACK_IN_UPTREND),
        SeedSpec("AMZN", "Amazon.com Inc.", "Consumer Cyclical", "NASDAQ", 208.15, 2190.0, 44.3, 33.4, 1.54, 3.5, 8.8, 18.9, 4.70, 22.6, 9.1, 8.1, 10.7, 11.9, 52.0, 0.59, 1.09, 0.00, 2.5, 1.15, 39.0, TrendRegime.STRONG_UPTREND),
        SeedSpec("META", "Meta Platforms Inc.", "Communication", "NASDAQ", 594.30, 1500.0, 27.8, 23.2, 1.32, 9.6, 9.1, 17.5, 21.38, 35.9, 23.8, 35.6, 41.8, 21.6, 37.2, 0.24, 2.73, 0.34, 3.6, 1.22, 14.0, TrendRegime.STRONG_UPTREND),
        SeedSpec("AVGO", "Broadcom Inc.", "Technology", "NASDAQ", 172.90, 808.0, 38.6, 27.9, 1.48, 15.8, 11.9, 28.4, 4.48, 32.4, 10.5, 22.8, 34.2, 44.1, 21.0, 1.02, 1.04, 1.23, 2.8, 1.21, 27.0, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("TSM", "Taiwan Semiconductor", "Technology", "NYSE", 191.60, 994.0, 28.9, 21.4, 1.15, 11.3, 7.6, 16.9, 6.63, 28.1, 17.4, 39.2, 43.7, 36.0, 48.5, 0.26, 2.38, 1.29, 2.6, 1.28, 16.0, TrendRegime.STRONG_UPTREND),
        SeedSpec("ORCL", "Oracle Corp.", "Technology", "NYSE", 183.40, 508.0, 42.6, 28.5, 2.08, 9.4, 44.2, 23.1, 4.30, 108.5, 8.2, 20.4, 30.1, 8.6, 15.8, 7.40, 0.72, 0.87, 2.3, 1.01, 10.5, TrendRegime.STRONG_UPTREND),
        SeedSpec("CRM", "Salesforce Inc.", "Technology", "NYSE", 329.80, 316.0, 52.8, 29.4, 1.68, 8.5, 5.4, 26.2, 6.24, 10.4, 6.2, 15.8, 20.5, 9.1, 28.4, 0.21, 1.04, 0.49, 3.8, 1.29, 6.4, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("AMD", "Advanced Micro Devices", "Technology", "NASDAQ", 136.75, 221.0, 41.2, 27.4, 1.12, 9.1, 3.9, 34.2, 3.32, 11.2, 5.8, 14.5, 18.2, 17.6, 33.0, 0.04, 2.62, 0.00, 1.4, 1.72, 42.0, TrendRegime.OVERSOLD_REVERSAL),
        SeedSpec("ADBE", "Adobe Inc.", "Technology", "NASDAQ", 482.10, 212.0, 38.4, 23.9, 1.65, 10.1, 14.4, 25.1, 12.55, 36.2, 19.2, 26.4, 36.8, 10.8, 14.4, 0.38, 1.12, 0.00, 3.9, 1.31, 3.6, TrendRegime.OVERSOLD_REVERSAL),
        SeedSpec("QCOM", "Qualcomm Inc.", "Technology", "NASDAQ", 160.45, 178.0, 17.8, 14.6, 1.16, 4.6, 6.8, 13.4, 9.01, 39.5, 19.1, 26.1, 28.9, 18.7, 26.2, 0.56, 2.52, 2.12, 6.3, 1.27, 8.9, TrendRegime.OVERSOLD_REVERSAL),
        SeedSpec("TXN", "Texas Instruments", "Technology", "NASDAQ", 196.20, 179.0, 36.2, 32.1, 2.85, 11.4, 10.4, 24.8, 5.42, 29.8, 15.2, 31.8, 35.1, -8.2, -16.4, 0.81, 5.10, 2.77, 1.6, 1.02, 5.2, TrendRegime.PULLBACK_IN_UPTREND),
        SeedSpec("JPM", "JPMorgan Chase & Co.", "Financials", "NYSE", 242.60, 684.0, 13.4, 14.1, 1.62, 3.9, 2.1, 10.2, 18.10, 17.2, 1.4, 32.8, 41.2, 11.4, 12.6, 1.22, 1.05, 2.06, 5.8, 1.09, 9.8, TrendRegime.STRONG_UPTREND, true),
        SeedSpec("V", "Visa Inc.", "Financials", "NYSE", 309.40, 612.0, 31.4, 27.6, 2.02, 17.1, 15.7, 24.6, 9.85, 50.4, 21.6, 54.9, 67.2, 11.8, 15.4, 0.53, 1.44, 0.76, 3.2, 0.94, 6.2, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("MA", "Mastercard Inc.", "Financials", "NYSE", 522.15, 481.0, 38.2, 32.4, 2.14, 17.6, 65.2, 29.1, 13.67, 178.0, 28.4, 46.1, 58.1, 12.9, 16.1, 2.28, 1.18, 0.51, 2.7, 1.06, 2.8, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("BRK-B", "Berkshire Hathaway", "Financials", "NYSE", 464.30, 1002.0, 21.8, 22.9, 2.25, 2.7, 1.6, 13.5, 21.30, 15.1, 8.2, 19.4, 23.0, 6.4, 11.2, 0.21, 1.80, 0.00, 4.9, 0.86, 3.7, TrendRegime.STEADY_DEFENSIVE),
        SeedSpec("GS", "Goldman Sachs Group", "Financials", "NYSE", 588.90, 185.0, 16.9, 14.2, 1.05, 3.6, 1.7, 11.9, 34.85, 11.4, 0.8, 23.6, 31.8, 16.5, 42.0, 2.40, 1.12, 2.04, 5.2, 1.32, 2.5, TrendRegime.STRONG_UPTREND),
        SeedSpec("LLY", "Eli Lilly and Co.", "Healthcare", "NYSE", 796.40, 756.0, 82.4, 35.8, 1.04, 18.6, 54.0, 46.2, 9.66, 68.4, 14.5, 20.6, 32.8, 36.1, 78.4, 2.15, 1.24, 0.65, 1.1, 0.42, 3.4, TrendRegime.PULLBACK_IN_UPTREND),
        SeedSpec("UNH", "UnitedHealth Group", "Healthcare", "NYSE", 584.20, 538.0, 21.4, 19.6, 1.64, 1.4, 5.6, 15.2, 27.30, 25.1, 7.9, 5.9, 8.5, 8.9, 9.4, 0.78, 0.83, 1.44, 4.6, 0.56, 3.8, TrendRegime.STEADY_DEFENSIVE),
        SeedSpec("JNJ", "Johnson & Johnson", "Healthcare", "NYSE", 151.80, 365.0, 15.2, 14.5, 2.42, 4.2, 5.1, 12.1, 9.98, 21.4, 9.6, 17.8, 26.2, 5.2, 6.8, 0.48, 1.15, 3.27, 5.4, 0.53, 7.4, TrendRegime.OVERSOLD_REVERSAL),
        SeedSpec("ABBV", "AbbVie Inc.", "Healthcare", "NYSE", 176.90, 312.0, 16.4, 14.8, 1.72, 5.6, 48.2, 13.8, 10.78, 72.1, 7.2, 18.4, 34.6, 3.9, 6.2, 8.40, 0.74, 3.71, 6.1, 0.61, 6.0, TrendRegime.PULLBACK_IN_UPTREND),
        SeedSpec("MRK", "Merck & Co. Inc.", "Healthcare", "NYSE", 101.40, 257.0, 13.2, 11.4, 0.94, 4.0, 5.8, 10.6, 7.68, 32.8, 11.8, 21.2, 31.4, 7.4, 18.2, 0.83, 1.38, 3.19, 6.8, 0.39, 10.4, TrendRegime.SOFT_DOWNTREND),
        SeedSpec("XOM", "Exxon Mobil Corp.", "Energy", "NYSE", 116.80, 514.0, 14.3, 13.8, 1.98, 1.5, 1.9, 7.4, 8.17, 15.8, 9.1, 10.1, 14.2, 2.8, -4.1, 0.16, 1.34, 3.39, 6.9, 0.88, 15.5, TrendRegime.STEADY_DEFENSIVE),
        SeedSpec("CVX", "Chevron Corp.", "Energy", "NYSE", 156.25, 281.0, 15.1, 13.6, 1.85, 1.4, 1.8, 7.6, 10.35, 11.9, 7.0, 9.4, 13.1, -1.6, -7.2, 0.15, 1.18, 4.17, 6.4, 1.04, 8.2, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("COST", "Costco Wholesale", "Consumer Defensive", "NASDAQ", 948.60, 421.0, 56.8, 52.1, 4.82, 1.7, 17.8, 35.6, 16.70, 30.8, 10.9, 2.9, 3.7, 7.8, 12.1, 0.34, 0.97, 0.49, 1.8, 0.78, 1.9, TrendRegime.STRONG_UPTREND),
        SeedSpec("WMT", "Walmart Inc.", "Consumer Defensive", "NYSE", 91.85, 738.0, 37.6, 33.4, 3.65, 1.1, 8.5, 19.4, 2.44, 23.4, 7.8, 2.9, 4.3, 5.5, 11.4, 0.76, 0.82, 0.90, 2.2, 0.52, 16.2, TrendRegime.STRONG_UPTREND),
        SeedSpec("PG", "Procter & Gamble", "Consumer Defensive", "NYSE", 171.20, 403.0, 25.4, 23.8, 3.12, 4.8, 8.1, 17.8, 6.74, 31.2, 12.6, 18.6, 24.4, 2.1, 6.9, 0.72, 0.74, 2.35, 4.2, 0.44, 6.1, TrendRegime.STEADY_DEFENSIVE),
        SeedSpec("KO", "The Coca-Cola Co.", "Consumer Defensive", "NYSE", 63.15, 272.0, 22.8, 21.1, 2.88, 5.9, 10.2, 19.6, 2.77, 42.1, 10.8, 23.1, 29.8, 3.2, 7.5, 1.54, 1.08, 3.07, 3.6, 0.59, 13.8, TrendRegime.OVERSOLD_REVERSAL),
        SeedSpec("HD", "The Home Depot Inc.", "Consumer Cyclical", "NYSE", 416.80, 414.0, 27.9, 26.2, 3.15, 2.7, 74.0, 18.6, 14.94, 410.0, 19.1, 9.7, 13.9, 4.8, 3.1, 9.20, 1.16, 2.16, 4.1, 1.02, 3.5, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("MCD", "McDonald's Corp.", "Consumer Cyclical", "NYSE", 294.10, 211.0, 25.1, 23.4, 2.96, 8.2, 0.0, 17.4, 11.72, 28.0, 15.2, 32.4, 46.1, 2.7, 4.5, 3.10, 1.14, 2.41, 3.4, 0.69, 3.1, TrendRegime.STEADY_DEFENSIVE),
        SeedSpec("NKE", "NIKE Inc.", "Consumer Cyclical", "NYSE", 77.40, 116.0, 22.6, 26.4, 2.92, 2.3, 8.1, 16.2, 3.42, 34.8, 13.4, 10.4, 12.1, -9.4, -22.5, 0.85, 2.40, 2.07, 5.1, 1.08, 11.4, TrendRegime.SOFT_DOWNTREND),
        SeedSpec("CAT", "Caterpillar Inc.", "Industrials", "NYSE", 386.50, 187.0, 17.6, 17.1, 1.78, 2.9, 9.6, 13.2, 21.96, 56.4, 12.4, 16.5, 20.6, 1.8, 8.9, 1.92, 1.37, 1.46, 5.7, 1.14, 2.6, TrendRegime.CONSOLIDATION_BREAKOUT),
        SeedSpec("GE", "GE Aerospace", "Industrials", "NYSE", 174.90, 189.0, 33.8, 31.2, 1.54, 5.2, 9.8, 22.9, 5.17, 26.4, 6.8, 16.1, 19.8, 12.4, 29.8, 1.05, 1.18, 0.64, 3.3, 1.24, 5.4, TrendRegime.STRONG_UPTREND),
        SeedSpec("NEE", "NextEra Energy Inc.", "Utilities", "NYSE", 74.60, 153.0, 21.8, 20.1, 2.45, 5.9, 3.1, 15.8, 3.42, 14.6, 4.1, 26.8, 31.2, 6.9, 8.4, 1.48, 0.61, 2.76, 2.1, 0.55, 9.2, TrendRegime.OVERSOLD_REVERSAL)
    )

    fun createSeedStocks(nowMillis: Long = System.currentTimeMillis()): List<StockEntity> {
        return universeSpecs.mapIndexed { idx, spec ->
            val bars = synthesizeBars(spec, idx, nowMillis)
            val lastClose = bars.last().close
            val prevClose = bars[bars.size - 2].close
            val changePct = ((lastClose - prevClose) / prevClose) * 100.0
            val high52W = bars.maxOf { it.high }
            val low52W = bars.minOf { it.low }
            val latestVol = bars.last().volume
            val avgVol = bars.takeLast(20).map { it.volume }.average().toLong()

            StockEntity(
                symbol = spec.symbol,
                name = spec.name,
                sector = spec.sector,
                exchange = spec.exchange,
                price = lastClose,
                changePercent = changePct,
                volume = latestVol,
                avgVolume = avgVol,
                marketCapBillions = spec.marketCapB,
                peRatio = spec.pe,
                forwardPe = spec.fwdPe,
                pegRatio = spec.peg,
                priceToSales = spec.ps,
                priceToBook = spec.pb,
                evToEbitda = spec.evEbitda,
                eps = spec.eps,
                roePct = spec.roe,
                roaPct = spec.roa,
                profitMarginPct = spec.profitMgn,
                operatingMarginPct = spec.opMgn,
                revenueGrowthPct = spec.revGrowth,
                epsGrowthPct = spec.epsGrowth,
                debtToEquity = spec.debtToEq,
                currentRatio = spec.currentRatio,
                dividendYieldPct = spec.divYield,
                fcfYieldPct = spec.fcfYield,
                beta = spec.beta,
                fiftyTwoWeekHigh = high52W,
                fiftyTwoWeekLow = low52W,
                isWatchlisted = spec.watchlisted,
                isLiveSynced = false,
                lastSyncedMillis = nowMillis,
                ohlcvCsv = OhlcCodec.encode(bars)
            )
        }
    }

    private fun synthesizeBars(spec: SeedSpec, seedIndex: Int, nowMillis: Long): List<OhlcBar> {
        val count = 230
        val rng = Random(spec.symbol.hashCode() * 31 + seedIndex * 17)
        val volScale = ((spec.beta ?: 1.0).coerceIn(0.45, 1.85)) * 0.014
        val closes = DoubleArray(count)
        closes[0] = 100.0

        for (i in 1 until count) {
            val t = i.toDouble() / (count - 1).toDouble()
            val drift = when (spec.regime) {
                TrendRegime.STRONG_UPTREND -> 0.0019 + 0.0012 * t
                TrendRegime.PULLBACK_IN_UPTREND -> if (t < 0.82) 0.0018 else -0.0036
                TrendRegime.OVERSOLD_REVERSAL -> if (t < 0.65) 0.0006 else if (t < 0.94) -0.0044 else -0.0022
                TrendRegime.CONSOLIDATION_BREAKOUT -> if (t < 0.70) 0.0012 else if (t < 0.90) 0.0001 else 0.0038
                TrendRegime.STEADY_DEFENSIVE -> 0.0006 + 0.0004 * sin(t * 4.0 * PI)
                TrendRegime.SOFT_DOWNTREND -> -0.0014 - 0.0006 * t
            }
            val wave = sin(i * 0.14 + seedIndex) * volScale * 0.45
            val noise = (rng.nextDouble() - 0.5) * 2.0 * volScale
            val step = (drift + wave + noise).coerceIn(-0.06, 0.06)
            closes[i] = max(10.0, closes[i - 1] * (1.0 + step))
        }

        // Rescale series cleanly so final close equals spec.price
        val scale = spec.price / closes.last()
        val endDaySec = (nowMillis / 1000L) - 3600L
        val baseVol = (spec.avgVolM * 1_000_000.0).toLong().coerceAtLeast(500_000L)

        val bars = ArrayList<OhlcBar>(count)
        for (i in 0 until count) {
            val close = (closes[i] * scale).coerceAtLeast(1.0)
            val prev = if (i == 0) close * 0.996 else closes[i - 1] * scale
            val open = (prev + (close - prev) * (0.15 + rng.nextDouble() * 0.35)).coerceAtLeast(1.0)
            val spread = max(abs(close - open), close * volScale * (0.55 + rng.nextDouble() * 0.8))
            val high = max(open, close) + spread * (0.25 + rng.nextDouble() * 0.45)
            val low = max(0.5, min(open, close) - spread * (0.25 + rng.nextDouble() * 0.45))

            val volBoost = when {
                i >= count - 3 && spec.regime == TrendRegime.CONSOLIDATION_BREAKOUT -> 1.48
                i >= count - 3 && spec.regime == TrendRegime.STRONG_UPTREND -> 1.24
                i >= count - 3 && spec.regime == TrendRegime.OVERSOLD_REVERSAL -> 1.32
                else -> 0.75 + rng.nextDouble() * 0.55
            }
            val volume = (baseVol * volBoost).toLong().coerceAtLeast(100_000L)
            val daysAgo = (count - 1 - i).toLong()
            val ts = endDaySec - daysAgo * 86_400L
            bars.add(OhlcBar(ts, open, high, low, close, volume))
        }
        return bars
    }

    fun createBuiltInScreens(nowMillis: Long = System.currentTimeMillis()): List<SavedScreenEntity> {
        val defaults = TechnicalIndicatorConfig()
        val screens = listOf(
            SavedScreen(
                id = "preset_oversold_quality",
                name = "Oversold Quality",
                description = "High-ROE businesses pulling back to oversold RSI levels at reasonable valuation.",
                logicMode = LogicMode.AND,
                sectorFilter = null,
                rules = listOf(
                    FilterRule("r_oq_1", ScreenerMetric.RSI, FilterOperator.LESS_THAN, 44.0),
                    FilterRule("r_oq_2", ScreenerMetric.ROE_PCT, FilterOperator.GREATER_THAN, 15.0),
                    FilterRule("r_oq_3", ScreenerMetric.PE_RATIO, FilterOperator.LESS_THAN, 42.0)
                ),
                indicatorConfig = defaults,
                isBuiltIn = true,
                updatedAtMillis = nowMillis
            ),
            SavedScreen(
                id = "preset_golden_momentum",
                name = "Golden Cross Momentum",
                description = "Secular uptrends with SMA(50) > SMA(200), positive MACD histogram, and active volume.",
                logicMode = LogicMode.AND,
                sectorFilter = null,
                rules = listOf(
                    FilterRule("r_gm_1", ScreenerMetric.SMA_SPREAD_PCT, FilterOperator.GREATER_THAN, 0.0),
                    FilterRule("r_gm_2", ScreenerMetric.MACD_HISTOGRAM, FilterOperator.GREATER_THAN, 0.0),
                    FilterRule("r_gm_3", ScreenerMetric.RELATIVE_VOLUME, FilterOperator.GREATER_THAN, 1.0)
                ),
                indicatorConfig = defaults,
                isBuiltIn = true,
                updatedAtMillis = nowMillis - 1000
            ),
            SavedScreen(
                id = "preset_garp_compounders",
                name = "GARP Compounders",
                description = "Growth-at-a-reasonable-price leaders combining PEG < 1.8, strong sales growth, and fat margins.",
                logicMode = LogicMode.AND,
                sectorFilter = null,
                rules = listOf(
                    FilterRule("r_gc_1", ScreenerMetric.PEG_RATIO, FilterOperator.LESS_THAN, 1.8),
                    FilterRule("r_gc_2", ScreenerMetric.REVENUE_GROWTH_PCT, FilterOperator.GREATER_THAN, 10.0),
                    FilterRule("r_gc_3", ScreenerMetric.PROFIT_MARGIN_PCT, FilterOperator.GREATER_THAN, 15.0)
                ),
                indicatorConfig = defaults,
                isBuiltIn = true,
                updatedAtMillis = nowMillis - 2000
            ),
            SavedScreen(
                id = "preset_high_yield_value",
                name = "High-Yield Value",
                description = "Cash-generative dividend payers trading below 22x earnings with disciplined balance sheets.",
                logicMode = LogicMode.AND,
                sectorFilter = null,
                rules = listOf(
                    FilterRule("r_hv_1", ScreenerMetric.DIVIDEND_YIELD_PCT, FilterOperator.GREATER_THAN, 2.0),
                    FilterRule("r_hv_2", ScreenerMetric.PE_RATIO, FilterOperator.LESS_THAN, 22.0),
                    FilterRule("r_hv_3", ScreenerMetric.FCF_YIELD_PCT, FilterOperator.GREATER_THAN, 4.0)
                ),
                indicatorConfig = defaults,
                isBuiltIn = true,
                updatedAtMillis = nowMillis - 3000
            ),
            SavedScreen(
                id = "preset_breakout_watch",
                name = "52-Week Breakout Watch",
                description = "Stocks trading within 8% of 52-week highs above SMA(50) with healthy RSI momentum.",
                logicMode = LogicMode.AND,
                sectorFilter = null,
                rules = listOf(
                    FilterRule("r_bw_1", ScreenerMetric.DIST_52W_HIGH_PCT, FilterOperator.GREATER_THAN, -8.0),
                    FilterRule("r_bw_2", ScreenerMetric.PRICE_VS_SMA_MEDIUM_PCT, FilterOperator.GREATER_THAN, 0.0),
                    FilterRule("r_bw_3", ScreenerMetric.RSI, FilterOperator.BETWEEN, 50.0, 78.0)
                ),
                indicatorConfig = defaults,
                isBuiltIn = true,
                updatedAtMillis = nowMillis - 4000
            ),
            SavedScreen(
                id = "preset_low_vol_cash",
                name = "Low-Vol Cash Cows",
                description = "Defensive compounders with Beta < 1.0, strong free cash flow yield, and high ROE.",
                logicMode = LogicMode.AND,
                sectorFilter = null,
                rules = listOf(
                    FilterRule("r_lv_1", ScreenerMetric.BETA, FilterOperator.LESS_THAN, 1.0),
                    FilterRule("r_lv_2", ScreenerMetric.FCF_YIELD_PCT, FilterOperator.GREATER_THAN, 3.0),
                    FilterRule("r_lv_3", ScreenerMetric.ROE_PCT, FilterOperator.GREATER_THAN, 18.0)
                ),
                indicatorConfig = defaults,
                isBuiltIn = true,
                updatedAtMillis = nowMillis - 5000
            )
        )
        return screens.map { ScreenCodec.toEntity(it) }
    }
}
