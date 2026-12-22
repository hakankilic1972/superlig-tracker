package com.superlig.app

import android.app.Application
import android.content.Context
import com.superlig.app.core.NetworkMonitor
import com.superlig.app.data.local.SuperLigDatabase
import com.superlig.app.data.remote.NetworkModule
import com.superlig.app.data.repository.SuperLigRepository
import com.superlig.app.worker.DailySyncWorker

class AppContainer(context: Context) {
    private val database: SuperLigDatabase by lazy { SuperLigDatabase.getInstance(context) }
    private val apiService by lazy { NetworkModule.createGoalApiService() }
    private val networkMonitor by lazy { NetworkMonitor(context) }

    val repository: SuperLigRepository by lazy {
        SuperLigRepository(
            database = database,
            apiService = apiService,
            networkMonitor = networkMonitor
        )
    }
}

class SuperLigApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DailySyncWorker.schedule(this)
    }
}
