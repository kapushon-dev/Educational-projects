package com.example.passwordmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.components.AppTextField
import com.example.passwordmanager.ui.components.ItemCard
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.components.SecondaryButton
import com.example.passwordmanager.ui.components.TextActionButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onSettingsClick: () -> Unit,
    onDatailScreen: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.app_name)) }) }
    ) { innerPadding ->
        ComponentsShowcase(
            modifier = Modifier.padding(innerPadding),
            onSettingsClick = onSettingsClick,
            onDatailScreen = onDatailScreen
        )
    }
}

@Composable
fun ComponentsShowcase(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {},
    onDatailScreen: () -> Unit = {}
) {
    var input by rememberSaveable { mutableStateOf("") }
    var validationMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.m),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.m)
    ) {
        AppTextField(
            value = input,
            onValueChange = { value ->
                input = value
                if (value.isNotBlank()) validationMessage = null
            },
            label = "Назва запису",
            modifier = Modifier.fillMaxWidth(),
            errorText = validationMessage,
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
        ) {
            PrimaryButton(
                text = "Зберегти",
                onClick = {
                    validationMessage = if (input.isBlank()) {
                        "Поле не може бути порожнім"
                    } else {
                        null
                    }
                },
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = "Очистити",
                onClick = {
                    input = ""
                    validationMessage = null
                },
                modifier = Modifier.weight(1f)
            )
        }

        TextActionButton(
            text = "Налаштування",
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth()
        )

        PrimaryButton(
            text = "Недоступно",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )

        ItemCard(
            title = "Пошта",
            description = "Обліковий запис поштового сервісу",
            label = "Особисте",
            onClick = onDatailScreen,
            modifier = Modifier.fillMaxWidth()
        )
        ItemCard(
            title = "Банк",
            description = "Доступ до банківського профілю",
            label = "Фінанси",
            onClick = onDatailScreen,
            modifier = Modifier.fillMaxWidth()
        )
        ItemCard(
            title = "Соціальна мережа",
            description = "Обліковий запис соціальної мережі",
            label = "Соцмережі",
            onClick = onDatailScreen,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "Світла тема", showBackground = true)
@Composable
private fun MainScreenLightPreview() {
    PasswordManagerTheme(darkTheme = false) {
        MainScreen(onSettingsClick = {}, onDatailScreen = {})
    }
}

@Preview(name = "Темна тема", showBackground = true)
@Composable
private fun MainScreenDarkPreview() {
    PasswordManagerTheme(darkTheme = true) {
        MainScreen(onSettingsClick = {}, onDatailScreen = {})
    }
}