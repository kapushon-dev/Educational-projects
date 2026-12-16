package com.example.passwordmanager.ui.secondary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.passwordmanager.domain.security.SecondaryCodeRepository

@Composable
fun SecondaryCodeRoute(
    repository: SecondaryCodeRepository,
    onNavigateBack: () -> Unit
) {
    val viewModel: SecondaryCodeViewModel = viewModel(
        factory = remember(repository) { SecondaryCodeViewModelFactory(repository) }
    )
    val state by viewModel.uiState.collectAsState()

    SecondaryCodeScreen(
        state = state,
        onInputChanged = viewModel::onInputChanged,
        onSave = viewModel::saveCode,
        onRemove = viewModel::removeCode,
        onNavigateBack = onNavigateBack
    )
}

private class SecondaryCodeViewModelFactory(
    private val repository: SecondaryCodeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SecondaryCodeViewModel::class.java))
        return SecondaryCodeViewModel(repository) as T
    }
}
