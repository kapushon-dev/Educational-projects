package com.example.passwordmanager.domain.rotation

import java.time.ZoneId

/** Результат планування одного запуску нагадувань. */
data class RotationReminderPlan(
    val dueEntryIds: List<Int>,
    val nextReminderAtMillis: Long?
)

/**
 * Визначає, про які записи нагадати зараз і коли запустити наступну перевірку.
 * Не використовує назви сервісів чи паролі, тому працює й для заблокованого сховища.
 */
class RotationReminderPlanner(
    private val scheduleCalculator: RotationScheduleCalculator = RotationScheduleCalculator(),
    private val clock: () -> Long = System::currentTimeMillis
) {
    fun plan(
        timestamps: List<RotationTimestamp>,
        policy: RotationPolicy,
        zoneId: ZoneId
    ): RotationReminderPlan {
        if (!policy.remindersEnabled) {
            return RotationReminderPlan(emptyList(), null)
        }
        val now = clock()
        val dueEntryIds = timestamps
            .filter { timestamp ->
                now >= scheduleCalculator.expiresAtMillis(
                    timestamp.lastChangedAtMillis,
                    policy
                )
            }
            .map(RotationTimestamp::entryId)
        val nextReminderAt = timestamps
            .mapNotNull { timestamp ->
                scheduleCalculator.nextReminderAtMillis(timestamp, policy, zoneId, now)
            }
            .minOrNull()
        return RotationReminderPlan(dueEntryIds, nextReminderAt)
    }
}
