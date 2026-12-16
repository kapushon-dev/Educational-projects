package com.example.passwordmanager.ui.vault.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.EmptyState
import com.example.passwordmanager.ui.components.ErrorState
import com.example.passwordmanager.ui.components.ItemCard
import com.example.passwordmanager.ui.components.LoadingState
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.theme.UiDimensions

private const val PREVIEW_PASSWORD_ID = 1

@Composable
fun PasswordListScreen(
    state: PasswordListUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onPasswordClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.password_list_title),
                actions = {
                    TextButton(onClick = onAddClick) {
                        Text(
                            text = stringResource(R.string.action_add),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings_gear),
                            contentDescription = stringResource(R.string.action_settings),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (state) {
            PasswordListUiState.Loading -> LoadingState(
                modifier = Modifier.padding(innerPadding)
            )
            is PasswordListUiState.Error -> ErrorState(
                message = stringResource(state.messageRes),
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding)
            )
            is PasswordListUiState.Success -> PasswordListContent(
                state = state,
                onQueryChange = onQueryChange,
                onPasswordClick = onPasswordClick,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun PasswordListContent(
    state: PasswordListUiState.Success,
    onQueryChange: (String) -> Unit,
    onPasswordClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = stringResource(R.string.password_list_search_hint),
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppTheme.spacing.m,
                    vertical = AppTheme.spacing.s
                ),
            singleLine = true
        )

        if (state.items.isEmpty()) {
            EmptyState(
                message = if (state.query.isBlank()) {
                    stringResource(R.string.password_list_empty)
                } else {
                    stringResource(R.string.password_list_empty_search, state.query.trim())
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = AppTheme.spacing.m,
                    top = AppTheme.spacing.s,
                    end = AppTheme.spacing.m,
                    bottom = AppTheme.spacing.xl * UiDimensions.listBottomSpacingMultiplier
                ),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
            ) {
                items(state.items, key = { it.id }) { item ->
                    ItemCard(
                        title = item.serviceName,
                        description = item.username,
                        label = if (item.isMarked) {
                            stringResource(R.string.password_list_category_marked, item.category)
                        } else {
                            item.category
                        },
                        onClick = { onPasswordClick(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(name = "Список — завантаження", showBackground = true)
@Composable
private fun PasswordListLoadingPreview() {
    PasswordManagerTheme {
        PasswordListScreen(
            state = PasswordListUiState.Loading,
            onQueryChange = {},
            onRetry = {},
            onPasswordClick = {},
            onAddClick = {},
            onSettingsClick = {}
        )
    }
}

@Preview(name = "Список — помилка", showBackground = true)
@Composable
private fun PasswordListErrorPreview() {
    PasswordManagerTheme {
        PasswordListScreen(
            state = PasswordListUiState.Error(R.string.password_list_load_error),
            onQueryChange = {},
            onRetry = {},
            onPasswordClick = {},
            onAddClick = {},
            onSettingsClick = {}
        )
    }
}

@Preview(name = "Список — успіх", showBackground = true)
@Composable
private fun PasswordListSuccessPreview() {
    PasswordManagerTheme {
        PasswordListScreen(
            state = PasswordListUiState.Success(
                items = listOf(
                    PasswordEntry(
                        id = PREVIEW_PASSWORD_ID,
                        serviceName = stringResource(R.string.preview_service),
                        username = stringResource(R.string.preview_username),
                        password = stringResource(R.string.preview_password),
                        website = stringResource(R.string.preview_website),
                        category = stringResource(R.string.preview_category),
                        notes = stringResource(R.string.preview_notes),
                        isMarked = true
                    )
                ),
                query = ""
            ),
            onQueryChange = {},
            onRetry = {},
            onPasswordClick = {},
            onAddClick = {},
            onSettingsClick = {}
        )
    }
}
