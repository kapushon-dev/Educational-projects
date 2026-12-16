package com.example.passwordmanager.ui.vault.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.usecase.AddPasswordValidationError
import com.example.passwordmanager.domain.usecase.AddPasswordValidationException
import com.example.passwordmanager.domain.usecase.AddPasswordUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddPasswordUiState(
    val serviceName: String = "",
    val username: String = "",
    val password: String = "",
    val website: String = "",
    val category: String = "",
    val notes: String = "",
    val errorMessageRes: Int? = null,
    val isSaving: Boolean = false
)

class AddPasswordViewModel(
    private val addPassword: AddPasswordUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddPasswordUiState())
    val uiState: StateFlow<AddPasswordUiState> = _uiState.asStateFlow()

    private val savedEvents = Channel<Unit>(Channel.BUFFERED)
    val saved = savedEvents.receiveAsFlow()

    fun onServiceNameChange(value: String) = updateForm { copy(serviceName = value) }
    fun onUsernameChange(value: String) = updateForm { copy(username = value) }
    fun onPasswordChange(value: String) = updateForm { copy(password = value) }
    fun onWebsiteChange(value: String) = updateForm { copy(website = value) }
    fun onCategoryChange(value: String) = updateForm { copy(category = value) }
    fun onNotesChange(value: String) = updateForm { copy(notes = value) }

    fun onSaveClick() {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessageRes = null) }
            try {
                val state = _uiState.value
                addPassword(
                    serviceName = state.serviceName,
                    username = state.username,
                    password = state.password,
                    website = state.website,
                    category = state.category,
                    notes = state.notes
                )
                savedEvents.send(Unit)
            } catch (error: AddPasswordValidationException) {
                _uiState.update {
                    it.copy(errorMessageRes = error.toStringResource())
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private inline fun updateForm(crossinline update: AddPasswordUiState.() -> AddPasswordUiState) {
        _uiState.update { it.update().copy(errorMessageRes = null) }
    }

    private fun AddPasswordValidationException.toStringResource(): Int =
        when (reason) {
            AddPasswordValidationError.SERVICE_NAME -> R.string.password_add_service_error
            AddPasswordValidationError.USERNAME -> R.string.password_add_username_error
            AddPasswordValidationError.PASSWORD -> R.string.password_add_password_error
        }
}
