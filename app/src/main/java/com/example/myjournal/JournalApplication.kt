package com.example.myjournal

import android.app.Application
import com.example.myjournal.security.AppLockSessionManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class JournalApplication : Application() {

    @Inject
    lateinit var appLockSessionManager: AppLockSessionManager

    override fun onCreate() {
        super.onCreate()
        appLockSessionManager.start()
    }
}
