package com.superlig.app.ui.fixtures

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superlig.app.core.ApiConfig
import com.superlig.app.data.local.entity.FixtureEntity
import com.superlig.app.data.repository.SuperLigRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FixturesUiState(
    val selectedRound: Int = ApiConfig.DEFAULT_CURRENT_ROUND,
    val totalRounds: Int = ApiConfig.DEFAULT_TOTAL_ROUNDS,
    val activeRound: Int = ApiConfig.DEFAULT_CURRENT_ROUND,
    val jumpInput: String = "",
    val jumpError: String? = null,
    val fixtures: List<FixtureEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class FixturesViewModel(
    private val repository: SuperLigRepository
) : ViewModel() {

    private val _selectedRound = MutableStateFlow(ApiConfig.DEFAULT_CURRENT_ROUND)
    private val _jumpInput = MutableStateFlow("")
    private val _jumpError = MutableStateFlow<String?>(null)

    private val fixturesForRound = _selectedRound.flatMapLatest { round ->
        repository.observeFixturesByRound(round)
    }

    val uiState: StateFlow<FixturesUiState> = combine(
        repository.observeLeagueMeta(),
        repository.observeMaxRound(),
        _selectedRound,
        _jumpInput,
        _jumpError,
        fixturesForRound
    ) { values ->
        val meta = values[0] as? com.superlig.app.data.local.entity.LeagueMetaEntity
        val maxRoundInDb = values[1] as? Int
        val selected = values[2] as Int
        val input = values[3] as String
        val error = values[4] as String?
        @Suppress("UNCHECKED_CAST")
        val fixtures = values[5] as List<FixtureEntity>

        val total = (maxRoundInDb ?: meta?.totalRounds ?: ApiConfig.DEFAULT_TOTAL_ROUNDS)
            .coerceAtLeast(1)
        val active = (meta?.currentRound ?: ApiConfig.DEFAULT_CURRENT_ROUND)
            .coerceIn(1, total)

        FixturesUiState(
            selectedRound = selected.coerceIn(1, total),
            totalRounds = total,
            activeRound = active,
            jumpInput = input,
            jumpError = error,
            fixtures = fixtures
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FixturesUiState()
    )

    init {
        // Sayfa açıldığında otomatik olarak ligin aktif haftasını seç
        viewModelScope.launch {
            val meta = repository.observeLeagueMeta().filterNotNull().first()
            _selectedRound.value = meta.currentRound.coerceAtLeast(1)
        }
    }

    fun onPreviousRound() {
        val current = _selectedRound.value
        if (current > 1) {
            _selectedRound.value = current - 1
            _jumpError.value = null
        }
    }

    fun onNextRound() {
        val total = uiState.value.totalRounds
        val current = _selectedRound.value
        if (current < total) {
            _selectedRound.value = current + 1
            _jumpError.value = null
        }
    }

    fun onJumpInputChanged(raw: String) {
        // Yalnızca sayısal karakterleri kabul et (en fazla 2 hane)
        val digitsOnly = raw.filter { it.isDigit() }.take(2)
        _jumpInput.value = digitsOnly
        if (_jumpError.value != null) {
            _jumpError.value = null
        }
    }

    fun onJumpToRound() {
        val total = uiState.value.totalRounds
        val parsed = _jumpInput.value.toIntOrNull()
        if (parsed == null || parsed < 1 || parsed > total) {
            _jumpError.value = "Lütfen 1 ile $total arasında geçerli bir hafta girin."
            return
        }
        _selectedRound.value = parsed
        _jumpInput.value = ""
        _jumpError.value = null
    }

    class Factory(private val repository: SuperLigRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FixturesViewModel(repository) as T
        }
    }
}
