package com.example.passwordmanager.worker

import com.example.passwordmanager.domain.rotation.RotationPolicy
import com.example.passwordmanager.domain.rotation.RotationReminderPlanner
import com.example.passwordmanager.domain.rotation.RotationRepository
import com.example.passwordmanager.domain.rotation.RotationReminderScheduler
import com.example.passwordmanager.domain.rotation.RotationTimestamp
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationReminderRunnerTest {
    private val now = Instant.parse("2026-06-01T10:00:00Z").toEpochMilli()
    private val kyiv = ZoneId.of("Europe/Kyiv")
    private val repository = FakeRotationRepository()
    private val notifier = RecordingNotifier()
    private val scheduler = RecordingScheduler()
    private val runner = RotationReminderRunner(
        repository = repository,
        planner = RotationReminderPlanner(clock = { now }),
        notifier = notifier,
        scheduler = scheduler,
        zoneId = { kyiv }
    )

    @Test
    fun overdueEntriesTriggerReminderAndNextSchedule() = runTest {
        repository.policy = RotationPolicy()
        repository.timestamps = listOf(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = now - 120L * DAY)
        )

        val run = runner.run() as RotationReminderRun.Scheduled

        assertTrue(run.notified)
        assertEquals(1, notifier.calls)
        val expectedNext = Instant.ofEpochMilli(now)
            .atZone(kyiv)
            .toLocalDate()
            .plusDays(1)
            .atTime(LocalTime.of(9, 0))
            .atZone(kyiv)
            .toInstant()
            .toEpochMilli()
        assertEquals(expectedNext, scheduler.scheduledAt.single())
        assertEquals(expectedNext, run.nextReminderAtMillis)
    }

    @Test
    fun noOverdueEntriesDoesNotNotify() = runTest {
        repository.policy = RotationPolicy()
        repository.timestamps = listOf(
            RotationTimestamp(entryId = 1, lastChangedAtMillis = now)
        )

        val run = runner.run() as RotationReminderRun.Scheduled

        assertFalse(run.notified)
        assertEquals(0, notifier.calls)
        val expectedNext = Instant.ofEpochMilli(now + 90L * DAY)
            .atZone(kyiv)
            .toLocalDate()
            .atTime(LocalTime.of(9, 0))
            .atZone(kyiv)
            .toInstant()
            .toEpochMilli()
        assertEquals(expectedNext, scheduler.scheduledAt.single())
    }

    @Test
    fun disabledRemindersCancelScheduledWork() = runTest {
        repository.policy = RotationPolicy(remindersEnabled = false)

        val run = runner.run()

        assertEquals(RotationReminderRun.Disabled, run)
        assertEquals(0, notifier.calls)
        assertEquals(1, scheduler.cancelCalls)
        assertTrue(scheduler.scheduledAt.isEmpty())
    }

    @Test
    fun emptyVaultCancelsScheduledWork() = runTest {
        repository.policy = RotationPolicy()
        repository.timestamps = emptyList()

        val run = runner.run() as RotationReminderRun.Scheduled

        assertFalse(run.notified)
        assertEquals(1, scheduler.cancelCalls)
        assertEquals(0, notifier.calls)
    }

    private companion object {
        const val DAY = 24L * 60L * 60L * 1000L
    }
}

private class FakeRotationRepository : RotationRepository {
    var policy: RotationPolicy = RotationPolicy()
    var timestamps: List<RotationTimestamp> = emptyList()

    override fun observePolicy(): Flow<RotationPolicy> = flowOf(policy)

    override suspend fun getPolicy(): RotationPolicy = policy

    override suspend fun savePolicy(policy: RotationPolicy) {
        this.policy = policy
    }

    override suspend fun getTimestamps(): List<RotationTimestamp> = timestamps
}

private class RecordingNotifier : RotationNotifier {
    var calls = 0

    override fun notifyDue() {
        calls += 1
    }
}

private class RecordingScheduler : RotationReminderScheduler {
    val scheduledAt = mutableListOf<Long>()
    var cancelCalls = 0

    override fun scheduleAt(epochMillis: Long) {
        scheduledAt += epochMillis
    }

    override fun cancel() {
        cancelCalls += 1
    }
}
