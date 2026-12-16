package com.example.passwordmanager.domain.rotation

import com.example.passwordmanager.domain.generator.PasswordGenerationConfig
import com.example.passwordmanager.domain.generator.PasswordGenerationResult
import com.example.passwordmanager.domain.generator.PasswordGenerationUseCase
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository

/** Результат спроби ротації без розкриття старого чи нового пароля. */
sealed interface RotationOutcome {
    data class AutomaticallyRotated(val entryId: Int) : RotationOutcome
    data class ManualActionRequired(val entryId: Int) : RotationOutcome
    data class RetryLater(val entryId: Int) : RotationOutcome
    data class Failed(val entryId: Int) : RotationOutcome
}

/**
 * Змінює пароль лише там, де є перевірена безпечна інтеграція.
 * Для решти сайтів повертає ручний сценарій, не змінюючи запис.
 */
class RotatePasswordUseCase(
    private val passwordRepository: PasswordRepository,
    private val siteRegistry: RotationSiteRegistry,
    private val passwordGeneration: PasswordGenerationUseCase
) {
    suspend fun rotate(entry: PasswordEntry): RotationOutcome {
        val host = SiteHostNormalizer.normalize(entry.website)
        val gateway = siteRegistry.gatewayFor(entry.website)
            ?: return RotationOutcome.ManualActionRequired(entry.id)
        val generated = passwordGeneration.generate(
            PasswordGenerationConfig(
                length = RotationConstants.ROTATION_PASSWORD_LENGTH
            )
        )
        val newPassword = when (generated) {
            is PasswordGenerationResult.Failure -> return RotationOutcome.Failed(entry.id)
            is PasswordGenerationResult.Success -> generated.password
        }
        return when (val result = gateway.changePassword(
            RotationRequest(
                siteHost = host ?: entry.website,
                username = entry.username,
                newPassword = newPassword
            )
        )) {
            RotationGatewayResult.Success -> {
                passwordRepository.changePassword(entry.id, newPassword)
                RotationOutcome.AutomaticallyRotated(entry.id)
            }
            is RotationGatewayResult.Failure -> when (result.error) {
                RotationGatewayError.NETWORK_UNAVAILABLE -> RotationOutcome.RetryLater(entry.id)
                RotationGatewayError.REJECTED,
                RotationGatewayError.UNSUPPORTED_SITE -> RotationOutcome.Failed(entry.id)
            }
        }
    }
}
