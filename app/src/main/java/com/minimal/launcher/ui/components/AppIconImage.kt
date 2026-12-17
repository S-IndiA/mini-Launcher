package com.minimal.launcher.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextSecondary

data class IconPackStyle(
    val mode: IconPackMode = IconPackMode.DEFAULT,
    val tonePercent: Int = 8,
    val useMaterialYou: Boolean = false,
    val iconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val useThemedIcons: Boolean = false
)

val LocalIconPackStyle = compositionLocalOf { IconPackStyle() }

private val SquircleShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val path = Path().apply {
        moveTo(cx, 0f)
        cubicTo(w * 0.90f, 0f, w, h * 0.10f, w, cy)
        cubicTo(w, h * 0.90f, w * 0.90f, h, cx, h)
        cubicTo(w * 0.10f, h, 0f, h * 0.90f, 0f, cy)
        cubicTo(0f, h * 0.10f, w * 0.10f, 0f, cx, 0f)
        close()
    }
    addPath(path)
}

fun resolveAppIconComposeShape(shape: AppIconShape): Shape = when (shape) {
    AppIconShape.SYSTEM_DEFAULT -> RoundedCornerShape(percent = 28)
    AppIconShape.CIRCLE -> CircleShape
    AppIconShape.SQUIRCLE -> SquircleShape
    AppIconShape.ROUNDED_SQUARE -> RoundedCornerShape(percent = 20)
    AppIconShape.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 12
    )
}

private data class CachedAdaptiveBitmap(
    val bitmap: ImageBitmap,
    val isAdaptive: Boolean,
    val isMonochromeLayer: Boolean
)

fun clearAppIconCache() {
    AppIconCache.clearAll()
}

private object AppIconCache {
    private val fullCache = LruCache<String, CachedAdaptiveBitmap>(180)
    private val glyphCache = LruCache<String, CachedAdaptiveBitmap>(180)

    fun clearAll() {
        fullCache.evictAll()
        glyphCache.evictAll()
    }

