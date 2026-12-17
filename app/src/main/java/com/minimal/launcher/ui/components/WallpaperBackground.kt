package com.minimal.launcher.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerBackgroundSource
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import java.io.File
import java.io.FileOutputStream

enum class LauncherWallpaper(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SYSTEM("system", "Device Wallpaper", "Uses your current Android wallpaper"),
    CUSTOM_IMAGE("custom_image", "Custom Image", "Pick any photo or wallpaper from your phone"),
    PURE_BLACK("pure_black", "Pure Black", "True AMOLED black without wallpaper");

    companion object {
        fun fromId(id: String?): LauncherWallpaper =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

object WallpaperStorage {
    private const val FILE_NAME = "custom_wallpaper.jpg"

    fun customWallpaperFile(context: Context): File = File(context.filesDir, FILE_NAME)

    fun hasCustomWallpaper(context: Context): Boolean = customWallpaperFile(context).exists()

    fun saveFromUri(context: Context, uri: Uri): Boolean {
        return try {
            val target = customWallpaperFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun loadCustomBitmap(context: Context): ImageBitmap? {
        val file = customWallpaperFile(context)
        if (!file.exists()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxDim > 2160) (maxDim / 1440).coerceAtLeast(1) else 1
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun createSystemWallpaperPickerIntent(): Intent =
        Intent(Intent.ACTION_SET_WALLPAPER)
}

@Composable
fun WallpaperBackground(
    wallpaper: LauncherWallpaper,
    revision: Int = 0,
    rawWallpaper: Boolean = false,
    monochromeIntensity: Float = 0f,
    blurRadiusDp: Float = 0f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalLauncherIsDark.current
    val clampedMono = monochromeIntensity.coerceIn(0f, 1f)
    val clampedBlur = blurRadiusDp.coerceIn(0f, 36f)
    val imageColorFilter = remember(clampedMono) {
        if (clampedMono > 0f) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1f - clampedMono) })
        } else {
            null
        }
    }

    when (wallpaper) {
        LauncherWallpaper.SYSTEM -> {
            // Transparent window lets Android's real system/live wallpaper show through.
            val systemScrim = when {
                clampedMono > 0f -> {
                    val base = if (isDark) Color(0xFF1A1A1D) else Color(0xFFDADADE)
                    base.copy(alpha = 0.28f + 0.44f * clampedMono)
                }
                rawWallpaper -> Color.Transparent
                else -> Color.Black.copy(alpha = 0.25f)
            }
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .then(
                        if (systemScrim.alpha > 0f) Modifier.background(systemScrim)
                        else Modifier
                    )
            )
        }

        LauncherWallpaper.CUSTOM_IMAGE -> {
            val bitmap = remember(wallpaper, revision) {
                WallpaperStorage.loadCustomBitmap(context)
            }
            if (bitmap != null) {
                val blurMod = if (clampedBlur > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(clampedBlur.dp, BlurredEdgeTreatment.Rectangle)
                } else {
                    Modifier
                }
                Box(modifier = modifier.fillMaxSize()) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Custom Wallpaper",
                        contentScale = ContentScale.Crop,
                        colorFilter = imageColorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurMod)
                    )
                    if (!rawWallpaper) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.30f))
                        )
                    }
                }
            } else {
                val fallbackScrim = when {
                    clampedMono > 0f -> {
                        val base = if (isDark) Color(0xFF1A1A1D) else Color(0xFFDADADE)
                        base.copy(alpha = 0.28f + 0.44f * clampedMono)
                    }
                    rawWallpaper -> Color.Transparent
                    else -> Color.Black.copy(alpha = 0.25f)
                }
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .then(
                            if (fallbackScrim.alpha > 0f) Modifier.background(fallbackScrim)
                            else Modifier
                        )
                )
            }
        }

        LauncherWallpaper.PURE_BLACK -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF000000))
            )
        }
    }
}

object DrawerBackgroundStorage {
    private const val FILE_NAME = "custom_drawer_background.jpg"

    fun customDrawerFile(context: Context): File = File(context.filesDir, FILE_NAME)

    fun hasCustomImage(context: Context): Boolean = customDrawerFile(context).exists()

    fun saveFromUri(context: Context, uri: Uri): Boolean {
        return try {
            val target = customDrawerFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun loadCustomBitmap(context: Context): ImageBitmap? {
        val file = customDrawerFile(context)
        if (!file.exists()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxDim > 2160) (maxDim / 1440).coerceAtLeast(1) else 1
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun DrawerBackgroundLayer(
    source: DrawerBackgroundSource,
    solidColorArgb: Long,
    drawerImageRevision: Int,
    fallbackWallpaper: LauncherWallpaper,
    fallbackWallpaperRevision: Int,
    monochromeIntensity: Float = 0f,
    blurRadiusDp: Float = 0f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalLauncherIsDark.current
    val clampedMono = monochromeIntensity.coerceIn(0f, 1f)
    val clampedBlur = blurRadiusDp.coerceIn(0f, 36f)
    val imageColorFilter = remember(clampedMono) {
        if (clampedMono > 0f) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1f - clampedMono) })
        } else {
            null
        }
    }

