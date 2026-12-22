package com.superlig.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String = "",
    val logoUrl: String? = null,
    val badgeColorHex: Long = 0xFFD90429L
)
