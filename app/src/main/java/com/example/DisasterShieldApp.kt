package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.DisasterShieldRepository

class DisasterShieldApp : Application() {
    lateinit var repository: DisasterShieldRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getInstance(this)
        val prefsRepo = UserPreferencesRepository(this)
        repository = DisasterShieldRepository(this, database, prefsRepo)
    }
}
