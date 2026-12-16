package com.example.passwordmanager.ui.security

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.passwordmanager.R
import com.example.passwordmanager.ui.theme.AppTheme
import com.example.passwordmanager.ui.theme.CyberColors
import com.example.passwordmanager.ui.theme.CyberMotion
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.theme.UiDimensions

/** Стилізований замок, колір якого відображає стан перевірки кодової фрази. */
@Composable
fun VaultLockIndicator(
    status: VaultUnlockStatus,
    modifier: Modifier = Modifier
) {
    val statusColor = when (status) {
        VaultUnlockStatus.NEUTRAL -> CyberColors.StatusNeutral
        VaultUnlockStatus.SUCCESS -> CyberColors.StatusSuccess
        VaultUnlockStatus.ERROR -> CyberColors.StatusError
    }
    val animatedColor by animateColorAsState(
        targetValue = statusColor,
        animationSpec = tween(durationMillis = CyberMotion.statusTransitionMillis),
        label = "lock_indicator_color"
    )
    val ringTransition = rememberInfiniteTransition(label = "lock_indicator_ring")
    val ringAngle by ringTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lock_indicator_ring_angle"
    )
    val label = stringResource(
        when (status) {
            VaultUnlockStatus.NEUTRAL -> R.string.vault_lock_indicator_neutral
            VaultUnlockStatus.SUCCESS -> R.string.vault_lock_indicator_success
            VaultUnlockStatus.ERROR -> R.string.vault_lock_indicator_error
        }
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s)
    ) {
        Box(
            modifier = Modifier
                .size(UiDimensions.lockIndicatorSize)
                .shadow(
                    elevation = UiDimensions.lockIndicatorElevation,
                    shape = CircleShape,
                    ambientColor = animatedColor,
                    spotColor = animatedColor
                )
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                .border(
                    width = UiDimensions.lockIndicatorBorderWidth,
                    color = animatedColor,
                    shape = CircleShape
                )
                .drawBehind {
                    val inset = 6.dp.toPx()
                    rotate(degrees = ringAngle) {
                        drawArc(
                            color = animatedColor.copy(alpha = 0.85f),
                            startAngle = 0f,
                            sweepAngle = 70f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - 2 * inset, size.height - 2 * inset),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(UiDimensions.lockIndicatorInnerRingSize)
                    .border(
                        width = UiDimensions.lockIndicatorInnerBorderWidth,
                        color = MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cyber_lock),
                    contentDescription = label,
                    tint = animatedColor,
                    modifier = Modifier.size(UiDimensions.lockIconSize)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = animatedColor
        )
    }
}

@Preview(name = "Індикатор замка — нейтральний", showBackground = true)
@Composable
private fun VaultLockIndicatorNeutralPreview() {
    PasswordManagerTheme {
        VaultLockIndicator(status = VaultUnlockStatus.NEUTRAL)
    }
}

@Preview(name = "Індикатор замка — успіх", showBackground = true)
@Composable
private fun VaultLockIndicatorSuccessPreview() {
    PasswordManagerTheme {
        VaultLockIndicator(status = VaultUnlockStatus.SUCCESS)
    }
}

@Preview(name = "Індикатор замка — помилка", showBackground = true)
@Composable
private fun VaultLockIndicatorErrorPreview() {
    PasswordManagerTheme {
        VaultLockIndicator(status = VaultUnlockStatus.ERROR)
    }
}
