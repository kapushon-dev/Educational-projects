package com.example.passwordmanager.domain.rotation

/** Спільні межі та технічні значення керування строком дії паролів. */
object RotationConstants {
    /** Типовий строк дії — три місяці. */
    const val DEFAULT_INTERVAL_DAYS = 90
    const val MIN_INTERVAL_DAYS = 7
    const val MAX_INTERVAL_DAYS = 365
    const val DUE_SOON_DAYS = 7L
    const val REMINDER_HOUR = 9
    const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    const val ROTATION_PASSWORD_LENGTH = 24
    const val WORK_NAME = "password-rotation-reminders"
    const val WORK_TAG = "password-rotation"
    const val NOTIFICATION_CHANNEL_ID = "password_rotation_reminders"
    const val NOTIFICATION_ID = 4101
    const val RETRY_BACKOFF_SECONDS = 30L
    const val INVALID_POLICY_MESSAGE = "Некоректний інтервал строку дії"
}

/** Локальна політика строку дії паролів. */
data class RotationPolicy(
    val intervalDays: Int = RotationConstants.DEFAULT_INTERVAL_DAYS,
    val remindersEnabled: Boolean = true
) {
    /** Повертає помилку, якщо інтервал виходить за дозволені межі. */
    fun validationError(): RotationPolicyError? = when {
        intervalDays < RotationConstants.MIN_INTERVAL_DAYS -> RotationPolicyError.INTERVAL_TOO_SHORT
        intervalDays > RotationConstants.MAX_INTERVAL_DAYS -> RotationPolicyError.INTERVAL_TOO_LONG
        else -> null
    }
}

enum class RotationPolicyError {
    INTERVAL_TOO_SHORT,
    INTERVAL_TOO_LONG
}

enum class RotationStatus {
    CURRENT,
    DUE_SOON,
    OVERDUE
}

/** Стан строку дії одного запису без розкриття пароля. */
data class PasswordRotationState(
    val entryId: Int,
    val serviceName: String,
    val username: String,
    val website: String,
    val lastChangedAtMillis: Long,
    val expiresAtMillis: Long,
    val daysUntilExpiry: Long,
    val status: RotationStatus
) {
    val isActionRequired: Boolean
        get() = status != RotationStatus.CURRENT
}

/** Мінімальні дані запису, потрібні фоновому нагадуванню. */
data class RotationTimestamp(
    val entryId: Int,
    val lastChangedAtMillis: Long
)
