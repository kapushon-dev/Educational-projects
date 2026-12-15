package com.example.passwordmanager.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.usecase.ObservePasswordUseCase
import com.example.passwordmanager.domain.usecase.SetPasswordMarkedUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PasswordDetailsUiState {
    data object Loading : PasswordDetailsUiState
    data object NotFound : PasswordDetailsUiState
    data class Error(val message: String) : PasswordDetailsUiState
    data class Success(val item: PasswordEntry) : PasswordDetailsUiState
}

class PasswordDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    observePassword: ObservePasswordUseCase,
    private val setPasswordMarked: SetPasswordMarkedUseCase
) : ViewModel() {
    private val passwordId: Int = savedStateHandle["id"] ?: -1

    val uiState: StateFlow<PasswordDetailsUiState> = observePassword(passwordId)
        .map<PasswordEntry?, PasswordDetailsUiState> { item ->
            if (item == null) PasswordDetailsUiState.NotFound
            else PasswordDetailsUiState.Success(item)
        }
        .onStart { emit(PasswordDetailsUiState.Loading) }
        .catch { error ->
            emit(PasswordDetailsUiState.Error(error.message ?: "Не вдалося завантажити запис"))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            PasswordDetailsUiState.Loading
        )

    fun onToggleMarked(marked: Boolean) {
        viewModelScope.launch {
            setPasswordMarked(passwordId, marked)
        }
    }
}
