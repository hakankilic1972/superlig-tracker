package com.superlig.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fixtures",
    indices = [Index(value = ["round"]), Index(value = ["kickoffEpochMs"])]
)
data class FixtureEntity(
    @PrimaryKey val id: String,
    val round: Int,
    val kickoffUtc: String,
    val kickoffEpochMs: Long,
    val homeTeamId: String,
    val homeTeamName: String,
    val homeTeamLogoUrl: String? = null,
    val awayTeamId: String,
    val awayTeamName: String,
    val awayTeamLogoUrl: String? = null,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    /** Standart durum: FINISHED, LIVE, SCHEDULED, POSTPONED */
    val status: String = STATUS_SCHEDULED,
    val matchMinute: String? = null
) {
    companion object {
        const val STATUS_FINISHED = "FINISHED"
        const val STATUS_LIVE = "LIVE"
        const val STATUS_SCHEDULED = "SCHEDULED"
        const val STATUS_POSTPONED = "POSTPONED"
    }
}
