package com.kaimonostock.personal.rebuild.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kaimonostock.personal.rebuild.appearance.AppearanceSettings
import com.kaimonostock.personal.rebuild.appearance.DisplaySize
import com.kaimonostock.personal.rebuild.appearance.TextSize
import com.kaimonostock.personal.rebuild.inventory.AppMode

private const val PRIVACY_POLICY_URL = "https://atelier-mile.github.io/kurashi-no-stock/privacy/"

@Composable
fun ModeSettingsModal(
    visible: Boolean,
    mode: AppMode,
    settings: AppearanceSettings,
    onClose: () -> Unit,
    onModeChange: (AppMode) -> Unit,
    onTextSizeChange: (TextSize) -> Unit,
    onDisplaySizeChange: (DisplaySize) -> Unit,
    onColumnsChange: (Int) -> Unit
) {
    if (!visible) return

    val uriHandler = LocalUriHandler.current

    Dialog(onDismissRequest = onClose) {
        AppearanceScale(settings) {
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
                Text("設定", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E3427))

                // Text Size
                Text("文字サイズ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF344638))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextSize.entries.forEach { choice ->
                        val isSelected = settings.textSize == choice
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(
                                    color = if (isSelected) Color(0xFF315B40) else Color.White,
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .clickable { onTextSizeChange(choice) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = choice.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF27382B)
                            )
                        }
                    }
                }
                Text("選んだ文字サイズは、アプリを開き直しても維持されます。", fontSize = 12.sp, color = Color(0xFF667368))

                // Display Size
                Text("画面全体の表示サイズ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF344638))
                Text("文字サイズとは別に、画面の余白・ボタン・入力欄の大きさや間隔を調整します。", fontSize = 12.sp, color = Color(0xFF667368))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DisplaySize.entries.forEach { choice ->
                        val isSelected = settings.displaySize == choice
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .background(
                                    color = if (isSelected) Color(0xFF315B40) else Color.White,
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .clickable { onDisplaySizeChange(choice) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = choice.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF27382B)
                            )
                        }
                    }
                }

                // Inventory Columns
                Text("表示列数", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF344638))
                Text("在庫一覧を1列または2列で表示します。選んだ列数は保存されます。", fontSize = 12.sp, color = Color(0xFF667368))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2).forEach { columns ->
                        val isSelected = settings.inventoryColumns == columns
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(
                                    color = if (isSelected) Color(0xFF315B40) else Color.White,
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .clickable { onColumnsChange(columns) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${columns}列",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF27382B)
                            )
                        }
                    }
                }

                // App Mode
                Text("表示モード", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF344638))
                Text("品物の一覧を保ったまま、使う機能を切り替えられます。", fontSize = 12.sp, color = Color(0xFF667368))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Simple Mode option
                    val isSimple = mode == AppMode.SIMPLE
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isSimple) Color(0xFF315B40) else Color.White,
                                shape = RoundedCornerShape(15.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSimple) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                shape = RoundedCornerShape(15.dp)
                            )
                            .clickable { onModeChange(AppMode.SIMPLE) }
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "シンプルモード",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSimple) Color.White else Color(0xFF27382B)
                            )
                            Text(
                                text = "基本の操作だけを表示します",
                                fontSize = 12.sp,
                                color = if (isSimple) Color.White else Color(0xFF748076)
                            )
                        }
                    }

                    // Advanced Mode option
                    val isAdvanced = mode == AppMode.ADVANCED
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isAdvanced) Color(0xFF315B40) else Color.White,
                                shape = RoundedCornerShape(15.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isAdvanced) Color(0xFF315B40) else Color(0xFFDDE3D9),
                                shape = RoundedCornerShape(15.dp)
                            )
                            .clickable { onModeChange(AppMode.ADVANCED) }
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "アドバンスモード",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdvanced) Color.White else Color(0xFF27382B)
                            )
                            Text(
                                text = "買う頻度や目安の金額も使えます",
                                fontSize = 12.sp,
                                color = if (isAdvanced) Color.White else Color(0xFF748076)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        // ブラウザーがない端末でもアプリが止まらないようにする
                        runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("プライバシーポリシー", color = Color(0xFF315B40), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("閉じる", color = Color(0xFF536357), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        }
    }
}
