package com.rooted.app.core.di

import android.content.Context
import com.rooted.app.data.preferences.DataStoreSettingsRepository
import com.rooted.app.domain.repository.SettingsRepository

interface AppContainer {
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(context)
    }
}