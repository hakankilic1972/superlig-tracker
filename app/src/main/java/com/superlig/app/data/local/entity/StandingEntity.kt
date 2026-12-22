package com.superlig.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Puan durumu tablosu satırı.
 * zoneType: "CHAMPIONS_LEAGUE", "EUROPE", "RELEGATION", "NONE"
 */
@Entity(tableName = "standings")
data class StandingEntity(
    @PrimaryKey val teamId: String,
    val position: Int,
    val teamName: String,
    val teamLogoUrl: String? = null,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int,
    val form: String = "",
    val zoneType: String = ZONE_NONE
) {
    companion object {
        const val ZONE_CHAMPIONS_LEAGUE = "CHAMPIONS_LEAGUE"
        const val ZONE_EUROPE = "EUROPE"
        const val ZONE_RELEGATION = "RELEGATION"
        const val ZONE_NONE = "NONE"

        fun inferZone(position: Int, totalTeams: Int = 18): String = when {
            position == 1 -> ZONE_CHAMPIONS_LEAGUE
            position in 2..4 -> ZONE_EUROPE
            totalTeams >= 10 && position >= totalTeams - 2 -> ZONE_RELEGATION
            else -> ZONE_NONE
        }
    }
}
