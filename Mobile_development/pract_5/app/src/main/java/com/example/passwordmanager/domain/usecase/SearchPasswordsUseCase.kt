package com.example.passwordmanager.domain.usecase

import com.example.passwordmanager.domain.model.PasswordEntry
import com.example.passwordmanager.domain.model.PasswordSearchCriteria
import com.example.passwordmanager.domain.repository.PasswordRepository
import kotlinx.coroutines.flow.first
import java.util.Locale

/**
 * Searches password metadata.
 *
 * Input: [PasswordSearchCriteria] and a result limit from 1 to 100. Returns matching [PasswordEntry]s.
 * Rules: trims and matches text case-insensitively across service, username, and category; optionally
 * filters by category; sorts by service name and returns no more than the requested limit.
 * Uses [PasswordRepository.observePasswords] to load entries.
 */
class SearchPasswordsUseCase(
    private val passwordRepository: PasswordRepository
) {
    suspend operator fun invoke(
        criteria: PasswordSearchCriteria,
        limit: Int = DEFAULT_LIMIT
    ): List<PasswordEntry> {
        require(limit in 1..MAX_LIMIT) {
            "Кількість результатів має бути від 1 до $MAX_LIMIT"
        }

        val query = criteria.query.trim()
        val category = criteria.category?.trim()?.takeIf { it.isNotEmpty() }

        return passwordRepository.observePasswords().first()
            .asSequence()
            .filter { password ->
                val matchesQuery = query.isEmpty() ||
                    password.serviceName.contains(query, ignoreCase = true) ||
                    password.username.contains(query, ignoreCase = true) ||
                    password.category.contains(query, ignoreCase = true)
                val matchesCategory = category == null ||
                    password.category.equals(category, ignoreCase = true)
                matchesQuery && matchesCategory
            }
            .sortedBy { it.serviceName.lowercase(Locale.ROOT) }
            .take(limit)
            .toList()
    }

    private companion object {
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 100
    }
}