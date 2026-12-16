package com.example.passwordmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.UiDimensions

/** Панель із зрізаними кутами та неоновою градієнтною рамкою — базовий контейнер HUD-інтерфейсу. */
@Composable
fun CyberPanel(
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.large
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    listOf(colors.surfaceContainerHigh, colors.surfaceContainer)
                ),
                shape = shape
            )
            .border(
                width = UiDimensions.cardBorderWidth,
                brush = Brush.linearGradient(
                    listOf(accent, accent.copy(alpha = 0.18f), colors.secondary.copy(alpha = 0.7f))
                ),
                shape = shape
            )
            .padding(AppTheme.spacing.m),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s),
        content = content
    )
}
