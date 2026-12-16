package com.example.passwordmanager.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.passwordmanager.PasswordManagerApplication
import kotlinx.coroutines.CancellationException

/**
 * Фонове нагадування про завершення строку дії паролів.
 * У разі збою повертає retry із експоненційною затримкою WorkManager.
 */
class RotationReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as PasswordManagerApplication).container
        return try {
            container.rotationReminderRunner.run()
            Result.success()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
