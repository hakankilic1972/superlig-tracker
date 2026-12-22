package com.superlig.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "top_scorers")
data class TopScorerEntity(
    @PrimaryKey val id: String,
    val rank: Int,
    val playerName: String,
    val teamId: String = "",
    val teamName: String,
    val teamLogoUrl: String? = null,
    val goals: Int,
    val penalties: Int? = null,
    val matchesPlayed: Int? = null,
    val assists: Int? = null
)
