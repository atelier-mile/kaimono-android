package com.kaimonostock.personal.rebuild.appearance

enum class TextSize(val label: String, val scale: Float) {
    SMALL("小", 0.9f),
    STANDARD("標準", 1.0f),
    LARGE("大", 1.2f);

    companion object {
        fun fromValue(value: String): TextSize = entries.find { it.name.equals(value, ignoreCase = true) } ?: STANDARD
    }
}

enum class DisplaySize(val label: String, val scale: Float) {
    COMPACT("コンパクト", 0.85f),
    STANDARD("標準", 1.0f),
    ROOMY("ゆったり", 1.2f);

    companion object {
        fun fromValue(value: String): DisplaySize = entries.find { it.name.equals(value, ignoreCase = true) } ?: STANDARD
    }
}

data class AppearanceSettings(
    val textSize: TextSize = TextSize.STANDARD,
    val displaySize: DisplaySize = DisplaySize.STANDARD,
    val inventoryColumns: Int = 1
) {
    /** 画面全体の倍率。余白・ボタン・入力欄の大きさに使う。 */
    fun scaledDensity(baseDensity: Float): Float = baseDensity * displaySize.scale

    /**
     * 文字の倍率。文字は画面全体の倍率の影響も受けるため、その分を割り戻し、
     * 文字サイズの設定だけで大きさが決まるようにする。
     */
    fun scaledFontScale(baseFontScale: Float): Float =
        baseFontScale * textSize.scale / displaySize.scale

    val isStandardScale: Boolean
        get() = textSize == TextSize.STANDARD && displaySize == DisplaySize.STANDARD
}
