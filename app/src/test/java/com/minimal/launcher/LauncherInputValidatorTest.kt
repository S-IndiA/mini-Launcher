package com.minimal.launcher

import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.SectionLabelStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherInputValidatorTest {

    @Test
    fun `sanitizeName strips control and bidi chars collapses spaces and caps length`() {
        assertEquals("Folder", LauncherInputValidator.sanitizeName(null, "Folder"))
        assertEquals("Folder", LauncherInputValidator.sanitizeName("   \u0007\u202E  ", "Folder"))
        assertEquals(
            "My Clean Name",
            LauncherInputValidator.sanitizeName("  My \u202EClean\t\nName  ", "Fallback")
        )
        val longName = "A".repeat(48)
        assertEquals(
            LauncherInputValidator.MAX_CONTAINER_NAME_LENGTH,
            LauncherInputValidator.sanitizeName(longName).length
        )
    }

    @Test
    fun `clampIconSizeDp enforces strict 20 to 80 dp range`() {
        assertEquals(20, LauncherInputValidator.clampIconSizeDp(-5))
        assertEquals(20, LauncherInputValidator.clampIconSizeDp(19))
        assertEquals(60, LauncherInputValidator.clampIconSizeDp(60))
        assertEquals(80, LauncherInputValidator.clampIconSizeDp(120))
    }

    @Test
    fun `clampFraction handles NaN Infinity and out-of-range values safely`() {
        assertEquals(0.5f, LauncherInputValidator.clampFraction(Float.NaN), 0.0001f)
        assertEquals(0.5f, LauncherInputValidator.clampFraction(Float.POSITIVE_INFINITY), 0.0001f)
        assertEquals(0.5f, LauncherInputValidator.clampFraction(Float.NEGATIVE_INFINITY), 0.0001f)
        assertEquals(0f, LauncherInputValidator.clampFraction(-0.75f), 0.0001f)
        assertEquals(1f, LauncherInputValidator.clampFraction(1.75f), 0.0001f)
        assertEquals(0.42f, LauncherInputValidator.clampFraction(0.42f), 0.0001f)
    }

    @Test
    fun `clock size search scale and closed folder scale clamp safely within bounds`() {
        assertEquals(28, LauncherInputValidator.clampMinimalClockSizeSp(10))
        assertEquals(54, LauncherInputValidator.clampMinimalClockSizeSp(54))
        assertEquals(96, LauncherInputValidator.clampMinimalClockSizeSp(150))

        assertEquals(75, LauncherInputValidator.clampDrawerSearchSizePercent(40))
        assertEquals(100, LauncherInputValidator.clampDrawerSearchSizePercent(100))
        assertEquals(135, LauncherInputValidator.clampDrawerSearchSizePercent(200))

        assertEquals(1, LauncherInputValidator.clampClosedFolderGridScale(0))
        assertEquals(2, LauncherInputValidator.clampClosedFolderGridScale(2))
        assertEquals(3, LauncherInputValidator.clampClosedFolderGridScale(9))
    }

    @Test
    fun `isSafePackageIdentifier validates normal and work tags and rejects control inputs`() {
        assertTrue(LauncherInputValidator.isSafePackageIdentifier("com.minimal.launcher"))
        assertTrue(LauncherInputValidator.isSafePackageIdentifier("com.example.app#work_10"))
        assertFalse(LauncherInputValidator.isSafePackageIdentifier(null))
        assertFalse(LauncherInputValidator.isSafePackageIdentifier("   "))
        assertFalse(LauncherInputValidator.isSafePackageIdentifier("com.bad pkg"))
        assertFalse(LauncherInputValidator.isSafePackageIdentifier("com.bad\npkg"))
        assertFalse(LauncherInputValidator.isSafePackageIdentifier("a".repeat(181)))
    }

    @Test
    fun `clampFilterIntensityPercent and sanitizeOpaqueColorArgb enforce safe bounds`() {
        assertEquals(0, LauncherInputValidator.clampFilterIntensityPercent(-25))
        assertEquals(65, LauncherInputValidator.clampFilterIntensityPercent(65))
        assertEquals(100, LauncherInputValidator.clampFilterIntensityPercent(250))

        assertEquals(0xFF336699L, LauncherInputValidator.sanitizeOpaqueColorArgb(0x20336699L))
        assertEquals(0xFFFFFFFFL, LauncherInputValidator.sanitizeOpaqueColorArgb(0x00FFFFFFL))
    }

    @Test
    fun `label validators prevent invisible 0sp or transparent custom colors`() {
        assertEquals(LauncherInputValidator.MIN_GRID_LABEL_SP, LauncherInputValidator.clampGridLabelSizeSp(0))
        assertEquals(LauncherInputValidator.MAX_GRID_LABEL_SP, LauncherInputValidator.clampGridLabelSizeSp(50))
        assertEquals(LauncherInputValidator.MIN_MINIMAL_LABEL_SP, LauncherInputValidator.clampMinimalLabelSizeSp(2))
        assertEquals(LauncherInputValidator.MAX_MINIMAL_LABEL_SP, LauncherInputValidator.clampMinimalLabelSizeSp(64))

        val clamped = LauncherInputValidator.clampLabelStyle(
            SectionLabelStyle(
                showLabels = true,
                labelSizeSp = 0,
                colorMode = MinimalTextColorMode.CUSTOM,
                customColorArgb = 0x00123456L
            )
        )
        assertEquals(LauncherInputValidator.MIN_GRID_LABEL_SP, clamped.labelSizeSp)
        assertEquals(0xFF123456L, clamped.customColorArgb)
        assertEquals(15, LauncherInputValidator.MAX_MINIMAL_PINNED_APPS)
        assertEquals(0f, LauncherInputValidator.clampAlignFraction(Float.NaN, 0f), 0.0001f)
        assertEquals(1f, LauncherInputValidator.clampAlignFraction(2.5f, 0f), 0.0001f)
    }
}
