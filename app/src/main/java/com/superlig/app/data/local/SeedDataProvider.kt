package com.superlig.app.data.local

import com.superlig.app.core.ApiConfig
import com.superlig.app.core.DateTimeUtils
import com.superlig.app.data.local.entity.FixtureEntity
import com.superlig.app.data.local.entity.LeagueMetaEntity
import com.superlig.app.data.local.entity.StandingEntity
import com.superlig.app.data.local.entity.TeamEntity
import com.superlig.app.data.local.entity.TopScorerEntity
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

data class SeedBundle(
    val meta: LeagueMetaEntity,
    val teams: List<TeamEntity>,
    val standings: List<StandingEntity>,
    val fixtures: List<FixtureEntity>,
    val topScorers: List<TopScorerEntity>
)

/**
 * Veritabanı boşsa ve GOAL_API_KEY henüz girilmemişse, uygulamanın hemen test edilebilmesi
 * için 2026-2027 Türkiye Süper Ligi yapısına (18 takım, 34 hafta, 306 maç) uygun
 * matematiksel olarak tutarlı örnek (seed) veriler üretir.
 */
object SeedDataProvider {

    private data class SeedTeamSpec(
        val id: String,
        val name: String,
        val shortName: String,
        val colorHex: Long,
        val strength: Int
    )

    private val teamSpecs = listOf(
        SeedTeamSpec("sl_gs", "Galatasaray", "GS", 0xFFA90432L, 92),
        SeedTeamSpec("sl_fb", "Fenerbahçe", "FB", 0xFF00205BL, 90),
        SeedTeamSpec("sl_bjk", "Beşiktaş", "BJK", 0xFF1F2937L, 84),
        SeedTeamSpec("sl_ts", "Trabzonspor", "TS", 0xFF7B113AL, 81),
        SeedTeamSpec("sl_sam", "Samsunspor", "SAM", 0xFFD90429L, 78),
        SeedTeamSpec("sl_goz", "Göztepe", "GÖZ", 0xFFD97706L, 76),
        SeedTeamSpec("sl_ibfk", "İstanbul Başakşehir", "BFK", 0xFFEA580CL, 75),
        SeedTeamSpec("sl_eyp", "Eyüpspor", "EYP", 0xFF6D28D9L, 74),
        SeedTeamSpec("sl_koc", "Kocaelispor", "KOC", 0xFF15803DL, 71),
        SeedTeamSpec("sl_kas", "Kasımpaşa", "KAS", 0xFF1D4ED8L, 70),
        SeedTeamSpec("sl_riz", "Çaykur Rizespor", "RİZ", 0xFF047857L, 69),
        SeedTeamSpec("sl_gfk", "Gaziantep FK", "GFK", 0xFFB91C1CL, 68),
        SeedTeamSpec("sl_kon", "Konyaspor", "KON", 0xFF166534L, 68),
        SeedTeamSpec("sl_ant", "Antalyaspor", "ANT", 0xFFDC2626L, 67),
        SeedTeamSpec("sl_ala", "Alanyaspor", "ALA", 0xFFF97316L, 66),
        SeedTeamSpec("sl_kay", "Kayserispor", "KAY", 0xFFCA8A04L, 64),
        SeedTeamSpec("sl_gen", "Gençlerbirliği", "GB", 0xFF991B1BL, 62),
        SeedTeamSpec("sl_fkg", "Fatih Karagümrük", "FKG", 0xFF7F1D1DL, 61)
    )

    fun buildSeedBundle(nowEpochMs: Long = System.currentTimeMillis()): SeedBundle {
        val teams = teamSpecs.map {
            TeamEntity(
                id = it.id,
                name = it.name,
                shortName = it.shortName,
                logoUrl = null,
                badgeColorHex = it.colorHex
            )
        }

        val currentRound = ApiConfig.DEFAULT_CURRENT_ROUND // 13. Hafta
        val fixtures = generate34WeekFixtures(currentRound)
        val standings = computeStandingsFromFixtures(teams, fixtures)
        val topScorers = buildTopScorers()

        val meta = LeagueMetaEntity(
            id = 1,
            leagueId = ApiConfig.LEAGUE_ID,
            leagueName = ApiConfig.DEFAULT_LEAGUE_NAME,
            seasonLabel = ApiConfig.DEFAULT_SEASON_LABEL,
            currentRound = currentRound,
            totalRounds = ApiConfig.DEFAULT_TOTAL_ROUNDS,
            lastSyncEpochMs = nowEpochMs,
            isDemoData = true
        )

        return SeedBundle(
            meta = meta,
            teams = teams,
            standings = standings,
            fixtures = fixtures,
            topScorers = topScorers
        )
    }

