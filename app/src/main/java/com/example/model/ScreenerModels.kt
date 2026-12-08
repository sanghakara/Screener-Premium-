package com.example.model

import java.util.Locale
import java.util.UUID

data class OhlcBar(
    val timestampSec: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
)

data class TechnicalIndicatorConfig(
    val rsiPeriod: Int = 14,
    val fastSmaPeriod: Int = 20,
    val mediumSmaPeriod: Int = 50,
    val slowSmaPeriod: Int = 200,
    val bollingerPeriod: Int = 20,
    val bollingerStdDev: Double = 2.0
)

enum class TechnicalSignal(val label: String) {
    STRONG_BUY("Strong Buy"),
    BUY("Buy"),
    NEUTRAL("Neutral"),
    SELL("Sell"),
    STRONG_SELL("Strong Sell")
}

data class TechnicalSnapshot(
    val rsi: Double,
    val smaFast: Double,
    val smaMedium: Double,
    val smaSlow: Double,
    val ema12: Double,
    val ema26: Double,
    val macdLine: Double,
    val macdSignal: Double,
    val macdHistogram: Double,
    val bollingerUpper: Double,
    val bollingerMiddle: Double,
    val bollingerLower: Double,
    val bollingerPercentB: Double,
    val bollingerWidthPct: Double,
    val stochasticK: Double,
    val stochasticD: Double,
    val atr14: Double,
    val atrPercent: Double,
    val relativeVolume: Double,
    val return1MPct: Double,
    val return3MPct: Double,
    val return6MPct: Double,
    val distanceFrom52WHighPct: Double,
    val priceVsSmaFastPct: Double,
    val priceVsSmaMediumPct: Double,
    val priceVsSmaSlowPct: Double,
    val smaSpreadPct: Double,
    val compositeScore: Int,
    val signal: TechnicalSignal,
    val rsiSeries: List<Double?>,
    val smaFastSeries: List<Double?>,
    val smaMediumSeries: List<Double?>,
    val smaSlowSeries: List<Double?>,
    val bollingerUpperSeries: List<Double?>,
    val bollingerLowerSeries: List<Double?>,
    val macdHistSeries: List<Double?>
)

data class StockAnalysis(
    val symbol: String,
    val name: String,
    val sector: String,
    val exchange: String,
    val price: Double,
    val changePercent: Double,
    val volume: Long,
    val avgVolume: Long,
    val marketCapBillions: Double,
    val peRatio: Double?,
    val forwardPe: Double?,
    val pegRatio: Double?,
    val priceToSales: Double?,
    val priceToBook: Double?,
    val evToEbitda: Double?,
    val eps: Double?,
    val roePct: Double?,
    val roaPct: Double?,
    val profitMarginPct: Double?,
    val operatingMarginPct: Double?,
    val revenueGrowthPct: Double?,
    val epsGrowthPct: Double?,
    val debtToEquity: Double?,
    val currentRatio: Double?,
    val dividendYieldPct: Double?,
    val fcfYieldPct: Double?,
    val beta: Double?,
    val fiftyTwoWeekHigh: Double,
    val fiftyTwoWeekLow: Double,
    val isWatchlisted: Boolean,
    val isLiveSynced: Boolean,
    val lastSyncedMillis: Long,
    val bars: List<OhlcBar>,
    val technicals: TechnicalSnapshot,
    val quality: QualityForensics
)

enum class AltmanZone(val label: String) {
    SAFE("Safe Zone"),
    GREY("Grey Zone"),
    DISTRESS("Distress Risk"),
    UNKNOWN("Unrated")
}

data class PiotroskiCriterion(
    val label: String,
    val detail: String,
    val passed: Boolean
)

data class QualityForensics(
    val piotroskiScore: Int?,
    val piotroskiCriteria: List<PiotroskiCriterion>,
    val altmanZScore: Double?,
    val altmanZone: AltmanZone,
    val intrinsicValue: Double?,
    val marginOfSafetyPct: Double?,
    val rocePct: Double?,
    val earningsYieldPct: Double?
)

