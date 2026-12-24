package com.kaimonostock.personal.rebuild.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kaimonostock.personal.rebuild.appearance.AppearanceSettings
import com.kaimonostock.personal.rebuild.inventory.*

@Composable
fun ItemFormModal(
    visible: Boolean,
    item: InventoryItem?,
    mode: AppMode,
    appearance: AppearanceSettings,
    onClose: () -> Unit,
    onDelete: (itemId: String) -> Unit,
    onSave: (name: String, category: ItemCategory, frequency: ShoppingFrequency, estimatedPrice: Long?, icon: String?, inStock: Boolean) -> Unit
) {
    if (!visible) return

    var name by remember { mutableStateOf(item?.name ?: "") }
    var category by remember { mutableStateOf(item?.category ?: ItemCategory.FOOD) }
    var frequency by remember { mutableStateOf(item?.frequency ?: ShoppingFrequency.ALWAYS) }
    var estimatedPriceStr by remember { mutableStateOf(item?.estimatedPrice?.toString() ?: "") }
    var selectedIcon by remember { mutableStateOf(item?.icon ?: "") }

    // 新しく追加するときだけ選ぶ。追加後は一覧の「あり／買う」ボタンで切り替える
    var inStock by remember { mutableStateOf(item?.inStock ?: true) }
    var isDeleteConfirmVisible by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf("") }
    var priceError by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onClose) {
        AppearanceScale(appearance) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7F2))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Heading row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (item != null) "品物の内容を編集" else "新しい品物を登録",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6A806E)
                        )
                        Text(
                            text = if (item != null) "品物を変更" else "品物を追加",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E3427)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Text(text = "✕", fontSize = 18.sp, color = Color(0xFF536357))
                    }
                }

                // Name input
                Text("品物の名前", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) nameError = ""
                    },
                    placeholder = { Text("例：牛乳", color = Color(0xA0A0AAA1)) },
                    singleLine = true,
                    isError = nameError.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                if (nameError.isNotEmpty()) {
                    Text(nameError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                // Category choice
                Text("カテゴリー", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemCategory.entries.forEach { choice ->
                        val isSelected = category == choice
                        val theme = categoryColorMap[choice]!!
                        Button(
                            onClick = { category = choice },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) theme.accent else theme.background,
                                contentColor = if (isSelected) Color.White else theme.text
                            )
                        ) {
                            Text(choice.displayName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Stock choice (new item only)
                if (item == null) {
                    Text("いま家にありますか？", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(true to "✓ あり", false to "＋ 買う").forEach { (choice, label) ->
                            val isSelected = inStock == choice
                            Button(
                                onClick = { inStock = choice },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF315B40) else Color.White,
                                    contentColor = if (isSelected) Color.White else Color(0xFF6D786E)
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF315B40) else Color(0xFFDDE3D9))
                            ) {
                                Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("「買う」を選ぶと、買うものリストに入ります。", fontSize = 12.sp, color = Color(0xFF667368))
                }

                // Icon choice (optional)
                Text("アイコン（任意）", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemIcons.take(6).forEach { icon ->
                        val isSelected = selectedIcon == icon
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .background(
                                    color = if (isSelected) Color(0xFFEAF2EA) else Color.White,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedIcon = if (isSelected) "" else icon
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(icon, fontSize = 20.sp)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemIcons.drop(6).forEach { icon ->
                        val isSelected = selectedIcon == icon
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .background(
                                    color = if (isSelected) Color(0xFFEAF2EA) else Color.White,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedIcon = if (isSelected) "" else icon
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(icon, fontSize = 20.sp)
                        }
                    }
                }

                // Advanced Mode fields
                if (mode == AppMode.ADVANCED) {
                    Text("買う頻度", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShoppingFrequency.entries.forEach { choice ->
                            val isSelected = frequency == choice
                            Button(
                                onClick = { frequency = choice },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFFE7F0E7) else Color.White,
                                    contentColor = if (isSelected) Color(0xFF315B40) else Color(0xFF6D786E)
                                ),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBCD0BE)) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDDE3D9))
                            ) {
                                Text(choice.displayName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("目安の金額（任意・円）", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF24392B))
                    OutlinedTextField(
                        value = estimatedPriceStr,
                        onValueChange = {
                            estimatedPriceStr = it
                            priceError = ""
                        },
                        placeholder = { Text("例：250", color = Color(0xA0A0AAA1)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        isError = priceError.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (priceError.isNotEmpty()) {
                        Text(priceError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("キャンセル", color = Color(0xFF536357))
                    }
                    Button(
                        onClick = {
                            val trimmedName = name.trim()
                            if (trimmedName.isBlank()) {
                                nameError = "品物の名前を入力してください。"
                                return@Button
                            }
                            val parsedPrice = if (estimatedPriceStr.isNotBlank()) parseEstimatedPrice(estimatedPriceStr) else null
                            if (mode == AppMode.ADVANCED && estimatedPriceStr.isNotBlank() && parsedPrice == null) {
                                priceError = "目安の金額は0以上の整数で入力してください。"
                                return@Button
                            }

                            onSave(
                                trimmedName,
                                category,
                                if (mode == AppMode.ADVANCED) frequency else (item?.frequency ?: ShoppingFrequency.ALWAYS),
                                if (mode == AppMode.ADVANCED) parsedPrice else item?.estimatedPrice,
                                selectedIcon.ifBlank { null },
                                inStock
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF315B40))
                    ) {
                        Text("保存する", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Delete (existing item only)
                if (item != null) {
                    TextButton(
                        onClick = { isDeleteConfirmVisible = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("この品物を削除", color = Color(0xFFB3261E), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        }
    }

    if (item != null && isDeleteConfirmVisible) {
        DeleteConfirmDialog(
            itemName = item.name,
            appearance = appearance,
            onCancel = { isDeleteConfirmVisible = false },
            onConfirm = { onDelete(item.id) }
        )
    }
}

@Composable
private fun DeleteConfirmDialog(
    itemName: String,
    appearance: AppearanceSettings,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onCancel) {
        AppearanceScale(appearance) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("「${itemName}」を削除しますか？", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3427))
                    Text("一覧からなくなり、元には戻せません。", fontSize = 13.sp, color = Color(0xFF667368))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("やめる", color = Color(0xFF536357))
                        }
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E))
                        ) {
                            Text("削除する", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
