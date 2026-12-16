package com.example.passwordmanager.ui.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.TextActionButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@Composable
fun VaultAccessScreen(
    state: VaultAccessUiState,
    onCreateVault: (String, String) -> Unit,
    onUnlock: (String) -> Unit,
    onPassphraseInputChanged: () -> Unit,
    onBiometricUnlock: () -> Unit
) {
    var passphrase by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val isSetup = !state.isConfigured

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(
                    if (isSetup) R.string.vault_setup_title
                    else R.string.vault_unlock_title
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                return@Column
            }

            VaultLockIndicator(status = state.unlockStatus)
            Spacer(modifier = Modifier.height(AppTheme.spacing.m))

            Text(
                text = stringResource(
                    if (isSetup) R.string.vault_setup_description
                    else R.string.vault_unlock_description
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(AppTheme.spacing.m))

            AppTextField(
                value = passphrase,
                onValueChange = { value ->
                    passphrase = value
                    onPassphraseInputChanged()
                },
                label = stringResource(R.string.vault_passphrase_label),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !state.isProcessing,
                modifier = Modifier.fillMaxWidth()
            )

            if (isSetup) {
                Spacer(modifier = Modifier.height(AppTheme.spacing.s))
                AppTextField(
                    value = confirmation,
                    onValueChange = { value ->
                        confirmation = value
                        onPassphraseInputChanged()
                    },
                    label = stringResource(R.string.vault_passphrase_confirmation_label),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !state.isProcessing,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.errorMessage?.let { errorMessage ->
                Spacer(modifier = Modifier.height(AppTheme.spacing.s))
                Text(
                    text = stringResource(errorMessage),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(AppTheme.spacing.m))
            PrimaryButton(
                text = stringResource(
                    if (isSetup) R.string.vault_action_create
                    else R.string.vault_action_unlock
                ),
                onClick = {
                    if (isSetup) {
                        onCreateVault(passphrase, confirmation)
                        confirmation = ""
                    } else {
                        onUnlock(passphrase)
                    }
                    passphrase = ""
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isProcessing
            )

            if (!isSetup) {
                Spacer(modifier = Modifier.height(AppTheme.spacing.s))
                BiometricUnlockSection(
                    state = state,
                    onBiometricUnlock = onBiometricUnlock
                )
            }
        }
    }
}

@Composable
private fun BiometricUnlockSection(
    state: VaultAccessUiState,
    onBiometricUnlock: () -> Unit
) {
    when {
        state.hasBiometricUnlock &&
            state.biometricAvailability == BiometricAvailability.AVAILABLE -> {
            TextActionButton(
                text = stringResource(R.string.vault_action_biometric),
                onClick = onBiometricUnlock,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isProcessing
            )
        }
        state.hasBiometricUnlock -> {
            Text(
                text = stringResource(state.biometricAvailability.statusMessageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        state.biometricAvailability == BiometricAvailability.AVAILABLE -> {
            Text(
                text = stringResource(R.string.vault_biometric_not_enabled_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Розблокування сховища", showBackground = true)
@Composable
private fun VaultAccessScreenPreview() {
    PasswordManagerTheme {
        VaultAccessScreen(
            state = VaultAccessUiState(
                isLoading = false,
                isConfigured = true,
                hasBiometricUnlock = true,
                biometricAvailability = BiometricAvailability.AVAILABLE
            ),
            onCreateVault = { _, _ -> },
            onUnlock = {},
            onPassphraseInputChanged = {},
            onBiometricUnlock = {}
        )
    }
}

@Preview(name = "Створення сховища", showBackground = true)
@Composable
private fun VaultSetupScreenPreview() {
    PasswordManagerTheme {
        VaultAccessScreen(
            state = VaultAccessUiState(isLoading = false, isConfigured = false),
            onCreateVault = { _, _ -> },
            onUnlock = {},
            onPassphraseInputChanged = {},
            onBiometricUnlock = {}
        )
    }
}
