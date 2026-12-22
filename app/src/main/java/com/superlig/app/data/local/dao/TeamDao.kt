package com.superlig.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.superlig.app.data.local.entity.TeamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams")
    fun observeAll(): Flow<List<TeamEntity>>

    @Query("SELECT COUNT(*) FROM teams")
    suspend fun count(): Int

    @Query("DELETE FROM teams")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(teams: List<TeamEntity>)

    @Transaction
    suspend fun replaceAll(teams: List<TeamEntity>) {
        clearAll()
        insertAll(teams)
    }
}
