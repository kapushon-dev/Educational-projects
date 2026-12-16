package com.example.passwordmanager.ui.vault.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.ui.components.EmptyState
import com.example.passwordmanager.ui.components.ErrorState
import com.example.passwordmanager.ui.components.InfoRow
import com.example.passwordmanager.ui.components.LoadingState
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.SecondaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.theme.UiDimensions
import com.example.passwordmanager.ui.util.UiDateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordDetailsScreen(
    state: PasswordDetailsUiState,
    onToggleMarked: (Boolean) -> Unit,
    onNavigateBack: () -> Unit
) {
    val title = when (state) {
        is PasswordDetailsUiState.Success -> state.item.serviceName
        else -> stringResource(R.string.password_details_title)
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = title,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        when (state) {
            PasswordDetailsUiState.Loading -> LoadingState(
                modifier = Modifier.padding(innerPadding)
            )
            PasswordDetailsUiState.NotFound -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center
            ) {
                EmptyState(
                    message = stringResource(R.string.password_details_not_found),
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.action_back),
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppTheme.spacing.m)
                )
            }
            is PasswordDetailsUiState.Error -> ErrorState(
                message = stringResource(state.messageRes),
                onRetry = onNavigateBack,
                modifier = Modifier.padding(innerPadding),
                actionLabelRes = R.string.action_back
            )
            is PasswordDetailsUiState.Success -> PasswordDetailsContent(
                item = state.item,
                onToggleMarked = onToggleMarked,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun PasswordDetailsContent(
    item: PasswordEntry,
    onToggleMarked: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPasswordVisible by rememberSaveable(item.id) { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.m),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
    ) {
        Text(
            text = item.serviceName,
            style = MaterialTheme.typography.headlineMedium
        )
        InfoRow(
            label = stringResource(R.string.password_add_username_label),
            value = item.username
        )
        InfoRow(
            label = stringResource(R.string.password_add_password_label),
            value = if (isPasswordVisible) item.password else item.maskedPassword()
        )
        SecondaryButton(
            text = stringResource(
                if (isPasswordVisible) {
                    R.string.password_details_hide
                } else {
                    R.string.password_details_show
                }
            ),
            onClick = { isPasswordVisible = !isPasswordVisible },
            modifier = Modifier.fillMaxWidth()
        )
        InfoRow(
            label = stringResource(R.string.password_add_website_label),
            value = item.website.ifBlank {
                stringResource(R.string.password_details_website_missing)
            }
        )
        InfoRow(label = stringResource(R.string.password_add_category_label), value = item.category)
        InfoRow(
            label = stringResource(R.string.password_add_notes_label),
            value = item.notes.ifBlank { stringResource(R.string.password_details_notes_missing) }
        )
        InfoRow(
            label = stringResource(R.string.password_details_last_changed_label),
            value = UiDateFormatter.formatDateTime(item.lastChangedAtMillis)
                ?: stringResource(R.string.date_unknown)
        )
        PrimaryButton(
            text = stringResource(
                if (item.isMarked) {
                    R.string.password_details_unmark
                } else {
                    R.string.password_details_mark
                }
            ),
            onClick = { onToggleMarked(!item.isMarked) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private const val PREVIEW_PASSWORD_ID = 1

@Composable
private fun previewPassword() = PasswordEntry(
    id = PREVIEW_PASSWORD_ID,
    serviceName = stringResource(R.string.preview_service),
    username = stringResource(R.string.preview_username),
    password = stringResource(R.string.preview_password),
    website = stringResource(R.string.preview_website),
    category = stringResource(R.string.preview_category),
    notes = stringResource(R.string.preview_notes)
)

@Preview(name = "Деталі — завантаження", showBackground = true)
@Composable
private fun PasswordDetailsLoadingPreview() {
    PasswordManagerTheme {
        PasswordDetailsScreen(PasswordDetailsUiState.Loading, {}, {})
    }
}

@Preview(name = "Деталі — помилка", showBackground = true)
@Composable
private fun PasswordDetailsErrorPreview() {
    PasswordManagerTheme {
        PasswordDetailsScreen(
            PasswordDetailsUiState.Error(R.string.password_details_load_error),
            {},
            {}
        )
    }
}

@Preview(name = "Деталі — успіх", showBackground = true)
@Composable
private fun PasswordDetailsSuccessPreview() {
    PasswordManagerTheme {
        PasswordDetailsScreen(
            PasswordDetailsUiState.Success(previewPassword()),
            {},
            {}
        )
    }
}
