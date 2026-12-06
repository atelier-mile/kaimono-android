package com.kaimonostock.personal.rebuild.inventory

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO インターフェース
 * 品物データの全件取得 (Flow 監視)、新規追加、在庫ステータス更新、品物更新、削除を定義。
 */
@Dao
interface InventoryItemDao {

    /**
     * 全品物を登録順 (SQLite rowid 昇順) でリアルタイム監視する Flow を取得。
     * 「在庫一覧」と「買うもの」の両画面が同一の Flow を購読することで同期する。
     */
    @Query("SELECT * FROM inventory_items ORDER BY rowid ASC")
    fun getAllItems(): Flow<List<InventoryItemEntity>>

    /**
     * 全品物を1回限りのリストとして取得。
     */
    @Query("SELECT * FROM inventory_items ORDER BY rowid ASC")
    suspend fun getAllItemsList(): List<InventoryItemEntity>

    /**
     * ID指定で特定品物を1件取得。
     */
    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getItemById(id: String): InventoryItemEntity?

    /**
     * 品物の新規登録。
     * 既存の同じIDを持つ品物は上書きせず無視 (OnConflictStrategy.IGNORE) する。
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: InventoryItemEntity): Long

    /**
     * 指定IDの品物の在庫状態(in_stock)のみを更新。
     * 名前、カテゴリー、買う頻度、金額、アイコン等の他項目は維持保持される。
     */
    @Query("UPDATE inventory_items SET in_stock = :inStock WHERE id = :id")
    suspend fun updateStockStatus(id: String, inStock: Boolean): Int

    /**
     * 品物の全項目更新（編集用）。
     */
    @Update
    suspend fun updateItem(item: InventoryItemEntity): Int

    /**
     * 指定IDの品物を削除（「一度だけ」品の「買って削除」等用）。
     */
    @Query("DELETE FROM inventory_items WHERE id = :id")
    suspend fun deleteItemById(id: String): Int
}
