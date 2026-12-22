package com.superlig.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.superlig.app.data.local.entity.LeagueMetaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LeagueMetaDao {
    @Query("SELECT * FROM league_meta WHERE id = 1")
    fun observeMeta(): Flow<LeagueMetaEntity?>

    @Query("SELECT * FROM league_meta WHERE id = 1")
    suspend fun getMeta(): LeagueMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meta: LeagueMetaEntity)
}
