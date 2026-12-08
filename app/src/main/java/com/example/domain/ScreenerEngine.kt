package com.example.domain

import com.example.model.EvaluatedAlert
import com.example.model.FilterOperator
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.MarketBreadth
import com.example.model.RuleEvaluation
import com.example.model.SectorSummary
import com.example.model.SortOption
import com.example.model.StockAlert
import com.example.model.StockAnalysis
import com.example.model.TechnicalSignal
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

object ScreenerEngine {

    fun evaluateRule(stock: StockAnalysis, rule: FilterRule): RuleEvaluation {
        val actual = rule.metric.extract(stock)
        if (actual == null || actual.isNaN() || actual.isInfinite()) {
            return RuleEvaluation(rule = rule, actualValue = null, passed = false)
        }
        val passed = when (rule.operator) {
            FilterOperator.GREATER_THAN -> actual > rule.value1
            FilterOperator.LESS_THAN -> actual < rule.value1
            FilterOperator.BETWEEN -> {
                val raw2 = rule.value2 ?: rule.value1
                val low = min(rule.value1, raw2)
                val high = max(rule.value1, raw2)
                actual in low..high
            }
        }
        return RuleEvaluation(rule = rule, actualValue = actual, passed = passed)
    }

    fun evaluateAllRules(stock: StockAnalysis, rules: List<FilterRule>): List<RuleEvaluation> {
        return rules.map { evaluateRule(stock, it) }
    }

