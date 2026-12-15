package com.example.passwordmanager.ui.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.data.sampleItems
import com.example.passwordmanager.data.model.Password
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.EmptyState
import com.example.passwordmanager.ui.components.ItemCard
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    allItems: List<Password>,
    onItemClick: (Int) -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filteredItems = remember(query, allItems) {
        val normalizedQuery = query.trim()
        allItems.filter { item ->
            item.serviceName.contains(normalizedQuery, ignoreCase = true) ||
                item.username.contains(normalizedQuery, ignoreCase = true) ||
                item.category.contains(normalizedQuery, ignoreCase = true)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Паролі") },
                actions = {
                    TextButton(onClick = onSettingsClick) {
                        Text(text = "Налаштування")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AppTextField(
                value = query,
                onValueChange = { query = it },
                label = "Поиск по сервису, логину или категории",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = AppTheme.spacing.m,
                        vertical = AppTheme.spacing.s
                    ),
                singleLine = true
            )

            if (filteredItems.isEmpty()) {
                EmptyState(
                    message = if (allItems.isEmpty()) {
                        "Сохранённых записей пока нет"
                    } else {
                        "Записи по запросу «${query.trim()}» не найдены"
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = AppTheme.spacing.m,
                        vertical = AppTheme.spacing.s
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        ItemCard(
                            title = item.serviceName,
                            description = item.username,
                            label = item.category,
                            onClick = { onItemClick(item.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Список — светлая тема", showBackground = true)
@Composable
private fun MainScreenLightPreview() {
    PasswordManagerTheme(darkTheme = false, dynamicColor = false) {
        MainScreen(allItems = sampleItems, onItemClick = {})
    }
}

@Preview(name = "Список — темная тема", showBackground = true)
@Composable
private fun MainScreenDarkPreview() {
    PasswordManagerTheme(darkTheme = true, dynamicColor = false) {
        MainScreen(allItems = sampleItems, onItemClick = {})
    }
}