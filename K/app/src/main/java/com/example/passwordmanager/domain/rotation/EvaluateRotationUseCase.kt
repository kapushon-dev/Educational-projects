package com.example.passwordmanager.domain.rotation

import com.example.passwordmanager.domain.model.PasswordEntry

/**
 * Обчислює стан строку дії для кожного запису сховища.
 * Записи без дати зміни не показуються, доки їх не оновлять.
 */
class EvaluateRotationUseCase(
    private val clock: () -> Long = System::currentTimeMillis
) {
    fun evaluate(
        entries: List<PasswordEntry>,
        policy: RotationPolicy
    ): List<PasswordRotationState> {
        val now = clock()
        return entries
            .mapNotNull { entry -> entry.toRotationState(now, policy) }
            .sortedWith(
                compareByDescending<PasswordRotationState> { it.status.ordinal }
                    .thenBy { it.expiresAtMillis }
            )
    }

    private fun PasswordEntry.toRotationState(
        now: Long,
        policy: RotationPolicy
    ): PasswordRotationState? {
        if (lastChangedAtMillis <= 0L) return null
        val expiresAt = lastChangedAtMillis +
            policy.intervalDays.toLong() * RotationConstants.MILLIS_PER_DAY
        val remaining = expiresAt - now
        val status = when {
            remaining <= 0L -> RotationStatus.OVERDUE
            remaining <= RotationConstants.DUE_SOON_DAYS * RotationConstants.MILLIS_PER_DAY ->
                RotationStatus.DUE_SOON
            else -> RotationStatus.CURRENT
        }
        return PasswordRotationState(
            entryId = id,
            serviceName = serviceName,
            username = username,
            website = website,
            lastChangedAtMillis = lastChangedAtMillis,
            expiresAtMillis = expiresAt,
            daysUntilExpiry = daysUntil(remaining),
            status = status
        )
    }

    private fun daysUntil(remainingMillis: Long): Long =
        if (remainingMillis <= 0L) {
            0L
        } else {
            (remainingMillis + RotationConstants.MILLIS_PER_DAY - 1L) /
                RotationConstants.MILLIS_PER_DAY
        }
}
