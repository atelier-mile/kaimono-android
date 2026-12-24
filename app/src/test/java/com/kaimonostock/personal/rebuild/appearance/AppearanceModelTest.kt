package com.kaimonostock.personal.rebuild.appearance

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceModelTest {

    @Test
    fun testTextSizeEnumMappingAndScales() {
        assertEquals("小", TextSize.SMALL.label)
        assertEquals(0.9f, TextSize.SMALL.scale, 0.001f)
        assertEquals("標準", TextSize.STANDARD.label)
        assertEquals(1.0f, TextSize.STANDARD.scale, 0.001f)
        assertEquals("大", TextSize.LARGE.label)
        assertEquals(1.2f, TextSize.LARGE.scale, 0.001f)

        assertEquals(TextSize.SMALL, TextSize.fromValue("SMALL"))
        assertEquals(TextSize.STANDARD, TextSize.fromValue("UNKNOWN"))
    }

    @Test
    fun testDisplaySizeEnumMappingAndScales() {
        assertEquals("コンパクト", DisplaySize.COMPACT.label)
        assertEquals(0.85f, DisplaySize.COMPACT.scale, 0.001f)
        assertEquals("標準", DisplaySize.STANDARD.label)
        assertEquals(1.0f, DisplaySize.STANDARD.scale, 0.001f)
        assertEquals("ゆったり", DisplaySize.ROOMY.label)
        assertEquals(1.2f, DisplaySize.ROOMY.scale, 0.001f)

        assertEquals(DisplaySize.COMPACT, DisplaySize.fromValue("COMPACT"))
        assertEquals(DisplaySize.STANDARD, DisplaySize.fromValue("INVALID"))
    }

    @Test
    fun testDefaultSettingsKeepBaseScale() {
        val settings = AppearanceSettings()
        assertEquals(true, settings.isStandardScale)
        assertEquals(3.0f, settings.scaledDensity(3.0f), 0.001f)
        assertEquals(1.3f, settings.scaledFontScale(1.3f), 0.001f)
    }

    @Test
    fun testTextSizeChangesOnlyText() {
        val settings = AppearanceSettings(textSize = TextSize.LARGE)
        assertEquals(3.0f, settings.scaledDensity(3.0f), 0.001f)
        assertEquals(1.2f, settings.scaledFontScale(1.0f), 0.001f)
    }

    @Test
    fun testDisplaySizeDoesNotChangeText() {
        val settings = AppearanceSettings(displaySize = DisplaySize.ROOMY)
        val density = settings.scaledDensity(3.0f)
        assertEquals(3.6f, density, 0.001f)
        // 実際の文字の大きさ (density x fontScale) は元のまま
        assertEquals(3.0f, density * settings.scaledFontScale(1.0f), 0.001f)
    }
}
