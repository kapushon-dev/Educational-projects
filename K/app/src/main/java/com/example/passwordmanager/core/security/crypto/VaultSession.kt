package com.example.passwordmanager.core.security.crypto

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Режим поточної сесії сховища. */
enum class VaultAccessMode {
    LOCKED,
    OWNER,
    SECONDARY
}

class VaultSession {
    private val lock = Any()
    private var keyBytes: ByteArray? = null
    private val mutableIsUnlocked = MutableStateFlow(false)
    private val mutableAccessMode = MutableStateFlow(VaultAccessMode.LOCKED)

    val isUnlocked: StateFlow<Boolean> = mutableIsUnlocked.asStateFlow()
    val accessMode: StateFlow<VaultAccessMode> = mutableAccessMode.asStateFlow()

    /** Відкриває сесію власника сховища. */
    fun unlock(key: ByteArray) {
        openSession(key, VaultAccessMode.OWNER)
    }

    /** Відкриває сесію, розблоковану другим кодом доступу (без прав на налаштування безпеки). */
    fun unlockSecondary(key: ByteArray) {
        openSession(key, VaultAccessMode.SECONDARY)
    }

    fun lock() {
        synchronized(lock) {
            keyBytes?.fill(0)
            keyBytes = null
            mutableIsUnlocked.value = false
            mutableAccessMode.value = VaultAccessMode.LOCKED
        }
    }

    fun <T> withKey(action: (ByteArray) -> T): T = synchronized(lock) {
        val activeKey = checkNotNull(keyBytes) {
            VaultSecurityConstants.VAULT_LOCKED_ERROR
        }.copyOf()
        try {
            action(activeKey)
        } finally {
            activeKey.fill(0)
        }
    }

    private fun openSession(key: ByteArray, mode: VaultAccessMode) {
        require(key.size == VaultSecurityConstants.VAULT_KEY_SIZE_BYTES)
        synchronized(lock) {
            keyBytes?.fill(0)
            keyBytes = key.copyOf()
            mutableIsUnlocked.value = true
            mutableAccessMode.value = mode
        }
    }
}
