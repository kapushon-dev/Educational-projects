package com.example.passwordmanager.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.passwordmanager.ui.theme.CyberColors

/**
 * Кібер-тло поверх усього інтерфейсу: неонові відблиски в кутах, тонка сітка
 * та сканлінії. Усе намальовано з дуже низькою прозорістю, тож не заважає читанню.
 */
@Composable
fun CyberBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.drawWithContent {
            drawContent()
            val width = size.width
            val height = size.height
            val radius = maxOf(width, height) * GLOW_RADIUS_FACTOR

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(CyberColors.GlowCyan.copy(alpha = GLOW_ALPHA), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = radius
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(CyberColors.GlowMagenta.copy(alpha = GLOW_ALPHA), Color.Transparent),
                    center = Offset(width, height),
                    radius = radius
                )
            )

            val gridStep = GRID_STEP.dp.toPx()
            val gridColor = CyberColors.GridLine.copy(alpha = GRID_ALPHA)
            var x = 0f
            while (x <= width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, height), strokeWidth = 1f)
                x += gridStep
            }
            var y = 0f
            while (y <= height) {
                drawLine(gridColor, Offset(0f, y), Offset(width, y), strokeWidth = 1f)
                y += gridStep
            }

            val scanStep = SCANLINE_STEP.dp.toPx()
            val scanColor = Color.Black.copy(alpha = SCANLINE_ALPHA)
            var line = 0f
            while (line <= height) {
                drawLine(scanColor, Offset(0f, line), Offset(width, line), strokeWidth = 1f)
                line += scanStep
            }
        }
    ) {
        content()
    }
}

private const val GLOW_RADIUS_FACTOR = 0.75f
private const val GLOW_ALPHA = 0.16f
private const val GRID_STEP = 32
private const val GRID_ALPHA = 0.035f
private const val SCANLINE_STEP = 3
private const val SCANLINE_ALPHA = 0.10f
