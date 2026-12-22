package com.superlig.app.data.repository

/**
 * Veri senkronizasyonunun sonucunu ve arayüzde gösterilecek bilgi çubuğu durumunu temsil eder.
 */
sealed class SyncStatus {
    data object Idle : SyncStatus()
    data object Syncing : SyncStatus()
    data object Synced : SyncStatus()
    data object SkippedCooldown : SyncStatus()
    data class OfflineCached(
        val message: String = "Çevrimdışı mod: Son kayıtlı veriler gösteriliyor"
    ) : SyncStatus()

    data class DemoMode(
        val message: String = "Demo veriler gösteriliyor (API anahtarı bekleniyor)"
    ) : SyncStatus()

    data class ErrorCached(
        val message: String = "Çevrimdışı mod: Son kayıtlı veriler gösteriliyor"
    ) : SyncStatus()
}
