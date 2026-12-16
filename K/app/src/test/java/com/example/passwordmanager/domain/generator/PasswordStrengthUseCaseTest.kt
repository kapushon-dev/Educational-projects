package com.example.passwordmanager.domain.generator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordStrengthUseCaseTest {
    private val useCase = PasswordStrengthUseCase()

    @Test
    fun shortRepeatedCharactersAreWeak() {
        val assessment = useCase.assess("aaaa")
        assertTrue(assessment.strength.score <= PasswordStrength.WEAK.score)
    }

    @Test
    fun diverseLongPasswordIsStrong() {
        val assessment = useCase.assess("A9!qL2#vX7\$mP4&")
        assertTrue(
            assessment.strength == PasswordStrength.GOOD ||
                assessment.strength == PasswordStrength.STRONG
        )
        assertTrue(assessment.entropyBits >= PasswordStrengthConstants.FAIR_ENTROPY)
    }

    @Test
    fun emptyPasswordHasNoEntropy() {
        val assessment = useCase.assess("")
        assertEquals(0.0, assessment.entropyBits, 0.0)
        assertEquals(PasswordStrength.VERY_WEAK, assessment.strength)
    }
}
