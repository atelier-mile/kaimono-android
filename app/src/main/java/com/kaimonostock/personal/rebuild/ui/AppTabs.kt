package com.kaimonostock.personal.rebuild.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kaimonostock.personal.rebuild.R
import com.kaimonostock.personal.rebuild.inventory.*

enum class AppTab(val title: String, val iconResId: Int) {
    SHOPPING("買うもの", R.drawable.ic_tab_explore),
    INVENTORY("在庫一覧", R.drawable.ic_tab_home)
}

@Composable
fun AppTabsScreen(
    uiState: InventoryUiState,
    onOpenSettings: () -> Unit,
    onToggleStock: (String) -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (InventoryItem) -> Unit,
    onRemoveItem: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(AppTab.SHOPPING) }

    val missingCount = remember(uiState.items) { uiState.items.count { !it.inStock } }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (tab == AppTab.SHOPPING && missingCount > 0) {
                                        Badge(
                                            containerColor = Color(0xFF315B40),
                                            contentColor = Color.White
                                        ) {
                                            Text("$missingCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = tab.iconResId),
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(24.dp),
                                    tint = if (isSelected) Color(0xFF315B40) else Color(0xFF879188)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF315B40) else Color(0xFF879188)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFFEAF2EA)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                AppTab.SHOPPING -> {
                    ShoppingScreen(
                        items = uiState.items,
                        mode = uiState.mode,
                        onOpenSettings = onOpenSettings,
                        onToggleStock = onToggleStock,
                        onRemoveItem = onRemoveItem
                    )
                }
                AppTab.INVENTORY -> {
                    InventoryScreen(
                        items = uiState.items,
                        mode = uiState.mode,
                        appearance = uiState.appearance,
                        onOpenSettings = onOpenSettings,
                        onToggleStock = onToggleStock,
                        onAddItem = onAddItem,
                        onEditItem = onEditItem
                    )
                }
            }
        }
    }
}