data class StockAlert(
    val id: String,
    val symbol: String,
    val metric: ScreenerMetric,
    val operator: FilterOperator,
    val targetValue: Double,
    val note: String,
    val createdAtMillis: Long,
    val isAcknowledged: Boolean = false
)

data class EvaluatedAlert(
    val alert: StockAlert,
    val stockName: String,
    val currentValue: Double?,
    val isTriggered: Boolean
)

data class SectorSummary(
    val sector: String,
    val count: Int,
    val avgChangePct: Double,
    val avgReturn1MPct: Double,
    val avgRsi: Double,
    val avgPe: Double?,
    val bullishCount: Int,
    val topLeaderSymbol: String
)

data class MarketBreadth(
    val totalCount: Int,
    val advancers: Int,
    val decliners: Int,
    val aboveSma50Count: Int,
    val aboveSma200Count: Int,
    val goldenCrossCount: Int,
    val oversoldCount: Int,
    val overboughtCount: Int,
    val highPiotroskiCount: Int,
    val undervaluedCount: Int
)

enum class MetricCategory(val label: String) {
    TECHNICAL("Technical"),
    MOMENTUM("Momentum & Vol"),
    VALUATION("Valuation"),
    PROFITABILITY("Profitability"),
    GROWTH("Growth"),
    BALANCE_DIVIDEND("Balance & Yield"),
    QUALITY("Pro Forensics")
}

data class QuickRangePreset(
    val label: String,
    val operator: FilterOperator,
    val value1: Double,
    val value2: Double? = null
)

enum class FilterOperator(val symbol: String, val displayName: String) {
    GREATER_THAN(">", "Greater than"),
    LESS_THAN("<", "Less than"),
    BETWEEN("↔", "Between")
}

enum class LogicMode(val label: String) {
    AND("Match ALL (AND)"),
    OR("Match ANY (OR)")
}

