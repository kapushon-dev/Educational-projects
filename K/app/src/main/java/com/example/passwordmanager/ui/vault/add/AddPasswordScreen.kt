package com.example.passwordmanager.ui.vault.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.SecondaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPasswordScreen(
    state: AddPasswordUiState,
    onServiceNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onWebsiteChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.password_add_title),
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
            AppTextField(
                value = state.serviceName,
                onValueChange = onServiceNameChange,
                label = stringResource(R.string.password_add_service_label),
                errorText = state.errorMessageRes?.let { stringResource(it) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            AppTextField(
                value = state.username,
                onValueChange = onUsernameChange,
                label = stringResource(R.string.password_add_username_label),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            AppTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.password_add_password_label),
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )
            AppTextField(
                value = state.website,
                onValueChange = onWebsiteChange,
                label = stringResource(R.string.password_add_website_label),
                modifier = Modifier.fillMaxWidth(),
                keyboardType = KeyboardType.Uri,
                singleLine = true
            )
            AppTextField(
                value = state.category,
                onValueChange = onCategoryChange,
                label = stringResource(R.string.password_add_category_label),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            AppTextField(
                value = state.notes,
                onValueChange = onNotesChange,
                label = stringResource(R.string.password_add_notes_label),
                modifier = Modifier.fillMaxWidth()
            )
            PrimaryButton(
                text = stringResource(
                    if (state.isSaving) R.string.password_add_saving else R.string.action_save
                ),
                onClick = onSaveClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving
            )
            SecondaryButton(
                text = stringResource(R.string.action_cancel),
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddPasswordScreenPreview() {
    PasswordManagerTheme {
        AddPasswordScreen(
            state = AddPasswordUiState(),
            onServiceNameChange = {},
            onUsernameChange = {},
            onPasswordChange = {},
            onWebsiteChange = {},
            onCategoryChange = {},
            onNotesChange = {},
            onSaveClick = {},
            onNavigateBack = {}
        )
    }
}
