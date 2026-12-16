package com.example.passwordmanager.domain.generator

import kotlin.math.log2

object PasswordStrengthConstants {
    const val VERY_WEAK_ENTROPY = 28.0
    const val WEAK_ENTROPY = 50.0
    const val FAIR_ENTROPY = 75.0
    const val GOOD_ENTROPY = 100.0
}

class PasswordStrengthUseCase {
    fun assess(password: String): PasswordStrengthAssessment {
        val poolSize = estimatePoolSize(password)
        val entropy = if (password.isEmpty()) 0.0 else password.length * log2(poolSize.toDouble())
        val strength = when {
            entropy < PasswordStrengthConstants.VERY_WEAK_ENTROPY -> PasswordStrength.VERY_WEAK
            entropy < PasswordStrengthConstants.WEAK_ENTROPY -> PasswordStrength.WEAK
            entropy < PasswordStrengthConstants.FAIR_ENTROPY -> PasswordStrength.FAIR
            entropy < PasswordStrengthConstants.GOOD_ENTROPY -> PasswordStrength.GOOD
            else -> PasswordStrength.STRONG
        }
        return PasswordStrengthAssessment(strength, entropy)
    }

    private fun estimatePoolSize(password: String): Int {
        var poolSize = 0
        if (password.any(Char::isLowerCase)) poolSize += 26
        if (password.any(Char::isUpperCase)) poolSize += 26
        if (password.any(Char::isDigit)) poolSize += 10
        if (password.any { !it.isLetterOrDigit() }) poolSize += 32
        return poolSize.coerceAtLeast(1)
    }
}
