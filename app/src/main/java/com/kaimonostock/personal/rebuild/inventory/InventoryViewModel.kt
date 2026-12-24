package com.kaimonostock.personal.rebuild.inventory

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaimonostock.personal.rebuild.appearance.AppearanceSettings
import com.kaimonostock.personal.rebuild.appearance.DisplaySize
import com.kaimonostock.personal.rebuild.appearance.PreferencesRepository
import com.kaimonostock.personal.rebuild.appearance.TextSize
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InventoryUiState(
    val items: List<InventoryItem> = emptyList(),
    val mode: AppMode = AppMode.SIMPLE,
    val appearance: AppearanceSettings = AppearanceSettings(),
    val isReady: Boolean = false,
    val canSave: Boolean = true,
    val errorMessage: String? = null
)

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val inventoryRepository = InventoryRepository(db.inventoryItemDao())
    private val preferencesRepository = PreferencesRepository(application)

    init {
        viewModelScope.launch {
            try {
                inventoryRepository.initializeIfNeeded(preferencesRepository)
            } catch (_: Exception) {
                // 初期投入失敗時はフラグをオンにせず次回再試行可能とする
            }
        }
    }

    val uiState: StateFlow<InventoryUiState> = combine(
        inventoryRepository.itemsFlow,
        preferencesRepository.appModeFlow.catch { emit(AppMode.SIMPLE) },
        preferencesRepository.appearanceSettingsFlow.catch { emit(AppearanceSettings()) }
    ) { items, mode, appearance ->
        InventoryUiState(
            items = items,
            mode = mode,
            appearance = appearance,
            isReady = true,
            canSave = true,
            errorMessage = null
        )
    }.catch { error ->
        emit(
            InventoryUiState(
                isReady = true,
                canSave = false,
                errorMessage = "保存データを読み込めません。元のデータは保持しています。上書きを防ぐため変更は保存しません。アプリを開き直してください。"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InventoryUiState()
    )

    fun addItem(name: String, category: ItemCategory, frequency: ShoppingFrequency, estimatedPrice: Long?, icon: String?, inStock: Boolean) {
        if (!uiState.value.canSave) return
        viewModelScope.launch {
            inventoryRepository.addItem(
                InventoryRepository.NewItem(
                    name = name,
                    category = category,
                    frequency = frequency,
                    estimatedPrice = estimatedPrice,
                    icon = icon,
                    inStock = inStock
                )
            )
        }
    }

    fun updateItem(itemId: String, name: String, category: ItemCategory, frequency: ShoppingFrequency, estimatedPrice: Long?, icon: String?) {
        if (!uiState.value.canSave) return
        viewModelScope.launch {
            inventoryRepository.updateItem(itemId, name, category, frequency, estimatedPrice, icon)
        }
    }

    fun toggleStock(itemId: String) {
        if (!uiState.value.canSave) return
        viewModelScope.launch {
            inventoryRepository.toggleStock(itemId)
        }
    }

    fun removeItem(itemId: String) {
        if (!uiState.value.canSave) return
        viewModelScope.launch {
            inventoryRepository.removeItem(itemId)
        }
    }

    fun setMode(mode: AppMode) {
        viewModelScope.launch {
            preferencesRepository.setAppMode(mode)
        }
    }

    fun setTextSize(textSize: TextSize) {
        viewModelScope.launch {
            preferencesRepository.setTextSize(textSize)
        }
    }

    fun setDisplaySize(displaySize: DisplaySize) {
        viewModelScope.launch {
            preferencesRepository.setDisplaySize(displaySize)
        }
    }

    fun setInventoryColumns(columns: Int) {
        viewModelScope.launch {
            preferencesRepository.setInventoryColumns(columns)
        }
    }
}
