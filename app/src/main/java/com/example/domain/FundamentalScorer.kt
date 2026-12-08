package com.example.domain

import com.example.model.AltmanZone
import com.example.model.PiotroskiCriterion
import com.example.model.QualityForensics
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object FundamentalScorer {

    fun evaluate(
        price: Double,
        eps: Double?,
        peRatio: Double?,
        priceToBook: Double?,
        roePct: Double?,
        roaPct: Double?,
        profitMarginPct: Double?,
        operatingMarginPct: Double?,
        revenueGrowthPct: Double?,
        epsGrowthPct: Double?,
        debtToEquity: Double?,
        currentRatio: Double?,
        fcfYieldPct: Double?,
        marketCapBillions: Double
    ): QualityForensics {
        val earningsYieldPct = peRatio?.takeIf { it > 0.0 }?.let { 100.0 / it }

        // Estimate ROCE from ROE, Debt/Equity, and Operating Margin profile
        val rocePct = when {
            roePct != null && debtToEquity != null -> {
                val capitalMultiplier = 1.0 + max(0.0, debtToEquity) * 0.55
                (roePct / capitalMultiplier).coerceIn(-60.0, 120.0)
            }
            operatingMarginPct != null && roaPct != null -> (roaPct * 1.45).coerceIn(-60.0, 120.0)
            else -> null
        }

        // 9-Point Piotroski F-Score evaluation
        val criteria = listOf(
            PiotroskiCriterion(
                label = "Positive ROA",
                detail = roaPct?.let { String.format(java.util.Locale.US, "ROA %.1f%%", it) } ?: "N/A",
                passed = (roaPct ?: 0.0) > 0.0
            ),
            PiotroskiCriterion(
                label = "Positive Free Cash Flow",
                detail = fcfYieldPct?.let { String.format(java.util.Locale.US, "FCF Yield %.1f%%", it) } ?: "N/A",
                passed = (fcfYieldPct ?: 0.0) > 0.5
            ),
            PiotroskiCriterion(
                label = "Earnings Expansion",
                detail = epsGrowthPct?.let { String.format(java.util.Locale.US, "EPS %+.1f%%", it) } ?: "N/A",
                passed = (epsGrowthPct ?: -1.0) > 0.0
            ),
            PiotroskiCriterion(
                label = "Cash Conversion Quality",
                detail = if (fcfYieldPct != null && earningsYieldPct != null) {
                    String.format(java.util.Locale.US, "FCF %.1f%% vs EY %.1f%%", fcfYieldPct, earningsYieldPct)
                } else "N/A",
                passed = fcfYieldPct != null && earningsYieldPct != null && fcfYieldPct >= earningsYieldPct * 0.65
            ),
            PiotroskiCriterion(
                label = "Disciplined Leverage",
                detail = debtToEquity?.let { String.format(java.util.Locale.US, "D/E %.2fx", it) } ?: "N/A",
                passed = (debtToEquity ?: 99.0) < 1.25
            ),
            PiotroskiCriterion(
                label = "Healthy Liquidity",
                detail = currentRatio?.let { String.format(java.util.Locale.US, "CR %.2fx", it) } ?: "N/A",
                passed = (currentRatio ?: 0.0) >= 1.05
            ),
            PiotroskiCriterion(
                label = "High Return on Equity",
                detail = roePct?.let { String.format(java.util.Locale.US, "ROE %.1f%%", it) } ?: "N/A",
                passed = (roePct ?: 0.0) >= 15.0
            ),
            PiotroskiCriterion(
                label = "Strong Operating Margin",
                detail = operatingMarginPct?.let { String.format(java.util.Locale.US, "OpMgn %.1f%%", it) } ?: "N/A",
                passed = (operatingMarginPct ?: 0.0) >= 15.0
            ),
            PiotroskiCriterion(
                label = "Top-Line Revenue Growth",
                detail = revenueGrowthPct?.let { String.format(java.util.Locale.US, "Rev %+.1f%%", it) } ?: "N/A",
                passed = (revenueGrowthPct ?: -1.0) > 3.0
            )
        )
        val hasFundamentals = roaPct != null || roePct != null || peRatio != null
        val piotroskiScore = if (hasFundamentals) criteria.count { it.passed } else null

        // Altman Z-Score proxy from liquidity, profitability, leverage, and market-to-debt
        val altmanZ = if (hasFundamentals) {
            val cr = (currentRatio ?: 1.2).coerceIn(0.3, 5.0)
            val roa = (roaPct ?: 8.0) / 100.0
            val opM = (operatingMarginPct ?: 15.0) / 100.0
            val de = (debtToEquity ?: 1.0).coerceIn(0.05, 8.0)
            val pb = (priceToBook ?: 4.0).coerceIn(0.5, 25.0)
            val workingCapitalFactor = ((cr - 0.8) / (cr + 1.5)).coerceIn(-0.4, 0.7) * 1.2
            val retainedEarningsFactor = (roa * 2.4).coerceIn(-0.3, 1.2) * 1.4
            val ebitFactor = (roa * 1.35 + opM * 0.25).coerceIn(-0.2, 1.2) * 3.3
            val equityToDebtFactor = min(6.0, pb / de) * 0.6
            val assetTurnoverFactor = (0.65 + (revenueGrowthPct ?: 5.0).coerceIn(-15.0, 40.0) / 100.0) * 1.0
            (workingCapitalFactor + retainedEarningsFactor + ebitFactor + equityToDebtFactor + assetTurnoverFactor)
                .coerceIn(0.4, 14.0)
        } else null

        val altmanZone = when {
            altmanZ == null -> AltmanZone.UNKNOWN
            altmanZ >= 3.0 -> AltmanZone.SAFE
            altmanZ >= 1.8 -> AltmanZone.GREY
            else -> AltmanZone.DISTRESS
        }

        // Intrinsic Fair Value (Graham-Growth hybrid): EPS * (8.5 + 1.4 * cappedGrowth) * qualityAdj
        val intrinsicValue = if (eps != null && eps > 0.0 && price > 0.0) {
            val g = ((epsGrowthPct ?: revenueGrowthPct ?: 8.0).coerceIn(0.0, 26.0))
            val qualityMult = when {
                (roePct ?: 0.0) >= 30.0 && (profitMarginPct ?: 0.0) >= 22.0 -> 1.15
                (roePct ?: 0.0) >= 18.0 -> 1.05
                else -> 0.95
            }
            val grahamFair = eps * (9.5 + 1.25 * g) * qualityMult
            val bookFair = if (priceToBook != null && priceToBook > 0.0) {
                val bvps = price / priceToBook
                sqrt(max(1.0, 22.5 * eps * bvps))
            } else grahamFair
            // Blend growth-adjusted fair value (75%) + asset-backed value (25%)
            val blended = (grahamFair * 0.75 + bookFair * 0.25)
            // Keep realistic bounds for mega-cap compounders
            val capFloor = if (marketCapBillions > 200.0) price * 0.55 else price * 0.45
            blended.coerceIn(capFloor, price * 2.2)
        } else null

        val marginOfSafetyPct = if (intrinsicValue != null && intrinsicValue > 0.0 && price > 0.0) {
            ((intrinsicValue - price) / intrinsicValue) * 100.0
        } else null

        return QualityForensics(
            piotroskiScore = piotroskiScore,
            piotroskiCriteria = if (hasFundamentals) criteria else emptyList(),
            altmanZScore = altmanZ,
            altmanZone = altmanZone,
            intrinsicValue = intrinsicValue,
            marginOfSafetyPct = marginOfSafetyPct,
            rocePct = rocePct,
            earningsYieldPct = earningsYieldPct
        )
    }
}
