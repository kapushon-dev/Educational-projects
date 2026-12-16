package com.example.passwordmanager.ui.generator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.generator.PasswordGeneratorConstants
import com.example.passwordmanager.domain.generator.PasswordStrength
import com.example.passwordmanager.domain.generator.PasswordStrengthAssessment
import com.example.passwordmanager.ui.components.AppTopBar
import com.example.passwordmanager.ui.components.PrimaryButton
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorScreen(
    state: GeneratorUiState,
    onLengthChange: (Float) -> Unit,
    onUppercaseChange: (Boolean) -> Unit,
    onLowercaseChange: (Boolean) -> Unit,
    onDigitsChange: (Boolean) -> Unit,
    onSymbolsChange: (Boolean) -> Unit,
    onGenerateClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.generator_title),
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
                text = stringResource(R.string.generator_description),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.generator_length_label, state.length),
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = state.length.toFloat(),
                onValueChange = onLengthChange,
                valueRange = PasswordGeneratorConstants.MIN_LENGTH.toFloat()..
                    PasswordGeneratorConstants.MAX_LENGTH.toFloat(),
                steps = PasswordGeneratorConstants.MAX_LENGTH -
                    PasswordGeneratorConstants.MIN_LENGTH - 1
            )
            OptionRow(
                label = stringResource(R.string.generator_uppercase),
                checked = state.includeUppercase,
                onCheckedChange = onUppercaseChange
            )
            OptionRow(
                label = stringResource(R.string.generator_lowercase),
                checked = state.includeLowercase,
                onCheckedChange = onLowercaseChange
            )
            OptionRow(
                label = stringResource(R.string.generator_digits),
                checked = state.includeDigits,
                onCheckedChange = onDigitsChange
            )
            OptionRow(
                label = stringResource(R.string.generator_symbols),
                checked = state.includeSymbols,
                onCheckedChange = onSymbolsChange
            )
            PrimaryButton(
                text = stringResource(R.string.generator_generate),
                onClick = onGenerateClick,
                modifier = Modifier.fillMaxWidth()
            )
            state.errorRes?.let { errorRes ->
                Text(
                    text = stringResource(errorRes),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (state.password.isNotEmpty()) {
                GeneratorResult(state = state)
            }
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun GeneratorResult(state: GeneratorUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppTheme.spacing.m),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
    ) {
        Text(
            text = stringResource(R.string.generator_result_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SelectionContainer {
            Text(
                text = state.password,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Monospace
            )
        }
        state.assessment?.let { assessment ->
            Text(
                text = stringResource(
                    R.string.generator_strength_label,
                    stringResource(assessment.strength.labelRes())
                ),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(
                    R.string.generator_entropy_label,
                    assessment.entropyBits.toInt()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Генератор — результат", showBackground = true)
@Composable
private fun GeneratorScreenPreview() {
    PasswordManagerTheme {
        GeneratorScreen(
            state = GeneratorUiState(
                password = stringResource(R.string.preview_password),
                assessment = PasswordStrengthAssessment(
                    strength = PasswordStrength.GOOD,
                    entropyBits = PREVIEW_ENTROPY_BITS
                )
            ),
            onLengthChange = {},
            onUppercaseChange = {},
            onLowercaseChange = {},
            onDigitsChange = {},
            onSymbolsChange = {},
            onGenerateClick = {},
            onNavigateBack = {}
        )
    }
}

private const val PREVIEW_ENTROPY_BITS = 96.0
