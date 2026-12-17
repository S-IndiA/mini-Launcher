package com.minimal.launcher.ui

import android.content.Intent
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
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
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.rememberHomeAdaptiveLabelSpec
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Home-screen exclusive Minimal Text layout (clean negative space, header block,
 * curated 48dp+ text favorites list up to 15 apps with real-time horizontal/vertical alignment,
 * auto/custom contrast color, and identical Edit Mode GUI options: Wallpaper, Widgets, Settings).
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MinimalHomeContent(
    uiState: LauncherUiState,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWidgets: () -> Unit,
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

    val hFraction = uiState.minimalHorizontalAlignFraction.coerceIn(0f, 1f)
    val vFraction = uiState.minimalVerticalAlignFraction.coerceIn(0f, 1f)
    val hBias = -1f + 2f * hFraction
    val vBias = -1f + 2f * vFraction

    val colAlignment: Alignment.Horizontal = BiasAlignment.Horizontal(hBias)
    val itemContentAlignment = BiasAlignment(hBias, 0f)
    val textAlign = when {
        hFraction < 0.33f -> TextAlign.Start
        hFraction <= 0.67f -> TextAlign.Center
        else -> TextAlign.End
    }
    val startPad = (30f * (1f - hFraction) + 18f).dp
    val endPad = (30f * hFraction + 18f).dp

    val clockHFraction = uiState.minimalClockHorizontalAlignFraction.coerceIn(0f, 1f)
    val clockVFraction = uiState.minimalClockVerticalAlignFraction.coerceIn(0f, 1f)
    val clockHBias = -1f + 2f * clockHFraction
    val clockColAlignment: Alignment.Horizontal = BiasAlignment.Horizontal(clockHBias)
    val clockTextAlign = when {
        clockHFraction < 0.33f -> TextAlign.Start
        clockHFraction <= 0.67f -> TextAlign.Center
        else -> TextAlign.End
    }
    val clockStartPad = (30f * (1f - clockHFraction) + 18f).dp
    val clockEndPad = (30f * clockHFraction + 18f).dp
    val clockBelowApps = clockVFraction > 0.55f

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
                                if (uiState.longPressAction != GestureAction.NONE &&
                                    uiState.longPressAction != GestureAction.EDIT_HOME &&
                                    !isMinimalEditMode
                                ) {
                                    onGesture(uiState.longPressAction)
                                } else {
                                    isMinimalEditMode = true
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
                                } else if (!moved && !swipeTriggered && !change.isConsumed) {
                                    if (isMinimalEditMode) {
                                        isMinimalEditMode = false
                                    } else {
                                        val nowMs = System.currentTimeMillis()
                                        if (nowMs - lastTapTime < 280L) {
                                            lastTapTime = 0L
                                            onGesture(uiState.doubleTapAction)
                                        } else {
                                            lastTapTime = nowMs
                                        }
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
                .padding(top = 32.dp, bottom = 28.dp)
        ) {
            val renderHeader: @Composable () -> Unit = {
                if (uiState.minimalShowClock || uiState.minimalShowDate || uiState.minimalShowWeather) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = clockStartPad, end = clockEndPad),
                        horizontalAlignment = clockColAlignment
                    ) {
                        if (!clockBelowApps && clockVFraction > 0.005f) {
                            Spacer(modifier = Modifier.height((96f * (clockVFraction / 0.55f).coerceIn(0f, 1f)).dp))
                        }
                        if (uiState.minimalShowClock) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = when {
                                    clockHFraction < 0.33f -> Arrangement.Start
                                    clockHFraction <= 0.67f -> Arrangement.Center
                                    else -> Arrangement.End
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
                                textAlign = clockTextAlign,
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
                                textAlign = clockTextAlign,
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
                        if (clockBelowApps && clockVFraction < 0.995f) {
                            Spacer(modifier = Modifier.height((88f * ((1f - clockVFraction) / 0.45f).coerceIn(0f, 1f)).dp))
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                if (!clockBelowApps) {
                    renderHeader()
                    if (uiState.minimalShowClock || uiState.minimalShowDate || uiState.minimalShowWeather) {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = startPad, end = endPad)
                ) {
                    val viewportHeight = maxHeight
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = BiasAlignment(0f, vBias)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = viewportHeight)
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
                                                            if (!isMinimalEditMode) {
                                                                onLaunchApp(app)
                                                            }
                                                        },
                                                        onLongClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            isMinimalEditMode = true
                                                        }
                                                    )
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = itemContentAlignment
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
                                                    if (!isMinimalEditMode) {
                                                        onLaunchApp(app)
                                                    }
                                                },
                                                onLongClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    isMinimalEditMode = true
                                                }
                                            )
                                            .padding(vertical = 6.dp),
                                        contentAlignment = itemContentAlignment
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

                            if (favoriteApps.isEmpty() && isMinimalEditMode) {
                                Text(
                                    text = "Tap Settings below to choose favorites or enable Recent Apps",
                                    style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                                    color = secondaryTextColor,
                                    textAlign = textAlign
                                )
                            }
                        }
                    }
                }

                if (clockBelowApps) {
                    if (uiState.minimalShowClock || uiState.minimalShowDate || uiState.minimalShowWeather) {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                    renderHeader()
                }
            }
        }

        if (isMinimalEditMode) {
            HomeEditBottomGuiBar(
                onWallpaper = onOpenWallpaperPicker,
                onWidgets = onOpenWidgets,
                onSettings = {
                    isMinimalEditMode = false
                    onOpenSettings()
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
