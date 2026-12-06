package com.kaimonostock.personal.rebuild.inventory

/**
 * 品物のカテゴリー分類
 */
enum class ItemCategory(val displayName: String) {
    FOOD("食品"),
    DRINK("飲み物"),
    DAILY("日用品");

    companion object {
        fun fromDisplayName(displayName: String): ItemCategory? {
            return entries.find { it.displayName == displayName }
        }
    }
}

/**
 * 買う頻度
 */
enum class ShoppingFrequency(val displayName: String) {
    ALWAYS("いつも買う"),
    SOMETIMES("たまに買う"),
    ONCE("一度だけ");

    companion object {
        fun fromDisplayName(displayName: String): ShoppingFrequency? {
            return entries.find { it.displayName == displayName }
        }
    }
}

/**
 * アプリの表示モード
 */
enum class AppMode(val displayName: String) {
    SIMPLE("シンプルモード"),
    ADVANCED("アドバンスモード");

    companion object {
        fun fromValue(value: String): AppMode? {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName == value }
        }
    }
}

/**
 * 品物データモデル
 */
data class InventoryItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val frequency: ShoppingFrequency,
    val inStock: Boolean,
    val estimatedPrice: Long? = null,
    val icon: String? = null
)
