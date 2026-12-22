package com.superlig.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.superlig.app.core.ApiConfig

@Entity(tableName = "league_meta")
data class LeagueMetaEntity(
    @PrimaryKey val id: Int = 1,
    val leagueId: String = ApiConfig.LEAGUE_ID,
    val leagueName: String = ApiConfig.DEFAULT_LEAGUE_NAME,
    val seasonLabel: String = ApiConfig.DEFAULT_SEASON_LABEL,
    val currentRound: Int = ApiConfig.DEFAULT_CURRENT_ROUND,
    val totalRounds: Int = ApiConfig.DEFAULT_TOTAL_ROUNDS,
    val lastSyncEpochMs: Long = 0L,
    val isDemoData: Boolean = false
)
