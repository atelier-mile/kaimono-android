package com.kaimonostock.personal.rebuild.inventory

import androidx.compose.ui.graphics.Color

data class CategoryColorTheme(
    val background: Color,
    val border: Color,
    val text: Color,
    val accent: Color
)

val categoryColorMap: Map<ItemCategory, CategoryColorTheme> = mapOf(
    ItemCategory.FOOD to CategoryColorTheme(
        background = Color(0xFFEDF3ED),
        border = Color(0xFFBCD0BE),
        text = Color(0xFF24392B),
        accent = Color(0xFF315B40)
    ),
    ItemCategory.DRINK to CategoryColorTheme(
        background = Color(0xFFEBF3F6),
        border = Color(0xFFB2CEE0),
        text = Color(0xFF1E3A4B),
        accent = Color(0xFF2C5E7A)
    ),
    ItemCategory.DAILY to CategoryColorTheme(
        background = Color(0xFFF6F2EB),
        border = Color(0xFFD8CDBC),
        text = Color(0xFF42382D),
        accent = Color(0xFF6E5A47)
    )
)
