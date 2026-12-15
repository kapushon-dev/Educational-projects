package com.example.passwordmanager.presentation.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.passwordmanager.PasswordManagerApplication

@Composable
fun AddPasswordRoute(
    onSaved: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as PasswordManagerApplication).container
    val viewModel: AddPasswordViewModel = viewModel(
        factory = viewModelFactory {
            initializer { AddPasswordViewModel(container.addPassword) }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.saved.collect { onSaved() }
    }

    AddPasswordScreen(
        state = state,
        onServiceNameChange = viewModel::onServiceNameChange,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onWebsiteChange = viewModel::onWebsiteChange,
        onCategoryChange = viewModel::onCategoryChange,
        onNotesChange = viewModel::onNotesChange,
        onSaveClick = viewModel::onSaveClick,
        onNavigateBack = onNavigateBack
    )
}
