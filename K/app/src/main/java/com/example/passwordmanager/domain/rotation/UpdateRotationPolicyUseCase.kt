package com.example.passwordmanager.domain.rotation

/**
 * Зберігає політику строку дії та переплановує фонову перевірку.
 * Повертає помилку перевірки або null, якщо політику збережено.
 */
class UpdateRotationPolicyUseCase(
    private val repository: RotationRepository,
    private val scheduler: RotationReminderScheduler,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(policy: RotationPolicy): RotationPolicyError? {
        val error = policy.validationError()
        if (error != null) return error
        repository.savePolicy(policy)
        if (policy.remindersEnabled) {
            scheduler.scheduleAt(clock())
        } else {
            scheduler.cancel()
        }
        return null
    }
}