    fun matches(
        stock: StockAnalysis,
        rules: List<FilterRule>,
        logicMode: LogicMode,
        sectorFilter: String?,
        searchQuery: String,
        customFormulaAst: BoolExpr? = null
    ): Boolean {
        if (!sectorFilter.isNullOrBlank() && !stock.sector.equals(sectorFilter, ignoreCase = true)) {
            return false
        }
        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim()
            val hit = stock.symbol.contains(q, ignoreCase = true) ||
                stock.name.contains(q, ignoreCase = true) ||
                stock.sector.contains(q, ignoreCase = true)
            if (!hit) return false
        }
        if (customFormulaAst != null && !customFormulaAst.evaluate(stock)) {
            return false
        }
        if (rules.isEmpty()) return true
        return when (logicMode) {
            LogicMode.AND -> rules.all { evaluateRule(stock, it).passed }
            LogicMode.OR -> rules.any { evaluateRule(stock, it).passed }
        }
    }

    fun filterAndSort(
        stocks: List<StockAnalysis>,
        rules: List<FilterRule>,
        logicMode: LogicMode,
        sectorFilter: String?,
        searchQuery: String,
        sortOption: SortOption,
        customFormulaAst: BoolExpr? = null
    ): List<StockAnalysis> {
        val filtered = stocks.filter {
            matches(it, rules, logicMode, sectorFilter, searchQuery, customFormulaAst)
        }
        return when (sortOption) {
            SortOption.MARKET_CAP_DESC -> filtered.sortedByDescending { it.marketCapBillions }
            SortOption.CHANGE_DESC -> filtered.sortedByDescending { it.changePercent }
            SortOption.CHANGE_ASC -> filtered.sortedBy { it.changePercent }
            SortOption.TECH_SCORE_DESC -> filtered.sortedByDescending { it.technicals.compositeScore }
            SortOption.PIOTROSKI_DESC -> filtered.sortedWith(compareByDescending(nullsLast()) { it.quality.piotroskiScore })
            SortOption.MARGIN_OF_SAFETY_DESC -> filtered.sortedWith(compareByDescending(nullsLast()) { it.quality.marginOfSafetyPct })
            SortOption.ROCE_DESC -> filtered.sortedWith(compareByDescending(nullsLast()) { it.quality.rocePct })
            SortOption.RSI_ASC -> filtered.sortedBy { it.technicals.rsi }
            SortOption.RSI_DESC -> filtered.sortedByDescending { it.technicals.rsi }
            SortOption.PE_ASC -> filtered.sortedWith(compareBy(nullsLast()) { it.peRatio })
            SortOption.ROE_DESC -> filtered.sortedWith(compareByDescending(nullsLast()) { it.roePct })
            SortOption.REV_GROWTH_DESC -> filtered.sortedWith(compareByDescending(nullsLast()) { it.revenueGrowthPct })
            SortOption.DIV_YIELD_DESC -> filtered.sortedWith(compareByDescending(nullsLast()) { it.dividendYieldPct })
            SortOption.RVOL_DESC -> filtered.sortedByDescending { it.technicals.relativeVolume }
        }
    }

    fun evaluateAlerts(
        alerts: List<StockAlert>,
        stocksBySymbol: Map<String, StockAnalysis>
    ): List<EvaluatedAlert> {
        return alerts.map { alert ->
            val stock = stocksBySymbol[alert.symbol]
            val current = stock?.let { alert.metric.extract(it) }
            val triggered = if (current != null && !current.isNaN() && !current.isInfinite()) {
                when (alert.operator) {
                    FilterOperator.GREATER_THAN -> current > alert.targetValue
                    FilterOperator.LESS_THAN -> current < alert.targetValue
                    FilterOperator.BETWEEN -> current >= alert.targetValue
                }
            } else false
            EvaluatedAlert(
                alert = alert,
                stockName = stock?.name ?: alert.symbol,
                currentValue = current,
                isTriggered = triggered
            )
        }.sortedWith(
            compareByDescending<EvaluatedAlert> { it.isTriggered && !it.alert.isAcknowledged }
                .thenByDescending { it.isTriggered }
                .thenByDescending { it.alert.createdAtMillis }
        )
    }

    fun computeSectorSummaries(stocks: List<StockAnalysis>): List<SectorSummary> {
        return stocks.groupBy { it.sector }
            .map { (sector, list) ->
                val peList = list.mapNotNull { it.peRatio }
                val leader = list.maxByOrNull { it.technicals.return1MPct }?.symbol ?: list.first().symbol
                SectorSummary(
                    sector = sector,
                    count = list.size,
                    avgChangePct = list.map { it.changePercent }.average(),
                    avgReturn1MPct = list.map { it.technicals.return1MPct }.average(),
                    avgRsi = list.map { it.technicals.rsi }.average(),
                    avgPe = if (peList.isNotEmpty()) peList.average() else null,
                    bullishCount = list.count {
                        it.technicals.signal == TechnicalSignal.BUY ||
                            it.technicals.signal == TechnicalSignal.STRONG_BUY
                    },
                    topLeaderSymbol = leader
                )
            }
            .sortedByDescending { it.avgReturn1MPct }
    }

    fun computeMarketBreadth(stocks: List<StockAnalysis>): MarketBreadth {
        return MarketBreadth(
            totalCount = stocks.size,
            advancers = stocks.count { it.changePercent > 0.0 },
            decliners = stocks.count { it.changePercent < 0.0 },
            aboveSma50Count = stocks.count { it.technicals.priceVsSmaMediumPct > 0.0 },
            aboveSma200Count = stocks.count { it.technicals.priceVsSmaSlowPct > 0.0 },
            goldenCrossCount = stocks.count { it.technicals.smaSpreadPct > 0.0 },
            oversoldCount = stocks.count { it.technicals.rsi < 35.0 },
            overboughtCount = stocks.count { it.technicals.rsi > 70.0 },
            highPiotroskiCount = stocks.count { (it.quality.piotroskiScore ?: 0) >= 7 },
            undervaluedCount = stocks.count { (it.quality.marginOfSafetyPct ?: -100.0) > 5.0 }
        )
    }

    fun exportToCsv(stocks: List<StockAnalysis>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Symbol,Name,Sector,Price,Change%,RSI,SMA50vs200%,MACD_Hist,TechScore,MarketCapB,PE,FwdPE,PEG,ROE%,ROCE%,ProfitMargin%,RevGrowth%,DivYield%,FCFYield%,PiotroskiF,AltmanZ,MarginOfSafety%"
        )
        fun csvNum(v: Double?, fmt: String = "%.2f"): String =
            if (v == null || v.isNaN() || v.isInfinite()) "" else String.format(Locale.US, fmt, v)

        stocks.forEach { s ->
            val safeName = "\"${s.name.replace("\"", "\"\"")}\""
            val safeSector = "\"${s.sector.replace("\"", "\"\"")}\""
            sb.append(s.symbol).append(',')
                .append(safeName).append(',')
                .append(safeSector).append(',')
                .append(csvNum(s.price)).append(',')
                .append(csvNum(s.changePercent)).append(',')
                .append(csvNum(s.technicals.rsi, "%.1f")).append(',')
                .append(csvNum(s.technicals.smaSpreadPct, "%.1f")).append(',')
                .append(csvNum(s.technicals.macdHistogram)).append(',')
                .append(s.technicals.compositeScore).append(',')
                .append(csvNum(s.marketCapBillions, "%.1f")).append(',')
                .append(csvNum(s.peRatio)).append(',')
                .append(csvNum(s.forwardPe)).append(',')
                .append(csvNum(s.pegRatio)).append(',')
                .append(csvNum(s.roePct, "%.1f")).append(',')
                .append(csvNum(s.quality.rocePct, "%.1f")).append(',')
                .append(csvNum(s.profitMarginPct, "%.1f")).append(',')
                .append(csvNum(s.revenueGrowthPct, "%.1f")).append(',')
                .append(csvNum(s.dividendYieldPct)).append(',')
                .append(csvNum(s.fcfYieldPct, "%.1f")).append(',')
                .append(s.quality.piotroskiScore?.toString() ?: "").append(',')
                .append(csvNum(s.quality.altmanZScore)).append(',')
                .append(csvNum(s.quality.marginOfSafetyPct, "%.1f"))
                .appendLine()
        }
        return sb.toString()
    }
}
