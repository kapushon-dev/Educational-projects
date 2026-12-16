package com.example.passwordmanager

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.passwordmanager.PasswordManagerApplication
import com.example.passwordmanager.ui.components.CyberBackdrop
import com.example.passwordmanager.ui.navigation.AppNavigation
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

class MainActivity : FragmentActivity() {
    private val appContainer
        get() = (application as PasswordManagerApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Забороняє знімки екрана та показ вмісту в списку нещодавніх застосунків.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        requestNotificationPermissionIfNeeded()
        setContent {
            PasswordManagerTheme {
                CyberBackdrop {
                    AppNavigation(appContainer)
                }
            }
        }
    }

    override fun onStop() {
        // Поворот екрана перестворює Activity, але не повинен блокувати сховище.
        if (!isChangingConfigurations) {
            appContainer.lockVault()
        }
        super.onStop()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    private companion object {
        const val NOTIFICATION_PERMISSION_REQUEST_CODE = 4101
    }
}
