package com.example.passwordmanager.domain.rotation

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * Переводить строк дії та нагадування в абсолютний час із урахуванням
 * часового поясу й переходів на літній/зимовий час.
 */
class RotationScheduleCalculator {
    fun expiresAtMillis(
        lastChangedAtMillis: Long,
        policy: RotationPolicy
    ): Long = lastChangedAtMillis +
        policy.intervalDays.toLong() * RotationConstants.MILLIS_PER_DAY

    /**
     * Повертає найближчий момент, коли варто знову перевірити запис:
     * ранок дня завершення строку, сам строк або наступний ранок для простроченого.
     */
    fun nextReminderAtMillis(
        timestamp: RotationTimestamp,
        policy: RotationPolicy,
        zoneId: ZoneId,
        nowMillis: Long
    ): Long? {
        if (!policy.remindersEnabled || timestamp.lastChangedAtMillis <= 0L) return null
        val expiresAt = expiresAtMillis(timestamp.lastChangedAtMillis, policy)
        val reminderAt = reminderMillis(expiresAt, zoneId)
        return when {
            nowMillis < reminderAt -> reminderAt
            nowMillis < expiresAt -> expiresAt
            else -> nextMorningMillis(nowMillis, zoneId)
        }
    }

    private fun reminderMillis(expiresAtMillis: Long, zoneId: ZoneId): Long =
        Instant.ofEpochMilli(expiresAtMillis)
            .atZone(zoneId)
            .toLocalDate()
            .atTime(LocalTime.of(RotationConstants.REMINDER_HOUR, 0))
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()

    private fun nextMorningMillis(nowMillis: Long, zoneId: ZoneId): Long =
        Instant.ofEpochMilli(nowMillis)
            .atZone(zoneId)
            .toLocalDate()
            .plusDays(1L)
            .atTime(LocalTime.of(RotationConstants.REMINDER_HOUR, 0))
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
}
