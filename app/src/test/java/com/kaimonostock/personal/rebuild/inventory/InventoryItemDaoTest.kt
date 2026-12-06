package com.kaimonostock.personal.rebuild.inventory

import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryItemDaoTest {

    @Test
    fun testDaoInterfaceStructureAndMethodsExist() {
        val methods = InventoryItemDao::class.java.methods
        val methodNames = methods.map { it.name }

        assertTrue("getAllItems should exist", methodNames.contains("getAllItems"))
        assertTrue("getAllItemsList should exist", methodNames.contains("getAllItemsList"))
        assertTrue("getItemById should exist", methodNames.contains("getItemById"))
        assertTrue("insertItem should exist", methodNames.contains("insertItem"))
        assertTrue("updateStockStatus should exist", methodNames.contains("updateStockStatus"))
        assertTrue("updateItem should exist", methodNames.contains("updateItem"))
        assertTrue("deleteItemById should exist", methodNames.contains("deleteItemById"))
    }
}
