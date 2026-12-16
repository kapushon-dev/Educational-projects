package com.example.passwordmanager.domain.rotation

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RotationScheduleCalculatorTest {
    private val calculator = RotationScheduleCalculator()
    private val kyiv = ZoneId.of("Europe/Kyiv")

    @Test
    fun reminderIsScheduledForLocalMorningOfExpiryDate() {
        val lastChanged = instant("2026-01-01T10:00:00Z")
        val expiresAt = calculator.expiresAtMillis(lastChanged, POLICY)
        val now = instant("2026-03-01T00:00:00Z")

        val next = calculator.nextReminderAtMillis(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = lastChanged),
            POLICY,
            kyiv,
            now
        )

        val expected = Instant.ofEpochMilli(expiresAt)
            .atZone(kyiv)
            .toLocalDate()
            .atTime(LocalTime.of(9, 0))
            .atZone(kyiv)
            .toInstant()
            .toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun reminderMovesToExpiryWhenMorningAlreadyPassed() {
        val lastChanged = instant("2026-01-01T10:00:00Z")
        val expiresAt = calculator.expiresAtMillis(lastChanged, POLICY)
        val now = expiresAt - 60L * 60L * 1000L

        val next = calculator.nextReminderAtMillis(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = lastChanged),
            POLICY,
            kyiv,
            now
        )

        assertEquals(expiresAt, next)
    }

    @Test
    fun overdueEntryIsRemindedNextLocalMorning() {
        val lastChanged = instant("2025-01-01T10:00:00Z")
        val now = instant("2026-03-20T15:00:00Z")

        val next = calculator.nextReminderAtMillis(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = lastChanged),
            POLICY,
            kyiv,
            now
        )

        val expected = Instant.ofEpochMilli(now)
            .atZone(kyiv)
            .toLocalDate()
            .plusDays(1)
            .atTime(LocalTime.of(9, 0))
            .atZone(kyiv)
            .toInstant()
            .toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun reminderTimeFollowsDaylightSavingOffset() {
        val expiresAt = instant("2026-03-29T12:00:00Z")
        val lastChanged = expiresAt - 90L * RotationConstants.MILLIS_PER_DAY
        val now = instant("2026-03-28T00:00:00Z")

        val next = calculator.nextReminderAtMillis(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = lastChanged),
            POLICY,
            kyiv,
            now
        )

        val reminder = Instant.ofEpochMilli(checkNotNull(next)).atZone(kyiv)
        assertEquals(LocalTime.of(9, 0), reminder.toLocalTime())
        assertEquals(9, reminder.hour)
    }

    @Test
    fun disabledPolicyProducesNoReminder() {
        val next = calculator.nextReminderAtMillis(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = instant("2026-01-01T10:00:00Z")),
            POLICY.copy(remindersEnabled = false),
            kyiv,
            instant("2026-04-10T00:00:00Z")
        )

        assertNull(next)
    }

    private fun instant(value: String): Long = Instant.parse(value).toEpochMilli()

    private companion object {
        val POLICY = RotationPolicy(intervalDays = 90)
    }
}
