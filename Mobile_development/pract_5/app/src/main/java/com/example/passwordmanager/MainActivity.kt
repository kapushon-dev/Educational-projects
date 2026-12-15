package com.example.passwordmanager

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.passwordmanager.data.remote.mapper.toDomain
import com.example.passwordmanager.data.remote.safeRemoteCall
import com.example.passwordmanager.presentation.navigation.AppNavigation
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (BuildConfig.DEBUG) {
            // Видалити в Лаб5.
            lifecycleScope.launch {
                val container = (application as PasswordManagerApplication).container
                safeRemoteCall {
                    container.passwordRemoteDataSource.fetchPasswords().map { it.toDomain() }
                }.onSuccess { passwords ->
                    val first = passwords.firstOrNull()?.let {
                        "PasswordEntry(id=${it.id}, password=${it.maskedPassword()})"
                    }
                    Log.d("RemoteCheck", "Отримано ${passwords.size}, перший після мапінгу: $first")
                }.onFailure { error ->
                    Log.e("RemoteCheck", "Помилка: ${error::class.simpleName}", error)
                }
            }
        }
        setContent {
            PasswordManagerTheme {
                AppNavigation()
            }
        }
    }
}

