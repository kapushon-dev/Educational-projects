package com.example.passwordmanager.ui.security

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.passwordmanager.domain.security.VaultAccessRepository

@Composable
fun SettingsRoute(
    repository: VaultAccessRepository,
    isOwnerSession: Boolean,
    onGeneratorClick: () -> Unit,
    onRotationClick: () -> Unit,
    onSecondaryCodeClick: () -> Unit,
    onLockClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val activity = LocalContext.current as FragmentActivity
    val authenticator = remember(activity) { BiometricPromptAuthenticator(activity) }
    val viewModel: SecuritySettingsViewModel = viewModel(
        factory = remember(repository) { SecuritySettingsViewModelFactory(repository) }
    )
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel, authenticator) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.updateBiometricAvailability(authenticator.getAvailability())
                viewModel.refreshAvailability()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        viewModel.updateBiometricAvailability(authenticator.getAvailability())
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(viewModel, authenticator) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SecuritySettingsEffect.AuthenticateBiometricSetup -> {
                    val availability = authenticator.getAvailability()
                    viewModel.updateBiometricAvailability(availability)
                    if (availability == BiometricAvailability.AVAILABLE) {
                        authenticator.authenticate(
                            cipher = effect.cipher,
                            onSuccess = viewModel::onBiometricSetupAuthenticated,
                            onCancelled = viewModel::onBiometricSetupCancelled,
                            onError = { error ->
                                viewModel.onBiometricSetupError(error)
                                viewModel.updateBiometricAvailability(authenticator.getAvailability())
                            }
                        )
                    } else {
                        viewModel.onBiometricSetupBlocked(availability)
                    }
                }
            }
        }
    }

    SettingsScreen(
        securityState = state,
        isOwnerSession = isOwnerSession,
        onEnableBiometricClick = viewModel::requestEnableBiometricUnlock,
        onDisableBiometricClick = viewModel::disableBiometricUnlock,
        onGeneratorClick = onGeneratorClick,
        onRotationClick = onRotationClick,
        onSecondaryCodeClick = onSecondaryCodeClick,
        onLockClick = onLockClick,
        onNavigateBack = onNavigateBack
    )
}

private class SecuritySettingsViewModelFactory(
    private val repository: VaultAccessRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SecuritySettingsViewModel::class.java))
        return SecuritySettingsViewModel(repository) as T
    }
}
