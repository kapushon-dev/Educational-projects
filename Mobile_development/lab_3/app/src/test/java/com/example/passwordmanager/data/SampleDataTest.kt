package com.example.passwordmanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDataTest {
    @Test
    fun sampleItemsHaveAtLeastEightUniqueIds() {
        assertTrue(sampleItems.size >= 8)
        assertEquals(sampleItems.size, sampleItems.map { it.id }.toSet().size)
    }

    @Test
    fun findItemByIdReturnsMatchingItemOrNull() {
        assertEquals(sampleItems[0], findItemById(sampleItems[0].id))
        assertNull(findItemById(-1))
    }
}
