package com.kaimonostock.personal.rebuild.inventory

import java.text.Normalizer
import java.util.Locale

/**
 * 品物名の部分一致判定用正規化関数。
 * 1. NFKC正規化 (全角/半角英数字・カナ・記号等の共通化)
 * 2. 日本語ロケールでの小文字化
 * 3. カタカナ ('\u30A1'..'\u30F6') を ひらがな ('\u3041'..'\u3096') に変換
 */
fun normalizeName(value: String): String {
    val normalized = Normalizer.normalize(value, Normalizer.Form.NFKC)
        .lowercase(Locale.JAPANESE)
    val builder = StringBuilder(normalized.length)
    for (char in normalized) {
        if (char in '\u30A1'..'\u30F6') {
            builder.append((char.code - 0x60).toChar())
        } else {
            builder.append(char)
        }
    }
    return builder.toString()
}

/**
 * 品物は変更せず、名前の部分一致だけを判定する。
 * 空の検索語、または空白のみの検索語はすべての品名に一致（true）とする。
 * 複数の空白区切りキーワードが指定された場合は、全単語部分一致（AND検索）とする。
 */
fun matchesItemName(name: String, query: String): Boolean {
    val normalizedName = normalizeName(name)
    val trimmedQuery = normalizeName(query).trim()
    if (trimmedQuery.isEmpty()) {
        return true
    }
    val words = trimmedQuery.split(Regex("\\s+"))
    return words.all { word -> normalizedName.contains(word) }
}
