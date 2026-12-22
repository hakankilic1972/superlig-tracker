package com.superlig.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.superlig.app.data.local.entity.TopScorerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TopScorerDao {
    @Query("SELECT * FROM top_scorers ORDER BY rank ASC, goals DESC LIMIT 10")
    fun observeTopTen(): Flow<List<TopScorerEntity>>

    @Query("SELECT COUNT(*) FROM top_scorers")
    suspend fun count(): Int

    @Query("DELETE FROM top_scorers")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scorers: List<TopScorerEntity>)

    @Transaction
    suspend fun replaceAll(scorers: List<TopScorerEntity>) {
        clearAll()
        insertAll(scorers)
    }
}
