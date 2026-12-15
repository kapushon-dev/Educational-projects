package com.example.passwordmanager.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val error: String? = null,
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
            _uiState.update { it.copy(isSaving = true, error = null) }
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
            } catch (error: IllegalArgumentException) {
                _uiState.update {
                    it.copy(error = error.message ?: "Перевірте введені дані")
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private inline fun updateForm(crossinline update: AddPasswordUiState.() -> AddPasswordUiState) {
        _uiState.update { it.update().copy(error = null) }
    }
}
