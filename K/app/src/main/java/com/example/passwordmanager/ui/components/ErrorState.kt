package com.example.passwordmanager.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.annotation.StringRes
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes actionLabelRes: Int = R.string.action_retry
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppTheme.spacing.l),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            AppTheme.spacing.m,
            Alignment.CenterVertically
        )
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        PrimaryButton(text = stringResource(actionLabelRes), onClick = onRetry)
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    PasswordManagerTheme {
        ErrorState(
            message = stringResource(R.string.preview_error_state),
            onRetry = {}
        )
    }
}
