package com.example.passwordmanager.presentation.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.passwordmanager.PasswordManagerApplication

@Composable
fun PasswordListRoute(
    onPasswordClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as PasswordManagerApplication).container
    val viewModel: PasswordListViewModel = viewModel(
        factory = viewModelFactory {
            initializer { PasswordListViewModel(container.observePasswords) }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PasswordListScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::onRetry,
        onPasswordClick = onPasswordClick,
        onAddClick = onAddClick,
        onSettingsClick = onSettingsClick
    )
}
