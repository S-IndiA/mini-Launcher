package com.minimal.launcher.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.minimal.launcher.data.DrawerBackgroundFilter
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalLauncherIsDark.current
    val clampedMono = monochromeIntensity.coerceIn(0f, 1f)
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
                Box(modifier = modifier.fillMaxSize()) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Custom Wallpaper",
                        contentScale = ContentScale.Crop,
                        colorFilter = imageColorFilter,
                        modifier = Modifier.fillMaxSize()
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

/**
 * Renders the stationary App Drawer backdrop filter (monochrome / gradient / vignette) anchored
 * behind both Home and Drawer layers over the device's base wallpaper with zero blur overhead.
 */
@Composable
fun StationaryDrawerBackdropOverlay(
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
    if (filter == DrawerBackgroundFilter.NONE || filterIntensity <= 0.005f) return

    val filterCustomColor = Color(
        LauncherInputValidator.sanitizeOpaqueColorArgb(filterCustomColorArgb, 0xFF141824L)
    )
    val monochromeStrength = if (filter == DrawerBackgroundFilter.MONOCHROME) filterIntensity else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = clampedProgress }
    ) {
        if (filter == DrawerBackgroundFilter.MONOCHROME) {
            WallpaperBackground(
                wallpaper = fallbackWallpaper,
                revision = fallbackWallpaperRevision,
                rawWallpaper = true,
                monochromeIntensity = monochromeStrength
            )
        }
        when (filter) {
            DrawerBackgroundFilter.NONE, DrawerBackgroundFilter.MONOCHROME -> Unit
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
