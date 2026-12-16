package com.example.passwordmanager.ui.vault.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.annotation.StringRes
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

sealed interface PasswordListUiState {
    data object Loading : PasswordListUiState
    data class Error(@StringRes val messageRes: Int) : PasswordListUiState
    data class Success(
        val items: List<PasswordEntry>,
        val query: String
    ) : PasswordListUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class PasswordListViewModel(
    observePasswords: ObservePasswordsUseCase
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val retryRequests = MutableStateFlow(INITIAL_RETRY_COUNT)

    private val passwordLoadState = retryRequests.flatMapLatest {
        observePasswords()
            .map<List<PasswordEntry>, PasswordLoadState> { PasswordLoadState.Success(it) }
            .onStart { emit(PasswordLoadState.Loading) }
            .catch {
                emit(PasswordLoadState.Error(R.string.password_list_load_error))
            }
    }

    val uiState: StateFlow<PasswordListUiState> = combine(
        passwordLoadState,
        query
    ) { loadState, text ->
        when (loadState) {
            PasswordLoadState.Loading -> PasswordListUiState.Loading
            is PasswordLoadState.Error -> PasswordListUiState.Error(loadState.messageRes)
            is PasswordLoadState.Success -> {
                val normalizedQuery = text.trim()
                val filteredItems = loadState.items.filter { password ->
                    normalizedQuery.isEmpty() ||
                        password.serviceName.contains(normalizedQuery, ignoreCase = true) ||
                        password.username.contains(normalizedQuery, ignoreCase = true) ||
                        password.category.contains(normalizedQuery, ignoreCase = true)
                }
                PasswordListUiState.Success(filteredItems, text)
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(SUBSCRIPTION_STOP_TIMEOUT_MILLIS),
        PasswordListUiState.Loading
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onRetry() {
        retryRequests.update { it + RETRY_REQUEST_INCREMENT }
    }

    private companion object {
        const val INITIAL_RETRY_COUNT = 0
        const val RETRY_REQUEST_INCREMENT = 1
        const val SUBSCRIPTION_STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private sealed interface PasswordLoadState {
    data object Loading : PasswordLoadState
    data class Error(@StringRes val messageRes: Int) : PasswordLoadState
    data class Success(val items: List<PasswordEntry>) : PasswordLoadState
}
