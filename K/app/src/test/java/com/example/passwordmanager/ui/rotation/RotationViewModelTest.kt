package com.example.passwordmanager.ui.rotation

import com.example.passwordmanager.R
import com.example.passwordmanager.domain.generator.PasswordGenerationUseCase
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import com.example.passwordmanager.domain.rotation.EvaluateRotationUseCase
import com.example.passwordmanager.domain.rotation.RotatePasswordUseCase
import com.example.passwordmanager.domain.rotation.RotationPolicy
import com.example.passwordmanager.domain.rotation.RotationReminderScheduler
import com.example.passwordmanager.domain.rotation.RotationRepository
import com.example.passwordmanager.domain.rotation.RotationSiteRegistry
import com.example.passwordmanager.domain.rotation.RotationTimestamp
import com.example.passwordmanager.domain.rotation.UpdateRotationPolicyUseCase
import com.example.passwordmanager.domain.usecase.ObservePasswordsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RotationViewModelTest {
    @Test
    fun loadsStatusesAndSavesValidPolicy() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val rotationRepository = FakeRotationRepository()
            val passwordRepository = FakeRotationPasswordRepository(
                listOf(entry(id = 1, lastChangedAtMillis = NOW - 120L * DAY))
            )
            val scheduler = RecordingRotationScheduler()
            val viewModel = createViewModel(rotationRepository, passwordRepository, scheduler)

            advanceUntilIdle()
            val initial = viewModel.uiState.value
            assertFalse(initial.isLoading)
            assertEquals(1, initial.statuses.size)

            viewModel.onIntervalChange("45")
            viewModel.onSavePolicyClick()
            advanceUntilIdle()

            assertEquals(RotationPolicy(intervalDays = 45, remindersEnabled = true), rotationRepository.policy.value)
            assertEquals(1, scheduler.scheduledAt.size)
            assertEquals(R.string.rotation_policy_saved, viewModel.uiState.value.messageRes)

            viewModel.onRemindersChange(false)
            viewModel.onSavePolicyClick()
            advanceUntilIdle()

            assertEquals(RotationPolicy(intervalDays = 45, remindersEnabled = false), rotationRepository.policy.value)
            assertEquals(1, scheduler.cancelCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun rejectsOutOfRangeIntervalWithoutSaving() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val rotationRepository = FakeRotationRepository()
            val passwordRepository = FakeRotationPasswordRepository(emptyList())
            val scheduler = RecordingRotationScheduler()
            val viewModel = createViewModel(rotationRepository, passwordRepository, scheduler)
            advanceUntilIdle()

            viewModel.onIntervalChange("3")
            viewModel.onSavePolicyClick()
            advanceUntilIdle()

            assertEquals(
                R.string.rotation_policy_error_too_short,
                viewModel.uiState.value.errorRes
            )
            assertEquals(RotationPolicy(), rotationRepository.policy.value)
            assertTrue(scheduler.scheduledAt.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun emptyIntervalShowsRequiredError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val rotationRepository = FakeRotationRepository()
            val passwordRepository = FakeRotationPasswordRepository(emptyList())
            val viewModel = createViewModel(
                rotationRepository,
                passwordRepository,
                RecordingRotationScheduler()
            )
            advanceUntilIdle()

            viewModel.onIntervalChange("")
            viewModel.onSavePolicyClick()

            assertEquals(
                R.string.rotation_policy_error_required,
                viewModel.uiState.value.errorRes
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun createViewModel(
        rotationRepository: FakeRotationRepository,
        passwordRepository: FakeRotationPasswordRepository,
        scheduler: RecordingRotationScheduler
    ) = RotationViewModel(
        rotationRepository = rotationRepository,
        observePasswords = ObservePasswordsUseCase(passwordRepository),
        evaluateRotation = EvaluateRotationUseCase(clock = { NOW }),
        updateRotationPolicy = UpdateRotationPolicyUseCase(
            repository = rotationRepository,
            scheduler = scheduler,
            clock = { NOW }
        ),
        rotatePassword = RotatePasswordUseCase(
            passwordRepository = passwordRepository,
            siteRegistry = RotationSiteRegistry(),
            passwordGeneration = PasswordGenerationUseCase()
        ),
        siteRegistry = RotationSiteRegistry()
    )

    private fun entry(id: Int, lastChangedAtMillis: Long) = PasswordEntry(
        id = id,
        serviceName = "Навчальний сервіс",
        username = "користувач",
        password = "тестовий-пароль",
        website = "https://example.test",
        category = "Інше",
        notes = "",
        lastChangedAtMillis = lastChangedAtMillis
    )

    private companion object {
        const val NOW = 1_800_000_000_000L
        const val DAY = 24L * 60L * 60L * 1000L
    }
}

private class FakeRotationRepository : RotationRepository {
    val policy = MutableStateFlow(RotationPolicy())

    override fun observePolicy(): Flow<RotationPolicy> = policy

    override suspend fun getPolicy(): RotationPolicy = policy.value

    override suspend fun savePolicy(policy: RotationPolicy) {
        this.policy.value = policy
    }

    override suspend fun getTimestamps(): List<RotationTimestamp> = emptyList()
}

private class FakeRotationPasswordRepository(
    initialEntries: List<PasswordEntry>
) : PasswordRepository {
    private val entries = MutableStateFlow(initialEntries)

    override fun observePasswords(): Flow<List<PasswordEntry>> = entries

    override fun observePassword(id: Int): Flow<PasswordEntry?> =
        flowOf(entries.value.firstOrNull { it.id == id })

    override suspend fun addPassword(password: PasswordEntry) = Unit

    override suspend fun setMarked(id: Int, marked: Boolean) = Unit

    override suspend fun changePassword(id: Int, newPassword: String) {
        entries.value = entries.value.map { entry ->
            if (entry.id == id) entry.copy(password = newPassword) else entry
        }
    }
}

private class RecordingRotationScheduler : RotationReminderScheduler {
    val scheduledAt = mutableListOf<Long>()
    var cancelCalls = 0

    override fun scheduleAt(epochMillis: Long) {
        scheduledAt += epochMillis
    }

    override fun cancel() {
        cancelCalls += 1
    }
}
