package com.superlig.app.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superlig.app.core.ApiConfig
import com.superlig.app.data.repository.SuperLigRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashViewModel(
    private val repository: SuperLigRepository
) : ViewModel() {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    init {
        startInitialSync()
    }

    private fun startInitialSync() {
        viewModelScope.launch {
            val startMs = System.currentTimeMillis()
            // Maksimum 5 saniyelik zaman aşımı ile veritabanı senkronizasyonu
            withTimeoutOrNull(ApiConfig.SPLASH_SYNC_TIMEOUT_MS) {
                repository.syncIfNeeded(force = false)
            }
            val elapsed = System.currentTimeMillis() - startMs
            val minSplashMs = 650L
            if (elapsed < minSplashMs) {
                delay(minSplashMs - elapsed)
            }
            _isReady.value = true
        }
    }

    class Factory(private val repository: SuperLigRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SplashViewModel(repository) as T
        }
    }
}
