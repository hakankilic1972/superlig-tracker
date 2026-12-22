package com.superlig.app.core

import com.superlig.app.BuildConfig

/**
 * GOAL API ve uygulama genelindeki temel yapılandırma sabitleri.
 * İleride farklı bir lig veya yeni sezon parametrelerine geçiş için tek merkezdir.
 */
object ApiConfig {
    const val BASE_URL = "https://api.goal-api.com/v1/"

    /** Türkiye Süper Ligi GOAL API kimliği */
    const val LEAGUE_ID = "cmr77dw0q00eprx06rqew3m48"

    /** Açılışta API kotasını korumak için minimum bekleme süresi (15 dakika) */
    const val SYNC_COOLDOWN_MS = 15L * 60L * 1000L

    /** Açılış ekranında (Splash) senkronizasyon için maksimum bekleme süresi (5 saniye) */
    const val SPLASH_SYNC_TIMEOUT_MS = 5_000L

    /** Gol krallığı istek limiti */
    const val TOP_SCORERS_LIMIT = 10

    /** Varsayılan sezon ve hafta bilgileri */
    const val DEFAULT_SEASON_LABEL = "2026 - 2027"
    const val DEFAULT_LEAGUE_NAME = "Türkiye Süper Ligi"
    const val DEFAULT_TOTAL_ROUNDS = 34
    const val DEFAULT_CURRENT_ROUND = 13

    private const val PLACEHOLDER_KEY = "BURAYA_ANAHTARINIZI_YAZIN"

    val apiKey: String
        get() = BuildConfig.GOAL_API_KEY.trim()

    fun hasValidApiKey(): Boolean {
        val key = apiKey
        return key.isNotBlank() && !key.equals(PLACEHOLDER_KEY, ignoreCase = true)
    }
}
