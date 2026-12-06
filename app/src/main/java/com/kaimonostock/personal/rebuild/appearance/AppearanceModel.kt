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
)
