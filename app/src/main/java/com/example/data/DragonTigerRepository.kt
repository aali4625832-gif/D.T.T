package com.example.data

import kotlinx.coroutines.flow.Flow

class DragonTigerRepository(private val dao: DragonTigerDao) {
  val playerStats: Flow<PlayerStatsEntity?> = dao.observeStats()
  val recentHistory: Flow<List<RoundHistoryEntity>> = dao.observeRecentHistory()

  suspend fun ensureInitialized(): PlayerStatsEntity {
    val existing = dao.getStatsOnce()
    if (existing != null) return existing
    val initial = PlayerStatsEntity()
    dao.upsertStats(initial)
    return initial
  }

  suspend fun updateStats(stats: PlayerStatsEntity) {
    dao.upsertStats(stats)
  }

  suspend fun recordRound(entry: RoundHistoryEntity) {
    dao.insertHistory(entry)
  }

  suspend fun clearShoeHistory() {
    dao.clearHistory()
  }
}
