package com.arisman.nangdia

import android.app.Application
import com.arisman.nangdia.util.CrashHandler
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PilemApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)
    }
}
