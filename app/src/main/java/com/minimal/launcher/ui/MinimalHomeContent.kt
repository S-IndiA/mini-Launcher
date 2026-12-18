package com.minimal.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.text.format.DateFormat
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.data.WorkPlacementOrder
import com.minimal.launcher.media.NowPlayingState
import com.minimal.launcher.ui.components.ClockNowPlayingWidget
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.rememberHomeAdaptiveLabelSpec
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Home-screen Minimal Text layout:
 * - Clean negative-space typography page (with configurable Clock Size slider)
 * - Swipeable Widgets page housing vertically scrollable, stackable widgets
 * - Automatic Work Profile Tab ordered via WorkPlacementOrder (First / Alphabetical / Last)
 * - Zero borders across all components and universal swipes anywhere on screen.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MinimalHomeContent(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    nowPlayingState: NowPlayingState = NowPlayingState(),
    onNowPlayingClick: () -> Unit = {},
    onNowPlayingPlayPause: () -> Unit = {},
    onNowPlayingNext: () -> Unit = {},
    onOpenWidgetOptions: (HomeWidgetItem) -> Unit = {},
    onUnstackWidget: (Int) -> Unit = {},
    onBindWidgetPlaceholder: (HomeWidgetItem) -> Unit = {},
    homeReturnTrigger: Int = 0,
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

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(5000L)
        }
    }

    var isMinimalEditMode by remember { mutableStateOf(false) }

    BackHandler(enabled = isMinimalEditMode) {
        isMinimalEditMode = false
    }

    val canvasScale by animateFloatAsState(
        targetValue = if (isMinimalEditMode) 0.84f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "minimal_home_edit_scale"
    )
    val frameAlpha = ((1f - canvasScale) / 0.16f).coerceIn(0f, 1f)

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

    val clockSizeSp = LauncherInputValidator.clampMinimalClockSizeSp(uiState.minimalClockSizeSp)
    val amPmSizeSp = (clockSizeSp * 0.30f).roundToInt().coerceIn(12, 24)

    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val locale = remember { Locale.getDefault() }
    val nowDate = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val timeText = remember(currentTimeMillis, is24Hour, locale) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", locale).format(nowDate)
    }
    val amPmSuffix = remember(currentTimeMillis, is24Hour, locale) {
        if (is24Hour) "" else SimpleDateFormat(" a", locale).format(nowDate)
    }
    val dateText = remember(currentTimeMillis, locale) {
        SimpleDateFormat("EEEE, MMM d", locale).format(nowDate)
    }

    val favoriteApps = remember(uiState.minimalPinnedApps) {
        uiState.minimalPinnedApps.take(LauncherInputValidator.MAX_MINIMAL_PINNED_APPS)
    }
    val favoritesScrollState = rememberScrollState()
    val workApps = remember(uiState.workProfileApps) { uiState.workProfileApps }

    val minimalPages = remember(workApps.isNotEmpty(), uiState.workPlacementOrder) {
        if (workApps.isEmpty()) {
            listOf("home", "widgets")
        } else {
            when (uiState.workPlacementOrder) {
                WorkPlacementOrder.FIRST -> listOf("work", "home", "widgets")
                WorkPlacementOrder.ALPHABETICAL -> listOf("home", "widgets", "work")
                WorkPlacementOrder.LAST -> listOf("home", "widgets", "work")
            }
        }
    }
    val homePageIdx = minimalPages.indexOf("home").coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = homePageIdx,
        pageCount = { minimalPages.size }
    )

    LaunchedEffect(homeReturnTrigger, homePageIdx) {
        if (homeReturnTrigger > 0 && pagerState.currentPage != homePageIdx) {
            pagerState.animateScrollToPage(homePageIdx)
        }
    }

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
                            .background(PureBlack.copy(alpha = 0.14f * frameAlpha))
                    } else {
                        Modifier
                    }
                )
                .systemBarsPadding()
                .pointerInput(
                    uiState.swipeUpAction,
                    uiState.swipeDownAction,
                    uiState.doubleTapAction,
                    uiState.longPressAction,
                    isMinimalEditMode,
                    favoritesScrollState.maxValue
                ) {
                    val thresholdPx = 72.dp.toPx()
                    val tapSlopPx = viewConfiguration.touchSlop
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    var lastTapTime = 0L

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val downTime = System.currentTimeMillis()
                        var totalDx = 0f
                        var totalDy = 0f
                        var moved = false
                        var pullingDrawer = false
                        var swipeTriggered = false
                        var longPressTriggered = false
                        val listCanScroll = favoritesScrollState.maxValue > 0

                        while (true) {
                            val rem = (longPressMs - (System.currentTimeMillis() - downTime)).coerceAtLeast(1L)
                            val event = if (!moved && !longPressTriggered) {
                                withTimeoutOrNull(rem) { awaitPointerEvent(PointerEventPass.Initial) }
                            } else {
                                awaitPointerEvent(PointerEventPass.Initial)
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
                                    change.consume()
                                    val shouldOpen = (-totalDy) > thresholdPx * 0.85f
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
                            totalDx += delta.x
                            totalDy += delta.y
                            if (abs(totalDx) > tapSlopPx || abs(totalDy) > tapSlopPx) {
                                moved = true
                            }

                            val verticalDominant = abs(totalDy) > tapSlopPx * 1.25f && abs(totalDy) > abs(totalDx) * 1.35f
                            val listConsumingVertical = listCanScroll && (
                                (totalDy < 0f && favoritesScrollState.canScrollForward) ||
                                    (totalDy > 0f && favoritesScrollState.canScrollBackward)
                                )
                            if (!longPressTriggered && !swipeTriggered && !isMinimalEditMode && verticalDominant && !listConsumingVertical) {
                                if (uiState.swipeUpAction == GestureAction.OPEN_DRAWER && totalDy < 0f) {
                                    pullingDrawer = true
                                    change.consume()
                                    val maxPullPx = (size.height * 0.42f).coerceAtLeast(180f)
                                    onDrawerPullProgress((-totalDy / maxPullPx).coerceIn(0f, 1f))
                                } else if (pullingDrawer && uiState.swipeUpAction == GestureAction.OPEN_DRAWER) {
                                    change.consume()
                                    val maxPullPx = (size.height * 0.42f).coerceAtLeast(180f)
                                    onDrawerPullProgress((-totalDy / maxPullPx).coerceIn(0f, 1f))
                                } else if (abs(totalDy) > thresholdPx) {
                                    swipeTriggered = true
                                    change.consume()
                                    if (totalDy < 0f) onGesture(uiState.swipeUpAction)
                                    else onGesture(uiState.swipeDownAction)
                                }
                            }
                        }
                    }
                }
                .padding(top = 24.dp, bottom = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.weight(1f)
                ) { pageIdx ->
                    when (minimalPages[pageIdx]) {
                        "home" -> {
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
                                                        fontSize = clockSizeSp.sp,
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
                                                            fontSize = amPmSizeSp.sp,
                                                            fontWeight = FontWeight.Normal,
                                                            shadow = textShadow
                                                        ),
                                                        color = secondaryTextColor,
                                                        modifier = Modifier.padding(bottom = 8.dp, start = 2.dp)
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
                                                style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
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

                            Column(modifier = Modifier.fillMaxSize()) {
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
                                                                            if (!isMinimalEditMode) onLaunchApp(app)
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
                                                                    if (!isMinimalEditMode) onLaunchApp(app)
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

                        "widgets" -> {
                            MinimalWidgetsPage(
                                uiState = uiState,
                                appWidgetHost = appWidgetHost,
                                nowPlayingState = nowPlayingState,
                                isEditMode = isMinimalEditMode,
                                textColor = textColor,
                                secondaryTextColor = secondaryTextColor,
                                textShadow = textShadow,
                                onNowPlayingClick = onNowPlayingClick,
                                onNowPlayingPlayPause = onNowPlayingPlayPause,
                                onNowPlayingNext = onNowPlayingNext,
                                onOpenWidgets = onOpenWidgets,
                                onOpenWidgetOptions = onOpenWidgetOptions,
                                onUnstackWidget = onUnstackWidget,
                                onBindWidgetPlaceholder = onBindWidgetPlaceholder
                            )
                        }

                        "work" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Work",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        shadow = textShadow
                                    ),
                                    color = textColor
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = colAlignment,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    workApps.forEach { app ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .combinedClickable(
                                                    onClick = { if (!isMinimalEditMode) onLaunchApp(app) },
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
                            }
                        }
                    }
                }

                if (minimalPages.size > 1 && !isMinimalEditMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(minimalPages.size) { idx ->
                            val active = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (active) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(if (active) textColor else textColor.copy(alpha = 0.4f))
                            )
                        }
                    }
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

