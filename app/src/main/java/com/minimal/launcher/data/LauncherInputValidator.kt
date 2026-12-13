package com.minimal.launcher.data

/**
 * Input validation and strict numeric clamping utilities so user-supplied labels,
 * surface styling, layout bounds, and animation fractions cannot corrupt state or cause
 * overflow / division-by-zero in UI layout code.
 */
object LauncherInputValidator {

    const val MAX_CONTAINER_NAME_LENGTH = 32
    const val MIN_ICON_SIZE_DP = 20
    const val MAX_ICON_SIZE_DP = 80
    const val MAX_MINIMAL_PINNED_APPS = 8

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

    fun clampFraction(value: Float): Float =
        if (value.isNaN() || value.isInfinite()) 0.5f else value.coerceIn(0f, 1f)

    fun clampOpaquePercent(value: Int): Int = value.coerceIn(0, 100)

    fun clampFilterIntensityPercent(value: Int): Int = value.coerceIn(0, 100)

    fun sanitizeOpaqueColorArgb(value: Long, fallback: Long = 0xFFFFFFFFL): Long {
        if (value == 0L) return fallback
        return (value or 0xFF000000L) and 0xFFFFFFFFL
    }

    fun clampHomeSpacing(config: HomeSpacingConfig): HomeSpacingConfig = config.copy(
        horizontalMarginDp = config.horizontalMarginDp.coerceIn(0, 48),
        verticalMarginDp = config.verticalMarginDp.coerceIn(0, 48),
        cellSpacingDp = config.cellSpacingDp.coerceIn(0, 24),
        dockTopMarginDp = config.dockTopMarginDp.coerceIn(0, 36),
        dockBottomMarginDp = config.dockBottomMarginDp.coerceIn(0, 48),
        iconLabelGapDp = config.iconLabelGapDp.coerceIn(0, 16),
        dockHorizontalPaddingDp = config.dockHorizontalPaddingDp.coerceIn(4, 36),
        dockVerticalPaddingDp = config.dockVerticalPaddingDp.coerceIn(4, 24),
        dockIconSpacingDp = config.dockIconSpacingDp.coerceIn(0, 20)
    )

    fun clampFolderSpacing(config: FolderSpacingConfig): FolderSpacingConfig = config.copy(
        internalGridSpacingDp = config.internalGridSpacingDp.coerceIn(2, 24),
        containerPaddingDp = config.containerPaddingDp.coerceIn(8, 36),
        iconLabelGapDp = config.iconLabelGapDp.coerceIn(0, 16)
    )

    fun clampDrawerSpacing(config: DrawerSpacingConfig): DrawerSpacingConfig = config.copy(
        horizontalMarginDp = config.horizontalMarginDp.coerceIn(0, 48),
        verticalMarginDp = config.verticalMarginDp.coerceIn(0, 48),
        itemRowSpacingDp = config.itemRowSpacingDp.coerceIn(0, 28),
        itemColSpacingDp = config.itemColSpacingDp.coerceIn(0, 24),
        topBarClearanceDp = config.topBarClearanceDp.coerceIn(0, 36),
        cellPaddingDp = config.cellPaddingDp.coerceIn(0, 16)
    )

    fun clampSpacingConfig(config: LauncherSpacingConfig): LauncherSpacingConfig = LauncherSpacingConfig(
        home = clampHomeSpacing(config.home),
        folder = clampFolderSpacing(config.folder),
        drawer = clampDrawerSpacing(config.drawer)
    )

    fun clampSurfaceConfig(config: ComponentSurfaceConfig): ComponentSurfaceConfig {
        val clampedOpaque = clampOpaquePercent(config.opaqueFilterPercent)
        return config.copy(
            transparencyPercent = 100 - clampedOpaque,
            opaqueFilterPercent = clampedOpaque
        )
    }

    fun isSafePackageIdentifier(value: String?): Boolean {
        if (value.isNullOrBlank() || value.length > 180) return false
        val basePkg = value.substringBefore("#work_")
        return basePkg.none { it.isWhitespace() || it.isISOControl() }
    }
}
