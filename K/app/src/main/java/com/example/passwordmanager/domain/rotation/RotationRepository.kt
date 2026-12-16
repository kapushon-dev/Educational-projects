package com.example.passwordmanager.domain.rotation

import kotlinx.coroutines.flow.Flow

/** Контракт локального зберігання політики строку дії. */
interface RotationRepository {
    fun observePolicy(): Flow<RotationPolicy>

    suspend fun getPolicy(): RotationPolicy

    suspend fun savePolicy(policy: RotationPolicy)

    /** Повертає лише дати зміни, не розшифровуючи назви та паролі. */
    suspend fun getTimestamps(): List<RotationTimestamp>
}

/** Планувальник фонових нагадувань про завершення строку дії. */
interface RotationReminderScheduler {
    fun scheduleAt(epochMillis: Long)

    fun cancel()
}
