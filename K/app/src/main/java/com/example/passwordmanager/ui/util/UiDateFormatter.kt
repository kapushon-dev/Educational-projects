package com.example.passwordmanager.ui.util

import java.text.DateFormat
import java.util.Date
import java.util.Locale

/** Технічні значення форматування дат для українського інтерфейсу. */
object UiDateFormatterConstants {
    const val LOCALE_TAG = "uk-UA"
}

/** Форматує часові позначки для показу в інтерфейсі українською мовою. */
object UiDateFormatter {
    private val uiLocale: Locale = Locale.forLanguageTag(UiDateFormatterConstants.LOCALE_TAG)

    fun formatDateTime(millis: Long): String? {
        if (millis <= 0L) return null
        return DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT,
            uiLocale
        ).format(Date(millis))
    }
}
