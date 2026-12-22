package com.superlig.app.data.remote

import com.superlig.app.core.ApiConfig
import com.superlig.app.core.DateTimeUtils
import com.superlig.app.data.local.entity.FixtureEntity
import com.superlig.app.data.local.entity.StandingEntity
import com.superlig.app.data.local.entity.TeamEntity
import com.superlig.app.data.local.entity.TopScorerEntity
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlin.math.abs

/**
 * GOAL API'nin farklı uç noktalarındaki olası alan adı varyasyonlarını
 * güvenli biçimde Room varlıklarına dönüştüren esnek dönüştürücüler.
 */
object GoalApiMappers {

    private val paletteColors = listOf(
        0xFFD90429L, 0xFF1B263BL, 0xFF047857L, 0xFF1D4ED8L,
        0xFFD97706L, 0xFF7B113AL, 0xFF6D28D9L, 0xFF0F766EL,
        0xFFB91C1CL, 0xFF15803DL
    )

    fun extractDataArray(root: JsonElement?): List<JsonObject> {
        if (root == null || root is JsonNull) return emptyList()
        return when (root) {
            is JsonArray -> root.mapNotNull { it as? JsonObject }
            is JsonObject -> {
                val data = root["data"]
                when (data) {
                    is JsonArray -> data.mapNotNull { it as? JsonObject }
                    is JsonObject -> {
                        val nested = data["standings"] ?: data["rows"] ?: data["items"]
                            ?: data["fixtures"] ?: data["teams"] ?: data["topScorers"]
                        (nested as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
                    }
                    else -> emptyList()
                }
            }
            else -> emptyList()
        }
    }

    fun extractDataObject(root: JsonElement?): JsonObject? {
        val obj = root as? JsonObject ?: return null
        return (obj["data"] as? JsonObject) ?: obj
    }

    fun hasMorePages(root: JsonElement?, fetchedCount: Int, limit: Int): Boolean {
        val obj = root as? JsonObject ?: return false
        val pagination = obj["pagination"] as? JsonObject
        if (pagination != null) {
            val hasMore = (pagination["hasMore"] as? JsonPrimitive)?.booleanOrNull
            if (hasMore != null) return hasMore
            val total = (pagination["total"] as? JsonPrimitive)?.intOrNull
            val offset = (pagination["offset"] as? JsonPrimitive)?.intOrNull ?: 0
            if (total != null) return (offset + fetchedCount) < total
        }
        return fetchedCount >= limit
    }

    fun parseLeagueSeason(root: JsonElement?): Pair<String, String> {
        val obj = extractDataObject(root)
        val leagueName = obj.str("name", "leagueName") ?: ApiConfig.DEFAULT_LEAGUE_NAME
        val rawSeason = obj.str("season", "currentSeason", "leagueSeason")
            ?: obj.obj("seasons")?.let { seasons ->
                val toYear = seasons.str("to")?.toIntOrNull()
                if (toYear != null) "${toYear - 1} - $toYear" else null
            }
        val seasonLabel = DateTimeUtils.formatSeasonLabel(rawSeason)
        return leagueName to seasonLabel
    }

    fun parseTeams(root: JsonElement?): List<TeamEntity> {
        return extractDataArray(root).mapNotNull { obj ->
            val name = obj.str("name", "teamName", "shortName")?.trim() ?: return@mapNotNull null
            val id = obj.str("id", "teamId", "apiId", "teamKey") ?: stableId("team", name)
            val shortName = obj.str("shortName", "code", "tla") ?: buildShortName(name)
            val logo = obj.str("logo", "logoUrl", "badge", "teamBadge", "crest", "imageUrl")
            TeamEntity(
                id = id,
                name = name,
                shortName = shortName,
                logoUrl = logo?.takeIf { it.startsWith("http") },
                badgeColorHex = colorForName(name)
            )
        }.distinctBy { it.id }
    }

    fun parseStandings(
        root: JsonElement?,
        teamLogoById: Map<String, String?> = emptyMap(),
        teamLogoByName: Map<String, String?> = emptyMap()
    ): List<StandingEntity> {
        val rawRows = extractDataArray(root)
        val total = rawRows.size.coerceAtLeast(18)

        val mapped = rawRows.mapIndexedNotNull { index, obj ->
            val teamObj = obj.obj("team")
            val teamName = teamObj.str("name", "teamName")
                ?: obj.str("teamName", "name", "team_name")
                ?: return@mapIndexedNotNull null
            val teamId = teamObj.str("id", "teamId", "apiId")
                ?: obj.str("teamId", "teamKey", "id")
                ?: stableId("team", teamName)
            val logoUrl = (teamObj.str("logo", "logoUrl", "badge", "teamBadge", "crest")
                ?: obj.str("teamLogo", "teamBadge", "logo", "logoUrl")
                ?: teamLogoById[teamId]
                ?: teamLogoByName[teamName.lowercase()])
                ?.takeIf { it.startsWith("http") }

            val position = obj.intVal(
                "position", "rank", "overallLeaguePosition", "overall_league_position"
            ) ?: (index + 1)
            val played = obj.intVal(
                "played", "matchesPlayed", "overallLeaguePayed", "overall_league_payed", "mp"
            ) ?: 0
            val won = obj.intVal(
                "won", "wins", "overallLeagueW", "overall_league_W"
            ) ?: 0
            val drawn = obj.intVal(
                "drawn", "draws", "overallLeagueD", "overall_league_D"
            ) ?: 0
            val lost = obj.intVal(
                "lost", "losses", "overallLeagueL", "overall_league_L"
            ) ?: 0
            val goalsFor = obj.intVal(
                "goalsFor", "goalsScored", "overallLeagueGF", "overall_league_GF", "gf"
            ) ?: 0
            val goalsAgainst = obj.intVal(
                "goalsAgainst", "goalsConceded", "overallLeagueGA", "overall_league_GA", "ga"
            ) ?: 0
            val goalDiff = obj.intVal(
                "goalDifference", "goalDiff", "gd"
            ) ?: (goalsFor - goalsAgainst)
            val points = obj.intVal(
                "points", "pts", "overallLeaguePTS", "overall_league_PTS"
            ) ?: (won * 3 + drawn)

            val form = extractForm(obj["form"])
            val rawZone = obj.str("zone", "zoneType", "promotion", "description")?.lowercase().orEmpty()
            val zoneType = when {
                rawZone.contains("champions") -> StandingEntity.ZONE_CHAMPIONS_LEAGUE
                rawZone.contains("europa") || rawZone.contains("conference") -> StandingEntity.ZONE_EUROPE
                rawZone.contains("relegation") -> StandingEntity.ZONE_RELEGATION
                else -> StandingEntity.inferZone(position, total)
            }

            StandingEntity(
                teamId = teamId,
                position = position,
                teamName = teamName,
                teamLogoUrl = logoUrl,
                played = played,
                won = won,
                drawn = drawn,
                lost = lost,
                goalsFor = goalsFor,
                goalsAgainst = goalsAgainst,
                goalDifference = goalDiff,
                points = points,
                form = form,
                zoneType = zoneType
            )
        }

        return mapped.sortedBy { it.position }
    }

    /**
     * Puan durumundan güncel aktif takımları (ör. 18 Süper Lig takımı) çıkarır ve
     * /teams yanıtındaki arma/kısa ad bilgileriyle zenginleştirir.
     */
    fun extractActiveTeams(
        standings: List<StandingEntity>,
        allFetchedTeams: List<TeamEntity>
    ): List<TeamEntity> {
        if (standings.isEmpty()) return allFetchedTeams

        val fetchedById = allFetchedTeams.associateBy { it.id }
        val fetchedByName = allFetchedTeams.associateBy { it.name.lowercase() }

        return standings.map { row ->
            val extra = fetchedById[row.teamId] ?: fetchedByName[row.teamName.lowercase()]
            TeamEntity(
                id = row.teamId,
                name = row.teamName,
                shortName = extra?.shortName?.takeIf { it.isNotBlank() } ?: buildShortName(row.teamName),
                logoUrl = row.teamLogoUrl ?: extra?.logoUrl,
                badgeColorHex = extra?.badgeColorHex ?: colorForName(row.teamName)
            )
        }.distinctBy { it.id }
    }

    fun parseFixtures(
        rawObjects: List<JsonObject>,
        teamLogoById: Map<String, String?> = emptyMap(),
        teamLogoByName: Map<String, String?> = emptyMap()
    ): List<FixtureEntity> {
        val prelim = rawObjects.mapNotNull { obj ->
            val homeObj = obj.obj("homeTeam")
            val awayObj = obj.obj("awayTeam")

            val homeName = homeObj.str("name", "teamName")
                ?: obj.str("homeTeamName", "matchHometeamName", "match_hometeam_name")
                ?: return@mapNotNull null
            val awayName = awayObj.str("name", "teamName")
                ?: obj.str("awayTeamName", "matchAwayteamName", "match_awayteam_name")
                ?: return@mapNotNull null

            val homeId = homeObj.str("id", "teamId")
                ?: obj.str("homeTeamId", "matchHometeamId")
                ?: stableId("team", homeName)
            val awayId = awayObj.str("id", "teamId")
                ?: obj.str("awayTeamId", "matchAwayteamId")
                ?: stableId("team", awayName)

            val kickoffUtc = obj.str("kickoffUtc", "kickoff_utc", "utcDate", "matchDate", "date")
                ?: combineDateAndTime(obj.str("matchDate"), obj.str("matchTime"))
                ?: ""
            val kickoffEpochMs = DateTimeUtils.parseUtcToEpochMs(kickoffUtc)

            val id = obj.str("id", "fixtureId", "matchId", "matchApiId")
                ?: stableId("fix", "${homeId}_${awayId}_$kickoffUtc")

            val homeLogo = (homeObj.str("logo", "logoUrl", "badge", "teamBadge")
                ?: obj.str("homeTeamLogo", "homeTeamBadge", "teamHomeBadge")
                ?: teamLogoById[homeId]
                ?: teamLogoByName[homeName.lowercase()])
                ?.takeIf { it.startsWith("http") }

            val awayLogo = (awayObj.str("logo", "logoUrl", "badge", "teamBadge")
                ?: obj.str("awayTeamLogo", "awayTeamBadge", "teamAwayBadge")
                ?: teamLogoById[awayId]
                ?: teamLogoByName[awayName.lowercase()])
                ?.takeIf { it.startsWith("http") }

            val rawStatus = obj.str("matchStatus", "status", "match_status")?.uppercase().orEmpty()
            val matchPeriod = obj.str("matchPeriod", "match_period")?.uppercase().orEmpty()
            val normalizedStatus = normalizeMatchStatus(rawStatus, matchPeriod)

            val homeScore = obj.intVal("homeScore", "homeTeamScore", "matchHometeamScore", "match_hometeam_score")
            val awayScore = obj.intVal("awayScore", "awayTeamScore", "matchAwayteamScore", "match_awayteam_score")

            val finalStatus = if (normalizedStatus == FixtureEntity.STATUS_SCHEDULED && homeScore != null && awayScore != null && kickoffEpochMs > 0L && kickoffEpochMs < System.currentTimeMillis() - 7_200_000L) {
                FixtureEntity.STATUS_FINISHED
            } else {
                normalizedStatus
            }

            val minute = obj.str("matchMinute", "minute")?.takeIf { it.isNotBlank() }
                ?: obj.intVal("matchElapsed")?.let { "$it'" }

            val parsedRound = parseRoundNumber(
                obj.str("matchRound", "round", "roundName", "matchweek", "week", "stage")
                    ?: obj.intVal("round", "matchRound", "matchweek", "week")?.toString()
            )

            FixtureEntity(
                id = id,
                round = parsedRound ?: 0,
                kickoffUtc = kickoffUtc,
                kickoffEpochMs = kickoffEpochMs,
                homeTeamId = homeId,
                homeTeamName = homeName,
                homeTeamLogoUrl = homeLogo,
                awayTeamId = awayId,
                awayTeamName = awayName,
                awayTeamLogoUrl = awayLogo,
                homeScore = if (finalStatus == FixtureEntity.STATUS_SCHEDULED) null else homeScore,
                awayScore = if (finalStatus == FixtureEntity.STATUS_SCHEDULED) null else awayScore,
                status = finalStatus,
                matchMinute = minute
            )
        }.distinctBy { it.id }

        if (prelim.isEmpty()) return emptyList()

        // Eğer API yanıtında hafta numarası hiç yoksa, tarih sırasına göre 9'lu maç haftalarına böl.
        val needsRoundInference = prelim.count { it.round > 0 } < (prelim.size / 2)
        return if (needsRoundInference) {
            prelim
                .sortedBy { it.kickoffEpochMs }
                .mapIndexed { idx, fixture ->
                    val inferredRound = (idx / 9) + 1
                    fixture.copy(round = if (fixture.round > 0) fixture.round else inferredRound)
                }
        } else {
            prelim.map { if (it.round <= 0) it.copy(round = 1) else it }
        }
    }

    fun parseTopScorers(
        root: JsonElement?,
        teamLogoById: Map<String, String?> = emptyMap(),
        teamLogoByName: Map<String, String?> = emptyMap()
    ): List<TopScorerEntity> {
        return extractDataArray(root)
            .mapIndexedNotNull { idx, obj ->
                val playerObj = obj.obj("player")
                val teamObj = obj.obj("team")

                val playerName = playerObj.str("name", "playerName", "fullName")
                    ?: obj.str("playerName", "player_name", "name")
                    ?: return@mapIndexedNotNull null

                val teamName = teamObj.str("name", "teamName")
                    ?: obj.str("teamName", "team_name")
                    ?: "Bilinmiyor"
                val teamId = teamObj.str("id", "teamId")
                    ?: obj.str("teamId", "teamKey")
                    ?: stableId("team", teamName)
                val teamLogo = (teamObj.str("logo", "logoUrl", "badge", "teamBadge")
                    ?: obj.str("teamLogo", "teamBadge")
                    ?: teamLogoById[teamId]
                    ?: teamLogoByName[teamName.lowercase()])
                    ?.takeIf { it.startsWith("http") }

                val goals = obj.intVal("goals", "playerGoals", "totalGoals", "scored") ?: 0
                val penalties = obj.intVal("penalties", "penaltyGoals", "penaltiesScored")
                val matches = obj.intVal("matchesPlayed", "appearances", "played", "matchPlayed", "matches")
                val assists = obj.intVal("assists", "playerAssists")
                val rank = obj.intVal("rank", "position", "playerPlace") ?: (idx + 1)
                val id = playerObj.str("id", "playerId")
                    ?: obj.str("playerId", "id")
                    ?: stableId("scorer", "${playerName}_$teamName")

                TopScorerEntity(
                    id = id,
                    rank = rank,
                    playerName = playerName,
                    teamId = teamId,
                    teamName = teamName,
                    teamLogoUrl = teamLogo,
                    goals = goals,
                    penalties = penalties,
                    matchesPlayed = matches,
                    assists = assists
                )
            }
            .sortedWith(compareByDescending<TopScorerEntity> { it.goals }.thenBy { it.rank })
            .take(ApiConfig.TOP_SCORERS_LIMIT)
            .mapIndexed { idx, item -> item.copy(rank = idx + 1) }
    }

    fun inferCurrentAndTotalRounds(fixtures: List<FixtureEntity>): Pair<Int, Int> {
        if (fixtures.isEmpty()) {
            return ApiConfig.DEFAULT_CURRENT_ROUND to ApiConfig.DEFAULT_TOTAL_ROUNDS
        }
        val maxRound = fixtures.maxOf { it.round }.coerceAtLeast(1)

        // 1. Canlı maç varsa o hafta aktif haftadır
        val liveRound = fixtures.firstOrNull { it.status == FixtureEntity.STATUS_LIVE }?.round
        if (liveRound != null) return liveRound to maxRound

        // 2. Oynanmamış (SCHEDULED) maçların bulunduğu en erken hafta aktif haftadır
        val nextScheduledRound = fixtures
            .filter { it.status == FixtureEntity.STATUS_SCHEDULED }
            .minOfOrNull { it.round }
        if (nextScheduledRound != null) return nextScheduledRound to maxRound

        // 3. Tüm maçlar bitmişse son oynanan hafta
        val lastFinishedRound = fixtures
            .filter { it.status == FixtureEntity.STATUS_FINISHED }
            .maxOfOrNull { it.round }
            ?: maxRound
        return lastFinishedRound to maxRound
    }

    private fun normalizeMatchStatus(rawStatus: String, matchPeriod: String): String {
        return when {
            rawStatus in setOf("LIVE", "IN_PLAY", "HALF_TIME", "HT", "1H", "2H", "ET") ||
                matchPeriod in setOf("FIRST_HALF", "HALF_TIME", "SECOND_HALF", "EXTRA_TIME", "PENALTIES") ->
                FixtureEntity.STATUS_LIVE
            rawStatus in setOf("FINISHED", "FT", "AFTER_ET", "AFTER_PEN", "AET", "PEN", "AWARDED") ||
                matchPeriod == "FINISHED" ->
                FixtureEntity.STATUS_FINISHED
            rawStatus in setOf("POSTPONED", "CANCELLED", "ABANDONED", "SUSPENDED") ->
                FixtureEntity.STATUS_POSTPONED
            else -> FixtureEntity.STATUS_SCHEDULED
        }
    }

    private fun parseRoundNumber(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val match = Regex("""\d+""").find(raw) ?: return null
        val num = match.value.toIntOrNull() ?: return null
        return num.takeIf { it in 1..60 }
    }

    private fun extractForm(element: JsonElement?): String {
        return when (element) {
            is JsonArray -> element.mapNotNull { (it as? JsonPrimitive)?.content }
                .takeLast(5)
                .joinToString("") { mapFormChar(it) }
            is JsonPrimitive -> element.content.replace(",", "").replace(" ", "")
                .takeLast(5)
                .map { mapFormChar(it.toString()) }
                .joinToString("")
            else -> ""
        }
    }

    private fun mapFormChar(c: String): String = when (c.uppercase()) {
        "W", "G" -> "G"
        "D", "B" -> "B"
        "L", "M" -> "M"
        else -> ""
    }

    private fun combineDateAndTime(date: String?, time: String?): String? {
        if (date.isNullOrBlank()) return null
        val t = time?.takeIf { it.isNotBlank() } ?: "16:00"
        return "${date.trim()}T${t.trim()}:00Z"
    }

    fun buildShortName(name: String): String {
        val cleaned = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            cleaned.isEmpty() -> "SL"
            cleaned.size == 1 -> cleaned[0].take(3).uppercase()
            else -> cleaned.take(3).map { it.first().uppercaseChar() }.joinToString("")
        }
    }

    fun colorForName(name: String): Long {
        return paletteColors[abs(name.hashCode()) % paletteColors.size]
    }

    private fun stableId(prefix: String, raw: String): String {
        val slug = raw.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        return "${prefix}_${slug.ifBlank { abs(raw.hashCode()).toString() }}"
    }

    private fun JsonObject?.obj(key: String): JsonObject? {
        return this?.get(key) as? JsonObject
    }

    private fun JsonObject?.str(vararg keys: String): String? {
        if (this == null) return null
        for (key in keys) {
            val el = this[key]
            if (el is JsonPrimitive && el !is JsonNull) {
                val value = el.content.trim()
                if (value.isNotEmpty() && value != "null") return value
            }
        }
        return null
    }

    private fun JsonObject?.intVal(vararg keys: String): Int? {
        if (this == null) return null
        for (key in keys) {
            val el = this[key]
            if (el is JsonPrimitive && el !is JsonNull) {
                el.intOrNull?.let { return it }
                el.content.trim().toIntOrNull()?.let { return it }
            }
        }
        return null
    }
}
