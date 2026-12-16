package com.example.passwordmanager.ui.generator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.passwordmanager.PasswordManagerApplication

@Composable
fun GeneratorRoute(onNavigateBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as PasswordManagerApplication).container
    val viewModel: GeneratorViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                GeneratorViewModel(
                    generatePassword = container.passwordGenerationUseCase,
                    assessStrength = container.passwordStrengthUseCase
                )
            }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    GeneratorScreen(
        state = state,
        onLengthChange = viewModel::onLengthChange,
        onUppercaseChange = viewModel::onUppercaseChange,
        onLowercaseChange = viewModel::onLowercaseChange,
        onDigitsChange = viewModel::onDigitsChange,
        onSymbolsChange = viewModel::onSymbolsChange,
        onGenerateClick = viewModel::onGenerateClick,
        onNavigateBack = onNavigateBack
    )
}