    /**
     * 18 takım için standart Berger (circle method) algoritmasıyla 34 haftalık (306 maç)
     * çift devreli fikstür üretir.
     */
    private fun generate34WeekFixtures(currentRound: Int): List<FixtureEntity> {
        val n = teamSpecs.size // 18
        val halfRounds = n - 1 // 17
        val matchesPerRound = n / 2 // 9

        // 2026-2027 sezonu başlangıcı: 7 Ağustos 2026 Cuma
        val seasonStartFriday = LocalDate.of(2026, 8, 7)

        // Her haftanın 9 maçı için Türkiye saatiyle (dayOffset, hour, minute) dağılımı
        val slotOffsets = listOf(
            Triple(0, 20, 0), // Cuma 20:00
            Triple(1, 14, 30), // Cumartesi 14:30
            Triple(1, 17, 0),  // Cumartesi 17:00
            Triple(1, 20, 0),  // Cumartesi 20:00
            Triple(2, 13, 30), // Pazar 13:30
            Triple(2, 16, 0),  // Pazar 16:00
            Triple(2, 19, 0),  // Pazar 19:00
            Triple(2, 19, 0),  // Pazar 19:00
            Triple(3, 20, 0)   // Pazartesi 20:00
        )

        val rotating = teamSpecs.drop(1).toMutableList()
        val fixed = teamSpecs.first()
        val allFixtures = ArrayList<FixtureEntity>(306)

        for (roundIdx in 0 until halfRounds) {
            val firstHalfRound = roundIdx + 1
            val secondHalfRound = roundIdx + 1 + halfRounds

            val pairs = ArrayList<Pair<SeedTeamSpec, SeedTeamSpec>>(matchesPerRound)
            if (roundIdx % 2 == 0) {
                pairs.add(fixed to rotating[0])
            } else {
                pairs.add(rotating[0] to fixed)
            }
            for (i in 1 until matchesPerRound) {
                val t1 = rotating[i]
                val t2 = rotating[rotating.size - i]
                if ((roundIdx + i) % 2 == 0) {
                    pairs.add(t1 to t2)
                } else {
                    pairs.add(t2 to t1)
                }
            }

            // İlk devre (1..17. hafta)
            pairs.forEachIndexed { matchIdx, (home, away) ->
                allFixtures.add(
                    createSeedFixture(
                        round = firstHalfRound,
                        matchIdx = matchIdx,
                        home = home,
                        away = away,
                        baseFriday = seasonStartFriday.plusWeeks(roundIdx.toLong()),
                        slot = slotOffsets[matchIdx],
                        currentRound = currentRound
                    )
                )
            }

            // İkinci devre (18..34. hafta) - 2 hafta devre arası eklenir
            pairs.forEachIndexed { matchIdx, (home, away) ->
                allFixtures.add(
                    createSeedFixture(
                        round = secondHalfRound,
                        matchIdx = matchIdx,
                        home = away,
                        away = home,
                        baseFriday = seasonStartFriday.plusWeeks((roundIdx + halfRounds + 2).toLong()),
                        slot = slotOffsets[matchIdx],
                        currentRound = currentRound
                    )
                )
            }

            // Berger rotasyonu
            val last = rotating.removeAt(rotating.lastIndex)
            rotating.add(0, last)
        }

        return allFixtures.sortedWith(compareBy<FixtureEntity> { it.round }.thenBy { it.kickoffEpochMs })
    }

    private fun createSeedFixture(
        round: Int,
        matchIdx: Int,
        home: SeedTeamSpec,
        away: SeedTeamSpec,
        baseFriday: LocalDate,
        slot: Triple<Int, Int, Int>,
        currentRound: Int
    ): FixtureEntity {
        val matchDate = baseFriday.plusDays(slot.first.toLong())
        val kickoffUtc = DateTimeUtils.turkeyToUtcIso(
            year = matchDate.year,
            month = matchDate.monthValue,
            day = matchDate.dayOfMonth,
            hour = slot.second,
            minute = slot.third
        )
        val kickoffEpochMs = DateTimeUtils.parseUtcToEpochMs(kickoffUtc)

        val status: String
        val homeScore: Int?
        val awayScore: Int?
        val minute: String?

        when {
            round < currentRound -> {
                status = FixtureEntity.STATUS_FINISHED
                val (h, a) = deterministicScore(round, matchIdx, home.strength, away.strength)
                homeScore = h
                awayScore = a
                minute = "MS"
            }
            round == currentRound && matchIdx < 3 -> {
                status = FixtureEntity.STATUS_FINISHED
                val (h, a) = deterministicScore(round, matchIdx, home.strength, away.strength)
                homeScore = h
                awayScore = a
                minute = "MS"
            }
            round == currentRound && matchIdx == 3 -> {
                status = FixtureEntity.STATUS_LIVE
                homeScore = 2
                awayScore = 1
                minute = "67'"
            }
            else -> {
                status = FixtureEntity.STATUS_SCHEDULED
                homeScore = null
                awayScore = null
                minute = null
            }
        }

        return FixtureEntity(
            id = "seed_r${round}_m${matchIdx}_${home.id}_${away.id}",
            round = round,
            kickoffUtc = kickoffUtc,
            kickoffEpochMs = kickoffEpochMs,
            homeTeamId = home.id,
            homeTeamName = home.name,
            homeTeamLogoUrl = null,
            awayTeamId = away.id,
            awayTeamName = away.name,
            awayTeamLogoUrl = null,
            homeScore = homeScore,
            awayScore = awayScore,
            status = status,
            matchMinute = minute
        )
    }

