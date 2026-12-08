package com.example.domain

import com.example.model.OhlcBar
import com.example.model.TechnicalIndicatorConfig
import com.example.model.TechnicalSignal
import com.example.model.TechnicalSnapshot
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object TechnicalIndicatorCalculator {

    fun calculate(
        bars: List<OhlcBar>,
        currentPrice: Double,
        fiftyTwoWeekHigh: Double,
        config: TechnicalIndicatorConfig = TechnicalIndicatorConfig()
    ): TechnicalSnapshot {
        if (bars.isEmpty()) {
            return emptySnapshot(currentPrice, fiftyTwoWeekHigh)
        }

        val closes = bars.map { it.close }
        val highs = bars.map { it.high }
        val lows = bars.map { it.low }
        val volumes = bars.map { it.volume.toDouble() }
        val latestClose = if (currentPrice > 0.0) currentPrice else closes.last()

        val rsiSeries = computeRsiSeries(closes, config.rsiPeriod.coerceIn(2, 50))
        val smaFastSeries = computeSmaSeries(closes, config.fastSmaPeriod.coerceIn(2, 100))
        val smaMediumSeries = computeSmaSeries(closes, config.mediumSmaPeriod.coerceIn(5, 150))
        val smaSlowSeries = computeSmaSeries(closes, config.slowSmaPeriod.coerceIn(20, 250))

        val ema12Series = computeEmaSeries(closes, 12)
        val ema26Series = computeEmaSeries(closes, 26)
        val macdSeries = closes.indices.map { idx ->
            val e12 = ema12Series[idx]
            val e26 = ema26Series[idx]
            if (e12 != null && e26 != null) e12 - e26 else null
        }
        val macdNonNull = macdSeries.mapNotNull { it }
        val macdSignalRaw = computeEmaSeries(macdNonNull, 9)
        val macdSignalSeries = MutableList<Double?>(closes.size) { null }
        var nonNullIdx = 0
        for (i in closes.indices) {
            if (macdSeries[i] != null) {
                macdSignalSeries[i] = macdSignalRaw.getOrNull(nonNullIdx)
                nonNullIdx++
            }
        }
        val macdHistSeries = closes.indices.map { i ->
            val m = macdSeries[i]
            val s = macdSignalSeries[i]
            if (m != null && s != null) m - s else null
        }

        val bbPeriod = config.bollingerPeriod.coerceIn(5, 60)
        val bbMult = config.bollingerStdDev.coerceIn(0.5, 4.0)
        val bbMiddleSeries = computeSmaSeries(closes, bbPeriod)
        val bbUpperSeries = MutableList<Double?>(closes.size) { null }
        val bbLowerSeries = MutableList<Double?>(closes.size) { null }

        for (i in closes.indices) {
            val mid = bbMiddleSeries[i]
            if (mid != null && i >= bbPeriod - 1) {
                var variance = 0.0
                for (j in (i - bbPeriod + 1)..i) {
                    variance += (closes[j] - mid).pow(2)
                }
                val std = sqrt(variance / bbPeriod)
                bbUpperSeries[i] = mid + bbMult * std
                bbLowerSeries[i] = mid - bbMult * std
            }
        }

        val rsi = rsiSeries.lastOrNull { it != null } ?: 50.0
        val smaFast = smaFastSeries.lastOrNull { it != null } ?: latestClose
        val smaMedium = smaMediumSeries.lastOrNull { it != null } ?: latestClose
        val smaSlow = smaSlowSeries.lastOrNull { it != null } ?: latestClose
        val ema12 = ema12Series.lastOrNull { it != null } ?: latestClose
        val ema26 = ema26Series.lastOrNull { it != null } ?: latestClose
        val macdLine = macdSeries.lastOrNull { it != null } ?: 0.0
        val macdSignal = macdSignalSeries.lastOrNull { it != null } ?: 0.0
        val macdHist = macdHistSeries.lastOrNull { it != null } ?: 0.0

        val bbUpper = bbUpperSeries.lastOrNull { it != null } ?: (latestClose * 1.04)
        val bbMiddle = bbMiddleSeries.lastOrNull { it != null } ?: latestClose
        val bbLower = bbLowerSeries.lastOrNull { it != null } ?: (latestClose * 0.96)
        val bbSpan = (bbUpper - bbLower).takeIf { it > 1e-6 } ?: 1.0
        val bbPercentB = ((latestClose - bbLower) / bbSpan) * 100.0
        val bbWidthPct = if (bbMiddle > 0.0) ((bbUpper - bbLower) / bbMiddle) * 100.0 else 0.0

        val (stochK, stochD) = computeStochastic(highs, lows, closes, 14, 3)
        val atr14 = computeAtr(highs, lows, closes, 14)
        val atrPct = if (latestClose > 0.0) (atr14 / latestClose) * 100.0 else 0.0

        val avgVol20 = if (volumes.size >= 20) {
            volumes.takeLast(20).average()
        } else {
            volumes.average()
        }.takeIf { it > 0.0 } ?: 1.0
        val latestVol = volumes.lastOrNull() ?: avgVol20
        val rvol = latestVol / avgVol20

        val return1M = computeTrailingReturn(closes, 21)
        val return3M = computeTrailingReturn(closes, 63)
        val return6M = computeTrailingReturn(closes, 126)

        val peak52W = max(fiftyTwoWeekHigh, highs.maxOrNull() ?: latestClose)
        val dist52WHigh = if (peak52W > 0.0) ((latestClose - peak52W) / peak52W) * 100.0 else 0.0

        val priceVsFast = pctDiff(latestClose, smaFast)
        val priceVsMedium = pctDiff(latestClose, smaMedium)
        val priceVsSlow = pctDiff(latestClose, smaSlow)
        val smaSpread = pctDiff(smaMedium, smaSlow)

        val score = computeCompositeScore(
            rsi = rsi,
            priceVsFast = priceVsFast,
            priceVsMedium = priceVsMedium,
            priceVsSlow = priceVsSlow,
            smaSpread = smaSpread,
            macdHist = macdHist,
            bbPercentB = bbPercentB,
            stochK = stochK
        )

        val signal = when {
            score >= 45 -> TechnicalSignal.STRONG_BUY
            score >= 15 -> TechnicalSignal.BUY
            score <= -45 -> TechnicalSignal.STRONG_SELL
            score <= -15 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }

        return TechnicalSnapshot(
            rsi = rsi,
            smaFast = smaFast,
            smaMedium = smaMedium,
            smaSlow = smaSlow,
            ema12 = ema12,
            ema26 = ema26,
            macdLine = macdLine,
            macdSignal = macdSignal,
            macdHistogram = macdHist,
            bollingerUpper = bbUpper,
            bollingerMiddle = bbMiddle,
            bollingerLower = bbLower,
            bollingerPercentB = bbPercentB,
            bollingerWidthPct = bbWidthPct,
            stochasticK = stochK,
            stochasticD = stochD,
            atr14 = atr14,
            atrPercent = atrPct,
            relativeVolume = rvol,
            return1MPct = return1M,
            return3MPct = return3M,
            return6MPct = return6M,
            distanceFrom52WHighPct = dist52WHigh,
            priceVsSmaFastPct = priceVsFast,
            priceVsSmaMediumPct = priceVsMedium,
            priceVsSmaSlowPct = priceVsSlow,
            smaSpreadPct = smaSpread,
            compositeScore = score,
            signal = signal,
            rsiSeries = rsiSeries,
            smaFastSeries = smaFastSeries,
            smaMediumSeries = smaMediumSeries,
            smaSlowSeries = smaSlowSeries,
            bollingerUpperSeries = bbUpperSeries,
            bollingerLowerSeries = bbLowerSeries,
            macdHistSeries = macdHistSeries
        )
    }

    private fun computeSmaSeries(values: List<Double>, period: Int): List<Double?> {
        if (values.isEmpty()) return emptyList()
        val effectivePeriod = period.coerceAtMost(values.size).coerceAtLeast(1)
        val result = MutableList<Double?>(values.size) { null }
        var runningSum = 0.0
        for (i in values.indices) {
            runningSum += values[i]
            if (i >= effectivePeriod) {
                runningSum -= values[i - effectivePeriod]
            }
            if (i >= effectivePeriod - 1) {
                result[i] = runningSum / effectivePeriod
            }
        }
        return result
    }

    private fun computeEmaSeries(values: List<Double>, period: Int): List<Double?> {
        if (values.isEmpty()) return emptyList()
        val effectivePeriod = period.coerceAtMost(values.size).coerceAtLeast(1)
        val result = MutableList<Double?>(values.size) { null }
        val k = 2.0 / (effectivePeriod + 1.0)
        var ema = values.take(effectivePeriod).average()
        result[effectivePeriod - 1] = ema
        for (i in effectivePeriod until values.size) {
            ema = values[i] * k + ema * (1.0 - k)
            result[i] = ema
        }
        return result
    }

    private fun computeRsiSeries(closes: List<Double>, period: Int): List<Double?> {
        if (closes.size <= period) return List(closes.size) { null }
        val result = MutableList<Double?>(closes.size) { null }
        var avgGain = 0.0
        var avgLoss = 0.0

        for (i in 1..period) {
            val delta = closes[i] - closes[i - 1]
            if (delta > 0) avgGain += delta else avgLoss += abs(delta)
        }
        avgGain /= period
        avgLoss /= period

        result[period] = rsiFromAverages(avgGain, avgLoss)

        for (i in (period + 1) until closes.size) {
            val delta = closes[i] - closes[i - 1]
            val gain = if (delta > 0) delta else 0.0
            val loss = if (delta < 0) abs(delta) else 0.0
            avgGain = ((avgGain * (period - 1)) + gain) / period
            avgLoss = ((avgLoss * (period - 1)) + loss) / period
            result[i] = rsiFromAverages(avgGain, avgLoss)
        }
        return result
    }

    private fun rsiFromAverages(avgGain: Double, avgLoss: Double): Double {
        if (avgLoss < 1e-9) return 100.0
        val rs = avgGain / avgLoss
        return 100.0 - (100.0 / (1.0 + rs))
    }

    private fun computeStochastic(
        highs: List<Double>,
        lows: List<Double>,
        closes: List<Double>,
        kPeriod: Int,
        dPeriod: Int
    ): Pair<Double, Double> {
        if (closes.size < kPeriod) return 50.0 to 50.0
        val kValues = mutableListOf<Double>()
        for (i in (kPeriod - 1) until closes.size) {
            var hi = Double.NEGATIVE_INFINITY
            var lo = Double.POSITIVE_INFINITY
            for (j in (i - kPeriod + 1)..i) {
                if (highs[j] > hi) hi = highs[j]
                if (lows[j] < lo) lo = lows[j]
            }
            val span = hi - lo
            val k = if (span > 1e-9) ((closes[i] - lo) / span) * 100.0 else 50.0
            kValues.add(k)
        }
        val latestK = kValues.lastOrNull() ?: 50.0
        val latestD = kValues.takeLast(dPeriod).average()
        return latestK to latestD
    }

    private fun computeAtr(
        highs: List<Double>,
        lows: List<Double>,
        closes: List<Double>,
        period: Int
    ): Double {
        if (closes.size < 2) return 0.0
        val trs = mutableListOf<Double>()
        for (i in 1 until closes.size) {
            val hMinusL = highs[i] - lows[i]
            val hMinusPrevC = abs(highs[i] - closes[i - 1])
            val lMinusPrevC = abs(lows[i] - closes[i - 1])
            trs.add(max(hMinusL, max(hMinusPrevC, lMinusPrevC)))
        }
        if (trs.size < period) return trs.average()
        var atr = trs.take(period).average()
        for (i in period until trs.size) {
            atr = ((atr * (period - 1)) + trs[i]) / period
        }
        return atr
    }

    private fun computeTrailingReturn(closes: List<Double>, lookbackBars: Int): Double {
        if (closes.size < 2) return 0.0
        val refIndex = (closes.size - 1 - lookbackBars).coerceAtLeast(0)
        val refPrice = closes[refIndex]
        val latest = closes.last()
        return if (refPrice > 0.0) ((latest - refPrice) / refPrice) * 100.0 else 0.0
    }

    private fun pctDiff(value: Double, base: Double): Double {
        return if (base > 1e-6) ((value - base) / base) * 100.0 else 0.0
    }

    private fun computeCompositeScore(
        rsi: Double,
        priceVsFast: Double,
        priceVsMedium: Double,
        priceVsSlow: Double,
        smaSpread: Double,
        macdHist: Double,
        bbPercentB: Double,
        stochK: Double
    ): Int {
        var points = 0.0
        // Trend alignment
        points += if (priceVsFast > 0) 14.0 else -14.0
        points += if (priceVsMedium > 0) 18.0 else -18.0
        points += if (priceVsSlow > 0) 20.0 else -20.0
        points += if (smaSpread > 0) 16.0 else -16.0
        // Momentum
        points += if (macdHist > 0) 14.0 else -14.0
        // Mean-reversion / oscillator nuance
        points += when {
            rsi in 50.0..68.0 -> 10.0
            rsi < 32.0 -> 6.0 // oversold bounce potential
            rsi > 75.0 -> -8.0 // overheated
            rsi < 45.0 -> -6.0
            else -> 0.0
        }
        points += when {
            stochK in 50.0..80.0 -> 8.0
            stochK < 20.0 -> 4.0
            stochK > 85.0 -> -6.0
            else -> -4.0
        }
        if (bbPercentB > 95.0) points -= 4.0
        return points.roundToInt().coerceIn(-100, 100)
    }

    private fun emptySnapshot(price: Double, high52W: Double) = TechnicalSnapshot(
        rsi = 50.0,
        smaFast = price,
        smaMedium = price,
        smaSlow = price,
        ema12 = price,
        ema26 = price,
        macdLine = 0.0,
        macdSignal = 0.0,
        macdHistogram = 0.0,
        bollingerUpper = price,
        bollingerMiddle = price,
        bollingerLower = price,
        bollingerPercentB = 50.0,
        bollingerWidthPct = 0.0,
        stochasticK = 50.0,
        stochasticD = 50.0,
        atr14 = 0.0,
        atrPercent = 0.0,
        relativeVolume = 1.0,
        return1MPct = 0.0,
        return3MPct = 0.0,
        return6MPct = 0.0,
        distanceFrom52WHighPct = if (high52W > 0.0) ((price - high52W) / high52W) * 100.0 else 0.0,
        priceVsSmaFastPct = 0.0,
        priceVsSmaMediumPct = 0.0,
        priceVsSmaSlowPct = 0.0,
        smaSpreadPct = 0.0,
        compositeScore = 0,
        signal = TechnicalSignal.NEUTRAL,
        rsiSeries = emptyList(),
        smaFastSeries = emptyList(),
        smaMediumSeries = emptyList(),
        smaSlowSeries = emptyList(),
        bollingerUpperSeries = emptyList(),
        bollingerLowerSeries = emptyList(),
        macdHistSeries = emptyList()
    )
}