    fun getOrCreateFull(
        key: String,
        shape: AppIconShape,
        drawable: Drawable?
    ): CachedAdaptiveBitmap? {
        if (drawable == null) return null
        val fullKey = "${key}_${shape.id}_${System.identityHashCode(drawable)}"
        fullCache.get(fullKey)?.let { return it }
        return try {
            val isAdaptive = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                drawable is AdaptiveIconDrawable
            val rendered = if (isAdaptive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                renderAdaptivePlateBitmap(drawable as AdaptiveIconDrawable)
            } else {
                drawable.toBitmap(width = 112, height = 112)
            }
            val entry = CachedAdaptiveBitmap(
                bitmap = rendered.asImageBitmap(),
                isAdaptive = isAdaptive,
                isMonochromeLayer = false
            )
            fullCache.put(fullKey, entry)
            entry
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Extracts Android 13+ monochrome drawable when available, falling back cleanly
     * to the adaptive foreground or legacy drawable.
     */
    fun getOrCreateGlyph(
        key: String,
        shape: AppIconShape,
        preferMonochrome: Boolean,
        drawable: Drawable?
    ): CachedAdaptiveBitmap? {
        if (drawable == null) return null
        val glyphKey = "${key}_${shape.id}_m_${preferMonochrome}_${System.identityHashCode(drawable)}"
        glyphCache.get(glyphKey)?.let { return it }
        return try {
            val adaptive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                drawable as? AdaptiveIconDrawable
            } else null

            val monochromeDrawable = if (preferMonochrome && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                adaptive?.monochrome
            } else null

            val targetDrawable = monochromeDrawable ?: adaptive?.foreground ?: drawable
            val bitmap = targetDrawable.toBitmap(width = 112, height = 112).asImageBitmap()
            val entry = CachedAdaptiveBitmap(
                bitmap = bitmap,
                isAdaptive = adaptive != null,
                isMonochromeLayer = monochromeDrawable != null
            )
            glyphCache.put(glyphKey, entry)
            entry
        } catch (_: Exception) {
            null
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.O)
    private fun renderAdaptivePlateBitmap(adaptive: AdaptiveIconDrawable): Bitmap {
        val sizePx = 112
        // AdaptiveIconDrawable layers occupy 108dp canvas with inner 72dp viewport (1.5x zoom).
        val inset = (-sizePx * 0.25f).toInt()
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        adaptive.background?.let { bg ->
            bg.setBounds(inset, inset, sizePx - inset, sizePx - inset)
            bg.draw(canvas)
        }
        adaptive.foreground?.let { fg ->
            fg.setBounds(inset, inset, sizePx - inset, sizePx - inset)
            fg.draw(canvas)
        }
        return out
    }
}

private val GrayscaleFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

@Composable
fun AppIconImage(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 32.dp,
    cacheKey: String = contentDescription,
    modifier: Modifier = Modifier
) {
    val style = LocalIconPackStyle.current
    val context = LocalContext.current
    val isDark = LocalLauncherIsDark.current
    val clipShape = remember(style.iconShape) { resolveAppIconComposeShape(style.iconShape) }

    if (style.mode == IconPackMode.DEFAULT && !style.useThemedIcons) {
        val fullEntry = remember(cacheKey, style.iconShape, drawable) {
            AppIconCache.getOrCreateFull(cacheKey, style.iconShape, drawable)
        }
        if (fullEntry != null) {
            if (!fullEntry.isAdaptive && style.iconShape != AppIconShape.SYSTEM_DEFAULT) {
                // Wrap legacy non-adaptive drawable on a crisp uniform mask plate
                Surface(
                    modifier = modifier.size(size),
                    shape = clipShape,
                    color = SurfaceElevated
                ) {
                    Image(
                        bitmap = fullEntry.bitmap,
                        contentDescription = contentDescription,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding((size * 0.12f))
                    )
                }
            } else {
                Image(
                    bitmap = fullEntry.bitmap,
                    contentDescription = contentDescription,
                    modifier = modifier
                        .size(size)
                        .clip(clipShape)
                )
            }
        } else {
            FallbackLetterIcon(contentDescription, size, clipShape, modifier)
        }
        return
    }

    val effectiveTone = style.tonePercent.coerceIn(0, 100)
    val t = effectiveTone / 100f

    val tileColor: Color
    val glyphColor: Color
    if (style.useThemedIcons && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val scheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        tileColor = scheme.primaryContainer
        glyphColor = scheme.onPrimaryContainer
    } else if ((style.useMaterialYou || style.useThemedIcons) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val scheme = dynamicDarkColorScheme(context)
        val midAccent = scheme.primaryContainer
        tileColor = if (t <= 0.5f) {
            lerp(Color(0xFF000000), midAccent, t * 2f)
        } else {
            lerp(midAccent, Color(0xFFFFFFFF), (t - 0.5f) * 2f)
        }
        glyphColor = if (tileColor.luminance() < 0.45f) {
            lerp(Color(0xFFFFFFFF), scheme.onPrimaryContainer, 0.25f)
        } else {
            lerp(Color(0xFF000000), scheme.primary, 0.20f)
        }
    } else if (style.useThemedIcons) {
        tileColor = if (isDark) Color(0xFF1F242D) else Color(0xFFE6EAF0)
        glyphColor = if (isDark) Color(0xFFEFF3F8) else Color(0xFF181D24)
    } else {
        tileColor = lerp(Color(0xFF000000), Color(0xFFFFFFFF), t)
        glyphColor = if (tileColor.luminance() < 0.48f) Color(0xFFFFFFFF) else Color(0xFF000000)
    }

    val borderColor = if (style.useThemedIcons) {
        tileColor.copy(alpha = 0.6f)
    } else {
        lerp(Color(0xFF2A2A2E), Color(0xFFD4D4D8), t)
    }
    val glyph = remember(cacheKey, style.iconShape, style.useThemedIcons, isDark, drawable) {
        AppIconCache.getOrCreateGlyph(
            key = cacheKey,
            shape = style.iconShape,
            preferMonochrome = style.useThemedIcons,
            drawable = drawable
        )
    }

    Surface(
        modifier = modifier.size(size),
        shape = clipShape,
        color = tileColor,
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        if (glyph != null) {
            val useTintMask = glyph.isMonochromeLayer || glyph.isAdaptive
            val insetPadding = when {
                glyph.isMonochromeLayer -> (size.value * 0.14f).dp
                glyph.isAdaptive -> (size.value * 0.14f).dp
                else -> (size.value * 0.08f).dp
            }
            Image(
                bitmap = glyph.bitmap,
                contentDescription = contentDescription,
                colorFilter = if (useTintMask) {
                    ColorFilter.tint(glyphColor, BlendMode.SrcIn)
                } else {
                    GrayscaleFilter
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(insetPadding)
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = contentDescription.take(1).uppercase(),
                    color = glyphColor
                )
            }
        }
    }
}

@Composable
private fun FallbackLetterIcon(
    contentDescription: String,
    size: Dp,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(SurfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = contentDescription.take(1).uppercase(),
            color = TextSecondary
        )
    }
}
