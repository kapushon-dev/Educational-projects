package com.example.passwordmanager

import android.app.Application
import com.example.passwordmanager.di.AppContainer

class PasswordManagerApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
