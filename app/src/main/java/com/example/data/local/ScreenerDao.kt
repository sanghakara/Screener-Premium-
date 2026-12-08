package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenerDao {
    @Query("SELECT * FROM stocks ORDER BY marketCapBillions DESC")
    fun observeAllStocks(): Flow<List<StockEntity>>

    @Query("SELECT * FROM stocks WHERE symbol = :symbol LIMIT 1")
    suspend fun getStockBySymbol(symbol: String): StockEntity?

    @Query("SELECT COUNT(*) FROM stocks")
    suspend fun countStocks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStocks(stocks: List<StockEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStock(stock: StockEntity)

    @Query("UPDATE stocks SET isWatchlisted = :watchlisted WHERE symbol = :symbol")
    suspend fun setWatchlisted(symbol: String, watchlisted: Boolean)

    @Query("SELECT * FROM saved_screens ORDER BY isBuiltIn ASC, updatedAtMillis DESC")
    fun observeSavedScreens(): Flow<List<SavedScreenEntity>>

    @Query("SELECT COUNT(*) FROM saved_screens")
    suspend fun countSavedScreens(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedScreens(screens: List<SavedScreenEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedScreen(screen: SavedScreenEntity)

    @Query("DELETE FROM saved_screens WHERE id = :id")
    suspend fun deleteSavedScreen(id: String)

    @Query("SELECT * FROM stock_alerts ORDER BY createdAtMillis DESC")
    fun observeAlerts(): Flow<List<StockAlertEntity>>

    @Query("SELECT COUNT(*) FROM stock_alerts")
    suspend fun countAlerts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlert(alert: StockAlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlerts(alerts: List<StockAlertEntity>)

    @Query("UPDATE stock_alerts SET isAcknowledged = :acknowledged WHERE id = :id")
    suspend fun setAlertAcknowledged(id: String, acknowledged: Boolean)

    @Query("DELETE FROM stock_alerts WHERE id = :id")
    suspend fun deleteAlert(id: String)
}

@Database(
    entities = [StockEntity::class, SavedScreenEntity::class, StockAlertEntity::class],
    version = 2,
    exportSchema = false
)
abstract class VantageDatabase : RoomDatabase() {
    abstract fun screenerDao(): ScreenerDao

    companion object {
        @Volatile
        private var INSTANCE: VantageDatabase? = null

        fun getInstance(context: Context): VantageDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VantageDatabase::class.java,
                    "vantage_screener.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
