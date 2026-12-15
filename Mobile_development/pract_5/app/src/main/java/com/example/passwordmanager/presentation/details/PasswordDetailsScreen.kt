package com.example.passwordmanager.presentation.details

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.ui.components.EmptyState
import com.example.passwordmanager.ui.components.ErrorState
import com.example.passwordmanager.ui.components.InfoRow
import com.example.passwordmanager.ui.components.LoadingState
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordDetailsScreen(
    state: PasswordDetailsUiState,
    onToggleMarked: (Boolean) -> Unit,
    onNavigateBack: () -> Unit
) {
    val title = when (state) {
        is PasswordDetailsUiState.Success -> state.item.serviceName
        else -> "Деталі пароля"
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text(
                            text = "←",
                            modifier = Modifier.semantics {
                                contentDescription = "Назад"
                            },
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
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
                    message = "Запис не знайдено",
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "Назад",
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppTheme.spacing.m)
                )
            }
            is PasswordDetailsUiState.Error -> ErrorState(
                message = state.message,
                onRetry = onNavigateBack,
                modifier = Modifier.padding(innerPadding),
                actionLabel = "Назад"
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
        InfoRow(label = "Логін", value = item.username)
        InfoRow(label = "Пароль", value = item.maskedPassword())
        InfoRow(label = "Сайт", value = item.website.ifBlank { "Не вказано" })
        InfoRow(label = "Категорія", value = item.category)
        InfoRow(label = "Нотатка", value = item.notes.ifBlank { "Немає нотаток" })
        PrimaryButton(
            text = if (item.isMarked) "Прибрати з обраного" else "Додати до обраного",
            onClick = { onToggleMarked(!item.isMarked) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private val previewPassword = PasswordEntry(
    id = 1,
    serviceName = "GitHub",
    username = "dev@example.test",
    password = "preview-password",
    website = "https://github.com",
    category = "Розробка",
    notes = "Навчальний обліковий запис"
)

@Preview(name = "Деталі — завантаження", showBackground = true)
@Composable
private fun PasswordDetailsLoadingPreview() {
    PasswordManagerTheme(dynamicColor = false) {
        PasswordDetailsScreen(PasswordDetailsUiState.Loading, {}, {})
    }
}

@Preview(name = "Деталі — помилка", showBackground = true)
@Composable
private fun PasswordDetailsErrorPreview() {
    PasswordManagerTheme(dynamicColor = false) {
        PasswordDetailsScreen(PasswordDetailsUiState.Error("Не вдалося завантажити запис"), {}, {})
    }
}

@Preview(name = "Деталі — успіх", showBackground = true)
@Composable
private fun PasswordDetailsSuccessPreview() {
    PasswordManagerTheme(dynamicColor = false) {
        PasswordDetailsScreen(
            PasswordDetailsUiState.Success(previewPassword),
            {},
            {}
        )
    }
}
