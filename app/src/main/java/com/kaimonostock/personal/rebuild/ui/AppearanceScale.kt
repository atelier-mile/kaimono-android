package com.kaimonostock.personal.rebuild.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.kaimonostock.personal.rebuild.appearance.AppearanceSettings

/**
 * 設定の「文字サイズ」と「画面全体の表示サイズ」を、中の表示に反映する。
 * Dialog は別の画面として作られ設定を引き継がないため、Dialog の中でも呼び出すこと。
 */
@Composable
fun AppearanceScale(settings: AppearanceSettings, content: @Composable () -> Unit) {
    val base = LocalDensity.current
    // 標準のときは、スマホ本体の文字サイズ設定をそのまま使う
    val scaled = if (settings.isStandardScale) {
        base
    } else {
        Density(
            density = settings.scaledDensity(base.density),
            fontScale = settings.scaledFontScale(base.fontScale)
        )
    }
    CompositionLocalProvider(LocalDensity provides scaled, content = content)
}
