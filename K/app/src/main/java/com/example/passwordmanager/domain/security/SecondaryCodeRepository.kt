package com.example.passwordmanager.domain.security

/**
 * Керування другим кодом доступу до сховища.
 * Другий код відкриває те саме сховище, що й основна кодова фраза, але сесія
 * з ним не може змінювати налаштування безпеки (див. [OwnerAccessRequiredException]).
 */
interface SecondaryCodeRepository {
    /** Повертає true, якщо другий код доступу вже задано. */
    suspend fun hasSecondaryCode(): Boolean

    /**
     * Задає або замінює другий код доступу.
     * @throws OwnerAccessRequiredException якщо сховище відкрито не основною кодовою фразою
     * @throws SecondaryCodeConflictException якщо код збігається з основною кодовою фразою
     */
    suspend fun setSecondaryCode(code: CharArray)

    /** Видаляє другий код доступу; після цього ним більше не можна відкрити сховище. */
    suspend fun removeSecondaryCode()
}
