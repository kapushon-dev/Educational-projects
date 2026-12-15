package com.example.passwordmanager.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.EmptyState
import com.example.passwordmanager.ui.components.ErrorState
import com.example.passwordmanager.ui.components.ItemCard
import com.example.passwordmanager.ui.components.LoadingState
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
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
            TopAppBar(
                title = { Text(text = "Паролі") },
                actions = {
                    TextButton(onClick = onAddClick) {
                        Text(text = "Додати")
                    }
                    TextButton(onClick = onSettingsClick) {
                        Text(text = "Налаштування")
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
                message = state.message,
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
            label = "Пошук за сервісом, логіном або категорією",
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
                    "Збережених записів поки немає"
                } else {
                    "За запитом «${state.query.trim()}» записів не знайдено"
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
                    bottom = AppTheme.spacing.xl * 3
                ),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
            ) {
                items(state.items, key = { it.id }) { item ->
                    ItemCard(
                        title = item.serviceName,
                        description = item.username,
                        label = if (item.isMarked) "${item.category}  ★" else item.category,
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
    PasswordManagerTheme(dynamicColor = false) {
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
    PasswordManagerTheme(dynamicColor = false) {
        PasswordListScreen(
            state = PasswordListUiState.Error("Не вдалося завантажити список"),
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
    PasswordManagerTheme(dynamicColor = false) {
        PasswordListScreen(
            state = PasswordListUiState.Success(
                items = listOf(
                    PasswordEntry(
                        id = 1,
                        serviceName = "Google",
                        username = "alex@example.test",
                        password = "preview-password",
                        website = "https://example.test",
                        category = "Пошта",
                        notes = "",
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
