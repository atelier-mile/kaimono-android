package com.kaimonostock.personal.rebuild.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.kaimonostock.personal.rebuild.appearance.AppearanceSettings
import com.kaimonostock.personal.rebuild.inventory.*

@Composable
fun InventoryScreen(
    items: List<InventoryItem>,
    mode: AppMode,
    appearance: AppearanceSettings,
    onOpenSettings: () -> Unit,
    onToggleStock: (String) -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (InventoryItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("すべて") }
    var selectedFrequency by remember { mutableStateOf("すべて") }
    var shoppingOnly by remember { mutableStateOf(false) }

    val missingCount = remember(items) { items.count { !it.inStock } }
    val isAdvanced = mode == AppMode.ADVANCED
    val twoColumns = appearance.inventoryColumns == 2
    val focusManager = LocalFocusManager.current

    // 頻度の絞り込みはアドバンスモードだけの機能。シンプルモードでは効かせない
    val activeFrequency = if (isAdvanced) selectedFrequency else "すべて"

    val visibleItems = remember(items, selectedCategory, activeFrequency, shoppingOnly, searchQuery) {
        items.filter { item ->
            val matchesCategory = selectedCategory == "すべて" || item.category.displayName == selectedCategory
            val matchesFrequency = activeFrequency == "すべて" || item.frequency.displayName == activeFrequency
            val matchesStock = !shoppingOnly || !item.inStock
            matchesCategory && matchesFrequency && matchesStock && matchesItemName(item.name, searchQuery)
        }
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
        // タイトルは幅いっぱいに1行で表示し、設定と買うものの数は下の行に置く（文字が大きくても崩れないように）
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Text("くらしのストック", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6A806E))
                Text(
                    "おうちの在庫",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E3427),
                    maxLines = 1,
                    softWrap = false
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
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
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F0E7))
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(min = 84.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$missingCount", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF376545))
                        Text(
                            "買うもの",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF54725B),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Summary Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF315B40)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(Color(0xFF477250), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧺", fontSize = 23.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("買い物リスト", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = if (missingCount == 0) "今は買うものがありません" else "在庫がないものが $missingCount 点あります",
                        fontSize = 12.sp,
                        color = Color(0xFFDCE9DC)
                    )
                }
                Button(
                    onClick = { shoppingOnly = !shoppingOnly },
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(
                        text = if (shoppingOnly) "すべて見る" else "見る",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF315B40)
                    )
                }
            }
        }

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("品物名で検索", color = Color(0xFF879188)) },
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    TextButton(onClick = {
                        searchQuery = ""
                        selectedCategory = "すべて"
                        selectedFrequency = "すべて"
                        shoppingOnly = false
                    }) {
                        Text("クリア", color = Color(0xFF315B40), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        // Category Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text("カテゴリー", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
            Text("種類でしぼる", fontSize = 12.sp, color = Color(0xFF879188))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categoryChoices = listOf("すべて", "食品", "飲み物", "日用品")
            categoryChoices.forEach { categoryName ->
                val isSelected = selectedCategory == categoryName
                val itemCategory = ItemCategory.fromDisplayName(categoryName)
                val theme = if (itemCategory != null) categoryColorMap[itemCategory] else null

                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) (theme?.accent ?: Color(0xFF315B40)) else (theme?.background ?: Color.White),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) (theme?.accent ?: Color(0xFF315B40)) else (theme?.border ?: Color(0xFFDDE3D9)),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedCategory = categoryName }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = categoryName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else (theme?.text ?: Color(0xFF5F6C61))
                    )
                }
            }
        }

        // Frequency Filter Buttons (Advanced Mode)
        if (isAdvanced) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("買う頻度", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                Text("いつも／たまに", fontSize = 12.sp, color = Color(0xFF879188))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val frequencyChoices = listOf("すべて", "いつも買う", "たまに買う")
                frequencyChoices.forEach { freqName ->
                    val isSelected = selectedFrequency == freqName
                    Button(
                        onClick = { selectedFrequency = freqName },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) Color(0xFFE7F0E7) else Color.White,
                            contentColor = if (isSelected) Color(0xFF315B40) else Color(0xFF6D786E)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFFBCD0BE) else Color(0xFFDDE3D9))
                    ) {
                        Text(freqName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // List Header & Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(if (shoppingOnly) "買うもの" else "品物一覧", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                Text("${visibleItems.size} 点", fontSize = 12.sp, color = Color(0xFF879188))
            }
            Button(
                onClick = onAddItem,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF315B40))
            ) {
                Text("＋ 品物を追加", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Item List Grid
        if (visibleItems.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("✨", fontSize = 26.sp)
                    Text(
                        text = if (items.isEmpty()) "まだ品物が登録されていません" else if (searchQuery.isNotBlank()) "検索に合う品物がありません" else "表示する品物はありません",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF344638)
                    )
                    Text(
                        text = if (items.isEmpty()) "「＋ 品物を追加」から登録できます" else "カテゴリーや検索条件を変えてみてください",
                        fontSize = 12.sp,
                        color = Color(0xFF879188)
                    )
                }
            }
        } else {
            // 画面全体がスクロールするため、一覧は高さを固定せず、すべて並べて表示する
            if (twoColumns) {
                visibleItems.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { item ->
                            Box(modifier = Modifier.weight(1f)) {
                                InventoryItemCard(
                                    item = item,
                                    isAdvanced = isAdvanced,
                                    onToggleStock = { onToggleStock(item.id) },
                                    onEdit = { onEditItem(item) },
                                    compact = true
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    visibleItems.forEach { item ->
                        InventoryItemCard(
                            item = item,
                            isAdvanced = isAdvanced,
                            onToggleStock = { onToggleStock(item.id) },
                            onEdit = { onEditItem(item) }
                        )
                    }
                }
            }
        }

        Text(
            text = "品物の一覧は、このスマホに自動で保存されます。",
            fontSize = 11.sp,
            color = Color(0xFF879188),
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * 2列表示用のカード内容。幅が半分しかないため、名前・カテゴリー・ボタンを縦に並べる。
 */
@Composable
private fun CompactInventoryContent(
    item: InventoryItem,
    isAdvanced: Boolean,
    onToggleStock: () -> Unit,
    onEdit: () -> Unit
) {
    val theme = categoryColorMap[item.category]!!
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!item.icon.isNullOrBlank()) {
                Text(item.icon, fontSize = 20.sp)
            }
            Text(item.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF27382B))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .background(theme.background, RoundedCornerShape(8.dp))
                    .border(1.dp, theme.border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(item.category.displayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = theme.text)
            }
            if (isAdvanced) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF4F1E8), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(item.frequency.displayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7B7662))
                }
            }
        }
        if (isAdvanced && item.estimatedPrice != null) {
            Text("目安：${item.estimatedPrice}円", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF315B40))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF0F2ED)),
                border = null,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
            ) {
                Text("変更", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF59685B), maxLines = 1)
            }
            Button(
                onClick = onToggleStock,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.inStock) Color(0xFFEAF2EA) else Color(0xFFFFF0E9),
                    contentColor = if (item.inStock) Color(0xFF3B7048) else Color(0xFFB65B36)
                ),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
            ) {
                Text(
                    if (item.inStock) "✓ あり" else "＋ 買う",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    isAdvanced: Boolean,
    onToggleStock: () -> Unit,
    onEdit: () -> Unit,
    compact: Boolean = false
) {
    val theme = categoryColorMap[item.category]!!

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFECEFE8)),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (compact) {
            CompactInventoryContent(item, isAdvanced, onToggleStock, onEdit)
        } else
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!item.icon.isNullOrBlank()) {
                        Text(item.icon, fontSize = 21.sp)
                    }
                    Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF27382B))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .background(theme.background, RoundedCornerShape(8.dp))
                            .border(1.dp, theme.border, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(item.category.displayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = theme.text)
                    }
                    if (isAdvanced) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF4F1E8), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(item.frequency.displayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7B7662))
                        }
                    }
                }
                if (isAdvanced && item.estimatedPrice != null) {
                    Text("目安：${item.estimatedPrice}円", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF315B40))
                }
            }

            // Edit button
            OutlinedButton(
                onClick = onEdit,
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF0F2ED)),
                border = null,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text("変更", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF59685B))
            }

            // Stock button
            Button(
                onClick = onToggleStock,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.inStock) Color(0xFFEAF2EA) else Color(0xFFFFF0E9),
                    contentColor = if (item.inStock) Color(0xFF3B7048) else Color(0xFFB65B36)
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(if (item.inStock) "✓ あり" else "＋ 買う", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
