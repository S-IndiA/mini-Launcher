package com.minimal.launcher.ui.theme

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerBackgroundSource
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.ui.components.DrawerBackgroundStorage
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperStorage

@Stable
data class ResolvedLabelSpec(
    val textColor: Color = Color.White,
    val secondaryTextColor: Color = Color(0xCCFFFFFF),
    val shadow: Shadow = DefaultDarkShadow,
    val fontSizeSp: Int = 12,
    val showLabels: Boolean = true,
    val isDarkInk: Boolean = false
) {
    companion object {
        val DefaultDarkShadow = Shadow(
            color = Color(0xB3000000),
            offset = Offset(1f, 2f),
            blurRadius = 4f
        )
        val SubtleLightShadow = Shadow(
            color = Color(0x80FFFFFF),
            offset = Offset(1f, 1.5f),
            blurRadius = 3f
        )
    }
}

val LocalAdaptiveLabelSpec = compositionLocalOf { ResolvedLabelSpec() }

data class WallpaperLuminanceSnapshot(
    val effectiveLuminance: Float?,
    val supportsDarkText: Boolean
)

/**
 * Tracks system WallpaperColors changes live on API 27+ without requiring a launcher restart.
 */
@Composable
fun rememberWallpaperColorsRevision(): Int {
    val context = LocalContext.current
    var revision by remember { mutableIntStateOf(0) }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        DisposableEffect(context) {
            val manager = runCatching { WallpaperManager.getInstance(context) }.getOrNull()
            val listener = WallpaperManager.OnColorsChangedListener { _, which ->
                if ((which and WallpaperManager.FLAG_SYSTEM) != 0) {
                    revision += 1
                }
            }
            val handler = Handler(Looper.getMainLooper())
            runCatching { manager?.addOnColorsChangedListener(listener, handler) }
            onDispose {
                runCatching { manager?.removeOnColorsChangedListener(listener) }
            }
        }
    }
    return revision
}

fun sampleBitmapLuminance(bitmap: Bitmap?): Float? {
    if (bitmap == null) return null
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return null
    var sum = 0f
    var count = 0
    val stepX = (w / 8).coerceAtLeast(1)
    val stepY = (h / 8).coerceAtLeast(1)
    var y = stepY / 2
    while (y < h) {
        var x = stepX / 2
        while (x < w) {
            val px = bitmap.getPixel(x, y)
            val r = ((px shr 16) and 0xFF) / 255f
            val g = ((px shr 8) and 0xFF) / 255f
            val b = (px and 0xFF) / 255f
            sum += 0.2126f * r + 0.7152f * g + 0.0722f * b
            count++
            x += stepX
        }
        y += stepY
    }
    return if (count > 0) (sum / count).coerceIn(0f, 1f) else null
}

private fun sampleSystemWallpaperSnapshot(context: Context): WallpaperLuminanceSnapshot {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) {
        return WallpaperLuminanceSnapshot(effectiveLuminance = null, supportsDarkText = false)
    }
    val colors = runCatching {
        WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
    }.getOrNull() ?: return WallpaperLuminanceSnapshot(effectiveLuminance = null, supportsDarkText = false)

    val supportsDark = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
    } else {
        false
    }
    val primaryLuma = colors.primaryColor.luminance()
    val secondaryLuma = colors.secondaryColor?.luminance()
    val weighted = if (secondaryLuma != null) {
        primaryLuma * 0.7f + secondaryLuma * 0.3f
    } else {
        primaryLuma
    }
    return WallpaperLuminanceSnapshot(effectiveLuminance = weighted.coerceIn(0f, 1f), supportsDarkText = supportsDark)
}

@Composable
fun rememberHomeAdaptiveLabelSpec(
    style: SectionLabelStyle,
    wallpaperId: String,
    wallpaperRevision: Int,
    overrideFontSizeSp: Int? = null,
    forceVisible: Boolean = false
): ResolvedLabelSpec {
    val context = LocalContext.current
    val systemColorsRev = rememberWallpaperColorsRevision()

    return remember(
        style,
        wallpaperId,
        wallpaperRevision,
        systemColorsRev,
        overrideFontSizeSp,
        forceVisible
    ) {
        val snapshot = when (LauncherWallpaper.fromId(wallpaperId)) {
            LauncherWallpaper.PURE_BLACK -> WallpaperLuminanceSnapshot(0f, false)
            LauncherWallpaper.CUSTOM_IMAGE -> {
                val bmp = WallpaperStorage.loadCustomBitmap(context)?.let {
                    runCatching { it.asAndroidBitmap() }.getOrNull()
                }
                WallpaperLuminanceSnapshot(sampleBitmapLuminance(bmp), false)
            }
            LauncherWallpaper.SYSTEM -> sampleSystemWallpaperSnapshot(context)
        }
        buildResolvedLabelSpec(
            style = style,
            snapshot = snapshot,
            overrideFontSizeSp = overrideFontSizeSp,
            forceVisible = forceVisible
        )
    }
}

