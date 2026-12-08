package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.FilterOperator
import com.example.model.FilterRule
import com.example.model.LogicMode
import com.example.model.OhlcBar
import com.example.model.SavedScreen
import com.example.model.ScreenerMetric
import com.example.model.TechnicalIndicatorConfig
import java.util.Locale

@Entity(tableName = "stocks")
data class StockEntity(
    @PrimaryKey val symbol: String,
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
    val isWatchlisted: Boolean = false,
    val isLiveSynced: Boolean = false,
    val lastSyncedMillis: Long = 0L,
    val ohlcvCsv: String = ""
)

@Entity(tableName = "saved_screens")
data class SavedScreenEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val logicMode: String,
    val sectorFilter: String?,
    val rulesEncoded: String,
    val indicatorConfigEncoded: String,
    val isBuiltIn: Boolean,
    val updatedAtMillis: Long
)

object OhlcCodec {
    fun encode(bars: List<OhlcBar>): String {
        if (bars.isEmpty()) return ""
        val sb = StringBuilder(bars.size * 42)
        bars.forEachIndexed { index, b ->
            if (index > 0) sb.append(';')
            sb.append(b.timestampSec).append(',')
                .append(String.format(Locale.US, "%.2f", b.open)).append(',')
                .append(String.format(Locale.US, "%.2f", b.high)).append(',')
                .append(String.format(Locale.US, "%.2f", b.low)).append(',')
                .append(String.format(Locale.US, "%.2f", b.close)).append(',')
                .append(b.volume)
        }
        return sb.toString()
    }

    fun decode(csv: String): List<OhlcBar> {
        if (csv.isBlank()) return emptyList()
        return csv.split(';').mapNotNull { row ->
            val parts = row.split(',')
            if (parts.size < 6) return@mapNotNull null
            val ts = parts[0].toLongOrNull() ?: return@mapNotNull null
            val o = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            val h = parts[2].toDoubleOrNull() ?: return@mapNotNull null
            val l = parts[3].toDoubleOrNull() ?: return@mapNotNull null
            val c = parts[4].toDoubleOrNull() ?: return@mapNotNull null
            val v = parts[5].toLongOrNull() ?: 0L
            OhlcBar(ts, o, h, l, c, v)
        }
    }
}

object ScreenCodec {
    fun encodeRules(rules: List<FilterRule>): String {
        return rules.joinToString(separator = "|") { r ->
            val v2 = r.value2?.toString() ?: ""
            "${r.id}~${r.metric.name}~${r.operator.name}~${r.value1}~$v2"
        }
    }

    fun decodeRules(encoded: String): List<FilterRule> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split('|').mapNotNull { token ->
            val p = token.split('~')
            if (p.size < 4) return@mapNotNull null
            val id = p[0]
            val metric = runCatching { ScreenerMetric.valueOf(p[1]) }.getOrNull() ?: return@mapNotNull null
            val op = runCatching { FilterOperator.valueOf(p[2]) }.getOrNull() ?: return@mapNotNull null
            val v1 = p[3].toDoubleOrNull() ?: return@mapNotNull null
            val v2 = p.getOrNull(4)?.takeIf { it.isNotBlank() }?.toDoubleOrNull()
            FilterRule(id = id, metric = metric, operator = op, value1 = v1, value2 = v2)
        }
    }

    fun encodeConfig(config: TechnicalIndicatorConfig): String {
        return "${config.rsiPeriod},${config.fastSmaPeriod},${config.mediumSmaPeriod},${config.slowSmaPeriod},${config.bollingerPeriod},${config.bollingerStdDev}"
    }

    fun decodeConfig(encoded: String): TechnicalIndicatorConfig {
        val p = encoded.split(',')
        if (p.size < 6) return TechnicalIndicatorConfig()
        return TechnicalIndicatorConfig(
            rsiPeriod = p[0].toIntOrNull() ?: 14,
            fastSmaPeriod = p[1].toIntOrNull() ?: 20,
            mediumSmaPeriod = p[2].toIntOrNull() ?: 50,
            slowSmaPeriod = p[3].toIntOrNull() ?: 200,
            bollingerPeriod = p[4].toIntOrNull() ?: 20,
            bollingerStdDev = p[5].toDoubleOrNull() ?: 2.0
        )
    }

    fun toDomain(entity: SavedScreenEntity): SavedScreen = SavedScreen(
        id = entity.id,
        name = entity.name,
        description = entity.description,
        logicMode = runCatching { LogicMode.valueOf(entity.logicMode) }.getOrDefault(LogicMode.AND),
        sectorFilter = entity.sectorFilter,
        rules = decodeRules(entity.rulesEncoded),
        indicatorConfig = decodeConfig(entity.indicatorConfigEncoded),
        isBuiltIn = entity.isBuiltIn,
        updatedAtMillis = entity.updatedAtMillis
    )

    fun toEntity(screen: SavedScreen): SavedScreenEntity = SavedScreenEntity(
        id = screen.id,
        name = screen.name,
        description = screen.description,
        logicMode = screen.logicMode.name,
        sectorFilter = screen.sectorFilter,
        rulesEncoded = encodeRules(screen.rules),
        indicatorConfigEncoded = encodeConfig(screen.indicatorConfig),
        isBuiltIn = screen.isBuiltIn,
        updatedAtMillis = screen.updatedAtMillis
    )
}

@Entity(tableName = "stock_alerts")
data class StockAlertEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val metricName: String,
    val operatorName: String,
    val targetValue: Double,
    val note: String,
    val createdAtMillis: Long,
    val isAcknowledged: Boolean = false
)

object AlertCodec {
    fun toDomain(entity: StockAlertEntity): com.example.model.StockAlert? {
        val metric = runCatching { ScreenerMetric.valueOf(entity.metricName) }.getOrNull() ?: return null
        val op = runCatching { FilterOperator.valueOf(entity.operatorName) }.getOrNull() ?: return null
        return com.example.model.StockAlert(
            id = entity.id,
            symbol = entity.symbol,
            metric = metric,
            operator = op,
            targetValue = entity.targetValue,
            note = entity.note,
            createdAtMillis = entity.createdAtMillis,
            isAcknowledged = entity.isAcknowledged
        )
    }

    fun toEntity(alert: com.example.model.StockAlert): StockAlertEntity = StockAlertEntity(
        id = alert.id,
        symbol = alert.symbol,
        metricName = alert.metric.name,
        operatorName = alert.operator.name,
        targetValue = alert.targetValue,
        note = alert.note,
        createdAtMillis = alert.createdAtMillis,
        isAcknowledged = alert.isAcknowledged
    )
}

