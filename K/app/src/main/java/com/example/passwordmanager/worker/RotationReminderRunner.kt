package com.example.passwordmanager.worker

import com.example.passwordmanager.domain.rotation.RotationReminderPlanner
import com.example.passwordmanager.domain.rotation.RotationReminderScheduler
import com.example.passwordmanager.domain.rotation.RotationRepository
import java.time.ZoneId

/** Підсумок одного запуску фонової перевірки строку дії. */
sealed interface RotationReminderRun {
    data object Disabled : RotationReminderRun
    data class Scheduled(
        val notified: Boolean,
        val nextReminderAtMillis: Long?
    ) : RotationReminderRun
}

/**
 * Читає політику й дати зміни, показує нагадування за потреби та планує
 * наступний запуск. Не торкається зашифрованих полів і не пише секрети в журнали.
 */
class RotationReminderRunner(
    private val repository: RotationRepository,
    private val planner: RotationReminderPlanner,
    private val notifier: RotationNotifier,
    private val scheduler: RotationReminderScheduler,
    private val zoneId: () -> ZoneId = ZoneId::systemDefault
) {
    suspend fun run(): RotationReminderRun {
        val policy = repository.getPolicy()
        if (!policy.remindersEnabled) {
            scheduler.cancel()
            return RotationReminderRun.Disabled
        }
        val plan = planner.plan(repository.getTimestamps(), policy, zoneId())
        if (plan.dueEntryIds.isNotEmpty()) {
            notifier.notifyDue()
        }
        val nextReminder = plan.nextReminderAtMillis
        if (nextReminder == null) {
            scheduler.cancel()
        } else {
            scheduler.scheduleAt(nextReminder)
        }
        return RotationReminderRun.Scheduled(
            notified = plan.dueEntryIds.isNotEmpty(),
            nextReminderAtMillis = nextReminder
        )
    }
}
