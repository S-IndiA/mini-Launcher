package com.minimal.launcher.ui

import android.content.Intent
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.MinimalHorizontalAlign
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.rememberHomeAdaptiveLabelSpec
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

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    var isMinimalEditMode by remember { mutableStateOf(false) }
    var showEmptySpaceMenu by remember { mutableStateOf(false) }
    var selectedMinimalAppMenu by remember { mutableStateOf<InstalledApp?>(null) }

    BackHandler(enabled = isMinimalEditMode) {
        isMinimalEditMode = false
    }

    val canvasScale by animateFloatAsState(
        targetValue = if (isMinimalEditMode) 0.85f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "minimal_home_edit_scale"
    )
    val frameAlpha = ((1f - canvasScale) / 0.15f).coerceIn(0f, 1f)

    val labelSpec = rememberHomeAdaptiveLabelSpec(
        style = SectionLabelStyle(
            showLabels = true,
            labelSizeSp = uiState.minimalLabelSizeSp.coerceIn(12, 28),
            colorMode = uiState.minimalTextColorMode,
            customColorArgb = uiState.minimalCustomTextColor
        ),
        wallpaperId = uiState.wallpaperId,
        wallpaperRevision = uiState.wallpaperRevision,
        overrideFontSizeSp = uiState.minimalLabelSizeSp.coerceIn(12, 28),
        forceVisible = true
    )
    val textColor = labelSpec.textColor
    val secondaryTextColor = labelSpec.secondaryTextColor
    val textShadow = labelSpec.shadow
    val itemFontSizeSp = labelSpec.fontSizeSp.sp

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
        uiState.minimalPinnedApps.take(LauncherInputValidator.MAX_MINIMAL_PINNED_APPS)
    }
    val favoritesScrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (frameAlpha > 0.01f) Modifier.background(PureBlack.copy(alpha = 0.38f * frameAlpha))
                else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = canvasScale
                    scaleY = canvasScale
                    transformOrigin = TransformOrigin.Center
                }
                .then(
                    if (frameAlpha > 0.01f) {
                        Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, HairlineBorder.copy(alpha = 0.9f * frameAlpha), RoundedCornerShape(24.dp))
                    } else {
                        Modifier
                    }
                )
                .systemBarsPadding()
                .pointerInput(uiState.swipeUpAction, uiState.swipeDownAction, uiState.doubleTapAction, uiState.longPressAction, isMinimalEditMode) {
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
                                if (uiState.longPressAction != GestureAction.NONE && !isMinimalEditMode) {
                                    if (uiState.longPressAction == GestureAction.EDIT_HOME) {
                                        isMinimalEditMode = true
                                    } else {
                                        onGesture(uiState.longPressAction)
                                    }
                                } else {
                                    isMinimalEditMode = true
                                    showEmptySpaceMenu = true
                                }
                                continue
                            }

                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (longPressTriggered) {
                                    change.consume()
                                } else if (pullingDrawer) {
                                    val shouldOpen = (-totalDy) > thresholdPx * 0.9f
                                    onDrawerPullEnd(shouldOpen)
                                } else if (!moved && !swipeTriggered && !change.isConsumed && !isMinimalEditMode) {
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
                            if (change.isConsumed) {
                                totalDx = 0f
                                totalDy = 0f
                            } else {
                                totalDx += delta.x
                                totalDy += delta.y
                                if (hypot(totalDx, totalDy) > tapSlopPx) {
                                    moved = true
                                }
                            }

                            if (!longPressTriggered && !swipeTriggered && !change.isConsumed && !isMinimalEditMode) {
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
                                .clickable(enabled = !isMinimalEditMode) {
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
                    .weight(1f, fill = false)
                    .verticalScroll(favoritesScrollState),
                horizontalAlignment = colAlignment,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (uiState.minimalTwoColumns && favoriteApps.size > 1) {
                    favoriteApps.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            pair.forEach { app ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .combinedClickable(
                                            onClick = {
                                                if (isMinimalEditMode) {
                                                    selectedMinimalAppMenu = app
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                isMinimalEditMode = true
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
                                            fontSize = itemFontSizeSp,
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
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    favoriteApps.forEach { app ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .combinedClickable(
                                    onClick = {
                                        if (isMinimalEditMode) {
                                            selectedMinimalAppMenu = app
                                        } else {
                                            onLaunchApp(app)
                                        }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        isMinimalEditMode = true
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
                                    fontSize = itemFontSizeSp,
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

        if (isMinimalEditMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { showEmptySpaceMenu = true },
                    shape = CircleShape,
                    color = SurfaceDark.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        text = "Options",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    onClick = { isMinimalEditMode = false },
                    shape = CircleShape,
                    color = AccentWhite
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Done",
                            tint = PureBlack,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureBlack
                        )
                    }
                }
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
