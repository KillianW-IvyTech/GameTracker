package com.example.mobilecourseproject

import android.app.Application
import com.example.mobilecourseproject.data.GameRepository
import com.example.mobilecourseproject.data.SettingsRepository

/** runs when the app starts, before any activity, to load saved data. */
class GameTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GameRepository.init(this)
        SettingsRepository.init(this)
    }
}
