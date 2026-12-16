package com.example.passwordmanager.core.security.crypto

object VaultSecurityConstants {
    const val VAULT_KEY_SIZE_BYTES = 32
    const val GCM_NONCE_SIZE_BYTES = 12
    const val GCM_TAG_SIZE_BITS = 128
    const val PASSPHRASE_SALT_SIZE_BYTES = 16
    const val PASSPHRASE_DERIVATION_ITERATIONS = 210_000
    const val ENCRYPTED_FIELD_VERSION = "v1"
    const val VAULT_LOCKED_ERROR = "Сховище заблоковане"
}
