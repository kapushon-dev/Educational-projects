package com.example.passwordmanager.domain.rotation

import java.net.URI

/** Опис підтримки автоматичної ротації для конкретного сайту. */
sealed interface SiteRotationCapability {
    data class Automatic(val integrationName: String) : SiteRotationCapability
    data object Manual : SiteRotationCapability
}

/** Запит на зміну пароля через безпечну інтеграцію сайту. */
data class RotationRequest(
    val siteHost: String,
    val username: String,
    val newPassword: String
)

sealed interface RotationGatewayResult {
    data object Success : RotationGatewayResult
    data class Failure(val error: RotationGatewayError) : RotationGatewayResult
}

enum class RotationGatewayError {
    NETWORK_UNAVAILABLE,
    REJECTED,
    UNSUPPORTED_SITE
}

/**
 * Безпечна інтеграція сайту, яка справді вміє змінити пароль.
 * У локальній збірці немає жодної такої інтеграції, тому реєстр порожній.
 */
interface AutomaticPasswordRotationGateway {
    val integrationName: String

    fun supports(siteHost: String): Boolean

    suspend fun changePassword(request: RotationRequest): RotationGatewayResult
}

/**
 * Реєстр перевірених інтеграцій. Якщо сайту немає в реєстрі, застосунок
 * показує інструкцію для ручної зміни й не вдає, що ротація відбулася.
 */
class RotationSiteRegistry(
    gateways: List<AutomaticPasswordRotationGateway> = emptyList()
) {
    private val integrations = gateways.toList()

    fun gatewayFor(website: String): AutomaticPasswordRotationGateway? {
        val host = SiteHostNormalizer.normalize(website) ?: return null
        return integrations.firstOrNull { gateway -> gateway.supports(host) }
    }

    fun capabilityFor(website: String): SiteRotationCapability {
        val gateway = gatewayFor(website) ?: return SiteRotationCapability.Manual
        return SiteRotationCapability.Automatic(gateway.integrationName)
    }
}

/** Перетворює адресу сайту на нормалізоване ім'я хоста. */
object SiteHostNormalizer {
    private const val WWW_PREFIX = "www."
    private const val SCHEME_SEPARATOR = "://"
    private const val DEFAULT_SCHEME = "https://"

    fun normalize(website: String): String? {
        val trimmed = website.trim()
        if (trimmed.isEmpty()) return null
        val withScheme = if (SCHEME_SEPARATOR in trimmed) trimmed else DEFAULT_SCHEME + trimmed
        val host = runCatching { URI(withScheme).host }.getOrNull() ?: return null
        return host
            .lowercase()
            .removePrefix(WWW_PREFIX)
            .takeIf { it.isNotBlank() }
    }
}
