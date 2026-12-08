package com.example

import com.example.data.local.MarketUniverseSeed
import com.example.data.repository.ScreenerRepository.Companion.toAnalysis
import com.example.domain.ScreenerEngine
import com.example.domain.TechnicalIndicatorCalculator
import com.example.model.FilterOperator
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.OhlcBar
import com.example.model.ScreenerMetric
import com.example.model.SortOption
import com.example.model.TechnicalIndicatorConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenerEngineTest {

    @Test
    fun `rsi rises toward 100 on monotonic uptrend and drops on downtrend`() {
        val upBars = (0 until 60).map { i ->
            val p = 100.0 + i * 1.5
            OhlcBar(1700000000L + i * 86400L, p - 0.5, p + 0.5, p - 1.0, p, 1_000_000L)
        }
        val downBars = (0 until 60).map { i ->
            val p = 200.0 - i * 1.5
            OhlcBar(1700000000L + i * 86400L, p + 0.5, p + 1.0, p - 0.5, p, 1_000_000L)
        }

        val upSnap = TechnicalIndicatorCalculator.calculate(upBars, upBars.last().close, upBars.last().high)
        val downSnap = TechnicalIndicatorCalculator.calculate(downBars, downBars.last().close, downBars.first().high)

        assertTrue("Expected bullish RSI > 85, got ${upSnap.rsi}", upSnap.rsi > 85.0)
        assertTrue("Expected bearish RSI < 15, got ${downSnap.rsi}", downSnap.rsi < 15.0)
        assertTrue("Expected positive MACD hist on uptrend", upSnap.macdHistogram >= 0.0)
        assertTrue("Expected price above SMA20 on uptrend", upSnap.priceVsSmaFastPct > 0.0)
    }

    @Test
    fun `custom technical parameters dynamically alter calculated SMA and RSI`() {
        val stocks = MarketUniverseSeed.createSeedStocks()
        val first = stocks.first()
        val defaultAnalysis = first.toAnalysis(TechnicalIndicatorConfig(rsiPeriod = 14, fastSmaPeriod = 20))
        val customAnalysis = first.toAnalysis(TechnicalIndicatorConfig(rsiPeriod = 7, fastSmaPeriod = 10))

        assertTrue(defaultAnalysis.technicals.rsi != customAnalysis.technicals.rsi)
        assertTrue(defaultAnalysis.technicals.smaFast != customAnalysis.technicals.smaFast)
    }

    @Test
    fun `screener engine evaluates AND and OR multi-factor rules accurately`() {
        val analyzed = MarketUniverseSeed.createSeedStocks().map { it.toAnalysis(TechnicalIndicatorConfig()) }

        val techRule = FilterRule("r1", ScreenerMetric.RSI, FilterOperator.LESS_THAN, 50.0)
        val valueRule = FilterRule("r2", ScreenerMetric.PE_RATIO, FilterOperator.LESS_THAN, 25.0)

        val andResults = ScreenerEngine.filterAndSort(
            stocks = analyzed,
            rules = listOf(techRule, valueRule),
            logicMode = LogicMode.AND,
            sectorFilter = null,
            searchQuery = "",
            sortOption = SortOption.MARKET_CAP_DESC
        )
        val orResults = ScreenerEngine.filterAndSort(
            stocks = analyzed,
            rules = listOf(techRule, valueRule),
            logicMode = LogicMode.OR,
            sectorFilter = null,
            searchQuery = "",
            sortOption = SortOption.MARKET_CAP_DESC
        )

        assertTrue(andResults.isNotEmpty())
        assertTrue(orResults.size >= andResults.size)
        andResults.forEach { stock ->
            assertTrue(stock.technicals.rsi < 50.0)
            assertTrue((stock.peRatio ?: Double.MAX_VALUE) < 25.0)
        }
    }

    @Test
    fun `between operator matches inclusive range bounds`() {
        val analyzed = MarketUniverseSeed.createSeedStocks().map { it.toAnalysis(TechnicalIndicatorConfig()) }
        val rangeRule = FilterRule("r_range", ScreenerMetric.PE_RATIO, FilterOperator.BETWEEN, 15.0, 30.0)
        val matches = ScreenerEngine.filterAndSort(
            stocks = analyzed,
            rules = listOf(rangeRule),
            logicMode = LogicMode.AND,
            sectorFilter = null,
            searchQuery = "",
            sortOption = SortOption.PE_ASC
        )
        assertTrue(matches.isNotEmpty())
        matches.forEach { stock ->
            val pe = stock.peRatio!!
            assertTrue("Expected $pe in 15..30", pe in 15.0..30.0)
        }
        assertEquals(matches.sortedBy { it.peRatio }, matches)
    }

    @Test
    fun `custom formula parser evaluates algebraic and indicator equations accurately`() {
        val analyzed = MarketUniverseSeed.createSeedStocks().map { it.toAnalysis(TechnicalIndicatorConfig()) }

        val parsed = com.example.domain.QueryFormulaParser.parse(
            "Piotroski >= 7 AND (PE / RevGrowth) < 3 AND Price > SMA50"
        )
        assertTrue(parsed is com.example.domain.FormulaParseResult.Valid)
        val ast = (parsed as com.example.domain.FormulaParseResult.Valid).ast

        val matches = analyzed.filter { ast.evaluate(it) }
        assertTrue(matches.isNotEmpty())
        matches.forEach { s ->
            assertTrue((s.quality.piotroskiScore ?: 0) >= 7)
            assertTrue(s.price > s.technicals.smaMedium)
            assertTrue((s.peRatio!! / s.revenueGrowthPct!!) < 3.0)
        }

        val bad = com.example.domain.QueryFormulaParser.parse("UnknownMetric > 10")
        assertTrue(bad is com.example.domain.FormulaParseResult.Error)
    }

    @Test
    fun `quality forensics, market breadth, and csv export work across universe`() {
        val analyzed = MarketUniverseSeed.createSeedStocks().map { it.toAnalysis(TechnicalIndicatorConfig()) }
        val breadth = ScreenerEngine.computeMarketBreadth(analyzed)
        val sectors = ScreenerEngine.computeSectorSummaries(analyzed)
        val csv = ScreenerEngine.exportToCsv(analyzed)

        assertEquals(analyzed.size, breadth.totalCount)
        assertTrue(sectors.size >= 6)
        assertTrue(csv.startsWith("Symbol,Name,Sector,"))
        assertTrue(csv.lines().size >= analyzed.size + 1)
        analyzed.forEach { s ->
            val f = s.quality.piotroskiScore
            assertTrue(f != null && f in 0..9)
            assertTrue(s.quality.altmanZScore != null && s.quality.altmanZScore > 0.0)
        }
    }
}
