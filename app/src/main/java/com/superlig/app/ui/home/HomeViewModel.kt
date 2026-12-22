package com.superlig.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superlig.app.core.ApiConfig
import com.superlig.app.core.DateTimeUtils
import com.superlig.app.data.repository.SuperLigRepository
import com.superlig.app.data.repository.SyncStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val leagueName: String = ApiConfig.DEFAULT_LEAGUE_NAME,
    val seasonDisplay: String = "${ApiConfig.DEFAULT_SEASON_LABEL} Sezonu",
    val lastSyncDisplay: String = "Henüz güncellenmedi",
    val currentRound: Int = ApiConfig.DEFAULT_CURRENT_ROUND,
    val isDemoData: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.Idle,
    val isRefreshing: Boolean = false
)

class HomeViewModel(
    private val repository: SuperLigRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeLeagueMeta(),
        repository.syncStatus
    ) { meta, status ->
        val season = meta?.seasonLabel?.takeIf { it.isNotBlank() } ?: ApiConfig.DEFAULT_SEASON_LABEL
        HomeUiState(
            leagueName = meta?.leagueName?.takeIf { it.isNotBlank() } ?: ApiConfig.DEFAULT_LEAGUE_NAME,
            seasonDisplay = "$season Sezonu",
            lastSyncDisplay = DateTimeUtils.formatLastSyncTr(meta?.lastSyncEpochMs ?: 0L),
            currentRound = meta?.currentRound ?: ApiConfig.DEFAULT_CURRENT_ROUND,
            isDemoData = meta?.isDemoData ?: false,
            syncStatus = status,
            isRefreshing = status is SyncStatus.Syncing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    /**
     * Ana ekrandaki Yenile düğmesi: 15 dakika kuralını atlayıp zorunlu güncelleme yapar.
     */
    fun onForceRefresh() {
        viewModelScope.launch {
            repository.syncIfNeeded(force = true)
        }
    }

    class Factory(private val repository: SuperLigRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
