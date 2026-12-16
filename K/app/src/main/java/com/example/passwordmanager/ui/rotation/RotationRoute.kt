package com.example.passwordmanager.ui.rotation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.passwordmanager.PasswordManagerApplication

@Composable
fun RotationRoute(onNavigateBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as PasswordManagerApplication).container
    val viewModel: RotationViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                RotationViewModel(
                    rotationRepository = container.rotationRepository,
                    observePasswords = container.observePasswords,
                    evaluateRotation = container.evaluateRotation,
                    updateRotationPolicy = container.updateRotationPolicy,
                    rotatePassword = container.rotatePassword,
                    siteRegistry = container.rotationSiteRegistry
                )
            }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    RotationScreen(
        state = state,
        onIntervalChange = viewModel::onIntervalChange,
        onRemindersChange = viewModel::onRemindersChange,
        onSavePolicyClick = viewModel::onSavePolicyClick,
        onRotateClick = viewModel::onRotateClick,
        onNavigateBack = onNavigateBack
    )
}
