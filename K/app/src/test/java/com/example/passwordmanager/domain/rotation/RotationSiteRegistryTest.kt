package com.example.passwordmanager.domain.rotation

import com.example.passwordmanager.domain.generator.PasswordGenerationUseCase
import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationSiteRegistryTest {
    @Test
    fun normalizesWebsiteToHost() {
        assertEquals("example.com", SiteHostNormalizer.normalize("https://www.Example.com/login"))
        assertEquals("example.com", SiteHostNormalizer.normalize("example.com"))
        assertEquals(null, SiteHostNormalizer.normalize("  "))
    }

    @Test
    fun unknownSitesAreManualByDefault() {
        val registry = RotationSiteRegistry()

        assertTrue(registry.capabilityFor("https://example.com") is SiteRotationCapability.Manual)
    }

    @Test
    fun verifiedGatewayEnablesAutomaticCapability() {
        val gateway = FakeGateway(supportedHost = "secure.example")
        val registry = RotationSiteRegistry(listOf(gateway))

        val capability = registry.capabilityFor("https://www.secure.example/login")

        assertEquals(
            SiteRotationCapability.Automatic(gateway.integrationName),
            capability
        )
        assertTrue(
            registry.capabilityFor("https://other.example") is SiteRotationCapability.Manual
        )
    }
}

class RotatePasswordUseCaseTest {
    private val gateway = FakeGateway(supportedHost = "secure.example")
    private val repository = RecordingPasswordRepository()
    private val useCaseWithGateway = RotatePasswordUseCase(
        passwordRepository = repository,
        siteRegistry = RotationSiteRegistry(listOf(gateway)),
        passwordGeneration = PasswordGenerationUseCase()
    )
    private val useCaseWithoutGateway = RotatePasswordUseCase(
        passwordRepository = repository,
        siteRegistry = RotationSiteRegistry(),
        passwordGeneration = PasswordGenerationUseCase()
    )

    @Test
    fun unsupportedSiteOnlyRequiresManualAction() = runTest {
        val outcome = useCaseWithoutGateway.rotate(entry())

        assertEquals(RotationOutcome.ManualActionRequired(ENTRY_ID), outcome)
        assertTrue(repository.changes.isEmpty())
        assertEquals(0, gateway.requests.size)
    }

    @Test
    fun supportedSiteRotatesPasswordAndUpdatesRepository() = runTest {
        gateway.result = RotationGatewayResult.Success

        val outcome = useCaseWithGateway.rotate(entry())

        assertEquals(RotationOutcome.AutomaticallyRotated(ENTRY_ID), outcome)
        val request = gateway.requests.single()
        assertEquals("secure.example", request.siteHost)
        assertEquals("користувач", request.username)
        assertTrue(request.newPassword.length == RotationConstants.ROTATION_PASSWORD_LENGTH)
        assertNotEquals(OLD_PASSWORD, request.newPassword)
        assertEquals(listOf(ENTRY_ID to request.newPassword), repository.changes)
    }

    @Test
    fun offlineGatewayKeepsExistingPasswordAndAllowsRetry() = runTest {
        gateway.result = RotationGatewayResult.Failure(RotationGatewayError.NETWORK_UNAVAILABLE)

        val outcome = useCaseWithGateway.rotate(entry())

        assertEquals(RotationOutcome.RetryLater(ENTRY_ID), outcome)
        assertTrue(repository.changes.isEmpty())
    }

    @Test
    fun rejectedChangeDoesNotModifyPassword() = runTest {
        gateway.result = RotationGatewayResult.Failure(RotationGatewayError.REJECTED)

        val outcome = useCaseWithGateway.rotate(entry())

        assertEquals(RotationOutcome.Failed(ENTRY_ID), outcome)
        assertTrue(repository.changes.isEmpty())
    }

    private fun entry() = PasswordEntry(
        id = ENTRY_ID,
        serviceName = "Навчальний сервіс",
        username = "користувач",
        password = OLD_PASSWORD,
        website = "https://www.secure.example/login",
        category = "Інше",
        notes = ""
    )

    private companion object {
        const val ENTRY_ID = 7
        const val OLD_PASSWORD = "старий-тестовий-пароль"
    }
}

private class FakeGateway(
    private val supportedHost: String
) : AutomaticPasswordRotationGateway {
    override val integrationName: String = "Навчальна інтеграція"
    val requests = mutableListOf<RotationRequest>()
    var result: RotationGatewayResult = RotationGatewayResult.Success

    override fun supports(siteHost: String): Boolean = siteHost == supportedHost

    override suspend fun changePassword(request: RotationRequest): RotationGatewayResult {
        requests += request
        return result
    }
}

private class RecordingPasswordRepository : PasswordRepository {
    val changes = mutableListOf<Pair<Int, String>>()

    override fun observePasswords(): Flow<List<PasswordEntry>> = flowOf(emptyList())

    override fun observePassword(id: Int): Flow<PasswordEntry?> = flowOf(null)

    override suspend fun addPassword(password: PasswordEntry) = Unit

    override suspend fun setMarked(id: Int, marked: Boolean) = Unit

    override suspend fun changePassword(id: Int, newPassword: String) {
        changes += id to newPassword
    }
}
