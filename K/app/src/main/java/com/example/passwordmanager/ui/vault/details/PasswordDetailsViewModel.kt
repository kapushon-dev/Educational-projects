package com.example.passwordmanager.ui.vault.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.annotation.StringRes
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.navigation.AppDestinations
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
    data class Error(@StringRes val messageRes: Int) : PasswordDetailsUiState
    data class Success(val item: PasswordEntry) : PasswordDetailsUiState
}

class PasswordDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    observePassword: ObservePasswordUseCase,
    private val setPasswordMarked: SetPasswordMarkedUseCase
) : ViewModel() {
    private val passwordId: Int = savedStateHandle[
        AppDestinations.PASSWORD_ID_ARGUMENT
    ] ?: INVALID_PASSWORD_ID

    val uiState: StateFlow<PasswordDetailsUiState> = observePassword(passwordId)
        .map<PasswordEntry?, PasswordDetailsUiState> { item ->
            if (item == null) PasswordDetailsUiState.NotFound
            else PasswordDetailsUiState.Success(item)
        }
        .onStart { emit(PasswordDetailsUiState.Loading) }
        .catch {
            emit(PasswordDetailsUiState.Error(R.string.password_details_load_error))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(SUBSCRIPTION_STOP_TIMEOUT_MILLIS),
            PasswordDetailsUiState.Loading
        )

    fun onToggleMarked(marked: Boolean) {
        viewModelScope.launch {
            setPasswordMarked(passwordId, marked)
        }
    }

    private companion object {
        const val INVALID_PASSWORD_ID = -1
        const val SUBSCRIPTION_STOP_TIMEOUT_MILLIS = 5_000L
    }
}