    when (source) {
        DrawerBackgroundSource.SYSTEM_WALLPAPER -> {
            WallpaperBackground(
                wallpaper = fallbackWallpaper,
                revision = fallbackWallpaperRevision,
                rawWallpaper = true,
                monochromeIntensity = clampedMono,
                blurRadiusDp = clampedBlur,
                modifier = modifier
            )
        }

        DrawerBackgroundSource.SOLID_COLOR -> {
            val solidColor = Color(LauncherInputValidator.sanitizeOpaqueColorArgb(solidColorArgb, 0xFF0E0E10L))
            val effectiveColor = if (clampedMono > 0f) {
                val r = solidColor.red
                val g = solidColor.green
                val b = solidColor.blue
                val gray = (0.2126f * r + 0.7152f * g + 0.0722f * b).coerceIn(0f, 1f)
                androidx.compose.ui.graphics.lerp(solidColor, Color(gray, gray, gray, 1f), clampedMono)
            } else {
                solidColor
            }
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(effectiveColor)
            )
        }

        DrawerBackgroundSource.CUSTOM_IMAGE -> {
            val bitmap = remember(drawerImageRevision) {
                DrawerBackgroundStorage.loadCustomBitmap(context)
            }
            if (bitmap != null) {
                val blurMod = if (clampedBlur > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(clampedBlur.dp, BlurredEdgeTreatment.Rectangle)
                } else {
                    Modifier
                }
                Box(modifier = modifier.fillMaxSize()) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "App Drawer Background",
                        contentScale = ContentScale.Crop,
                        colorFilter = imageColorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurMod)
                    )
                }
            } else {
                val baseColor = if (isDark) Color(0xFF0E0E10) else Color(0xFFF5F5F7)
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(baseColor)
                )
            }
        }
    }
}

/**
 * Renders the stationary App Drawer backdrop (custom image / solid color / monochrome /
 * frosted / gradient / vignette) anchored behind both Home and Drawer animated layers so the
 * wallpaper remains completely fixed while icons/surfaces transition over it.
 */
@Composable
fun StationaryDrawerBackdropOverlay(
    source: DrawerBackgroundSource,
    solidColorArgb: Long,
    drawerImageRevision: Int,
    fallbackWallpaper: LauncherWallpaper,
    fallbackWallpaperRevision: Int,
    filter: DrawerBackgroundFilter,
    filterIntensityPercent: Int,
    filterCustomColorArgb: Long,
    progress: Float
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    if (clampedProgress <= 0.002f) return
    val filterIntensity = filterIntensityPercent.coerceIn(0, 100) / 100f
    val hasActiveFilter = filter != DrawerBackgroundFilter.NONE && filterIntensity > 0.005f
    if (source == DrawerBackgroundSource.SYSTEM_WALLPAPER && !hasActiveFilter) return

    val filterCustomColor = Color(
        LauncherInputValidator.sanitizeOpaqueColorArgb(filterCustomColorArgb, 0xFF141824L)
    )
    val monochromeStrength = if (filter == DrawerBackgroundFilter.MONOCHROME) filterIntensity else 0f
    val frostedBlurDp = if (filter == DrawerBackgroundFilter.FROSTED_GLASS) 28f * filterIntensity else 0f
    val drawBaseLayer = source != DrawerBackgroundSource.SYSTEM_WALLPAPER ||
        filter == DrawerBackgroundFilter.MONOCHROME ||
        (filter == DrawerBackgroundFilter.FROSTED_GLASS && fallbackWallpaper != LauncherWallpaper.SYSTEM)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = clampedProgress }
    ) {
        if (drawBaseLayer) {
            DrawerBackgroundLayer(
                source = source,
                solidColorArgb = solidColorArgb,
                drawerImageRevision = drawerImageRevision,
                fallbackWallpaper = fallbackWallpaper,
                fallbackWallpaperRevision = fallbackWallpaperRevision,
                monochromeIntensity = monochromeStrength,
                blurRadiusDp = frostedBlurDp
            )
        }
        if (filterIntensity > 0.005f) {
            when (filter) {
                DrawerBackgroundFilter.NONE, DrawerBackgroundFilter.MONOCHROME -> Unit
                DrawerBackgroundFilter.FROSTED_GLASS -> {
                    val frostedAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        (0.14f + 0.34f * filterIntensity).coerceIn(0f, 0.72f)
                    } else {
                        (0.28f + 0.44f * filterIntensity).coerceIn(0f, 0.82f)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(filterCustomColor.copy(alpha = frostedAlpha))
                    )
                }
                DrawerBackgroundFilter.GRADIENT -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        filterCustomColor.copy(alpha = (0.82f * filterIntensity).coerceIn(0f, 0.88f)),
                                        filterCustomColor.copy(alpha = (0.36f * filterIntensity).coerceIn(0f, 0.60f)),
                                        Color.Black.copy(alpha = (0.58f * filterIntensity).coerceIn(0f, 0.75f))
                                    )
                                )
                            )
                    )
                }
                DrawerBackgroundFilter.VIGNETTE -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxRadius = maxOf(size.width, size.height).coerceAtLeast(1f) * 0.72f
                        drawRect(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.48f to filterCustomColor.copy(alpha = (0.28f * filterIntensity).coerceIn(0f, 0.55f)),
                                    1.0f to filterCustomColor.copy(alpha = (0.90f * filterIntensity).coerceIn(0f, 0.94f))
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = maxRadius
                            )
                        )
                    }
                }
            }
        }
    }
}
