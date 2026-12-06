package org.setu.returnpoint

import android.app.Application

// Runs once when the app process starts, before any activity, so the data is
// ready even if Android restarts the app on a screen other than the main one.
class MainApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppData.initialize(this)
    }
}
