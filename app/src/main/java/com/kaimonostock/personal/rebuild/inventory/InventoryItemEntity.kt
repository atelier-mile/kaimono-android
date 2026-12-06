package com.kaimonostock.personal.rebuild.inventory

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room保存用テーブル "inventory_items" のエンティティ
 * - id: 主キー (Primary Key)
 * - category / frequency: 列挙型(Enum)の定数名 ("FOOD", "ALWAYS"等) または日本語表記で保存。
 *   未知の値が検出された場合は例外(IllegalArgumentException)を発生させ、読み込みエラーとして上位へ伝える。
 * - estimatedPrice: Long? (null と 0L を明確に区別して保持)
 * - icon: String? (null で未設定を保持)
 */
@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "frequency")
    val frequency: String,

    @ColumnInfo(name = "in_stock")
    val inStock: Boolean,

    @ColumnInfo(name = "estimated_price")
    val estimatedPrice: Long? = null,

    @ColumnInfo(name = "icon")
    val icon: String? = null
) {
    /**
     * ドメインモデル InventoryItem への変換関数
     * 未知のカテゴリーや頻度の場合は例外を投げ、読み込みエラー処理へ回す。
     */
    fun toDomainModel(): InventoryItem {
        val domainCategory = ItemCategory.entries.find { it.name == category || it.displayName == category }
            ?: throw IllegalArgumentException("未知のカテゴリー: $category")

        val domainFrequency = ShoppingFrequency.entries.find { it.name == frequency || it.displayName == frequency }
            ?: throw IllegalArgumentException("未知の買う頻度: $frequency")

        return InventoryItem(
            id = id,
            name = name,
            category = domainCategory,
            frequency = domainFrequency,
            inStock = inStock,
            estimatedPrice = estimatedPrice,
            icon = icon
        )
    }

    companion object {
        /**
         * ドメインモデル InventoryItem からの生成関数
         */
        fun fromDomainModel(item: InventoryItem): InventoryItemEntity {
            return InventoryItemEntity(
                id = item.id,
                name = item.name,
                category = item.category.name,
                frequency = item.frequency.name,
                inStock = item.inStock,
                estimatedPrice = item.estimatedPrice,
                icon = item.icon
            )
        }
    }
}
