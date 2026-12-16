package com.example.passwordmanager

import android.app.Application
import com.example.passwordmanager.app.di.AppContainer

class PasswordManagerApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        container.scheduleRotationReminder()
    }
}
