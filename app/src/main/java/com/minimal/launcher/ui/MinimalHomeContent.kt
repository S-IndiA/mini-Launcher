package com.minimal.launcher.ui

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.MinimalHorizontalAlign
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperStorage
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Home-screen exclusive Minimal Text layout (clean negative space, header block,
 * curated 48dp+ text favorites list, auto/custom contrast color, zero icons or dock).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MinimalHomeContent(
    uiState: LauncherUiState,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onSwitchToStandardGrid: () -> Unit,
    onOpenWallpaperPicker: () -> Unit,
    onRefreshWeather: () -> Unit,
    onGesture: (GestureAction) -> Unit,
    onDrawerPullProgress: (Float) -> Unit,
    onDrawerPullEnd: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isDarkTheme = LocalLauncherIsDark.current

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    var showEmptySpaceMenu by remember { mutableStateOf(false) }
    var selectedMinimalAppMenu by remember { mutableStateOf<InstalledApp?>(null) }

    val textColor = remember(
        uiState.minimalTextColorMode,
        uiState.minimalCustomTextColor,
        uiState.wallpaperId,
        uiState.wallpaperRevision,
        isDarkTheme
    ) {
        if (uiState.minimalTextColorMode == MinimalTextColorMode.CUSTOM) {
            Color(uiState.minimalCustomTextColor.toInt())
        } else {
            resolveAutoWallpaperTextColor(context, uiState.wallpaperId, uiState.wallpaperRevision, isDarkTheme)
        }
    }
    val secondaryTextColor = textColor.copy(alpha = 0.78f)
    val shadowColor = if (textColor.luminance() > 0.5f) {
        Color.Black.copy(alpha = 0.45f)
    } else {
        Color.White.copy(alpha = 0.35f)
    }
    val textShadow = remember(shadowColor) {
        Shadow(color = shadowColor, offset = Offset(0f, 1.5f), blurRadius = 4f)
    }

    val colAlignment = when (uiState.minimalHorizontalAlign) {
        MinimalHorizontalAlign.LEFT -> Alignment.Start
        MinimalHorizontalAlign.CENTER -> Alignment.CenterHorizontally
        MinimalHorizontalAlign.RIGHT -> Alignment.End
    }
    val textAlign = when (uiState.minimalHorizontalAlign) {
        MinimalHorizontalAlign.LEFT -> TextAlign.Start
        MinimalHorizontalAlign.CENTER -> TextAlign.Center
        MinimalHorizontalAlign.RIGHT -> TextAlign.End
    }
    val startPad = when (uiState.minimalHorizontalAlign) {
        MinimalHorizontalAlign.LEFT -> 30.dp
        MinimalHorizontalAlign.CENTER -> 24.dp
        MinimalHorizontalAlign.RIGHT -> 24.dp
    }
    val endPad = when (uiState.minimalHorizontalAlign) {
        MinimalHorizontalAlign.LEFT -> 24.dp
        MinimalHorizontalAlign.CENTER -> 24.dp
        MinimalHorizontalAlign.RIGHT -> 30.dp
    }

    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val timeText = remember(now, is24Hour) {
        val pattern = if (is24Hour) "HH:mm" else "h:mm"
        now.format(DateTimeFormatter.ofPattern(pattern))
    }
    val amPmSuffix = remember(now, is24Hour) {
        if (is24Hour) "" else now.format(DateTimeFormatter.ofPattern(" a"))
    }
    val dateText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
    }
    val favoriteApps = remember(uiState.minimalPinnedApps) {
        uiState.minimalPinnedApps.take(8)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .pointerInput(uiState.swipeUpAction, uiState.swipeDownAction, uiState.doubleTapAction) {
                val thresholdPx = 76.dp.toPx()
                val tapSlopPx = viewConfiguration.touchSlop
                val longPressMs = viewConfiguration.longPressTimeoutMillis
                var lastTapTime = 0L

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    var totalDx = 0f
                    var totalDy = 0f
                    var moved = false
                    var pullingDrawer = false
                    var swipeTriggered = false
                    var longPressTriggered = false

                    while (true) {
                        val rem = (longPressMs - (System.currentTimeMillis() - downTime)).coerceAtLeast(1L)
                        val event = if (!moved && !longPressTriggered) {
                            withTimeoutOrNull(rem) { awaitPointerEvent() }
                        } else {
                            awaitPointerEvent()
                        }

                        if (event == null) {
                            longPressTriggered = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showEmptySpaceMenu = true
                            break
                        }

                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            if (pullingDrawer) {
                                val shouldOpen = (-totalDy) > thresholdPx * 0.9f
                                onDrawerPullEnd(shouldOpen)
                            } else if (!moved && !swipeTriggered && !change.isConsumed) {
                                val nowMs = System.currentTimeMillis()
                                if (nowMs - lastTapTime < 280L) {
                                    lastTapTime = 0L
                                    onGesture(uiState.doubleTapAction)
                                } else {
                                    lastTapTime = nowMs
                                }
                            }
                            break
                        }

                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        if (hypot(totalDx, totalDy) > tapSlopPx) {
                            moved = true
                        }

                        if (!swipeTriggered && !change.isConsumed) {
                            if (uiState.swipeUpAction == GestureAction.OPEN_DRAWER &&
                                (pullingDrawer || (totalDy < -tapSlopPx && abs(totalDy) > abs(totalDx) * 1.15f))
                            ) {
                                pullingDrawer = true
                                val maxPullPx = (size.height * 0.42f).coerceAtLeast(180f)
                                onDrawerPullProgress((-totalDy / maxPullPx).coerceIn(0f, 1f))
                            } else if (abs(totalDy) > thresholdPx && abs(totalDy) > abs(totalDx) * 1.15f) {
                                swipeTriggered = true
                                if (totalDy < 0f) onGesture(uiState.swipeUpAction)
                                else onGesture(uiState.swipeDownAction)
                            }
                        }
                    }
                }
            }
            .padding(start = startPad, end = endPad, top = 32.dp, bottom = 28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = colAlignment
        ) {
            if (uiState.minimalShowClock || uiState.minimalShowDate || uiState.minimalShowWeather) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = colAlignment
                ) {
                    if (uiState.minimalShowClock) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = when (uiState.minimalHorizontalAlign) {
                                MinimalHorizontalAlign.LEFT -> Arrangement.Start
                                MinimalHorizontalAlign.CENTER -> Arrangement.Center
                                MinimalHorizontalAlign.RIGHT -> Arrangement.End
                            }
                        ) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Light,
                                    shadow = textShadow
                                ),
                                color = textColor,
                                maxLines = 1
                            )
                            if (amPmSuffix.isNotEmpty()) {
                                Text(
                                    text = amPmSuffix,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        shadow = textShadow
                                    ),
                                    color = secondaryTextColor,
                                    modifier = Modifier.padding(bottom = 10.dp, start = 2.dp)
                                )
                            }
                        }
                    }
                    if (uiState.minimalShowDate) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Normal,
                                shadow = textShadow
                            ),
                            color = secondaryTextColor,
                            textAlign = textAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (uiState.minimalShowWeather) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val weatherLabel = uiState.minimalWeatherText.ifBlank { "Tap to refresh weather" }
                        Text(
                            text = weatherLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                shadow = textShadow
                            ),
                            color = secondaryTextColor,
                            textAlign = textAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clickable {
                                    val weatherIntent = Intent(Intent.ACTION_MAIN).apply {
                                        addCategory("android.intent.category.APP_WEATHER")
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    val launched = runCatching { context.startActivity(weatherIntent) }.isSuccess
                                    if (!launched) {
                                        onRefreshWeather()
                                    }
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            if (uiState.minimalAlignFromBottom) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                Spacer(modifier = Modifier.height(36.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!uiState.minimalAlignFromBottom) {
                            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                        } else {
                            Modifier
                        }
                    ),
                horizontalAlignment = colAlignment,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                favoriteApps.forEach { app ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .combinedClickable(
                                onClick = { onLaunchApp(app) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedMinimalAppMenu = app
                                }
                            )
                            .padding(vertical = 6.dp),
                        contentAlignment = when (uiState.minimalHorizontalAlign) {
                            MinimalHorizontalAlign.LEFT -> Alignment.CenterStart
                            MinimalHorizontalAlign.CENTER -> Alignment.Center
                            MinimalHorizontalAlign.RIGHT -> Alignment.CenterEnd
                        }
                    ) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Normal,
                                shadow = textShadow
                            ),
                            color = textColor,
                            textAlign = textAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (favoriteApps.isEmpty()) {
                    Text(
                        text = "Long press anywhere to configure Minimal favorites",
                        style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                        color = secondaryTextColor,
                        textAlign = textAlign
                    )
                }
            }

            if (uiState.minimalAlignFromBottom) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showEmptySpaceMenu) {
        ModalBottomSheet(
            onDismissRequest = { showEmptySpaceMenu = false },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Minimal Home Screen",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                MinimalMenuActionRow(
                    icon = Icons.Outlined.Apps,
                    label = "Switch to Standard Grid",
                    onClick = {
                        showEmptySpaceMenu = false
                        onSwitchToStandardGrid()
                    }
                )
                MinimalMenuActionRow(
                    icon = Icons.Outlined.Tune,
                    label = "Minimal Home options & pinned apps",
                    onClick = {
                        showEmptySpaceMenu = false
                        onOpenHomeSettings()
                    }
                )
                MinimalMenuActionRow(
                    icon = Icons.Outlined.Wallpaper,
                    label = "Change Wallpaper",
                    onClick = {
                        showEmptySpaceMenu = false
                        onOpenWallpaperPicker()
                    }
                )
                MinimalMenuActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Launcher Settings",
                    onClick = {
                        showEmptySpaceMenu = false
                        onOpenSettings()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    selectedMinimalAppMenu?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedMinimalAppMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))
                MinimalMenuActionRow(
                    icon = Icons.Outlined.Apps,
                    label = "Edit Pinned Text Apps",
                    onClick = {
                        selectedMinimalAppMenu = null
                        onOpenHomeSettings()
                    }
                )
                MinimalMenuActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Home Screen Settings",
                    onClick = {
                        selectedMinimalAppMenu = null
                        onOpenSettings()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MinimalMenuActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
    }
}

