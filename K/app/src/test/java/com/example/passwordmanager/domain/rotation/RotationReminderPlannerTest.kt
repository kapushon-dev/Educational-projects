package com.example.passwordmanager.domain.rotation

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationReminderPlannerTest {
    private val kyiv = ZoneId.of("Europe/Kyiv")
    private val clock = { NOW }
    private val planner = RotationReminderPlanner(clock = clock)

    @Test
    fun reportsOnlyOverdueEntriesAndNextCheck() {
        val timestamps = listOf(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = NOW - 100L * DAY),
            RotationTimestamp(entryId = 2, lastChangedAtMillis = NOW - 95L * DAY),
            RotationTimestamp(entryId = 3, lastChangedAtMillis = NOW)
        )

        val plan = planner.plan(timestamps, RotationPolicy(), kyiv)

        assertEquals(listOf(1, 2), plan.dueEntryIds)
        val expectedNext = Instant.ofEpochMilli(NOW)
            .atZone(kyiv)
            .toLocalDate()
            .plusDays(1)
            .atTime(java.time.LocalTime.of(9, 0))
            .atZone(kyiv)
            .toInstant()
            .toEpochMilli()
        assertEquals(expectedNext, plan.nextReminderAtMillis)
    }

    @Test
    fun disabledRemindersProduceEmptyPlan() {
        val plan = planner.plan(
            listOf(RotationTimestamp(entryId = 1, lastChangedAtMillis = NOW - 200L * DAY)),
            RotationPolicy(remindersEnabled = false),
            kyiv
        )

        assertTrue(plan.dueEntryIds.isEmpty())
        assertNull(plan.nextReminderAtMillis)
    }

    @Test
    fun noEntriesProduceNoNextCheck() {
        val plan = planner.plan(emptyList(), RotationPolicy(), kyiv)

        assertTrue(plan.dueEntryIds.isEmpty())
        assertNull(plan.nextReminderAtMillis)
    }

    private companion object {
        val NOW = Instant.parse("2026-06-01T10:00:00Z").toEpochMilli()
        const val DAY = 24L * 60L * 60L * 1000L
    }
}
