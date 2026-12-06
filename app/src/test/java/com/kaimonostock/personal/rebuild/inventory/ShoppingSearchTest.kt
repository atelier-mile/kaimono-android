package com.kaimonostock.personal.rebuild.inventory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingSearchTest {

    data class TestItem(
        val id: String,
        val name: String,
        val inStock: Boolean,
        val estimatedPrice: Int? = null
    )

    @Test
    fun testNameSearchSupportsPartialNamesSpacesWidthAndKanaVariations() {
        val testCases = listOf(
            "牛乳" to "牛",
            "牛乳" to " 牛乳 ",
            "ティッシュ" to "てぃっしゅ",
            "ミルク" to "ﾐﾙｸ",
            "ABC" to "ａｂｃ",
            "豆乳 牛乳" to "牛乳 豆乳"
        )

        for ((name, query) in testCases) {
            assertTrue("Expected matchesItemName('$name', '$query') to be true", matchesItemName(name, query))
        }

        assertTrue("Empty query should match everything", matchesItemName("牛乳", ""))
        assertFalse("Non-matching query should return false", matchesItemName("牛乳", "洗剤"))
    }

    @Test
    fun testSearchFollowsCurrentStockWithoutModifyingProducts() {
        val items = listOf(
            TestItem(id = "milk", name = "牛乳", inStock = false, estimatedPrice = 250),
            TestItem(id = "tea", name = "お茶", inStock = true)
        )

        val originalJson = items.toString()

        val result = items.filter { !it.inStock && matchesItemName(it.name, "乳") }
        assertEquals(listOf("milk"), result.map { it.id })
        assertEquals(originalJson, items.toString())

        val updated = items.map { it.copy(inStock = true) }
        val updatedResult = updated.filter { !it.inStock && matchesItemName(it.name, "乳") }
        assertEquals(0, updatedResult.size)
    }
}
