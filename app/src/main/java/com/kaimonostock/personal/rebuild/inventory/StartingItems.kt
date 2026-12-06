package com.kaimonostock.personal.rebuild.inventory

val startingItems: List<InventoryItem> = listOf(
    InventoryItem(id = "rice", name = "お米", category = ItemCategory.FOOD, frequency = ShoppingFrequency.ALWAYS, inStock = true),
    InventoryItem(id = "eggs", name = "たまご", category = ItemCategory.FOOD, frequency = ShoppingFrequency.ALWAYS, inStock = true),
    InventoryItem(id = "bread", name = "食パン", category = ItemCategory.FOOD, frequency = ShoppingFrequency.SOMETIMES, inStock = false),
    InventoryItem(id = "milk", name = "牛乳", category = ItemCategory.DRINK, frequency = ShoppingFrequency.ALWAYS, inStock = false),
    InventoryItem(id = "tea", name = "お茶", category = ItemCategory.DRINK, frequency = ShoppingFrequency.SOMETIMES, inStock = true),
    InventoryItem(id = "tissue", name = "ティッシュ", category = ItemCategory.DAILY, frequency = ShoppingFrequency.ALWAYS, inStock = false),
    InventoryItem(id = "detergent", name = "洗剤", category = ItemCategory.DAILY, frequency = ShoppingFrequency.SOMETIMES, inStock = true)
)
