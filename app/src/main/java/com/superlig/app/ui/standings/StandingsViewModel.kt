package com.superlig.app.ui.standings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superlig.app.data.local.entity.StandingEntity
import com.superlig.app.data.repository.SuperLigRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StandingsViewModel(
    repository: SuperLigRepository
) : ViewModel() {

    val standings: StateFlow<List<StandingEntity>> = repository.observeStandings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    class Factory(private val repository: SuperLigRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StandingsViewModel(repository) as T
        }
    }
}
