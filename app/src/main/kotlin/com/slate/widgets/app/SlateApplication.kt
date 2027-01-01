package com.slate.widgets.app

import android.app.Application
import com.slate.widgets.data.SlateAiClient
import com.slate.widgets.data.SlateDatabase
import com.slate.widgets.data.SlatePreferencesStore
import com.slate.widgets.data.SlateSecretVault
import com.slate.widgets.services.SlateDataSyncWorker

class SlateApplication : Application() {
    lateinit var database: SlateDatabase
        private set
    lateinit var preferencesStore: SlatePreferencesStore
        private set
    lateinit var secretVault: SlateSecretVault
        private set
    val aiClient = SlateAiClient()

    override fun onCreate() {
        super.onCreate()
        database = SlateDatabase.getInstance(this)
        preferencesStore = SlatePreferencesStore(this)
        secretVault = SlateSecretVault(this)
        SlateDataSyncWorker.schedule(this, 15L)
    }
}