    private fun deterministicScore(
        round: Int,
        matchIdx: Int,
        homeStrength: Int,
        awayStrength: Int
    ): Pair<Int, Int> {
        val hash = abs(round * 37 + matchIdx * 17 + homeStrength * 13 + awayStrength * 7)
        val diff = (homeStrength + 4) - awayStrength
        val baseHome = when {
            diff >= 18 -> 2 + (hash % 3)
            diff >= 8 -> 1 + (hash % 3)
            diff >= -4 -> hash % 3
            else -> hash % 2
        }
        val baseAway = when {
            diff <= -15 -> 2 + ((hash / 3) % 2)
            diff <= -5 -> 1 + ((hash / 3) % 2)
            diff <= 6 -> (hash / 3) % 3
            else -> (hash / 5) % 2
        }
        return baseHome.coerceAtMost(4) to baseAway.coerceAtMost(4)
    }

    private fun computeStandingsFromFixtures(
        teams: List<TeamEntity>,
        fixtures: List<FixtureEntity>
    ): List<StandingEntity> {
        class MutableRow(val team: TeamEntity) {
            var played = 0
            var won = 0
            var drawn = 0
            var lost = 0
            var gf = 0
            var ga = 0
            val formList = mutableListOf<String>()
            val points: Int get() = won * 3 + drawn
            val gd: Int get() = gf - ga
        }

        val map = teams.associate { it.id to MutableRow(it) }

        fixtures
            .filter { it.status == FixtureEntity.STATUS_FINISHED && it.homeScore != null && it.awayScore != null }
            .sortedBy { it.kickoffEpochMs }
            .forEach { f ->
                val h = map[f.homeTeamId] ?: return@forEach
                val a = map[f.awayTeamId] ?: return@forEach
                val hs = f.homeScore!!
                val asScore = f.awayScore!!

                h.played++
                a.played++
                h.gf += hs
                h.ga += asScore
                a.gf += asScore
                a.ga += hs

                when {
                    hs > asScore -> {
                        h.won++
                        a.lost++
                        h.formList.add("G")
                        a.formList.add("M")
                    }
                    hs < asScore -> {
                        a.won++
                        h.lost++
                        h.formList.add("M")
                        a.formList.add("G")
                    }
                    else -> {
                        h.drawn++
                        a.drawn++
                        h.formList.add("B")
                        a.formList.add("B")
                    }
                }
            }

        val sorted = map.values.sortedWith(
            compareByDescending<MutableRow> { it.points }
                .thenByDescending { it.gd }
                .thenByDescending { it.gf }
                .thenBy { it.team.name }
        )

        return sorted.mapIndexed { idx, row ->
            val pos = idx + 1
            StandingEntity(
                teamId = row.team.id,
                position = pos,
                teamName = row.team.name,
                teamLogoUrl = row.team.logoUrl,
                played = row.played,
                won = row.won,
                drawn = row.drawn,
                lost = row.lost,
                goalsFor = row.gf,
                goalsAgainst = row.ga,
                goalDifference = row.gd,
                points = row.points,
                form = row.formList.takeLast(5).joinToString(""),
                zoneType = StandingEntity.inferZone(pos, sorted.size)
            )
        }
    }

    private fun buildTopScorers(): List<TopScorerEntity> = listOf(
        TopScorerEntity("sc_1", 1, "Victor Osimhen", "sl_gs", "Galatasaray", null, 13, 2, 12, 4),
        TopScorerEntity("sc_2", 2, "Youssef En-Nesyri", "sl_fb", "Fenerbahçe", null, 11, 1, 12, 2),
        TopScorerEntity("sc_3", 3, "Ciro Immobile", "sl_bjk", "Beşiktaş", null, 10, 3, 12, 1),
        TopScorerEntity("sc_4", 4, "Simon Banza", "sl_ts", "Trabzonspor", null, 9, 2, 11, 2),
        TopScorerEntity("sc_5", 5, "Krzysztof Piątek", "sl_ibfk", "İstanbul Başakşehir", null, 9, 2, 12, 1),
        TopScorerEntity("sc_6", 6, "Mame Thiam", "sl_eyp", "Eyüpspor", null, 8, 1, 12, 3),
        TopScorerEntity("sc_7", 7, "Rômulo Cardoso", "sl_goz", "Göztepe", null, 8, 1, 12, 4),
        TopScorerEntity("sc_8", 8, "Marius Mouandilmadji", "sl_sam", "Samsunspor", null, 7, 0, 12, 2),
        TopScorerEntity("sc_9", 9, "Barış Alper Yılmaz", "sl_gs", "Galatasaray", null, 7, 0, 12, 5),
        TopScorerEntity("sc_10", 10, "Ali Sowe", "sl_riz", "Çaykur Rizespor", null, 6, 1, 11, 1)
    )
}