enum class ScreenerMetric(
    val displayName: String,
    val shortName: String,
    val unit: String,
    val category: MetricCategory,
    val description: String,
    val defaultOperator: FilterOperator,
    val defaultValue1: Double,
    val defaultValue2: Double? = null,
    val presets: List<QuickRangePreset> = emptyList()
) {
    RSI(
        displayName = "RSI Oscillator",
        shortName = "RSI",
        unit = "",
        category = MetricCategory.TECHNICAL,
        description = "Relative Strength Index (0–100) using your configured lookback period.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 40.0,
        presets = listOf(
            QuickRangePreset("Oversold (<35)", FilterOperator.LESS_THAN, 35.0),
            QuickRangePreset("Bullish (50–70)", FilterOperator.BETWEEN, 50.0, 70.0),
            QuickRangePreset("Overbought (>70)", FilterOperator.GREATER_THAN, 70.0)
        )
    ),
    PRICE_VS_SMA_FAST_PCT(
        displayName = "Price vs Fast SMA",
        shortName = "vs SMA20",
        unit = "%",
        category = MetricCategory.TECHNICAL,
        description = "Percentage distance of current price above or below Fast SMA.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 0.0,
        presets = listOf(
            QuickRangePreset("Above (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Pullback (-5 to 0%)", FilterOperator.BETWEEN, -5.0, 0.0),
            QuickRangePreset("Below (<0%)", FilterOperator.LESS_THAN, 0.0)
        )
    ),
    PRICE_VS_SMA_MEDIUM_PCT(
        displayName = "Price vs Medium SMA",
        shortName = "vs SMA50",
        unit = "%",
        category = MetricCategory.TECHNICAL,
        description = "Percentage distance of current price above or below Medium SMA (default 50).",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 0.0,
        presets = listOf(
            QuickRangePreset("Above SMA (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Strong (>5%)", FilterOperator.GREATER_THAN, 5.0),
            QuickRangePreset("Below (<0%)", FilterOperator.LESS_THAN, 0.0)
        )
    ),
    PRICE_VS_SMA_SLOW_PCT(
        displayName = "Price vs Slow SMA",
        shortName = "vs SMA200",
        unit = "%",
        category = MetricCategory.TECHNICAL,
        description = "Long-term trend position vs Slow SMA (default 200). Positive indicates secular uptrend.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 0.0,
        presets = listOf(
            QuickRangePreset("Uptrend (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Extended (>15%)", FilterOperator.GREATER_THAN, 15.0),
            QuickRangePreset("Downtrend (<0%)", FilterOperator.LESS_THAN, 0.0)
        )
    ),
    SMA_SPREAD_PCT(
        displayName = "Golden/Death Cross Spread",
        shortName = "SMA50/200",
        unit = "%",
        category = MetricCategory.TECHNICAL,
        description = "Spread between Medium SMA and Slow SMA. Positive = Golden Cross regime.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 0.0,
        presets = listOf(
            QuickRangePreset("Golden Cross (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Strong Trend (>5%)", FilterOperator.GREATER_THAN, 5.0),
            QuickRangePreset("Death Cross (<0%)", FilterOperator.LESS_THAN, 0.0)
        )
    ),
    MACD_HISTOGRAM(
        displayName = "MACD Histogram",
        shortName = "MACD Hist",
        unit = "",
        category = MetricCategory.TECHNICAL,
        description = "Difference between MACD(12,26) and 9-day Signal line. Positive signals bullish momentum.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 0.0,
        presets = listOf(
            QuickRangePreset("Bullish (>0)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Strong (>0.5)", FilterOperator.GREATER_THAN, 0.5),
            QuickRangePreset("Bearish (<0)", FilterOperator.LESS_THAN, 0.0)
        )
    ),
    BOLLINGER_PERCENT_B(
        displayName = "Bollinger %B",
        shortName = "BB %B",
        unit = "%",
        category = MetricCategory.TECHNICAL,
        description = "Price location within Bollinger Bands (0% = lower band, 100% = upper band).",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 25.0,
        presets = listOf(
            QuickRangePreset("Near Lower (<20%)", FilterOperator.LESS_THAN, 20.0),
            QuickRangePreset("Mid-Band (40–60%)", FilterOperator.BETWEEN, 40.0, 60.0),
            QuickRangePreset("Breakout (>85%)", FilterOperator.GREATER_THAN, 85.0)
        )
    ),
    STOCHASTIC_K(
        displayName = "Stochastic %K (14)",
        shortName = "Stoch %K",
        unit = "",
        category = MetricCategory.TECHNICAL,
        description = "Fast Stochastic oscillator position within 14-day high/low range.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 25.0,
        presets = listOf(
            QuickRangePreset("Oversold (<20)", FilterOperator.LESS_THAN, 20.0),
            QuickRangePreset("Mid (40–60)", FilterOperator.BETWEEN, 40.0, 60.0),
            QuickRangePreset("Overbought (>80)", FilterOperator.GREATER_THAN, 80.0)
        )
    ),
    TECHNICAL_SCORE(
        displayName = "Composite Tech Score",
        shortName = "Tech Score",
        unit = "",
        category = MetricCategory.TECHNICAL,
        description = "Aggregated technical score from -100 (Strong Sell) to +100 (Strong Buy).",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 25.0,
        presets = listOf(
            QuickRangePreset("Strong Buy (>45)", FilterOperator.GREATER_THAN, 45.0),
            QuickRangePreset("Bullish (>15)", FilterOperator.GREATER_THAN, 15.0),
            QuickRangePreset("Bearish (<-15)", FilterOperator.LESS_THAN, -15.0)
        )
    ),
    RELATIVE_VOLUME(
        displayName = "Relative Volume (RVOL)",
        shortName = "RVOL",
        unit = "x",
        category = MetricCategory.MOMENTUM,
        description = "Current session volume divided by 20-day average volume.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 1.2,
        presets = listOf(
            QuickRangePreset("Active (>1.1x)", FilterOperator.GREATER_THAN, 1.1),
            QuickRangePreset("Surge (>1.5x)", FilterOperator.GREATER_THAN, 1.5),
            QuickRangePreset("Quiet (<0.8x)", FilterOperator.LESS_THAN, 0.8)
        )
    ),
    ATR_PERCENT(
        displayName = "ATR Volatility (%)",
        shortName = "ATR %",
        unit = "%",
        category = MetricCategory.MOMENTUM,
        description = "14-day Average True Range expressed as percentage of current price.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 2.5,
        presets = listOf(
            QuickRangePreset("Calm (<2%)", FilterOperator.LESS_THAN, 2.0),
            QuickRangePreset("Moderate (2–3.5%)", FilterOperator.BETWEEN, 2.0, 3.5),
            QuickRangePreset("High Vol (>3.5%)", FilterOperator.GREATER_THAN, 3.5)
        )
    ),
    RETURN_1M_PCT(
        displayName = "1-Month Return",
        shortName = "1M Ret",
        unit = "%",
        category = MetricCategory.MOMENTUM,
        description = "Trailing 21-trading-day price performance.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 3.0,
        presets = listOf(
            QuickRangePreset("Positive (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Leaders (>5%)", FilterOperator.GREATER_THAN, 5.0),
            QuickRangePreset("Dip (<-3%)", FilterOperator.LESS_THAN, -3.0)
        )
    ),
    RETURN_3M_PCT(
        displayName = "3-Month Return",
        shortName = "3M Ret",
        unit = "%",
        category = MetricCategory.MOMENTUM,
        description = "Trailing 63-trading-day price performance.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 5.0,
        presets = listOf(
            QuickRangePreset("Positive (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Strong (>10%)", FilterOperator.GREATER_THAN, 10.0),
            QuickRangePreset("Laggards (<-5%)", FilterOperator.LESS_THAN, -5.0)
        )
    ),
    DIST_52W_HIGH_PCT(
        displayName = "Dist from 52W High",
        shortName = "vs 52W Hi",
        unit = "%",
        category = MetricCategory.MOMENTUM,
        description = "Percentage below 52-week peak (0% = at highs, -20% = 20% off high).",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = -10.0,
        presets = listOf(
            QuickRangePreset("Near High (>-5%)", FilterOperator.GREATER_THAN, -5.0),
            QuickRangePreset("Breakout Zone (>-10%)", FilterOperator.GREATER_THAN, -10.0),
            QuickRangePreset("Deep Value (<-20%)", FilterOperator.LESS_THAN, -20.0)
        )
    ),
    MARKET_CAP_B(
        displayName = "Market Cap (\$B)",
        shortName = "Mkt Cap",
        unit = "B",
        category = MetricCategory.VALUATION,
        description = "Total equity market capitalization in billions of USD.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 100.0,
        presets = listOf(
            QuickRangePreset("Mega Cap (>$200B)", FilterOperator.GREATER_THAN, 200.0),
            QuickRangePreset("Large Cap ($50–200B)", FilterOperator.BETWEEN, 50.0, 200.0),
            QuickRangePreset("Mid/Large (<$150B)", FilterOperator.LESS_THAN, 150.0)
        )
    ),
    PE_RATIO(
        displayName = "P/E Ratio (TTM)",
        shortName = "P/E",
        unit = "x",
        category = MetricCategory.VALUATION,
        description = "Trailing twelve-month Price-to-Earnings multiple.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 25.0,
        presets = listOf(
            QuickRangePreset("Value (<18x)", FilterOperator.LESS_THAN, 18.0),
            QuickRangePreset("Reasonable (15–30x)", FilterOperator.BETWEEN, 15.0, 30.0),
            QuickRangePreset("Growth (>35x)", FilterOperator.GREATER_THAN, 35.0)
        )
    ),
    FORWARD_PE(
        displayName = "Forward P/E",
        shortName = "Fwd P/E",
        unit = "x",
        category = MetricCategory.VALUATION,
        description = "Price divided by consensus next-12-month EPS.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 22.0,
        presets = listOf(
            QuickRangePreset("Cheap (<16x)", FilterOperator.LESS_THAN, 16.0),
            QuickRangePreset("Moderate (<25x)", FilterOperator.LESS_THAN, 25.0)
        )
    ),
    PEG_RATIO(
        displayName = "PEG Ratio",
        shortName = "PEG",
        unit = "x",
        category = MetricCategory.VALUATION,
        description = "P/E divided by expected earnings growth rate. Below 1.5 suggests GARP value.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 1.8,
        presets = listOf(
            QuickRangePreset("Undervalued (<1.2)", FilterOperator.LESS_THAN, 1.2),
            QuickRangePreset("GARP (<1.8)", FilterOperator.LESS_THAN, 1.8)
        )
    ),
    PRICE_TO_SALES(
        displayName = "Price / Sales",
        shortName = "P/S",
        unit = "x",
        category = MetricCategory.VALUATION,
        description = "Market capitalization divided by trailing twelve-month revenue.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 6.0,
        presets = listOf(
            QuickRangePreset("Low (<3x)", FilterOperator.LESS_THAN, 3.0),
            QuickRangePreset("Fair (<8x)", FilterOperator.LESS_THAN, 8.0)
        )
    ),
    ROE_PCT(
        displayName = "Return on Equity (ROE)",
        shortName = "ROE",
        unit = "%",
        category = MetricCategory.PROFITABILITY,
        description = "Net income as a percentage of shareholders' equity.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 15.0,
        presets = listOf(
            QuickRangePreset("Quality (>15%)", FilterOperator.GREATER_THAN, 15.0),
            QuickRangePreset("Elite (>25%)", FilterOperator.GREATER_THAN, 25.0)
        )
    ),
    PROFIT_MARGIN_PCT(
        displayName = "Net Profit Margin",
        shortName = "Net Mgn",
        unit = "%",
        category = MetricCategory.PROFITABILITY,
        description = "Percentage of revenue converted into net profit.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 15.0,
        presets = listOf(
            QuickRangePreset("Healthy (>12%)", FilterOperator.GREATER_THAN, 12.0),
            QuickRangePreset("High Margin (>25%)", FilterOperator.GREATER_THAN, 25.0)
        )
    ),
    REVENUE_GROWTH_PCT(
        displayName = "Revenue Growth (YoY)",
        shortName = "Rev Grw",
        unit = "%",
        category = MetricCategory.GROWTH,
        description = "Year-over-year top-line revenue expansion.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 10.0,
        presets = listOf(
            QuickRangePreset("Steady (>8%)", FilterOperator.GREATER_THAN, 8.0),
            QuickRangePreset("Fast (>15%)", FilterOperator.GREATER_THAN, 15.0),
            QuickRangePreset("Hyper (>25%)", FilterOperator.GREATER_THAN, 25.0)
        )
    ),
    EPS_GROWTH_PCT(
        displayName = "EPS Growth (YoY)",
        shortName = "EPS Grw",
        unit = "%",
        category = MetricCategory.GROWTH,
        description = "Year-over-year diluted earnings per share growth.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 12.0,
        presets = listOf(
            QuickRangePreset("Growing (>10%)", FilterOperator.GREATER_THAN, 10.0),
            QuickRangePreset("Accelerating (>20%)", FilterOperator.GREATER_THAN, 20.0)
        )
    ),
    DIVIDEND_YIELD_PCT(
        displayName = "Dividend Yield",
        shortName = "Div Yld",
        unit = "%",
        category = MetricCategory.BALANCE_DIVIDEND,
        description = "Annualized cash dividend per share divided by share price.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 2.0,
        presets = listOf(
            QuickRangePreset("Payer (>0.5%)", FilterOperator.GREATER_THAN, 0.5),
            QuickRangePreset("Income (>2.5%)", FilterOperator.GREATER_THAN, 2.5),
            QuickRangePreset("High Yield (>3.5%)", FilterOperator.GREATER_THAN, 3.5)
        )
    ),
    DEBT_TO_EQUITY(
        displayName = "Debt / Equity",
        shortName = "D/E",
        unit = "x",
        category = MetricCategory.BALANCE_DIVIDEND,
        description = "Total debt relative to shareholders' equity. Lower signals conservative leverage.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 1.2,
        presets = listOf(
            QuickRangePreset("Fortress (<0.6)", FilterOperator.LESS_THAN, 0.6),
            QuickRangePreset("Conservative (<1.2)", FilterOperator.LESS_THAN, 1.2)
        )
    ),
    FCF_YIELD_PCT(
        displayName = "Free Cash Flow Yield",
        shortName = "FCF Yld",
        unit = "%",
        category = MetricCategory.BALANCE_DIVIDEND,
        description = "Free cash flow per share divided by share price.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 3.5,
        presets = listOf(
            QuickRangePreset("Solid (>3%)", FilterOperator.GREATER_THAN, 3.0),
            QuickRangePreset("Cash Cow (>5%)", FilterOperator.GREATER_THAN, 5.0)
        )
    ),
    BETA(
        displayName = "Beta (5Y)",
        shortName = "Beta",
        unit = "",
        category = MetricCategory.BALANCE_DIVIDEND,
        description = "Historical volatility sensitivity relative to the S&P 500.",
        defaultOperator = FilterOperator.LESS_THAN,
        defaultValue1 = 1.0,
        presets = listOf(
            QuickRangePreset("Defensive (<0.85)", FilterOperator.LESS_THAN, 0.85),
            QuickRangePreset("Market (0.85–1.15)", FilterOperator.BETWEEN, 0.85, 1.15),
            QuickRangePreset("High Beta (>1.3)", FilterOperator.GREATER_THAN, 1.3)
        )
    ),
    PIOTROSKI_F_SCORE(
        displayName = "Piotroski F-Score (0–9)",
        shortName = "F-Score",
        unit = "/9",
        category = MetricCategory.QUALITY,
        description = "9-point institutional fundamental strength score across profitability, leverage, and efficiency.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 6.0,
        presets = listOf(
            QuickRangePreset("Strong (>6)", FilterOperator.GREATER_THAN, 6.0),
            QuickRangePreset("Elite (>7)", FilterOperator.GREATER_THAN, 7.0),
            QuickRangePreset("Weak (<4)", FilterOperator.LESS_THAN, 4.0)
        )
    ),
    ALTMAN_Z_SCORE(
        displayName = "Altman Z-Score",
        shortName = "Altman Z",
        unit = "",
        category = MetricCategory.QUALITY,
        description = "Balance-sheet solvency score. >3.0 indicates Safe Zone; <1.8 flags distress risk.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 3.0,
        presets = listOf(
            QuickRangePreset("Safe (>3.0)", FilterOperator.GREATER_THAN, 3.0),
            QuickRangePreset("Fortress (>5.0)", FilterOperator.GREATER_THAN, 5.0),
            QuickRangePreset("Watch (<2.0)", FilterOperator.LESS_THAN, 2.0)
        )
    ),
    MARGIN_OF_SAFETY_PCT(
        displayName = "Intrinsic Margin of Safety",
        shortName = "MoS %",
        unit = "%",
        category = MetricCategory.QUALITY,
        description = "Estimated discount (+) or premium (-) relative to Graham-Growth intrinsic fair value.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 5.0,
        presets = listOf(
            QuickRangePreset("Undervalued (>0%)", FilterOperator.GREATER_THAN, 0.0),
            QuickRangePreset("Deep Value (>15%)", FilterOperator.GREATER_THAN, 15.0),
            QuickRangePreset("Overvalued (<-15%)", FilterOperator.LESS_THAN, -15.0)
        )
    ),
    ROCE_PCT(
        displayName = "Return on Capital (ROCE)",
        shortName = "ROCE",
        unit = "%",
        category = MetricCategory.QUALITY,
        description = "Capital efficiency measuring operating return across total debt and equity capital.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 18.0,
        presets = listOf(
            QuickRangePreset("Compounder (>18%)", FilterOperator.GREATER_THAN, 18.0),
            QuickRangePreset("Moat (>30%)", FilterOperator.GREATER_THAN, 30.0)
        )
    ),
    EARNINGS_YIELD_PCT(
        displayName = "Earnings Yield (100/PE)",
        shortName = "Earn Yld",
        unit = "%",
        category = MetricCategory.QUALITY,
        description = "Inverse of P/E ratio used in Joel Greenblatt's Magic Formula.",
        defaultOperator = FilterOperator.GREATER_THAN,
        defaultValue1 = 4.5,
        presets = listOf(
            QuickRangePreset("Attractive (>4.5%)", FilterOperator.GREATER_THAN, 4.5),
            QuickRangePreset("Deep Value (>6.5%)", FilterOperator.GREATER_THAN, 6.5)
        )
    );

    fun extract(stock: StockAnalysis): Double? = when (this) {
        RSI -> stock.technicals.rsi
        PRICE_VS_SMA_FAST_PCT -> stock.technicals.priceVsSmaFastPct
        PRICE_VS_SMA_MEDIUM_PCT -> stock.technicals.priceVsSmaMediumPct
        PRICE_VS_SMA_SLOW_PCT -> stock.technicals.priceVsSmaSlowPct
        SMA_SPREAD_PCT -> stock.technicals.smaSpreadPct
        MACD_HISTOGRAM -> stock.technicals.macdHistogram
        BOLLINGER_PERCENT_B -> stock.technicals.bollingerPercentB
        STOCHASTIC_K -> stock.technicals.stochasticK
        TECHNICAL_SCORE -> stock.technicals.compositeScore.toDouble()
        RELATIVE_VOLUME -> stock.technicals.relativeVolume
        ATR_PERCENT -> stock.technicals.atrPercent
        RETURN_1M_PCT -> stock.technicals.return1MPct
        RETURN_3M_PCT -> stock.technicals.return3MPct
        DIST_52W_HIGH_PCT -> stock.technicals.distanceFrom52WHighPct
        MARKET_CAP_B -> stock.marketCapBillions
        PE_RATIO -> stock.peRatio
        FORWARD_PE -> stock.forwardPe
        PEG_RATIO -> stock.pegRatio
        PRICE_TO_SALES -> stock.priceToSales
        ROE_PCT -> stock.roePct
        PROFIT_MARGIN_PCT -> stock.profitMarginPct
        REVENUE_GROWTH_PCT -> stock.revenueGrowthPct
        EPS_GROWTH_PCT -> stock.epsGrowthPct
        DIVIDEND_YIELD_PCT -> stock.dividendYieldPct
        DEBT_TO_EQUITY -> stock.debtToEquity
        FCF_YIELD_PCT -> stock.fcfYieldPct
        BETA -> stock.beta
        PIOTROSKI_F_SCORE -> stock.quality.piotroskiScore?.toDouble()
        ALTMAN_Z_SCORE -> stock.quality.altmanZScore
        MARGIN_OF_SAFETY_PCT -> stock.quality.marginOfSafetyPct
        ROCE_PCT -> stock.quality.rocePct
        EARNINGS_YIELD_PCT -> stock.quality.earningsYieldPct
    }

    fun formatValue(value: Double?): String {
        if (value == null || value.isNaN() || value.isInfinite()) return "—"
        return when (this) {
            MARKET_CAP_B -> if (value >= 1000.0) {
                String.format(Locale.US, "$%.2fT", value / 1000.0)
            } else {
                String.format(Locale.US, "$%.1fB", value)
            }
            PIOTROSKI_F_SCORE -> String.format(Locale.US, "%.0f/9", value)
            ALTMAN_Z_SCORE -> String.format(Locale.US, "%.2f", value)
            TECHNICAL_SCORE -> String.format(Locale.US, "%+.0f", value)
            MACD_HISTOGRAM -> String.format(Locale.US, "%+.2f", value)
            RSI, STOCHASTIC_K -> String.format(Locale.US, "%.1f", value)
            RELATIVE_VOLUME, PE_RATIO, FORWARD_PE, PEG_RATIO, PRICE_TO_SALES, DEBT_TO_EQUITY ->
                String.format(Locale.US, "%.2f%s", value, unit)
            BETA -> String.format(Locale.US, "%.2f", value)
            PRICE_VS_SMA_FAST_PCT, PRICE_VS_SMA_MEDIUM_PCT, PRICE_VS_SMA_SLOW_PCT,
            SMA_SPREAD_PCT, RETURN_1M_PCT, RETURN_3M_PCT, DIST_52W_HIGH_PCT,
            REVENUE_GROWTH_PCT, EPS_GROWTH_PCT, MARGIN_OF_SAFETY_PCT ->
                String.format(Locale.US, "%+.1f%%", value)
            else -> String.format(Locale.US, "%.1f%s", value, unit)
        }
    }
}

