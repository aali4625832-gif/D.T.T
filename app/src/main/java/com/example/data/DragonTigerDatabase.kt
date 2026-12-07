package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_stats")
data class PlayerStatsEntity(
  @PrimaryKey val id: Int = 1,
  val chips: Long = 10_000L,
  val totalRounds: Int = 0,
  val dragonWins: Int = 0,
  val tigerWins: Int = 0,
  val tieWins: Int = 0,
  val currentWinStreak: Int = 0,
  val bestWinStreak: Int = 0,
  val biggestWin: Long = 0L,
  val totalWon: Long = 0L,
  val lastBonusClaimMs: Long = 0L,
  val soundEnabled: Boolean = true,
  val autoTimerEnabled: Boolean = true
)

@Entity(tableName = "round_history")
data class RoundHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val roundNumber: Int,
  val dragonRank: String,
  val dragonSuit: String,
  val tigerRank: String,
  val tigerSuit: String,
  val outcome: String,
  val totalBet: Long,
  val payout: Long,
  val netProfit: Long,
  val timestampMs: Long = System.currentTimeMillis()
)

@Dao
interface DragonTigerDao {
  @Query("SELECT * FROM player_stats WHERE id = 1")
  fun observeStats(): Flow<PlayerStatsEntity?>

  @Query("SELECT * FROM player_stats WHERE id = 1")
  suspend fun getStatsOnce(): PlayerStatsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStats(stats: PlayerStatsEntity)

  @Query("SELECT * FROM round_history ORDER BY id DESC LIMIT 120")
  fun observeRecentHistory(): Flow<List<RoundHistoryEntity>>

  @Insert
  suspend fun insertHistory(entry: RoundHistoryEntity)

  @Query("DELETE FROM round_history")
  suspend fun clearHistory()
}

@Database(
  entities = [PlayerStatsEntity::class, RoundHistoryEntity::class],
  version = 1,
  exportSchema = false
)
abstract class DragonTigerDatabase : RoomDatabase() {
  abstract fun dao(): DragonTigerDao

  companion object {
    @Volatile
    private var INSTANCE: DragonTigerDatabase? = null

    fun getInstance(context: Context): DragonTigerDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          DragonTigerDatabase::class.java,
          "dragon_tiger.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