@Composable
private fun MinimalWidgetsPage(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    nowPlayingState: NowPlayingState,
    isEditMode: Boolean,
    textColor: androidx.compose.ui.graphics.Color,
    secondaryTextColor: androidx.compose.ui.graphics.Color,
    textShadow: androidx.compose.ui.graphics.Shadow,
    onNowPlayingClick: () -> Unit,
    onNowPlayingPlayPause: () -> Unit,
    onNowPlayingNext: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenWidgetOptions: (HomeWidgetItem) -> Unit,
    onUnstackWidget: (Int) -> Unit,
    onBindWidgetPlaceholder: (HomeWidgetItem) -> Unit
) {
    val context = LocalContext.current
    val appWidgetManager = remember(context) { AppWidgetManager.getInstance(context) }
    val widgetStacks = remember(uiState.homeWidgets) {
        uiState.homeWidgets.groupBy { it.stackGroupId ?: "single_${it.appWidgetId}" }.values.toList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Widgets",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    shadow = textShadow
                ),
                color = textColor
            )
            Surface(
                onClick = onOpenWidgets,
                shape = CircleShape,
                color = resolveComponentContainerColor(alphaBoost = 0.08f),
                border = null
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add widget",
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Widget",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (widgetStacks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No widgets added yet\nTap Add Widget to pin stackable widgets here",
                    style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                    color = secondaryTextColor,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                widgetStacks.forEach { stack ->
                    val orderedStack = remember(stack) {
                        stack.sortedWith(compareBy<HomeWidgetItem> { it.stackOrder }.thenBy { it.appWidgetId })
                    }
                    val first = orderedStack.first()
                    val rowHeight = (first.rowSpan.coerceIn(1, 5) * 92).dp
                    val stackPagerState = rememberPagerState(pageCount = { orderedStack.size.coerceAtLeast(1) })
                    val currentItem = orderedStack.getOrElse(stackPagerState.currentPage) { first }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        HorizontalPager(
                            state = stackPagerState,
                            userScrollEnabled = orderedStack.size > 1,
                            modifier = Modifier.fillMaxSize()
                        ) { sIdx ->
                            val item = orderedStack[sIdx]
                            val provider = remember(item.appWidgetId, item.isBuiltInClockNowPlaying, item.isPlaceholder) {
                                if (item.isBuiltInClockNowPlaying || item.isPlaceholder) null
                                else runCatching { appWidgetManager.getAppWidgetInfo(item.appWidgetId) }.getOrNull()
                            }
                            when {
                                item.isBuiltInClockNowPlaying -> {
                                    ClockNowPlayingWidget(
                                        nowPlaying = nowPlayingState,
                                        isEditMode = isEditMode,
                                        onOpenClockClick = {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            }
                                        },
                                        onOpenMediaAppClick = onNowPlayingClick,
                                        onPlayPauseClick = onNowPlayingPlayPause,
                                        onNextClick = onNowPlayingNext,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                item.isPlaceholder -> {
                                    Surface(
                                        onClick = { onBindWidgetPlaceholder(item) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = resolveComponentContainerColor(),
                                        border = null,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Outlined.Widgets, null, tint = AccentWhite, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = item.placeholderLabel.ifBlank { "Tap to bind widget" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                                provider != null -> {
                                    AndroidView(
                                        factory = { ctx ->
                                            FrameLayout(ctx).apply {
                                                val hostView = appWidgetHost.createView(ctx, item.appWidgetId, provider).apply {
                                                    setAppWidget(item.appWidgetId, provider)
                                                }
                                                addView(
                                                    hostView,
                                                    FrameLayout.LayoutParams(
                                                        FrameLayout.LayoutParams.MATCH_PARENT,
                                                        FrameLayout.LayoutParams.MATCH_PARENT
                                                    )
                                                )
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        if (orderedStack.size > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(orderedStack.size) { dotIdx ->
                                    val selectedDot = stackPagerState.currentPage == dotIdx
                                    Box(
                                        modifier = Modifier
                                            .size(if (selectedDot) 6.dp else 4.dp)
                                            .clip(CircleShape)
                                            .background(if (selectedDot) AccentWhite else AccentWhite.copy(alpha = 0.4f))
                                    )
                                }
                            }
                        }

                        if (isEditMode) {
                            Surface(
                                onClick = { onOpenWidgetOptions(currentItem) },
                                shape = CircleShape,
                                color = SurfaceDark.copy(alpha = 0.9f),
                                border = null,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (orderedStack.size > 1) {
                                        Icon(
                                            imageVector = Icons.Outlined.LayersClear,
                                            contentDescription = "Unstack widget",
                                            tint = TextSecondary,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { onUnstackWidget(currentItem.appWidgetId) }
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.Settings,
                                        contentDescription = "Widget options",
                                        tint = AccentWhite,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}
