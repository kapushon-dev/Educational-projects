package com.example.passwordmanager.ui.secondary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.CyberPanel
import com.example.passwordmanager.ui.components.LoadingState
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.SecondaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@Composable
fun SecondaryCodeScreen(
    state: SecondaryCodeUiState,
    onInputChanged: () -> Unit,
    onSave: (String, String) -> Unit,
    onRemove: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.secondary_title),
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingState(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.m)
        ) {
            CyberPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        if (state.hasSecondaryCode) {
                            R.string.secondary_status_enabled
                        } else {
                            R.string.secondary_status_disabled
                        }
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.hasSecondaryCode) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = stringResource(R.string.secondary_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CyberPanel(modifier = Modifier.fillMaxWidth(), accent = MaterialTheme.colorScheme.secondary) {
                AppTextField(
                    value = code,
                    onValueChange = {
                        code = it
                        onInputChanged()
                    },
                    label = stringResource(R.string.secondary_code_label),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !state.isProcessing,
                    modifier = Modifier.fillMaxWidth()
                )
                AppTextField(
                    value = confirmation,
                    onValueChange = {
                        confirmation = it
                        onInputChanged()
                    },
                    label = stringResource(R.string.secondary_code_confirmation_label),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !state.isProcessing,
                    modifier = Modifier.fillMaxWidth()
                )
                state.errorRes?.let { error ->
                    Text(
                        text = stringResource(error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                state.messageRes?.let { message ->
                    Text(
                        text = stringResource(message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                PrimaryButton(
                    text = stringResource(
                        if (state.hasSecondaryCode) {
                            R.string.secondary_action_replace
                        } else {
                            R.string.secondary_action_set
                        }
                    ),
                    onClick = {
                        onSave(code, confirmation)
                        code = ""
                        confirmation = ""
                    },
                    enabled = !state.isProcessing,
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.hasSecondaryCode) {
                    SecondaryButton(
                        text = stringResource(R.string.secondary_action_remove),
                        onClick = onRemove,
                        enabled = !state.isProcessing,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(name = "Другий код доступу", showBackground = true)
@Composable
private fun SecondaryCodeScreenPreview() {
    PasswordManagerTheme {
        SecondaryCodeScreen(
            state = SecondaryCodeUiState(isLoading = false, hasSecondaryCode = true),
            onInputChanged = {},
            onSave = { _, _ -> },
            onRemove = {},
            onNavigateBack = {}
        )
    }
}
