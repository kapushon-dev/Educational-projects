package com.example.passwordmanager.domain.generator

object PasswordGeneratorConstants {
    const val MIN_LENGTH = 8
    const val MAX_LENGTH = 128
    const val DEFAULT_LENGTH = 20
}

enum class PasswordStrength(val score: Int) {
    VERY_WEAK(0),
    WEAK(1),
    FAIR(2),
    GOOD(3),
    STRONG(4)
}

data class PasswordGenerationConfig(
    val length: Int = 20,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true
)

sealed interface PasswordGenerationError {
    data object LengthOutOfRange : PasswordGenerationError
    data object NoCharacterGroup : PasswordGenerationError
}

sealed interface PasswordGenerationResult {
    data class Success(val password: String) : PasswordGenerationResult
    data class Failure(val error: PasswordGenerationError) : PasswordGenerationResult
}

data class PasswordStrengthAssessment(
    val strength: PasswordStrength,
    val entropyBits: Double
)
