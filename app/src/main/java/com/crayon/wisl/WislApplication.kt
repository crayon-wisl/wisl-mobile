package com.crayon.wisl

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WislApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}