private fun resolveAutoWallpaperTextColor(
    context: android.content.Context,
    wallpaperId: String,
    revision: Int,
    isDarkTheme: Boolean
): Color {
    val wp = LauncherWallpaper.fromId(wallpaperId)
    if (wp == LauncherWallpaper.PURE_BLACK) {
        return Color(0xFFF6F6F8)
    }
    if (wp == LauncherWallpaper.CUSTOM_IMAGE) {
        val img = WallpaperStorage.loadCustomBitmap(context)
        if (img != null) {
            val bmp = runCatching { img.asAndroidBitmap() }.getOrNull()
            if (bmp != null) {
                val luma = sampleBitmapLuminance(bmp)
                return if (luma > 0.56f) Color(0xFF141418) else Color(0xFFF6F6F8)
            }
        }
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        val colors: WallpaperColors? = runCatching {
            WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        }.getOrNull()
        if (colors != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val hints = colors.colorHints
                if ((hints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0) {
                    return Color(0xFF141418)
                }
            }
            val primaryLuma = colors.primaryColor.luminance()
            return if (primaryLuma > 0.58f) Color(0xFF141418) else Color(0xFFF6F6F8)
        }
    }
    return if (isDarkTheme) Color(0xFFF6F6F8) else Color(0xFF141418)
}

private fun sampleBitmapLuminance(bitmap: Bitmap): Float {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return 0f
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
    return if (count > 0) sum / count else 0f
}
