package com.example.passwordmanager.ui.generator

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.example.passwordmanager.R
import com.example.passwordmanager.domain.generator.PasswordGenerationConfig
import com.example.passwordmanager.domain.generator.PasswordGenerationError
import com.example.passwordmanager.domain.generator.PasswordGenerationResult
import com.example.passwordmanager.domain.generator.PasswordGenerationUseCase
import com.example.passwordmanager.domain.generator.PasswordGeneratorConstants
import com.example.passwordmanager.domain.generator.PasswordStrength
import com.example.passwordmanager.domain.generator.PasswordStrengthAssessment
import com.example.passwordmanager.domain.generator.PasswordStrengthUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

data class GeneratorUiState(
    val length: Int = PasswordGeneratorConstants.DEFAULT_LENGTH,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true,
    val password: String = "",
    val assessment: PasswordStrengthAssessment? = null,
    @StringRes val errorRes: Int? = null
)

/** Керує станом генератора; правила генерації та оцінки лежать у домені. */
class GeneratorViewModel(
    private val generatePassword: PasswordGenerationUseCase,
    private val assessStrength: PasswordStrengthUseCase
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(GeneratorUiState())
    val uiState: StateFlow<GeneratorUiState> = mutableUiState.asStateFlow()

    init {
        generateNewPassword()
    }

    fun onLengthChange(value: Float) {
        val length = value.roundToInt().coerceIn(
            PasswordGeneratorConstants.MIN_LENGTH,
            PasswordGeneratorConstants.MAX_LENGTH
        )
        updateConfig { copy(length = length) }
    }

    fun onUppercaseChange(value: Boolean) = updateConfig { copy(includeUppercase = value) }

    fun onLowercaseChange(value: Boolean) = updateConfig { copy(includeLowercase = value) }

    fun onDigitsChange(value: Boolean) = updateConfig { copy(includeDigits = value) }

    fun onSymbolsChange(value: Boolean) = updateConfig { copy(includeSymbols = value) }

    fun onGenerateClick() {
        generateNewPassword()
    }

    private fun updateConfig(update: GeneratorUiState.() -> GeneratorUiState) {
        mutableUiState.update { it.update().copy(errorRes = null) }
    }

    private fun generateNewPassword() {
        val state = mutableUiState.value
        val config = PasswordGenerationConfig(
            length = state.length,
            includeUppercase = state.includeUppercase,
            includeLowercase = state.includeLowercase,
            includeDigits = state.includeDigits,
            includeSymbols = state.includeSymbols
        )
        when (val result = generatePassword.generate(config)) {
            is PasswordGenerationResult.Success -> mutableUiState.update {
                it.copy(
                    password = result.password,
                    assessment = assessStrength.assess(result.password),
                    errorRes = null
                )
            }
            is PasswordGenerationResult.Failure -> mutableUiState.update {
                it.copy(
                    password = "",
                    assessment = null,
                    errorRes = result.error.toMessageRes()
                )
            }
        }
    }

    @StringRes
    private fun PasswordGenerationError.toMessageRes(): Int = when (this) {
        PasswordGenerationError.LengthOutOfRange ->
            R.string.generator_error_length_out_of_range
        PasswordGenerationError.NoCharacterGroup ->
            R.string.generator_error_no_character_group
    }
}

@StringRes
fun PasswordStrength.labelRes(): Int = when (this) {
    PasswordStrength.VERY_WEAK -> R.string.strength_very_weak
    PasswordStrength.WEAK -> R.string.strength_weak
    PasswordStrength.FAIR -> R.string.strength_fair
    PasswordStrength.GOOD -> R.string.strength_good
    PasswordStrength.STRONG -> R.string.strength_strong
}
