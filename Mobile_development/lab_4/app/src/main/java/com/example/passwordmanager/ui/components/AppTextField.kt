package com.example.passwordmanager.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    supportingText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = false,
    enabled: Boolean = true
) {
    val displayedSupportingText = errorText ?: supportingText
    val supportingTextContent: (@Composable () -> Unit)? = displayedSupportingText?.let { text ->
        { Text(text = text) }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(text = label) },
        leadingIcon = leadingIcon,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        singleLine = singleLine,
        enabled = enabled,
        isError = errorText != null,
        supportingText = supportingTextContent
    )
}

@Preview(name = "Поле введення")
@Composable
private fun AppTextFieldPreview() {
    PasswordManagerTheme(darkTheme = false, dynamicColor = false) {
        AppTextField(
            value = "",
            onValueChange = {},
            label = "Логін",
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.m),
            singleLine = true
        )
    }
}
