package com.kaimonostock.personal.rebuild.inventory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemFieldsTest {

    @Test
    fun testOptionalYenInputAcceptsZeroWholeNumbersFullWidthDigitsAndGroupedYen() {
        val testCases = listOf(
            "0" to 0L,
            "1250" to 1250L,
            "1,250" to 1250L,
            " １２５０ " to 1250L
        )

        for ((input, expected) in testCases) {
            assertEquals("Expected parseEstimatedPrice('$input') to be $expected", expected, parseEstimatedPrice(input))
        }

        assertNull("Empty string should parse as null", parseEstimatedPrice(""))
        assertNull("Whitespace string should parse as null", parseEstimatedPrice("   "))
    }

    @Test
    fun testInvalidYenNeverBecomesASavedPrice() {
        val invalidInputs = listOf(
            "-1", "1.5", "abc", "NaN", "Infinity", "1e3", "0x10", "1,2", "1,,250", ",", "9007199254740992"
        )

        for (input in invalidInputs) {
            assertNull("Expected parseEstimatedPrice('$input') to be null", parseEstimatedPrice(input))
        }

        val invalidValues: List<Any?> = listOf(
            null, "1250", -1, -1L, Double.NaN, Double.POSITIVE_INFINITY, 1.5, 9007199254740992L
        )

        for (value in invalidValues) {
            assertFalse("Expected isEstimatedPrice($value) to be false", isEstimatedPrice(value))
        }

        assertTrue("isEstimatedPrice(0) should be true", isEstimatedPrice(0))
        assertTrue("isEstimatedPrice(0L) should be true", isEstimatedPrice(0L))
        assertTrue("isEstimatedPrice(1250L) should be true", isEstimatedPrice(1250L))
        assertTrue("isEstimatedPrice(9007199254740991L) should be true", isEstimatedPrice(9007199254740991L))
    }

    @Test
    fun testItemIconsMaintains12IconsAndOrder() {
        val expectedIcons = listOf("🥛", "🧴", "🍚", "🍞", "🥚", "🍵", "🥫", "🧻", "🧼", "🧹", "🧺", "📦")
        assertEquals(12, itemIcons.size)
        assertEquals(expectedIcons, itemIcons)
    }
}
