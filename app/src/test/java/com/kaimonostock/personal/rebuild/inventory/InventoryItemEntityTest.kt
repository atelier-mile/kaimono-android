package com.kaimonostock.personal.rebuild.inventory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InventoryItemEntityTest {

    @Test
    fun testEntityConversionFromAndToDomainModel() {
        val domainItem = InventoryItem(
            id = "item-123",
            name = "たまご",
            category = ItemCategory.FOOD,
            frequency = ShoppingFrequency.ALWAYS,
            inStock = true,
            estimatedPrice = 250L,
            icon = "🥚"
        )

        val entity = InventoryItemEntity.fromDomainModel(domainItem)

        // Verify DB storage values
        assertEquals("item-123", entity.id)
        assertEquals("たまご", entity.name)
        assertEquals("FOOD", entity.category)
        assertEquals("ALWAYS", entity.frequency)
        assertEquals(true, entity.inStock)
        assertEquals(250L, entity.estimatedPrice)
        assertEquals("🥚", entity.icon)

        // Verify restoration back to domain model
        val restored = entity.toDomainModel()
        assertEquals(domainItem, restored)
    }

    @Test
    fun testEntityPreservesNullAndZeroPriceDistinctly() {
        val unpricedItem = InventoryItem(
            id = "tissue",
            name = "ティッシュ",
            category = ItemCategory.DAILY,
            frequency = ShoppingFrequency.SOMETIMES,
            inStock = false,
            estimatedPrice = null,
            icon = null
        )

        val zeroPricedItem = InventoryItem(
            id = "water",
            name = "水",
            category = ItemCategory.DRINK,
            frequency = ShoppingFrequency.ONCE,
            inStock = true,
            estimatedPrice = 0L,
            icon = null
        )

        val unpricedEntity = InventoryItemEntity.fromDomainModel(unpricedItem)
        val zeroPricedEntity = InventoryItemEntity.fromDomainModel(zeroPricedItem)

        assertNull(unpricedEntity.estimatedPrice)
        assertNull(unpricedEntity.icon)
        assertEquals(0L, zeroPricedEntity.estimatedPrice)

        assertEquals(null, unpricedEntity.toDomainModel().estimatedPrice)
        assertEquals(0L, zeroPricedEntity.toDomainModel().estimatedPrice)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testEntityThrowsExceptionOnUnknownCategory() {
        val unknownEntity = InventoryItemEntity(
            id = "unknown-1",
            name = "謎の品物",
            category = "存在しないカテゴリー",
            frequency = "ALWAYS",
            inStock = true
        )
        unknownEntity.toDomainModel()
    }

    @Test(expected = IllegalArgumentException::class)
    fun testEntityThrowsExceptionOnUnknownFrequency() {
        val unknownEntity = InventoryItemEntity(
            id = "unknown-2",
            name = "謎の品物2",
            category = "FOOD",
            frequency = "存在しない頻度",
            inStock = true
        )
        unknownEntity.toDomainModel()
    }
}
