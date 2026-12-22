package com.superlig.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.superlig.app.data.local.entity.StandingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StandingDao {
    @Query("SELECT * FROM standings ORDER BY position ASC")
    fun observeAll(): Flow<List<StandingEntity>>

    @Query("SELECT COUNT(*) FROM standings")
    suspend fun count(): Int

    @Query("DELETE FROM standings")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(standings: List<StandingEntity>)

    @Transaction
    suspend fun replaceAll(standings: List<StandingEntity>) {
        clearAll()
        insertAll(standings)
    }
}
