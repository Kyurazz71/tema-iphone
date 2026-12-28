package com.bima.ios17launcher

import android.app.Application

class IOS17LauncherApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: IOS17LauncherApp
            private set
    }
}
