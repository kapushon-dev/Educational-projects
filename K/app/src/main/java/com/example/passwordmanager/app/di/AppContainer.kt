package com.example.passwordmanager.app.di

import android.content.Context
import androidx.room.Room
import com.example.passwordmanager.core.security.crypto.AndroidKeystoreVaultKeyProtector
import com.example.passwordmanager.core.security.crypto.PassphraseKeyWrapper
import com.example.passwordmanager.core.security.crypto.VaultFieldCipher
import com.example.passwordmanager.core.security.crypto.VaultSession
import com.example.passwordmanager.data.local.database.PasswordDatabase
import com.example.passwordmanager.data.repository.LocalVaultAccessRepository
import com.example.passwordmanager.data.repository.LocalPasswordRepository
import com.example.passwordmanager.data.repository.LocalRotationRepository
import com.example.passwordmanager.domain.repository.PasswordRepository
import com.example.passwordmanager.domain.security.SecondaryCodeRepository
import com.example.passwordmanager.domain.security.VaultAccessRepository
import com.example.passwordmanager.domain.usecase.AddPasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import com.example.passwordmanager.domain.usecase.SearchPasswordsUseCase
import com.example.passwordmanager.domain.usecase.SetPasswordMarkedUseCase
import com.example.passwordmanager.domain.generator.PasswordGenerationUseCase
import com.example.passwordmanager.domain.generator.PasswordStrengthUseCase
import com.example.passwordmanager.domain.rotation.EvaluateRotationUseCase
import com.example.passwordmanager.domain.rotation.RotatePasswordUseCase
import com.example.passwordmanager.domain.rotation.RotationReminderPlanner
import com.example.passwordmanager.domain.rotation.RotationReminderScheduler
import com.example.passwordmanager.domain.rotation.RotationRepository
import com.example.passwordmanager.domain.rotation.RotationSiteRegistry
import com.example.passwordmanager.domain.rotation.UpdateRotationPolicyUseCase
import com.example.passwordmanager.worker.AndroidRotationNotifier
import com.example.passwordmanager.worker.RotationReminderRunner
import com.example.passwordmanager.worker.WorkManagerRotationReminderScheduler

/** Створює та надає залежності локального застосунку. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database by lazy {
        Room.databaseBuilder(
            appContext,
            PasswordDatabase::class.java,
            DATABASE_NAME
        )
            .addMigrations(
                PasswordDatabase.MIGRATION_1_2,
                PasswordDatabase.MIGRATION_2_3,
                PasswordDatabase.MIGRATION_3_4,
                PasswordDatabase.MIGRATION_4_5,
                PasswordDatabase.MIGRATION_5_6,
                PasswordDatabase.MIGRATION_6_7
            )
            .build()
    }

    val vaultSession: VaultSession by lazy { VaultSession() }
    private val vaultFieldCipher by lazy { VaultFieldCipher(vaultSession) }

    private val localPasswordRepository by lazy {
        LocalPasswordRepository(database.passwordEntryDao(), vaultFieldCipher, vaultSession)
    }

    private val localVaultAccessRepository: LocalVaultAccessRepository by lazy {
        LocalVaultAccessRepository(
            database = database,
            session = vaultSession,
            fieldCipher = vaultFieldCipher,
            passphraseKeyWrapper = PassphraseKeyWrapper(),
            keystoreProtector = AndroidKeystoreVaultKeyProtector()
        )
    }

    val vaultAccessRepository: VaultAccessRepository
        get() = localVaultAccessRepository

    val secondaryCodeRepository: SecondaryCodeRepository
        get() = localVaultAccessRepository

    val passwordRepository: PasswordRepository by lazy { localPasswordRepository }
    val passwordGenerationUseCase by lazy { PasswordGenerationUseCase() }
    val passwordStrengthUseCase by lazy { PasswordStrengthUseCase() }

    val rotationRepository: RotationRepository by lazy {
        LocalRotationRepository(database.passwordEntryDao(), database.rotationSettingsDao())
    }
    val rotationSiteRegistry: RotationSiteRegistry by lazy { RotationSiteRegistry() }
    val evaluateRotation by lazy { EvaluateRotationUseCase() }
    val updateRotationPolicy by lazy {
        UpdateRotationPolicyUseCase(rotationRepository, rotationReminderScheduler)
    }
    val rotatePassword by lazy {
        RotatePasswordUseCase(passwordRepository, rotationSiteRegistry, passwordGenerationUseCase)
    }
    val rotationReminderScheduler: RotationReminderScheduler by lazy {
        WorkManagerRotationReminderScheduler(appContext)
    }
    private val rotationNotifier by lazy { AndroidRotationNotifier(appContext) }
    val rotationReminderRunner: RotationReminderRunner by lazy {
        RotationReminderRunner(
            repository = rotationRepository,
            planner = RotationReminderPlanner(),
            notifier = rotationNotifier,
            scheduler = rotationReminderScheduler
        )
    }

    val observePasswords by lazy { ObservePasswordsUseCase(passwordRepository) }
    val observePassword by lazy { ObservePasswordUseCase(passwordRepository) }
    val setPasswordMarked by lazy { SetPasswordMarkedUseCase(passwordRepository) }
    val addPassword by lazy { AddPasswordUseCase(passwordRepository) }
    val searchPasswords by lazy { SearchPasswordsUseCase(passwordRepository) }

    fun lockVault() {
        vaultAccessRepository.lock()
    }

    /** Планує найближчу фонову перевірку строку дії паролів. */
    fun scheduleRotationReminder() {
        rotationReminderScheduler.scheduleAt(System.currentTimeMillis())
    }

    private companion object {
        const val DATABASE_NAME = "passwords.db"
    }
}
