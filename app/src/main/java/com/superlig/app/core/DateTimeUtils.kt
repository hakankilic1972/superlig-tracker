package com.superlig.app.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * GOAL API'den gelen UTC (kickoffUtc) zamanlarını otomatik olarak
 * Türkiye saatine (Europe/Istanbul, UTC+3) çevirir ve Türkçe biçimlendirir.
 */
object DateTimeUtils {
    val TR_LOCALE: Locale = Locale("tr", "TR")
    val ISTANBUL_ZONE: ZoneId = ZoneId.of("Europe/Istanbul")

    private val shortMonths = arrayOf(
        "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )

    private val shortDays = arrayOf(
        "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"
    )

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", TR_LOCALE)

    /**
     * ISO-8601 UTC stringini (ör. "2026-11-29T16:00:00.000Z") milisaniyeye çevirir.
     */
    fun parseUtcToEpochMs(utcString: String?): Long {
        if (utcString.isNullOrBlank()) return 0L
        val trimmed = utcString.trim()
        return runCatching { Instant.parse(trimmed).toEpochMilli() }
            .recoverCatching { OffsetDateTime.parse(trimmed).toInstant().toEpochMilli() }
            .recoverCatching {
                LocalDateTime.parse(trimmed.replace(" ", "T"))
                    .atZone(ZoneId.of("UTC"))
                    .toInstant()
                    .toEpochMilli()
            }
            .getOrDefault(0L)
    }

    /**
     * Maç kartları için Türkiye saatine çevrilmiş format: "29 Kas Paz · 19:00"
     */
    fun formatMatchDateTimeTr(kickoffEpochMs: Long, fallbackUtc: String? = null): String {
        val epoch = if (kickoffEpochMs > 0L) kickoffEpochMs else parseUtcToEpochMs(fallbackUtc)
        if (epoch <= 0L) return "Tarih bekleniyor"

        val zdt = Instant.ofEpochMilli(epoch).atZone(ISTANBUL_ZONE)
        val day = zdt.dayOfMonth
        val month = shortMonths[zdt.monthValue - 1]
        val weekday = shortDays[zdt.dayOfWeek.value - 1]
        val time = zdt.format(timeFormatter)
        return "$day $month $weekday · $time"
    }

    /**
     * Sadece Türkiye başlama saati: "19:00"
     */
    fun formatMatchTimeOnlyTr(kickoffEpochMs: Long, fallbackUtc: String? = null): String {
        val epoch = if (kickoffEpochMs > 0L) kickoffEpochMs else parseUtcToEpochMs(fallbackUtc)
        if (epoch <= 0L) return "vs"
        val zdt = Instant.ofEpochMilli(epoch).atZone(ISTANBUL_ZONE)
        return zdt.format(timeFormatter)
    }

    /**
     * Ana ekran "Son güncelleme" bilgisi: "04 Ara 2026 · 21:05"
     */
    fun formatLastSyncTr(epochMs: Long): String {
        if (epochMs <= 0L) return "Henüz güncellenmedi"
        val zdt = Instant.ofEpochMilli(epochMs).atZone(ISTANBUL_ZONE)
        val day = zdt.dayOfMonth.toString().padStart(2, '0')
        val month = shortMonths[zdt.monthValue - 1]
        val year = zdt.year
        val time = zdt.format(timeFormatter)
        return "$day $month $year · $time"
    }

    /**
     * Aktif sezon için API fikstür tarih aralığını (from, to) YYYY-MM-DD biçiminde üretir.
     * Örneğin 2026-2027 sezonu için ("2026-07-15", "2027-06-30").
     */
    fun currentSeasonDateRange(seasonLabel: String? = null): Pair<String, String> {
        val yearRegex = Regex("""(20\d{2})""")
        val foundYears = seasonLabel?.let { yearRegex.findAll(it).map { m -> m.value.toInt() }.toList() }.orEmpty()
        if (foundYears.size >= 2) {
            return "${foundYears[0]}-07-01" to "${foundYears[1]}-06-30"
        }
        val now = LocalDate.now(ISTANBUL_ZONE)
        val startYear = if (now.monthValue >= 7) now.year else now.year - 1
        return "$startYear-07-01" to "${startYear + 1}-06-30"
    }

    fun formatSeasonLabel(rawSeason: String?): String {
        if (rawSeason.isNullOrBlank()) return ApiConfig.DEFAULT_SEASON_LABEL
        val years = Regex("""20\d{2}""").findAll(rawSeason).map { it.value }.toList()
        return when {
            years.size >= 2 -> "${years[0]} - ${years[1]}"
            years.size == 1 -> {
                val y = years[0].toInt()
                "$y - ${y + 1}"
            }
            else -> rawSeason.trim()
        }
    }

    fun turkeyToUtcIso(year: Int, month: Int, day: Int, hour: Int, minute: Int): String {
        val zdt = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ISTANBUL_ZONE)
        return zdt.toInstant().toString()
    }
}
