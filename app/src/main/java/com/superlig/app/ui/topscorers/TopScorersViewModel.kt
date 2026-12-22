package com.superlig.app.ui.topscorers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superlig.app.data.local.entity.TopScorerEntity
import com.superlig.app.data.repository.SuperLigRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TopScorersViewModel(
    repository: SuperLigRepository
) : ViewModel() {

    val topScorers: StateFlow<List<TopScorerEntity>> = repository.observeTopScorers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    class Factory(private val repository: SuperLigRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TopScorersViewModel(repository) as T
        }
    }
}
