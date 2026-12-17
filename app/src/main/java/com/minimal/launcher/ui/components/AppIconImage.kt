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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextSecondary

data class IconPackStyle(
    val iconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val workIconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val workIconShapeSameAsPersonal: Boolean = false
) {
    val effectiveWorkShape: AppIconShape
        get() = if (workIconShapeSameAsPersonal) iconShape else workIconShape
}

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
    val isAdaptive: Boolean
)

fun clearAppIconCache() {
    AppIconCache.clearAll()
}

private object AppIconCache {
    private val fullCache = LruCache<String, CachedAdaptiveBitmap>(220)

    fun clearAll() {
        fullCache.evictAll()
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
                isAdaptive = isAdaptive
            )
            fullCache.put(fullKey, entry)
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

@Composable
fun AppIconImage(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 32.dp,
    cacheKey: String = contentDescription,
    isWorkApp: Boolean = false,
    modifier: Modifier = Modifier
) {
    val style = LocalIconPackStyle.current
    val effectiveShape = if (isWorkApp) style.effectiveWorkShape else style.iconShape
    val clipShape = remember(effectiveShape) { resolveAppIconComposeShape(effectiveShape) }
    val fullEntry = remember(cacheKey, effectiveShape, drawable) {
        AppIconCache.getOrCreateFull(cacheKey, effectiveShape, drawable)
    }

    Box(modifier = modifier.size(size)) {
        if (fullEntry != null) {
            if (!fullEntry.isAdaptive && effectiveShape != AppIconShape.SYSTEM_DEFAULT) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = clipShape,
                    color = SurfaceElevated
                ) {
                    Image(
                        bitmap = fullEntry.bitmap,
                        contentDescription = contentDescription,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(size * 0.12f)
                    )
                }
            } else {
                Image(
                    bitmap = fullEntry.bitmap,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(clipShape)
                )
            }
        } else {
            FallbackLetterIcon(
                contentDescription = contentDescription,
                size = size,
                shape = clipShape,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isWorkApp && size >= 24.dp) {
            val badgeSize = (size * 0.34f).coerceIn(13.dp, 20.dp)
            Surface(
                shape = CircleShape,
                color = PureBlack.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.78f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(badgeSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.WorkOutline,
                        contentDescription = "Work app",
                        tint = AccentWhite,
                        modifier = Modifier.size(badgeSize * 0.62f)
                    )
                }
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
