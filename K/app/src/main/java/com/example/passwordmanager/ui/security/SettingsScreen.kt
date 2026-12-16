package com.example.passwordmanager.ui.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.InfoRow
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.SecondaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.theme.UiDimensions

@Composable
fun SettingsScreen(
    securityState: SecuritySettingsUiState,
    isOwnerSession: Boolean,
    onEnableBiometricClick: () -> Unit,
    onDisableBiometricClick: () -> Unit,
    onGeneratorClick: () -> Unit,
    onRotationClick: () -> Unit,
    onSecondaryCodeClick: () -> Unit,
    onLockClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_title),
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
        ) {
            LocalProfileCard(biometricEnabled = securityState.isBiometricConfigured)
            if (isOwnerSession) {
                BiometricSecurityCard(
                    state = securityState,
                    onEnableClick = onEnableBiometricClick,
                    onDisableClick = onDisableBiometricClick
                )
            } else {
                Text(
                    text = stringResource(R.string.settings_restricted_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = stringResource(R.string.settings_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.settings_section_tools),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = AppTheme.spacing.m)
            )
            SecondaryButton(
                text = stringResource(R.string.settings_generator),
                onClick = onGeneratorClick,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = stringResource(R.string.settings_rotation),
                onClick = onRotationClick,
                modifier = Modifier.fillMaxWidth()
            )
            if (isOwnerSession) {
                SecondaryButton(
                    text = stringResource(R.string.settings_secondary_code),
                    onClick = onSecondaryCodeClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            PrimaryButton(
                text = stringResource(R.string.settings_lock),
                onClick = onLockClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppTheme.spacing.m)
            )
        }
    }
}

@Composable
private fun LocalProfileCard(
    biometricEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = UiDimensions.cardBorderWidth,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.m)
        ) {
            Text(
                text = stringResource(R.string.settings_profile_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatarShape = MaterialTheme.shapes.medium
                Image(
                    painter = painterResource(R.drawable.ic_cyber_face),
                    contentDescription = stringResource(R.string.settings_profile_face_description),
                    modifier = Modifier
                        .size(UiDimensions.profileAvatarSize)
                        .clip(avatarShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, avatarShape)
                        .border(
                            width = UiDimensions.cardBorderWidth,
                            color = MaterialTheme.colorScheme.outline,
                            shape = avatarShape
                        )
                        .padding(AppTheme.spacing.s)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
                ) {
                    Text(
                        text = stringResource(R.string.settings_profile_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.settings_profile_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier.padding(AppTheme.spacing.m),
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
                ) {
                    InfoRow(
                        label = stringResource(R.string.settings_profile_storage_label),
                        value = stringResource(R.string.settings_profile_storage_value)
                    )
                    InfoRow(
                        label = stringResource(R.string.settings_profile_encryption_label),
                        value = stringResource(R.string.settings_profile_encryption_value)
                    )
                    InfoRow(
                        label = stringResource(R.string.settings_profile_access_label),
                        value = stringResource(
                            if (biometricEnabled) {
                                R.string.settings_profile_access_value
                            } else {
                                R.string.settings_profile_access_value_passphrase
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BiometricSecurityCard(
    state: SecuritySettingsUiState,
    onEnableClick: () -> Unit,
    onDisableClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = UiDimensions.cardBorderWidth,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
        ) {
            Text(
                text = stringResource(R.string.settings_biometric_section_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(
                    if (state.isBiometricConfigured) {
                        R.string.settings_biometric_status_enabled
                    } else {
                        R.string.settings_biometric_status_disabled
                    }
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (state.biometricAvailability != BiometricAvailability.AVAILABLE) {
                Text(
                    text = stringResource(state.biometricAvailability.statusMessageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.statusMessage?.let { message ->
                Text(
                    text = stringResource(message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            state.errorMessage?.let { message ->
                Text(
                    text = stringResource(message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            when {
                state.isProcessing -> {
                    Text(
                        text = stringResource(R.string.settings_biometric_processing),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                state.isBiometricConfigured -> {
                    SecondaryButton(
                        text = stringResource(R.string.settings_biometric_disable),
                        onClick = onDisableClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                state.biometricAvailability == BiometricAvailability.AVAILABLE -> {
                    PrimaryButton(
                        text = stringResource(R.string.settings_biometric_enable),
                        onClick = onEnableClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(name = "Налаштування", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    PasswordManagerTheme {
        SettingsScreen(
            securityState = SecuritySettingsUiState(
                isLoading = false,
                isBiometricConfigured = true,
                biometricAvailability = BiometricAvailability.AVAILABLE
            ),
            isOwnerSession = true,
            onEnableBiometricClick = {},
            onDisableBiometricClick = {},
            onGeneratorClick = {},
            onRotationClick = {},
            onSecondaryCodeClick = {},
            onLockClick = {},
            onNavigateBack = {}
        )
    }
}
