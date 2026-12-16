package com.example.passwordmanager.domain.rotation

import com.example.passwordmanager.domain.model.PasswordEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationPolicyTest {
    @Test
    fun defaultPolicyUsesThreeMonths() {
        val policy = RotationPolicy()

        assertEquals(90, policy.intervalDays)
        assertTrue(policy.remindersEnabled)
    }

    @Test
    fun policyRejectsOutOfRangeInterval() {
        assertEquals(
            RotationPolicyError.INTERVAL_TOO_SHORT,
            RotationPolicy(intervalDays = 6).validationError()
        )
        assertEquals(
            RotationPolicyError.INTERVAL_TOO_LONG,
            RotationPolicy(intervalDays = 366).validationError()
        )
    }

    @Test
    fun policyAcceptsBoundaryIntervals() {
        assertEquals(null, RotationPolicy(intervalDays = 7).validationError())
        assertEquals(null, RotationPolicy(intervalDays = 365).validationError())
    }
}

class EvaluateRotationUseCaseTest {
    private val useCase = EvaluateRotationUseCase(clock = { NOW })

    @Test
    fun marksCurrentDueSoonAndOverdueEntries() {
        val entries = listOf(
            entry(id = 1, changedAt = NOW - 100L * DAY),
            entry(id = 2, changedAt = NOW - 85L * DAY),
            entry(id = 3, changedAt = NOW)
        )

        val states = useCase.evaluate(entries, RotationPolicy(intervalDays = 90))

        val overdue = states.first { it.entryId == 1 }
        val dueSoon = states.first { it.entryId == 2 }
        val current = states.first { it.entryId == 3 }
        assertEquals(RotationStatus.OVERDUE, overdue.status)
        assertEquals(RotationStatus.DUE_SOON, dueSoon.status)
        assertEquals(5L, dueSoon.daysUntilExpiry)
        assertEquals(RotationStatus.CURRENT, current.status)
        assertEquals(90L, current.daysUntilExpiry)
        assertEquals(listOf(1, 2, 3), states.map { it.entryId })
    }

    @Test
    fun skipsEntriesWithoutLastChangedDate() {
        val entries = listOf(entry(id = 1, changedAt = 0L))

        assertTrue(useCase.evaluate(entries, RotationPolicy()).isEmpty())
    }

    private fun entry(id: Int, changedAt: Long) = PasswordEntry(
        id = id,
        serviceName = "Навчальний сервіс",
        username = "користувач",
        password = "тестовий-пароль",
        website = "",
        category = "Інше",
        notes = "",
        lastChangedAtMillis = changedAt
    )

    private companion object {
        const val NOW = 1_800_000_000_000L
        const val DAY = 24L * 60L * 60L * 1000L
    }
}
