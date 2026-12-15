package com.example.passwordmanager.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker.Result as WorkerResult
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.passwordmanager.PasswordManagerApplication
import java.util.concurrent.TimeUnit

class PasswordSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): WorkerResult {
        val repository =
            (applicationContext as PasswordManagerApplication).container.offlineFirstPasswordRepository
        return repository.syncPending().fold(
            onSuccess = { WorkerResult.success() },
            onFailure = { WorkerResult.retry() }
        )
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "password-entry-sync"

        fun enqueue(context: Context) {
            val request = OneTimeWorkRequestBuilder<PasswordSyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
