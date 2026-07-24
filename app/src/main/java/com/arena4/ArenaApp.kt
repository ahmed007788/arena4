package com.arena4

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ArenaApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
