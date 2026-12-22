package com.superlig.app.data.repository

import androidx.room.withTransaction
import com.superlig.app.core.ApiConfig
import com.superlig.app.core.DateTimeUtils
import com.superlig.app.core.NetworkMonitor
import com.superlig.app.data.local.SeedDataProvider
import com.superlig.app.data.local.SuperLigDatabase
import com.superlig.app.data.local.entity.FixtureEntity
import com.superlig.app.data.local.entity.LeagueMetaEntity
import com.superlig.app.data.local.entity.StandingEntity
import com.superlig.app.data.local.entity.TeamEntity
import com.superlig.app.data.local.entity.TopScorerEntity
import com.superlig.app.data.remote.GoalApiMappers
import com.superlig.app.data.remote.GoalApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Single Source of Truth (Tek Doğruluk Kaynağı) prensibiyle çalışan Repository.
 * Arayüz her zaman Room yerel veritabanından beslenir; ağ istekleri yalnızca
 * veritabanını günceller.
 */
class SuperLigRepository(
    private val database: SuperLigDatabase,
    private val apiService: GoalApiService,
    private val networkMonitor: NetworkMonitor
) {
    private val syncMutex = Mutex()
    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    fun observeLeagueMeta(): Flow<LeagueMetaEntity?> = database.leagueMetaDao().observeMeta()

    fun observeTeams(): Flow<List<TeamEntity>> = database.teamDao().observeAll()

    fun observeStandings(): Flow<List<StandingEntity>> = database.standingDao().observeAll()

    fun observeFixturesByRound(round: Int): Flow<List<FixtureEntity>> =
        database.fixtureDao().observeByRound(round)

    fun observeMaxRound(): Flow<Int?> = database.fixtureDao().observeMaxRound()

    fun observeTopScorers(): Flow<List<TopScorerEntity>> = database.topScorerDao().observeTopTen()

    /**
     * Verileri akıllı kota korumasıyla senkronize eder.
     * - [force] = false: Son başarılı güncellemeden bu yana 15 dk geçmediyse yerel DB ile açılır.
     * - [force] = true: 15 dk kuralını atlayıp anında zorunlu güncelleme yapar.
     * - Çevrimdışı veya API anahtarı eksikse asla çökmez; kayıtlı veriyi veya 2026-2027 seed verisini yükler.
     */
    suspend fun syncIfNeeded(force: Boolean = false): SyncStatus = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val meta = database.leagueMetaDao().getMeta()
            val hasLocalData = database.standingDao().count() > 0 && database.teamDao().count() > 0
            val now = System.currentTimeMillis()

            // 1. API anahtarı girilmemişse güvenli fallback
            if (!ApiConfig.hasValidApiKey()) {
                return@withLock if (hasLocalData && meta != null && !meta.isDemoData) {
                    updateStatus(SyncStatus.OfflineCached())
                } else {
                    if (!hasLocalData) {
                        seedDatabaseIfEmpty(now)
                    }
                    updateStatus(SyncStatus.DemoMode())
                }
            }

            // 2. Kota koruması: zorunlu değilse ve son 15 dk içinde gerçek veri çekildiyse API'yi yorma
            if (!force && hasLocalData && meta != null && !meta.isDemoData) {
                val elapsed = now - meta.lastSyncEpochMs
                if (elapsed in 0 until ApiConfig.SYNC_COOLDOWN_MS) {
                    return@withLock updateStatus(SyncStatus.SkippedCooldown)
                }
            }

            // 3. İnternet yoksa çevrimdışı mod veya ilk açılışta seed
            if (!networkMonitor.isOnline()) {
                return@withLock if (hasLocalData) {
                    if (meta?.isDemoData == true) {
                        updateStatus(SyncStatus.DemoMode("Çevrimdışı mod: Örnek veriler gösteriliyor"))
                    } else {
                        updateStatus(SyncStatus.OfflineCached())
                    }
                } else {
                    seedDatabaseIfEmpty(now)
                    updateStatus(SyncStatus.DemoMode("Çevrimdışı mod: Örnek veriler yüklendi"))
                }
            }

            // 4. GOAL API'den verileri çek ve Room veritabanına yaz
            _syncStatus.value = SyncStatus.Syncing
            return@withLock try {
                fetchAndPersistFromGoalApi(now)
                updateStatus(SyncStatus.Synced)
            } catch (_: Exception) {
                if (hasLocalData) {
                    if (meta?.isDemoData == true) {
                        updateStatus(SyncStatus.DemoMode("API bağlantısı kurulamadı: Demo veriler gösteriliyor"))
                    } else {
                        updateStatus(SyncStatus.ErrorCached("Çevrimdışı mod: Son kayıtlı veriler gösteriliyor"))
                    }
                } else {
                    seedDatabaseIfEmpty(now)
                    updateStatus(SyncStatus.DemoMode("API verisi alınamadı: Demo veriler gösteriliyor"))
                }
            }
        }
    }

    private suspend fun fetchAndPersistFromGoalApi(nowEpochMs: Long) = coroutineScope {
        val leagueId = ApiConfig.LEAGUE_ID

        val leagueDeferred = async {
            runCatching { apiService.getLeague(leagueId) }.getOrNull()?.takeIf { it.isSuccessful }?.body()
        }

        val standingsDeferred = async {
            val primary = runCatching { apiService.getStandings(leagueId) }.getOrNull()
            if (primary != null && primary.isSuccessful && primary.body() != null) {
                primary.body()
            } else {
                runCatching { apiService.getLeagueStandingsFallback(leagueId) }
                    .getOrNull()?.takeIf { it.isSuccessful }?.body()
            }
        }

        val teamsDeferred = async {
            val primary = runCatching { apiService.getTeamsByLeague(leagueId, limit = 100, offset = 0) }.getOrNull()
            if (primary != null && primary.isSuccessful && primary.body() != null) {
                primary.body()
            } else {
                runCatching { apiService.getLeagueTeams(leagueId, limit = 100, offset = 0) }
                    .getOrNull()?.takeIf { it.isSuccessful }?.body()
            }
        }

        val scorersDeferred = async {
            runCatching { apiService.getTopScorers(leagueId, limit = ApiConfig.TOP_SCORERS_LIMIT) }
                .getOrNull()?.takeIf { it.isSuccessful }?.body()
        }

        val leagueJson = leagueDeferred.await()
        val (leagueName, seasonLabel) = GoalApiMappers.parseLeagueSeason(leagueJson)
        val (fromDate, toDate) = DateTimeUtils.currentSeasonDateRange(seasonLabel)

        val fixturesDeferred = async {
            fetchAllSeasonFixtures(leagueId, fromDate, toDate)
        }

        val standingsJson = standingsDeferred.await()
        val teamsJson = teamsDeferred.await()
        val scorersJson = scorersDeferred.await()
        val rawFixtures = fixturesDeferred.await()

        val fetchedTeams = GoalApiMappers.parseTeams(teamsJson)
        val logoById = fetchedTeams.associate { it.id to it.logoUrl }
        val logoByName = fetchedTeams.associate { it.name.lowercase() to it.logoUrl }

        val standings = GoalApiMappers.parseStandings(standingsJson, logoById, logoByName)
        val activeTeams = GoalApiMappers.extractActiveTeams(standings, fetchedTeams)
        val fixtures = GoalApiMappers.parseFixtures(rawFixtures, logoById, logoByName)
        val topScorers = GoalApiMappers.parseTopScorers(scorersJson, logoById, logoByName)

        // En az bir ana veri grubu başarılı dönmediyse (ör. 401/403/boş yanıt) hata fırlat ki mevcut önbellek korunabilsin
        if (standings.isEmpty() && fixtures.isEmpty() && activeTeams.isEmpty()) {
            throw IllegalStateException("GOAL API yanıtı boş veya yetkisiz")
        }

        val (currentRound, totalRounds) = GoalApiMappers.inferCurrentAndTotalRounds(fixtures)

        database.withTransaction {
            if (activeTeams.isNotEmpty()) database.teamDao().replaceAll(activeTeams)
            if (standings.isNotEmpty()) database.standingDao().replaceAll(standings)
            if (fixtures.isNotEmpty()) database.fixtureDao().replaceAll(fixtures)
            if (topScorers.isNotEmpty()) database.topScorerDao().replaceAll(topScorers)

            database.leagueMetaDao().upsert(
                LeagueMetaEntity(
                    id = 1,
                    leagueId = leagueId,
                    leagueName = leagueName,
                    seasonLabel = seasonLabel,
                    currentRound = currentRound,
                    totalRounds = totalRounds.coerceAtLeast(1),
                    lastSyncEpochMs = nowEpochMs,
                    isDemoData = false
                )
            )
        }
    }

    /**
     * Aktif sezonun fikstür ve sonuçlarını sayfalayarak (limit=100) toplar.
     * Kota dostu olması için en fazla 5 sayfa (500 maç; Süper Lig sezonu 306 maçtır) çeker.
     */
    private suspend fun fetchAllSeasonFixtures(
        leagueId: String,
        fromDate: String,
        toDate: String
    ): List<JsonObject> {
        val collected = mutableListOf<JsonObject>()
        val pageSize = 100
        val maxPages = 5

        // Önce /leagues/{id}/fixtures uç noktasını sayfala
        for (page in 0 until maxPages) {
            val response = runCatching {
                apiService.getLeagueFixtures(
                    leagueId = leagueId,
                    from = fromDate,
                    to = toDate,
                    limit = pageSize,
                    offset = page * pageSize
                )
            }.getOrNull() ?: break

            if (!response.isSuccessful) break
            val body: JsonElement = response.body() ?: break
            val items = GoalApiMappers.extractDataArray(body)
            collected.addAll(items)

            if (!GoalApiMappers.hasMorePages(body, items.size, pageSize) || items.isEmpty()) {
                break
            }
        }

        // Eğer geçmiş maçlar ayrı /results uç noktasında tutuluyorsa onları da birleştir
        for (page in 0 until 4) {
            val response = runCatching {
                apiService.getLeagueResults(
                    leagueId = leagueId,
                    from = fromDate,
                    to = toDate,
                    limit = pageSize,
                    offset = page * pageSize
                )
            }.getOrNull() ?: break

            if (!response.isSuccessful) break
            val body: JsonElement = response.body() ?: break
            val items = GoalApiMappers.extractDataArray(body)
            collected.addAll(items)

            if (!GoalApiMappers.hasMorePages(body, items.size, pageSize) || items.isEmpty()) {
                break
            }
        }

        return collected
    }

    private suspend fun seedDatabaseIfEmpty(nowEpochMs: Long) {
        val bundle = SeedDataProvider.buildSeedBundle(nowEpochMs)
        database.withTransaction {
            database.teamDao().replaceAll(bundle.teams)
            database.standingDao().replaceAll(bundle.standings)
            database.fixtureDao().replaceAll(bundle.fixtures)
            database.topScorerDao().replaceAll(bundle.topScorers)
            database.leagueMetaDao().upsert(bundle.meta)
        }
    }

    private fun updateStatus(status: SyncStatus): SyncStatus {
        _syncStatus.value = status
        return status
    }
}
