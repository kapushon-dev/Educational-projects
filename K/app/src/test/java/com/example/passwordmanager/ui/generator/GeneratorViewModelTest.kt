package com.example.passwordmanager.ui.generator

import com.example.passwordmanager.R
import com.example.passwordmanager.domain.generator.PasswordGenerationUseCase
import com.example.passwordmanager.domain.generator.PasswordStrengthUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratorViewModelTest {
    private val viewModel = GeneratorViewModel(
        generatePassword = PasswordGenerationUseCase(),
        assessStrength = PasswordStrengthUseCase()
    )

    @Test
    fun initialStateContainsGeneratedPasswordAndAssessment() {
        val state = viewModel.uiState.value

        assertEquals(20, state.password.length)
        assertNotNull(state.assessment)
        assertEquals(null, state.errorRes)
    }

    @Test
    fun generatesPasswordForSelectedLengthAndGroups() {
        viewModel.onLengthChange(32f)
        viewModel.onSymbolsChange(false)
        viewModel.onGenerateClick()

        val state = viewModel.uiState.value
        assertEquals(32, state.password.length)
        assertTrue(state.password.all { it.isLetterOrDigit() })
        assertEquals(null, state.errorRes)
    }

    @Test
    fun rejectsSelectionWithoutCharacterGroups() {
        viewModel.onUppercaseChange(false)
        viewModel.onLowercaseChange(false)
        viewModel.onDigitsChange(false)
        viewModel.onSymbolsChange(false)
        viewModel.onGenerateClick()

        val state = viewModel.uiState.value
        assertEquals("", state.password)
        assertEquals(R.string.generator_error_no_character_group, state.errorRes)
    }

    @Test
    fun lengthIsClampedToSupportedRange() {
        viewModel.onLengthChange(1_000f)

        assertEquals(128, viewModel.uiState.value.length)
    }
}
