package com.example.passwordmanager.domain.generator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordGenerationUseCaseTest {
    private val useCase = PasswordGenerationUseCase()

    @Test
    fun generatorProducesRequestedLengthAndEveryEnabledGroup() {
        val result = useCase.generate(
            PasswordGenerationConfig(
                length = 24,
                includeUppercase = true,
                includeLowercase = true,
                includeDigits = true,
                includeSymbols = true
            )
        )

        val password = (result as PasswordGenerationResult.Success).password
        assertEquals(24, password.length)
        assertTrue(password.any(Char::isUpperCase))
        assertTrue(password.any(Char::isLowerCase))
        assertTrue(password.any(Char::isDigit))
        assertTrue(password.any { !it.isLetterOrDigit() })
    }

    @Test
    fun generatorRejectsInvalidLength() {
        val result = useCase.generate(
            PasswordGenerationConfig(length = PasswordGeneratorConstants.MIN_LENGTH - 1)
        )
        assertEquals(
            PasswordGenerationError.LengthOutOfRange,
            (result as PasswordGenerationResult.Failure).error
        )
    }

    @Test
    fun generatorRejectsEmptyCharacterSelection() {
        val result = useCase.generate(
            PasswordGenerationConfig(
                includeUppercase = false,
                includeLowercase = false,
                includeDigits = false,
                includeSymbols = false
            )
        )
        assertEquals(
            PasswordGenerationError.NoCharacterGroup,
            (result as PasswordGenerationResult.Failure).error
        )
    }
}
