package com.example.passwordmanager.ui.rotation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.rotation.PasswordRotationState
import com.example.passwordmanager.domain.rotation.RotationConstants
import com.example.passwordmanager.domain.rotation.RotationStatus
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.SecondaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.util.UiDateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RotationScreen(
    state: RotationUiState,
    onIntervalChange: (String) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onSavePolicyClick: () -> Unit,
    onRotateClick: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.rotation_title),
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
            Text(
                text = stringResource(R.string.rotation_description),
                style = MaterialTheme.typography.bodyLarge
            )
            PolicySection(
                state = state,
                onIntervalChange = onIntervalChange,
                onRemindersChange = onRemindersChange,
                onSavePolicyClick = onSavePolicyClick
            )
            Text(
                text = stringResource(R.string.rotation_status_section),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = AppTheme.spacing.m)
            )
            if (!state.isLoading) {
                if (state.statuses.isEmpty()) {
                    Text(
                        text = stringResource(R.string.rotation_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.statuses.forEach { status ->
                        RotationStatusCard(
                            state = status,
                            isAutomatic = status.entryId in state.automaticEntryIds,
                            isRotating = state.isRotating,
                            onRotateClick = { onRotateClick(status.entryId) }
                        )
                    }
                }
            }
            ManualRotationSection()
        }
    }
}

@Composable
private fun PolicySection(
    state: RotationUiState,
    onIntervalChange: (String) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onSavePolicyClick: () -> Unit
) {
    Text(
        text = stringResource(R.string.rotation_policy_section),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = AppTheme.spacing.m)
    )
    AppTextField(
        value = state.intervalInput,
        onValueChange = onIntervalChange,
        label = stringResource(R.string.rotation_interval_label),
        supportingText = stringResource(R.string.rotation_interval_hint),
        keyboardType = KeyboardType.Number,
        singleLine = true,
        enabled = !state.isSaving,
        modifier = Modifier.fillMaxWidth()
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !state.isSaving) {
                onRemindersChange(!state.remindersEnabled)
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
    ) {
        Checkbox(
            checked = state.remindersEnabled,
            onCheckedChange = onRemindersChange,
            enabled = !state.isSaving
        )
        Text(
            text = stringResource(R.string.rotation_reminders_label),
            style = MaterialTheme.typography.bodyLarge
        )
    }
    PrimaryButton(
        text = stringResource(R.string.rotation_save_policy),
        onClick = onSavePolicyClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isSaving
    )
    state.errorRes?.let { errorRes ->
        Text(
            text = stringResource(errorRes),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
    state.messageRes?.let { messageRes ->
        Text(
            text = stringResource(messageRes),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun RotationStatusCard(
    state: PasswordRotationState,
    isAutomatic: Boolean,
    isRotating: Boolean,
    onRotateClick: () -> Unit
) {
    val statusColor = when (state.status) {
        RotationStatus.CURRENT -> MaterialTheme.colorScheme.primary
        RotationStatus.DUE_SOON -> MaterialTheme.colorScheme.tertiary
        RotationStatus.OVERDUE -> MaterialTheme.colorScheme.error
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
        ) {
            Text(
                text = state.serviceName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = state.username,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = statusText(state),
                style = MaterialTheme.typography.labelLarge,
                color = statusColor
            )
            Text(
                text = stringResource(
                    R.string.rotation_last_changed,
                    formatDate(state.lastChangedAtMillis)
                ),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = stringResource(
                    R.string.rotation_expires_at,
                    formatDate(state.expiresAtMillis)
                ),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = stringResource(
                    if (isAutomatic) {
                        R.string.rotation_automatic_badge
                    } else {
                        R.string.rotation_manual_only_badge
                    }
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isAutomatic) {
                SecondaryButton(
                    text = stringResource(R.string.rotation_rotate_automatic),
                    onClick = onRotateClick,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isRotating
                )
            }
        }
    }
}

@Composable
private fun ManualRotationSection() {
    Text(
        text = stringResource(R.string.rotation_manual_section),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = AppTheme.spacing.m)
    )
    Text(
        text = stringResource(R.string.rotation_manual_instruction),
        style = MaterialTheme.typography.bodyMedium
    )
    Text(
        text = stringResource(R.string.rotation_automatic_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun statusText(state: PasswordRotationState): String = when (state.status) {
    RotationStatus.CURRENT -> stringResource(R.string.rotation_status_current)
    RotationStatus.DUE_SOON -> stringResource(
        R.string.rotation_status_due_soon,
        state.daysUntilExpiry
    )
    RotationStatus.OVERDUE -> stringResource(R.string.rotation_status_overdue)
}

@Composable
private fun formatDate(millis: Long): String =
    UiDateFormatter.formatDateTime(millis) ?: stringResource(R.string.date_not_specified)

@Preview(name = "Ротація — стан записів", showBackground = true)
@Composable
private fun RotationScreenPreview() {
    val previewState = PasswordRotationState(
        entryId = PREVIEW_ENTRY_ID,
        serviceName = stringResource(R.string.preview_service),
        username = stringResource(R.string.preview_username),
        website = stringResource(R.string.preview_website),
        lastChangedAtMillis = PREVIEW_LAST_CHANGED_MILLIS,
        expiresAtMillis = PREVIEW_EXPIRES_AT_MILLIS,
        daysUntilExpiry = PREVIEW_DAYS_UNTIL_EXPIRY,
        status = RotationStatus.DUE_SOON
    )
    PasswordManagerTheme {
        RotationScreen(
            state = RotationUiState(
                intervalInput = RotationConstants.DEFAULT_INTERVAL_DAYS.toString(),
                statuses = listOf(previewState),
                isLoading = false
            ),
            onIntervalChange = {},
            onRemindersChange = {},
            onSavePolicyClick = {},
            onRotateClick = {},
            onNavigateBack = {}
        )
    }
}

private const val PREVIEW_ENTRY_ID = 1
private const val PREVIEW_LAST_CHANGED_MILLIS = 1_700_000_000_000L
private const val PREVIEW_EXPIRES_AT_MILLIS = 1_707_776_000_000L
private const val PREVIEW_DAYS_UNTIL_EXPIRY = 5L
