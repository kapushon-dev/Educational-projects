package com.example.passwordmanager.domain.security

/** Сховище вже налаштовано, повторне створення заборонено. */
class VaultAlreadyConfiguredException : IllegalStateException()

/** Сховище ще не налаштовано або його метадані відсутні. */
class VaultNotConfiguredException : IllegalStateException()

/** Біометричний ключ став недійсним або зник; потрібне повторне налаштування. */
class BiometricKeyInvalidatedException(cause: Throwable? = null) : Exception(cause)

/** Дія доступна лише тоді, коли сховище відкрито основною кодовою фразою або біометрією. */
class OwnerAccessRequiredException : IllegalStateException()

/** Другий код доступу не може збігатися з основною кодовою фразою. */
class SecondaryCodeConflictException : IllegalArgumentException()
