package com.superlig.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.superlig.app.data.local.dao.FixtureDao
import com.superlig.app.data.local.dao.LeagueMetaDao
import com.superlig.app.data.local.dao.StandingDao
import com.superlig.app.data.local.dao.TeamDao
import com.superlig.app.data.local.dao.TopScorerDao
import com.superlig.app.data.local.entity.FixtureEntity
import com.superlig.app.data.local.entity.LeagueMetaEntity
import com.superlig.app.data.local.entity.StandingEntity
import com.superlig.app.data.local.entity.TeamEntity
import com.superlig.app.data.local.entity.TopScorerEntity

@Database(
    entities = [
        LeagueMetaEntity::class,
        TeamEntity::class,
        StandingEntity::class,
        FixtureEntity::class,
        TopScorerEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SuperLigDatabase : RoomDatabase() {
    abstract fun leagueMetaDao(): LeagueMetaDao
    abstract fun teamDao(): TeamDao
    abstract fun standingDao(): StandingDao
    abstract fun fixtureDao(): FixtureDao
    abstract fun topScorerDao(): TopScorerDao

    companion object {
        private const val DB_NAME = "super_lig_database.db"

        @Volatile
        private var INSTANCE: SuperLigDatabase? = null

        fun getInstance(context: Context): SuperLigDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SuperLigDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
