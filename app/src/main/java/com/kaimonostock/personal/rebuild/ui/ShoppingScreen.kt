package com.kaimonostock.personal.rebuild.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaimonostock.personal.rebuild.inventory.*

private val categoryOrder: List<ItemCategory> = listOf(ItemCategory.FOOD, ItemCategory.DRINK, ItemCategory.DAILY)

@Composable
fun ShoppingScreen(
    items: List<InventoryItem>,
    mode: AppMode,
    onOpenSettings: () -> Unit,
    onToggleStock: (String) -> Unit,
    onRemoveItem: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val isAdvanced = mode == AppMode.ADVANCED

    val missingItems = remember(items, searchQuery) {
        items.filter { !it.inStock && matchesItemName(it.name, searchQuery) }
    }

    val estimatedTotal = remember(missingItems) {
        missingItems.sumOf { it.estimatedPrice ?: 0L }
    }
    val unpricedCount = remember(missingItems) {
        missingItems.count { it.estimatedPrice == null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F2))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        // タイトルは1行で表示し、設定ボタンは下の行に置く（文字が大きくても崩れないように）
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Text("お買い物のときに", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6A806E))
                Text(
                    "買うものリスト",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E3427),
                    maxLines = 1,
                    softWrap = false
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
            OutlinedButton(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFE7F0E7)),
                border = null
            ) {
                Text("⚙ 設定", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF315B40))
            }
            }
        }
        Text("在庫がない品物をカテゴリーごとに表示します。", fontSize = 13.sp, color = Color(0xFF748076))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("品物名で検索", color = Color(0xFF879188)) },
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    TextButton(onClick = { searchQuery = "" }) {
                        Text("クリア", color = Color(0xFF315B40), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        // Summary Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF315B40)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("🛒", fontSize = 30.sp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${missingItems.size} 点", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(
                        text = if (searchQuery.isNotBlank()) "検索に合う買うものを表示しています" else if (missingItems.isEmpty()) "今は買うものがありません" else "買い物が済んだら在庫を更新できます",
                        fontSize = 12.sp,
                        color = Color(0xFFDCE9DC)
                    )
                    if (isAdvanced) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("目安の合計：${estimatedTotal}円", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("金額未登録：${unpricedCount}点", fontSize = 12.sp, color = Color(0xFFDCE9DC))
                    }
                }
            }
        }

        // List or Empty Card
        if (missingItems.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🌿", fontSize = 30.sp)
                    Text(
                        text = if (searchQuery.isNotBlank()) "該当する品物が見つかりません" else "買うものはありません",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF344638)
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) "別の品物名で検索するか、「クリア」で一覧に戻れます。" else "在庫一覧で品物を「買う」にすると、ここに表示されます。",
                        fontSize = 12.sp,
                        color = Color(0xFF879188),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            // 画面全体がスクロールするため、一覧は高さを固定せず、すべて並べて表示する
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                categoryOrder.forEach { category ->
                    val categoryItems = missingItems.filter { it.category == category }
                    if (categoryItems.isNotEmpty()) {
                        run {
                            val theme = categoryColorMap[category]!!
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = theme.background),
                                border = androidx.compose.foundation.BorderStroke(1.dp, theme.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(category.displayName, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = theme.text)
                                    Text("${categoryItems.size} 点", fontSize = 12.sp, color = Color(0xFF879188))
                                }
                            }
                        }

                        categoryItems.forEach { item ->
                            ShoppingItemCard(
                                item = item,
                                isAdvanced = isAdvanced,
                                onDone = {
                                    if (isAdvanced && item.frequency == ShoppingFrequency.ONCE) {
                                        onRemoveItem(item.id)
                                    } else {
                                        onToggleStock(item.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShoppingItemCard(
    item: InventoryItem,
    isAdvanced: Boolean,
    onDone: () -> Unit
) {
    val isOnce = isAdvanced && item.frequency == ShoppingFrequency.ONCE

    Card(
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFECEFE8)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!item.icon.isNullOrBlank()) {
                        Text(item.icon, fontSize = 21.sp)
                    }
                    Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF27382B))
                }
                if (isAdvanced) {
                    Text(item.frequency.displayName, fontSize = 11.sp, color = Color(0xFF7B7662))
                    if (item.estimatedPrice != null) {
                        Text("目安：${item.estimatedPrice}円", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF315B40))
                    }
                }
            }

            Button(
                onClick = onDone,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOnce) Color(0xFFFFF0E9) else Color(0xFFEAF2EA),
                    contentColor = if (isOnce) Color(0xFFB65B36) else Color(0xFF3B7048)
                ),
                contentPadding = PaddingValues(horizontal = 15.dp, vertical = 10.dp)
            ) {
                Text(if (isOnce) "買って削除" else "買った", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
