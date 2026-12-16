package com.example.passwordmanager

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/** Перевіряє запуск інструментованого тесту на пристрої. */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Отримує контекст застосунку, що перевіряється.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.passwordmanager", appContext.packageName)
    }
}