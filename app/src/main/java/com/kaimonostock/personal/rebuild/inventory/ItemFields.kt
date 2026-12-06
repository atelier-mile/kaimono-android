package com.kaimonostock.personal.rebuild.inventory

import java.math.BigInteger

/** JS Number.MAX_SAFE_INTEGER = 2^53 - 1 = 9007199254740991 */
const val MAX_SAFE_INTEGER: Long = 9007199254740991L

/**
 * 円の目安金額は、0以上9007199254740991以下の安全な整数として扱う。
 */
fun isEstimatedPrice(value: Any?): Boolean {
    return when (value) {
        is Int -> value >= 0
        is Long -> value in 0L..MAX_SAFE_INTEGER
        else -> false
    }
}

/**
 * 目安金額の入力文字列を解析して数値(Long)を返す。
 * 空白、0円、半角・全角数字、正しい3桁カンマ区切りに対応。
 * 負数、小数、不正なカンマ区切り、旧版の安全な整数の上限を超える値は null を返す。
 */
fun parseEstimatedPrice(input: String): Long? {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) {
        return null
    }

    val value = StringBuilder(trimmed.length).apply {
        for (char in trimmed) {
            if (char in '\uFF10'..'\uFF19') {
                append((char.code - 0xFEE0).toChar())
            } else {
                append(char)
            }
        }
    }.toString()

    if (!Regex("^(?:\\d+|\\d{1,3}(?:,\\d{3})+)$").matches(value)) {
        return null
    }

    val unformatted = value.replace(",", "")
    return try {
        BigInteger(unformatted).let {
            if (it in BigInteger.ZERO..BigInteger.valueOf(MAX_SAFE_INTEGER)) {
                it.toLong()
            } else {
                null
            }
        }
    } catch (_: NumberFormatException) {
        null
    }
}

/**
 * 旧版に定義された12種類のアイコン一覧とその順序。
 */
val itemIcons: List<String> = listOf(
    "🥛", "🧴", "🍚", "🍞", "🥚", "🍵", "🥫", "🧻", "🧼", "🧹", "🧺", "📦"
)
