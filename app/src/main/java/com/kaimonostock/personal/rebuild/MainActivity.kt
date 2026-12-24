package com.kaimonostock.personal.rebuild

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.kaimonostock.personal.rebuild.inventory.InventoryItem
import com.kaimonostock.personal.rebuild.inventory.InventoryViewModel
import com.kaimonostock.personal.rebuild.ui.AppTabsScreen
import com.kaimonostock.personal.rebuild.ui.AppearanceScale
import com.kaimonostock.personal.rebuild.ui.ItemFormModal
import com.kaimonostock.personal.rebuild.ui.ModeSettingsModal

class MainActivity : ComponentActivity() {

    private val viewModel: InventoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val uiState by viewModel.uiState.collectAsState()

                    var isSettingsVisible by remember { mutableStateOf(false) }
                    var isFormVisible by remember { mutableStateOf(false) }
                    var editingItem by remember { mutableStateOf<InventoryItem?>(null) }

                    AppearanceScale(uiState.appearance) {
                        AppTabsScreen(
                            uiState = uiState,
                            onOpenSettings = { isSettingsVisible = true },
                            onToggleStock = { viewModel.toggleStock(it) },
                            onAddItem = {
                                editingItem = null
                                isFormVisible = true
                            },
                            onEditItem = { item ->
                                editingItem = item
                                isFormVisible = true
                            },
                            onRemoveItem = { viewModel.removeItem(it) }
                        )
                    }

                    ItemFormModal(
                        visible = isFormVisible,
                        item = editingItem,
                        mode = uiState.mode,
                        appearance = uiState.appearance,
                        onClose = {
                            isFormVisible = false
                            editingItem = null
                        },
                        onDelete = { itemId ->
                            viewModel.removeItem(itemId)
                            isFormVisible = false
                            editingItem = null
                        },
                        onSave = { name, category, frequency, estimatedPrice, icon, inStock ->
                            val currentEditing = editingItem
                            if (currentEditing != null) {
                                viewModel.updateItem(
                                    itemId = currentEditing.id,
                                    name = name,
                                    category = category,
                                    frequency = frequency,
                                    estimatedPrice = estimatedPrice,
                                    icon = icon
                                )
                            } else {
                                viewModel.addItem(
                                    name = name,
                                    category = category,
                                    frequency = frequency,
                                    estimatedPrice = estimatedPrice,
                                    icon = icon,
                                    inStock = inStock
                                )
                            }
                            isFormVisible = false
                            editingItem = null
                        }
                    )

                    ModeSettingsModal(
                        visible = isSettingsVisible,
                        mode = uiState.mode,
                        settings = uiState.appearance,
                        onClose = { isSettingsVisible = false },
                        onModeChange = { viewModel.setMode(it) },
                        onTextSizeChange = { viewModel.setTextSize(it) },
                        onDisplaySizeChange = { viewModel.setDisplaySize(it) },
                        onColumnsChange = { viewModel.setInventoryColumns(it) }
                    )
                }
            }
        }
    }
}
