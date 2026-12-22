package com.superlig.app.ui.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superlig.app.core.TurkishSorting
import com.superlig.app.data.local.entity.TeamEntity
import com.superlig.app.data.repository.SuperLigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TeamsUiState(
    val searchQuery: String = "",
    val teams: List<TeamEntity> = emptyList(),
    val totalCount: Int = 0
)

class TeamsViewModel(
    repository: SuperLigRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<TeamsUiState> = combine(
        repository.observeTeams(),
        _searchQuery
    ) { teams, query ->
        val sortedTeams = teams.sortedWith { a, b ->
            TurkishSorting.compareTurkish(a.name, b.name)
        }
        val normalizedQuery = TurkishSorting.normalizeForSearch(query)
        val filtered = if (normalizedQuery.isEmpty()) {
            sortedTeams
        } else {
            sortedTeams.filter { team ->
                TurkishSorting.normalizeForSearch(team.name).contains(normalizedQuery) ||
                    TurkishSorting.normalizeForSearch(team.shortName).contains(normalizedQuery)
            }
        }
        TeamsUiState(
            searchQuery = query,
            teams = filtered,
            totalCount = sortedTeams.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TeamsUiState()
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    class Factory(private val repository: SuperLigRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeamsViewModel(repository) as T
        }
    }
}
