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
fun VaultAccessRoute(
    repository: VaultAccessRepository,
    onUnlocked: () -> Unit
) {
    val activity = LocalContext.current as FragmentActivity
    val authenticator = remember(activity) { BiometricPromptAuthenticator(activity) }
    val viewModel: VaultAccessViewModel = viewModel(
        factory = remember(repository) { VaultAccessViewModelFactory(repository) }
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
                is VaultAccessEffect.Authenticate -> {
                    val availability = authenticator.getAvailability()
                    viewModel.updateBiometricAvailability(availability)
                    if (availability == BiometricAvailability.AVAILABLE) {
                        authenticator.authenticate(
                            cipher = effect.cipher,
                            onSuccess = { cipher ->
                                viewModel.onBiometricAuthenticated(cipher, effect.purpose)
                            },
                            onCancelled = {
                                viewModel.onBiometricCancelled(effect.purpose)
                            },
                            onError = { error ->
                                viewModel.onBiometricError(error, effect.purpose)
                                viewModel.updateBiometricAvailability(authenticator.getAvailability())
                            }
                        )
                    } else {
                        viewModel.onBiometricBlocked(availability, effect.purpose)
                    }
                }

                VaultAccessEffect.Unlocked -> onUnlocked()
            }
        }
    }

    VaultAccessScreen(
        state = state,
        onCreateVault = { passphrase, confirmation ->
            viewModel.createVault(
                passphrase = passphrase,
                confirmation = confirmation,
                biometricAvailable =
                    state.biometricAvailability == BiometricAvailability.AVAILABLE
            )
        },
        onUnlock = viewModel::unlockWithPassphrase,
        onPassphraseInputChanged = viewModel::onPassphraseInputChanged,
        onBiometricUnlock = viewModel::requestBiometricUnlock
    )
}

private class VaultAccessViewModelFactory(
    private val repository: VaultAccessRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(VaultAccessViewModel::class.java))
        return VaultAccessViewModel(repository) as T
    }
}
