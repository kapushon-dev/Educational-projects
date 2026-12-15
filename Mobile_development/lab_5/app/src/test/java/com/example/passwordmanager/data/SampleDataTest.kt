package com.example.passwordmanager.data

import com.example.passwordmanager.data.local.sampleItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDataTest {
    @Test
    fun sampleItemsHaveAtLeastEightUniqueIds() {
        assertTrue(sampleItems.size >= 8)
        assertEquals(sampleItems.size, sampleItems.map { it.id }.toSet().size)
    }

}
