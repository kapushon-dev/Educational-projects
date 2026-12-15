package com.example.passwordmanager.ui.screens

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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.data.model.Password
import com.example.passwordmanager.data.sampleItems
import com.example.passwordmanager.ui.components.EmptyState
import com.example.passwordmanager.ui.components.InfoRow
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(
    item: Password?,
    onNavigateBack: () -> Unit
) {
    var isFavorite by rememberSaveable(item?.id) { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = item?.serviceName ?: "Не найдено",
                        maxLines = 1
                    )
                },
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
        if (item == null) {
            EmptyState(
                message = "Запись не найдена",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(AppTheme.spacing.m),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
            ) {
                Text(
                    text = item.serviceName,
                    style = MaterialTheme.typography.headlineMedium
                )
                InfoRow(label = "Логин", value = item.username)
                InfoRow(label = "Пароль", value = item.maskedPassword())
                InfoRow(label = "Сайт", value = item.website)
                InfoRow(label = "Категория", value = item.category)
                InfoRow(label = "Заметка", value = item.notes)
                PrimaryButton(
                    text = if (isFavorite) "Убрать из избранного" else "Добавить в избранное",
                    onClick = { isFavorite = !isFavorite },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(name = "Детали — светлая тема", showBackground = true)
@Composable
private fun ItemDetailsLightPreview() {
    PasswordManagerTheme(darkTheme = false, dynamicColor = false) {
        ItemDetailsScreen(item = sampleItems.first(), onNavigateBack = {})
    }
}

@Preview(name = "Детали — темная тема", showBackground = true)
@Composable
private fun ItemDetailsDarkPreview() {
    PasswordManagerTheme(darkTheme = true, dynamicColor = false) {
        ItemDetailsScreen(item = sampleItems.first(), onNavigateBack = {})
    }
}

@Preview(name = "Запись не найдена", showBackground = true)
@Composable
private fun ItemDetailsNotFoundPreview() {
    PasswordManagerTheme(darkTheme = false, dynamicColor = false) {
        ItemDetailsScreen(item = null, onNavigateBack = {})
    }
}