@Composable
fun rememberDrawerAdaptiveLabelSpec(
    style: SectionLabelStyle,
    backgroundSource: DrawerBackgroundSource,
    backgroundColorArgb: Long,
    drawerImageRevision: Int,
    homeWallpaperId: String,
    homeWallpaperRevision: Int,
    filter: DrawerBackgroundFilter,
    filterIntensityPercent: Int,
    filterCustomColorArgb: Long
): ResolvedLabelSpec {
    val context = LocalContext.current
    val systemColorsRev = rememberWallpaperColorsRevision()

    return remember(
        style,
        backgroundSource,
        backgroundColorArgb,
        drawerImageRevision,
        homeWallpaperId,
        homeWallpaperRevision,
        systemColorsRev,
        filter,
        filterIntensityPercent,
        filterCustomColorArgb
    ) {
        val baseSnapshot = when (backgroundSource) {
            DrawerBackgroundSource.SOLID_COLOR -> {
                val solid = Color(LauncherInputValidator.sanitizeOpaqueColorArgb(backgroundColorArgb, 0xFF0E0E10L))
                val luma = solid.luminance()
                WallpaperLuminanceSnapshot(luma, luma > 0.65f)
            }
            DrawerBackgroundSource.CUSTOM_IMAGE -> {
                val bmp = DrawerBackgroundStorage.loadCustomBitmap(context)?.let {
                    runCatching { it.asAndroidBitmap() }.getOrNull()
                }
                val luma = sampleBitmapLuminance(bmp)
                WallpaperLuminanceSnapshot(luma, (luma ?: 0f) > 0.65f)
            }
            DrawerBackgroundSource.SYSTEM_WALLPAPER -> when (LauncherWallpaper.fromId(homeWallpaperId)) {
                LauncherWallpaper.PURE_BLACK -> WallpaperLuminanceSnapshot(0f, false)
                LauncherWallpaper.CUSTOM_IMAGE -> {
                    val bmp = WallpaperStorage.loadCustomBitmap(context)?.let {
                        runCatching { it.asAndroidBitmap() }.getOrNull()
                    }
                    WallpaperLuminanceSnapshot(sampleBitmapLuminance(bmp), false)
                }
                LauncherWallpaper.SYSTEM -> sampleSystemWallpaperSnapshot(context)
            }
        }

        val intensity = filterIntensityPercent.coerceIn(0, 100) / 100f
        val filterTintLuma = Color(
            LauncherInputValidator.sanitizeOpaqueColorArgb(filterCustomColorArgb, 0xFF141824L)
        ).luminance()
        val adjustedSnapshot = if (intensity <= 0.01f || filter == DrawerBackgroundFilter.NONE || filter == DrawerBackgroundFilter.MONOCHROME) {
            baseSnapshot
        } else {
            val baseLuma = baseSnapshot.effectiveLuminance ?: if (baseSnapshot.supportsDarkText) 0.85f else 0.12f
            val blendWeight = when (filter) {
                DrawerBackgroundFilter.FROSTED_GLASS -> (0.28f + 0.44f * intensity).coerceIn(0f, 0.82f)
                DrawerBackgroundFilter.GRADIENT -> (0.58f * intensity).coerceIn(0f, 0.72f)
                DrawerBackgroundFilter.VIGNETTE -> (0.35f * intensity).coerceIn(0f, 0.50f)
                else -> 0f
            }
            val combinedLuma = (baseLuma * (1f - blendWeight) + filterTintLuma * blendWeight).coerceIn(0f, 1f)
            WallpaperLuminanceSnapshot(
                effectiveLuminance = combinedLuma,
                supportsDarkText = combinedLuma > 0.65f
            )
        }

        buildResolvedLabelSpec(
            style = style,
            snapshot = adjustedSnapshot
        )
    }
}

private fun buildResolvedLabelSpec(
    style: SectionLabelStyle,
    snapshot: WallpaperLuminanceSnapshot,
    overrideFontSizeSp: Int? = null,
    forceVisible: Boolean = false
): ResolvedLabelSpec {
    val sizeSp = overrideFontSizeSp ?: LauncherInputValidator.clampGridLabelSizeSp(style.labelSizeSp)
    val visible = if (forceVisible) true else style.showLabels
    if (style.colorMode == MinimalTextColorMode.CUSTOM) {
        val custom = Color(LauncherInputValidator.sanitizeOpaqueColorArgb(style.customColorArgb, 0xFFFFFFFFL))
        val darkInk = custom.luminance() < 0.45f
        return ResolvedLabelSpec(
            textColor = custom,
            secondaryTextColor = custom.copy(alpha = 0.82f),
            shadow = if (darkInk) ResolvedLabelSpec.SubtleLightShadow else ResolvedLabelSpec.DefaultDarkShadow,
            fontSizeSp = sizeSp,
            showLabels = visible,
            isDarkInk = darkInk
        )
    }
    val useDarkInk = snapshot.supportsDarkText || ((snapshot.effectiveLuminance ?: 0f) > 0.65f)
    return if (useDarkInk) {
        val ink = Color(0xFF111111)
        ResolvedLabelSpec(
            textColor = ink,
            secondaryTextColor = Color(0xD9111111),
            shadow = ResolvedLabelSpec.SubtleLightShadow,
            fontSizeSp = sizeSp,
            showLabels = visible,
            isDarkInk = true
        )
    } else {
        ResolvedLabelSpec(
            textColor = Color(0xFFFFFFFF),
            secondaryTextColor = Color(0xD9FFFFFF),
            shadow = ResolvedLabelSpec.DefaultDarkShadow,
            fontSizeSp = sizeSp,
            showLabels = visible,
            isDarkInk = false
        )
    }
}
