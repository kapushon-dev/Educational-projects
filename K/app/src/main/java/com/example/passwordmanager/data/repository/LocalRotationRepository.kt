package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.local.database.PasswordEntryDao
import com.example.passwordmanager.data.local.database.RotationSettingsDao
import com.example.passwordmanager.data.local.database.RotationSettingsEntity
import com.example.passwordmanager.domain.rotation.RotationConstants
import com.example.passwordmanager.domain.rotation.RotationPolicy
import com.example.passwordmanager.domain.rotation.RotationRepository
import com.example.passwordmanager.domain.rotation.RotationTimestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Зберігає політику строку дії та читає дати зміни без розшифрування секретів. */
class LocalRotationRepository(
    private val passwordDao: PasswordEntryDao,
    private val settingsDao: RotationSettingsDao
) : RotationRepository {
    override fun observePolicy(): Flow<RotationPolicy> =
        settingsDao.observe(POLICY_ROW_ID).map { entity ->
            entity?.toDomain() ?: RotationPolicy()
        }

    override suspend fun getPolicy(): RotationPolicy =
        settingsDao.get(POLICY_ROW_ID)?.toDomain() ?: RotationPolicy()

    override suspend fun savePolicy(policy: RotationPolicy) {
        require(policy.validationError() == null) {
            RotationConstants.INVALID_POLICY_MESSAGE
        }
        settingsDao.save(
            RotationSettingsEntity(
                id = POLICY_ROW_ID,
                intervalDays = policy.intervalDays,
                remindersEnabled = policy.remindersEnabled
            )
        )
    }

    override suspend fun getTimestamps(): List<RotationTimestamp> =
        passwordDao.getAll().map { entity ->
            RotationTimestamp(
                entryId = entity.id,
                lastChangedAtMillis = entity.lastChangedAtMillis
            )
        }

    private fun RotationSettingsEntity.toDomain() = RotationPolicy(
        intervalDays = intervalDays,
        remindersEnabled = remindersEnabled
    )

    private companion object {
        const val POLICY_ROW_ID = 1
    }
}
