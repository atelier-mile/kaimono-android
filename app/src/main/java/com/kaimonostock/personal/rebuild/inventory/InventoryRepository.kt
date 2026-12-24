package com.kaimonostock.personal.rebuild.inventory

import com.kaimonostock.personal.rebuild.appearance.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class InventoryRepository(private val dao: InventoryItemDao) {

    val itemsFlow: Flow<List<InventoryItem>> = dao.getAllItems()
        .map { entities ->
            entities.map { it.toDomainModel() }
        }

    suspend fun initializeIfNeeded(preferencesRepository: PreferencesRepository) {
        if (preferencesRepository.isInitialSamplesInserted()) {
            return // 初回サンプル登録済みのため再登録しない (空のリストも維持される)
        }

        val existing = dao.getAllItemsList()
        if (existing.isEmpty()) {
            for (item in startingItems) {
                dao.insertItem(InventoryItemEntity.fromDomainModel(item))
            }
        }
        // 全件正常投入完了後に初回登録完了フラグをオンにする (失敗時は再試行可能)
        preferencesRepository.setInitialSamplesInserted(true)
    }

    suspend fun addItem(item: NewItem) {
        val newId = "${System.currentTimeMillis()}-${(100000..999999).random()}"
        val newItem = InventoryItem(
            id = newId,
            name = item.name,
            category = item.category,
            frequency = item.frequency,
            inStock = item.inStock,
            estimatedPrice = item.estimatedPrice,
            icon = item.icon
        )
        dao.insertItem(InventoryItemEntity.fromDomainModel(newItem))
    }

    suspend fun updateItem(
        itemId: String,
        name: String,
        category: ItemCategory,
        frequency: ShoppingFrequency,
        estimatedPrice: Long?,
        icon: String?
    ) {
        val existing = dao.getItemById(itemId) ?: return
        val updated = existing.copy(
            name = name,
            category = category.name,
            frequency = frequency.name,
            estimatedPrice = estimatedPrice,
            icon = icon
        )
        dao.updateItem(updated)
    }

    suspend fun toggleStock(itemId: String) {
        val existing = dao.getItemById(itemId) ?: return
        dao.updateStockStatus(itemId, !existing.inStock)
    }

    suspend fun removeItem(itemId: String) {
        dao.deleteItemById(itemId)
    }

    data class NewItem(
        val name: String,
        val category: ItemCategory,
        val frequency: ShoppingFrequency,
        val estimatedPrice: Long? = null,
        val icon: String? = null,
        val inStock: Boolean = true
    )
}
