package com.rooted.app

import android.app.Application
import com.rooted.app.core.di.AppContainer
import com.rooted.app.core.di.DefaultAppContainer

class RootedApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}