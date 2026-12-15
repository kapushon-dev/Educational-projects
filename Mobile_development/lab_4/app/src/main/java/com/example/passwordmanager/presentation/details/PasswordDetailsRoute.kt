package com.example.passwordmanager.presentation.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.passwordmanager.PasswordManagerApplication

@Composable
fun PasswordDetailsRoute(onNavigateBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as PasswordManagerApplication).container
    val viewModel: PasswordDetailsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                PasswordDetailsViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    observePassword = container.observePassword,
                    setPasswordMarked = container.setPasswordMarked
                )
            }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PasswordDetailsScreen(
        state = state,
        onToggleMarked = viewModel::onToggleMarked,
        onNavigateBack = onNavigateBack
    )
}
