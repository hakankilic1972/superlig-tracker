package com.superlig.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.superlig.app.data.local.entity.FixtureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FixtureDao {
    @Query("SELECT * FROM fixtures WHERE round = :round ORDER BY kickoffEpochMs ASC, id ASC")
    fun observeByRound(round: Int): Flow<List<FixtureEntity>>

    @Query("SELECT MAX(round) FROM fixtures")
    fun observeMaxRound(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM fixtures")
    suspend fun count(): Int

    @Query("DELETE FROM fixtures")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fixtures: List<FixtureEntity>)

    @Transaction
    suspend fun replaceAll(fixtures: List<FixtureEntity>) {
        clearAll()
        insertAll(fixtures)
    }
}
