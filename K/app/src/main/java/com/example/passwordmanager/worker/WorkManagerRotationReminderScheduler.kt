package com.example.passwordmanager.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.passwordmanager.domain.rotation.RotationConstants
import com.example.passwordmanager.domain.rotation.RotationReminderScheduler
import java.util.concurrent.TimeUnit

/** Планує одноразову перевірку нагадувань через WorkManager. */
class WorkManagerRotationReminderScheduler(
    private val context: Context,
    private val clock: () -> Long = System::currentTimeMillis
) : RotationReminderScheduler {
    override fun scheduleAt(epochMillis: Long) {
        val delay = (epochMillis - clock()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<RotationReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                RotationConstants.RETRY_BACKOFF_SECONDS,
                TimeUnit.SECONDS
            )
            .addTag(RotationConstants.WORK_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            RotationConstants.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(RotationConstants.WORK_NAME)
    }
}
