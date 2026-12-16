package com.example.passwordmanager.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.theme.UiDimensions

@Composable
fun ItemCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    val initial = title.firstOrNull()?.uppercaseChar()?.toString().orEmpty()

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = UiDimensions.cardBorderWidth,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.m),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(UiDimensions.itemLeadingSize),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                border = BorderStroke(
                    width = UiDimensions.cardBorderWidth,
                    color = MaterialTheme.colorScheme.primary
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = UiDimensions.itemTitleMaximumLines,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = UiDimensions.itemDescriptionMaximumLines,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = UiDimensions.itemTitleMaximumLines,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(name = "Картка пароля")
@Composable
private fun ItemCardPreview() {
    PasswordManagerTheme {
        ItemCard(
            title = stringResource(R.string.preview_service),
            description = stringResource(R.string.preview_username),
            label = stringResource(R.string.preview_category),
            onClick = {},
            modifier = Modifier.padding(AppTheme.spacing.m)
        )
    }
}
