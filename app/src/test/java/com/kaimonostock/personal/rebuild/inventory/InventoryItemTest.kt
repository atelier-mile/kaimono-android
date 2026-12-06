package com.kaimonostock.personal.rebuild.inventory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryItemTest {

    @Test
    fun testInventoryItemDataModelFieldsAndOptionalValues() {
        val item = InventoryItem(
            id = "milk",
            name = "牛乳",
            category = ItemCategory.DRINK,
            frequency = ShoppingFrequency.ALWAYS,
            inStock = false,
            estimatedPrice = 220L,
            icon = "🥛"
        )

        assertEquals("milk", item.id)
        assertEquals("牛乳", item.name)
        assertEquals(ItemCategory.DRINK, item.category)
        assertEquals("飲み物", item.category.displayName)
        assertEquals(ShoppingFrequency.ALWAYS, item.frequency)
        assertEquals("いつも買う", item.frequency.displayName)
        assertEquals(false, item.inStock)
        assertEquals(220L, item.estimatedPrice)
        assertEquals("🥛", item.icon)
    }

    @Test
    fun testInventoryItemDefaultsForOptionalFields() {
        val item = InventoryItem(
            id = "rice",
            name = "お米",
            category = ItemCategory.FOOD,
            frequency = ShoppingFrequency.ALWAYS,
            inStock = true
        )

        assertNull(item.estimatedPrice)
        assertNull(item.icon)
        assertTrue(item.inStock)
    }

    @Test
    fun testEnumDisplayNameMapping() {
        assertEquals("食品", ItemCategory.FOOD.displayName)
        assertEquals("飲み物", ItemCategory.DRINK.displayName)
        assertEquals("日用品", ItemCategory.DAILY.displayName)

        assertEquals(ItemCategory.FOOD, ItemCategory.fromDisplayName("食品"))
        assertEquals(ItemCategory.DRINK, ItemCategory.fromDisplayName("飲み物"))
        assertEquals(ItemCategory.DAILY, ItemCategory.fromDisplayName("日用品"))

        assertEquals("いつも買う", ShoppingFrequency.ALWAYS.displayName)
        assertEquals("たまに買う", ShoppingFrequency.SOMETIMES.displayName)
        assertEquals("一度だけ", ShoppingFrequency.ONCE.displayName)

        assertEquals(ShoppingFrequency.ALWAYS, ShoppingFrequency.fromDisplayName("いつも買う"))
        assertEquals(ShoppingFrequency.SOMETIMES, ShoppingFrequency.fromDisplayName("たまに買う"))
        assertEquals(ShoppingFrequency.ONCE, ShoppingFrequency.fromDisplayName("一度だけ"))
    }
}
