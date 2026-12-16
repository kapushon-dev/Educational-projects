package com.example.passwordmanager.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.theme.UiDimensions

/** Єдина верхня панель кібер-інтерфейсу з неоновим заголовком і кнопкою повернення. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val backLabel = stringResource(R.string.action_back)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    TopAppBar(
        modifier = Modifier.drawBehind {
            // Неонова лінія під панеллю: ціан → маджента.
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(primary, primary.copy(alpha = 0.2f), secondary)
                ),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )
        },
        title = {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                maxLines = UiDimensions.detailsTitleMaximumLines,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Text(
                        text = stringResource(R.string.action_back_icon),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics {
                            contentDescription = backLabel
                        }
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.primary,
            navigationIconContentColor = MaterialTheme.colorScheme.primary,
            actionIconContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Preview(name = "Верхня панель", showBackground = true)
@Composable
private fun AppTopBarPreview() {
    PasswordManagerTheme {
        AppTopBar(
            title = stringResource(R.string.password_list_title),
            onNavigateBack = {}
        )
    }
}
