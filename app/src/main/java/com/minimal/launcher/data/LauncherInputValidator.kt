package com.minimal.launcher.data

/**
 * Input validation and strict numeric clamping utilities so user-supplied labels,
 * surface styling, layout bounds, and animation fractions cannot corrupt state or cause
 * overflow / division-by-zero in UI layout code.
 */
object LauncherInputValidator {

    const val MAX_CONTAINER_NAME_LENGTH = 32
    const val DEFAULT_HOME_GRID_COLS = 4
    const val DEFAULT_HOME_GRID_ROWS = 7
    const val DEFAULT_DRAWER_GRID_COLS = 4
    const val DEFAULT_DRAWER_GRID_ROWS = 7
    const val DEFAULT_DOCK_GRID_COLS = 4
    const val DEFAULT_DOCK_GRID_ROWS = 1
    const val MIN_ICON_SIZE_DP = 20
    const val MAX_ICON_SIZE_DP = 80
    const val MIN_GRID_LABEL_SP = 10
    const val MAX_GRID_LABEL_SP = 18
    const val MIN_MINIMAL_LABEL_SP = 12
    const val MAX_MINIMAL_LABEL_SP = 28
    const val MIN_MINIMAL_CLOCK_SP = 28
    const val MAX_MINIMAL_CLOCK_SP = 96
    const val DEFAULT_CLOCK_SIZE_SP = 54
    const val MIN_SEARCH_SIZE_PERCENT = 75
    const val MAX_SEARCH_SIZE_PERCENT = 135
    const val MIN_CLOSED_FOLDER_SCALE = 1
    const val MAX_CLOSED_FOLDER_SCALE = 3
    const val MAX_MINIMAL_PINNED_APPS = 15

    private val bidiOrControlRegex = Regex("[\\p{Cc}\\p{Cf}]")
    private val whitespaceRegex = Regex("\\s+")

    fun sanitizeName(raw: String?, fallback: String = "", maxLength: Int = MAX_CONTAINER_NAME_LENGTH): String {
        if (raw == null) return fallback
        val stripped = bidiOrControlRegex.replace(raw, " ")
            .replace(whitespaceRegex, " ")
            .trim()
        if (stripped.isEmpty()) return fallback
        return stripped.take(maxLength.coerceAtLeast(1))
    }

    fun clampIconSizeDp(value: Int): Int = value.coerceIn(MIN_ICON_SIZE_DP, MAX_ICON_SIZE_DP)

    fun clampGridLabelSizeSp(value: Int): Int = value.coerceIn(MIN_GRID_LABEL_SP, MAX_GRID_LABEL_SP)

    fun clampMinimalLabelSizeSp(value: Int): Int = value.coerceIn(MIN_MINIMAL_LABEL_SP, MAX_MINIMAL_LABEL_SP)

    fun clampMinimalClockSizeSp(value: Int): Int = value.coerceIn(MIN_MINIMAL_CLOCK_SP, MAX_MINIMAL_CLOCK_SP)

    fun clampDrawerSearchSizePercent(value: Int): Int =
        value.coerceIn(MIN_SEARCH_SIZE_PERCENT, MAX_SEARCH_SIZE_PERCENT)

    fun clampClosedFolderGridScale(value: Int): Int =
        value.coerceIn(MIN_CLOSED_FOLDER_SCALE, MAX_CLOSED_FOLDER_SCALE)

    fun clampLabelStyle(style: SectionLabelStyle): SectionLabelStyle = style.copy(
        labelSizeSp = clampGridLabelSizeSp(style.labelSizeSp),
        customColorArgb = sanitizeOpaqueColorArgb(style.customColorArgb, 0xFFFFFFFFL)
    )

    fun clampMinimalDrawerLabelStyle(style: SectionLabelStyle): SectionLabelStyle = style.copy(
        showLabels = true,
        labelSizeSp = clampMinimalLabelSizeSp(style.labelSizeSp),
        customColorArgb = sanitizeOpaqueColorArgb(style.customColorArgb, 0xFFFFFFFFL)
    )

    fun clampFraction(value: Float): Float =
        if (value.isNaN() || value.isInfinite()) 0.5f else value.coerceIn(0f, 1f)

    fun clampAlignFraction(value: Float, fallback: Float = 0f): Float =
        if (value.isNaN() || value.isInfinite()) fallback.coerceIn(0f, 1f) else value.coerceIn(0f, 1f)

    fun clampOpaquePercent(value: Int): Int = value.coerceIn(0, 100)

    fun clampFilterIntensityPercent(value: Int): Int = value.coerceIn(0, 100)

    fun sanitizeOpaqueColorArgb(value: Long, fallback: Long = 0xFFFFFFFFL): Long {
        if (value == 0L) return fallback
        return (value or 0xFF000000L) and 0xFFFFFFFFL
    }

    fun isSafePackageIdentifier(value: String?): Boolean {
        if (value.isNullOrBlank() || value.length > 180) return false
        val basePkg = value.substringBefore("#work_")
        return basePkg.none { it.isWhitespace() || it.isISOControl() }
    }
}