data class FilterRule(
    val id: String = UUID.randomUUID().toString(),
    val metric: ScreenerMetric,
    val operator: FilterOperator,
    val value1: Double,
    val value2: Double? = null
) {
    fun toCompactLabel(): String {
        val v1 = formatNum(value1)
        return when (operator) {
            FilterOperator.GREATER_THAN -> "${metric.shortName} > $v1${metric.unit}"
            FilterOperator.LESS_THAN -> "${metric.shortName} < $v1${metric.unit}"
            FilterOperator.BETWEEN -> {
                val v2 = formatNum(value2 ?: value1)
                "${metric.shortName} $v1–$v2${metric.unit}"
            }
        }
    }

    private fun formatNum(v: Double): String {
        return if (v % 1.0 == 0.0) String.format(Locale.US, "%.0f", v)
        else String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
    }
}

data class RuleEvaluation(
    val rule: FilterRule,
    val actualValue: Double?,
    val passed: Boolean
)

enum class SortOption(val label: String) {
    MARKET_CAP_DESC("Market Cap ↓"),
    CHANGE_DESC("% Change ↓"),
    CHANGE_ASC("% Change ↑"),
    TECH_SCORE_DESC("Tech Score ↓"),
    PIOTROSKI_DESC("F-Score ↓"),
    MARGIN_OF_SAFETY_DESC("Discount (MoS) ↓"),
    ROCE_DESC("ROCE ↓"),
    RSI_ASC("RSI (Lowest)"),
    RSI_DESC("RSI (Highest)"),
    PE_ASC("P/E (Lowest)"),
    ROE_DESC("ROE (Highest)"),
    REV_GROWTH_DESC("Rev Growth ↓"),
    DIV_YIELD_DESC("Div Yield ↓"),
    RVOL_DESC("Rel Volume ↓")
}

data class SavedScreen(
    val id: String,
    val name: String,
    val description: String,
    val logicMode: LogicMode,
    val sectorFilter: String?,
    val rules: List<FilterRule>,
    val indicatorConfig: TechnicalIndicatorConfig,
    val isBuiltIn: Boolean,
    val updatedAtMillis: Long
)
