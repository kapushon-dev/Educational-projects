package com.example.passwordmanager.domain.generator

import java.security.SecureRandom

class PasswordGenerationUseCase(
    private val secureRandom: SecureRandom = SecureRandom()
) {
    fun generate(config: PasswordGenerationConfig): PasswordGenerationResult {
        if (config.length !in PasswordGeneratorConstants.MIN_LENGTH..PasswordGeneratorConstants.MAX_LENGTH) {
            return PasswordGenerationResult.Failure(PasswordGenerationError.LengthOutOfRange)
        }

        val groups = buildList {
            if (config.includeUppercase) add(UPPERCASE)
            if (config.includeLowercase) add(LOWERCASE)
            if (config.includeDigits) add(DIGITS)
            if (config.includeSymbols) add(SYMBOLS)
        }
        if (groups.isEmpty()) {
            return PasswordGenerationResult.Failure(PasswordGenerationError.NoCharacterGroup)
        }

        val password = CharArray(config.length)
        groups.forEachIndexed { index, group ->
            if (index < password.size) {
                password[index] = group[secureRandom.nextInt(group.length)]
            }
        }
        val allCharacters = groups.joinToString(separator = "")
        for (index in password.indices) {
            if (password[index] == '\u0000') {
                password[index] = allCharacters[secureRandom.nextInt(allCharacters.length)]
            }
        }
        password.shuffleBySecureRandom(secureRandom)
        return PasswordGenerationResult.Success(String(password))
    }

    private fun CharArray.shuffleBySecureRandom(random: SecureRandom) {
        for (index in indices.reversed()) {
            val swapIndex = random.nextInt(index + 1)
            val temporary = this[index]
            this[index] = this[swapIndex]
            this[swapIndex] = temporary
        }
    }

    private companion object {
        const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
        const val DIGITS = "0123456789"
        const val SYMBOLS = "!@#$%^&*()-_=+[]{}"
    }
}
