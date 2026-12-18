package com.minimal.launcher.ui.components

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.LiveGridEditorTarget
import com.minimal.launcher.ui.MAX_HOME_GRID_COLS
import com.minimal.launcher.ui.MAX_HOME_GRID_ROWS
import com.minimal.launcher.ui.MIN_HOME_GRID_COLS
import com.minimal.launcher.ui.MIN_HOME_GRID_ROWS
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import kotlin.math.roundToInt

/**
 * Interactive Live Mode Grid & Alignment editor rendered directly over Home, Dock, App Drawer,
 * or Minimal Home surfaces with 1-unit precise sliders and long-press Reset buttons.
 */
@Composable
fun LiveGridOverlayEditor(
    target: LiveGridEditorTarget,
    drawerStyle: AppDrawerStyle = AppDrawerStyle.VERTICAL_GRID,
    homeGridCols: Int = 4,
    homeGridRows: Int = 7,
    drawerGridCols: Int = 4,
    drawerGridRows: Int = 7,
    dockGridCols: Int = 4,
    dockGridRows: Int = 1,
    minimalColumns: Int = 1,
    minimalClockSizeSp: Int = 54,
    minimalHorizontalAlignFraction: Float = 0f,
    minimalVerticalAlignFraction: Float = 0f,
    minimalClockHorizontalAlignFraction: Float = 0f,
    minimalClockVerticalAlignFraction: Float = 0f,
    onSetHomeGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDrawerGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDockGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetMinimalColumns: (Int) -> Unit = {},
    onSetMinimalClockSizeSp: (Int) -> Unit = {},
    onSetMinimalHorizontalAlignFraction: (Float) -> Unit = {},
    onSetMinimalVerticalAlignFraction: (Float) -> Unit = {},
    onSetMinimalClockHorizontalAlignFraction: (Float) -> Unit = {},
    onSetMinimalClockVerticalAlignFraction: (Float) -> Unit = {},
    onResetMinimalAppsAlignment: () -> Unit = {},
    onResetMinimalClockAlignment: () -> Unit = {},
    onClose: () -> Unit
) {
    val isMinimalTarget = target == LiveGridEditorTarget.MINIMAL_HOME || target == LiveGridEditorTarget.MINIMAL_CLOCK
    var dockPanelAtTop by remember(target) {
        mutableStateOf(
            target == LiveGridEditorTarget.DOCK ||
                (target == LiveGridEditorTarget.MINIMAL_HOME && minimalVerticalAlignFraction >= 0.55f) ||
                (target == LiveGridEditorTarget.MINIMAL_CLOCK && minimalClockVerticalAlignFraction >= 0.55f)
        )
    }
    var activeSectionIndex by remember(target) {
        mutableIntStateOf(if (target == LiveGridEditorTarget.MINIMAL_CLOCK) 1 else 0)
    }

    val sections = remember(target) {
        when (target) {
            LiveGridEditorTarget.HOME -> listOf("Home Grid")
            LiveGridEditorTarget.DOCK -> listOf("Dock Grid")
            LiveGridEditorTarget.APP_DRAWER -> listOf("App Drawer Grid")
            LiveGridEditorTarget.MINIMAL_HOME, LiveGridEditorTarget.MINIMAL_CLOCK -> listOf("Apps", "Clock")
        }
    }
    val safeSectionIdx = activeSectionIndex.coerceIn(0, sections.lastIndex)
    val guideColor = AccentWhite.copy(alpha = 0.28f)

    Box(modifier = Modifier.fillMaxSize()) {
        if (target == LiveGridEditorTarget.HOME) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val cols = homeGridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
                val rows = homeGridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
                val cellW = size.width / cols
                val cellH = (size.height * 0.84f) / rows
                for (c in 1 until cols) {
                    val x = cellW * c
                    drawLine(guideColor, Offset(x, 0f), Offset(x, cellH * rows), strokeWidth = 1.5f)
                }
                for (r in 1 until rows) {
                    val y = cellH * r
                    drawLine(guideColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = resolveComponentContainerColor(alphaBoost = 0.12f),
            border = null,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(if (dockPanelAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                .then(if (dockPanelAtTop) Modifier.statusBarsPadding() else Modifier.navigationBarsPadding())
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (target) {
                                LiveGridEditorTarget.HOME -> "Live Mode Grid · Home"
                                LiveGridEditorTarget.DOCK -> "Live Mode Grid · Dock"
                                LiveGridEditorTarget.APP_DRAWER -> "Live Mode Grid · App Drawer"
                                LiveGridEditorTarget.MINIMAL_HOME, LiveGridEditorTarget.MINIMAL_CLOCK ->
                                    if (safeSectionIdx == 1) "Live Minimal · Clock" else "Live Minimal · Apps"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Changes update live · Long-press reset icons for defaults",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    IconButton(
                        onClick = { dockPanelAtTop = !dockPanelAtTop },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapVert,
                            contentDescription = "Move panel top/bottom",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = onClose) {
                        Text("Done", color = AccentWhite, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (sections.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sections.forEachIndexed { idx, label ->
                            val selected = idx == safeSectionIdx
                            Surface(
                                shape = CircleShape,
                                color = if (selected) AccentWhite else SurfaceElevated,
                                border = null,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeSectionIndex = idx }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PureBlack else TextPrimary,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (target) {
                        LiveGridEditorTarget.HOME -> {
                            LivePreciseIntSlider(
                                label = "Home Columns",
                                value = homeGridCols,
                                defaultValue = 4,
                                range = MIN_HOME_GRID_COLS..MAX_HOME_GRID_COLS,
                                unitSuffix = " cols",
                                onChange = { cols -> onSetHomeGridDimensions(cols, homeGridRows) }
                            )
                            LivePreciseIntSlider(
                                label = "Home Rows",
                                value = homeGridRows,
                                defaultValue = 7,
                                range = MIN_HOME_GRID_ROWS..MAX_HOME_GRID_ROWS,
                                unitSuffix = " rows",
                                onChange = { rows -> onSetHomeGridDimensions(homeGridCols, rows) }
                            )
                        }

                        LiveGridEditorTarget.DOCK -> {
                            LivePreciseIntSlider(
                                label = "Dock Columns",
                                value = dockGridCols,
                                defaultValue = 4,
                                range = 1..8,
                                unitSuffix = " cols",
                                onChange = { cols -> onSetDockGridDimensions(cols, dockGridRows) }
                            )
                            LivePreciseIntSlider(
                                label = "Dock Rows",
                                value = dockGridRows,
                                defaultValue = 1,
                                range = 1..3,
                                unitSuffix = if (dockGridRows == 1) " row" else " rows",
                                onChange = { rows -> onSetDockGridDimensions(dockGridCols, rows) }
                            )
                        }

                        LiveGridEditorTarget.APP_DRAWER -> {
                            LivePreciseIntSlider(
                                label = "Drawer Columns",
                                value = drawerGridCols,
                                defaultValue = 4,
                                range = 2..8,
                                unitSuffix = " cols",
                                onChange = { cols -> onSetDrawerGridDimensions(cols, drawerGridRows) }
                            )
                            if (drawerStyle != AppDrawerStyle.VERTICAL_GRID) {
                                LivePreciseIntSlider(
                                    label = "Drawer Rows",
                                    value = drawerGridRows,
                                    defaultValue = 7,
                                    range = 2..12,
                                    unitSuffix = " rows",
                                    onChange = { rows -> onSetDrawerGridDimensions(drawerGridCols, rows) }
                                )
                            }
                        }

                        LiveGridEditorTarget.MINIMAL_HOME, LiveGridEditorTarget.MINIMAL_CLOCK -> {
                            if (isMinimalTarget && safeSectionIdx == 0) {
                                LivePreciseIntSlider(
                                    label = "Columns",
                                    value = minimalColumns.coerceIn(1, 2),
                                    defaultValue = 1,
                                    range = 1..2,
                                    unitSuffix = if (minimalColumns >= 2) " cols" else " col",
                                    onChange = onSetMinimalColumns
                                )
                                val hPct = (minimalHorizontalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                val hDesc = when {
                                    hPct < 33 -> "Left ($hPct%)"
                                    hPct <= 67 -> "Center ($hPct%)"
                                    else -> "Right ($hPct%)"
                                }
                                LivePreciseFractionSlider(
                                    label = "Apps horizontal alignment",
                                    valueText = hDesc,
                                    fraction = minimalHorizontalAlignFraction,
                                    onReset = onResetMinimalAppsAlignment,
                                    onChange = onSetMinimalHorizontalAlignFraction
                                )
                                val vPct = (minimalVerticalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                val vDesc = when {
                                    vPct < 33 -> "Top ($vPct%)"
                                    vPct <= 67 -> "Center ($vPct%)"
                                    else -> "Bottom ($vPct%)"
                                }
                                LivePreciseFractionSlider(
                                    label = "Apps vertical alignment",
                                    valueText = vDesc,
                                    fraction = minimalVerticalAlignFraction,
                                    onReset = onResetMinimalAppsAlignment,
                                    onChange = onSetMinimalVerticalAlignFraction
                                )
                            } else {
                                LivePreciseIntSlider(
                                    label = "Clock Size",
                                    value = minimalClockSizeSp,
                                    defaultValue = 54,
                                    range = LauncherInputValidator.MIN_MINIMAL_CLOCK_SP..LauncherInputValidator.MAX_MINIMAL_CLOCK_SP,
                                    unitSuffix = "sp",
                                    onChange = onSetMinimalClockSizeSp
                                )
                                val chPct = (minimalClockHorizontalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                val chDesc = when {
                                    chPct < 33 -> "Left ($chPct%)"
                                    chPct <= 67 -> "Center ($chPct%)"
                                    else -> "Right ($chPct%)"
                                }
                                LivePreciseFractionSlider(
                                    label = "Clock horizontal alignment",
                                    valueText = chDesc,
                                    fraction = minimalClockHorizontalAlignFraction,
                                    onReset = onResetMinimalClockAlignment,
                                    onChange = onSetMinimalClockHorizontalAlignFraction
                                )
                                val cvPct = (minimalClockVerticalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                val cvDesc = when {
                                    cvPct <= 15 -> "Top ($cvPct%)"
                                    cvPct <= 55 -> "Upper ($cvPct%)"
                                    else -> "Bottom ($cvPct%)"
                                }
                                LivePreciseFractionSlider(
                                    label = "Clock vertical alignment",
                                    valueText = cvDesc,
                                    fraction = minimalClockVerticalAlignFraction,
                                    onReset = onResetMinimalClockAlignment,
                                    onChange = onSetMinimalClockVerticalAlignFraction
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LongPressResetButton(
    settingName: String,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .combinedClickable(
                onClick = {
                    Toast.makeText(context, "Long-press reset icon to reset $settingName", Toast.LENGTH_SHORT).show()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReset()
                    Toast.makeText(context, "$settingName reset to default", Toast.LENGTH_SHORT).show()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = "Long-press to reset $settingName",
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun LivePreciseIntSlider(
    label: String,
    value: Int,
    defaultValue: Int,
    range: IntRange,
    unitSuffix: String,
    onChange: (Int) -> Unit
) {
    val clamped = value.coerceIn(range.first, range.last)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$clamped$unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = AccentWhite
            )
            Spacer(modifier = Modifier.width(6.dp))
            LongPressResetButton(settingName = label) {
                onChange(defaultValue.coerceIn(range.first, range.last))
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Slider(
            value = clamped.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(range.first, range.last)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = (range.last - range.first - 1).coerceAtLeast(0),
            colors = SliderDefaults.colors(
                thumbColor = AccentWhite,
                activeTrackColor = AccentWhite,
                inactiveTrackColor = HairlineBorder
            )
        )
    }
}

@Composable
private fun LivePreciseFractionSlider(
    label: String,
    valueText: String,
    fraction: Float,
    onReset: () -> Unit,
    onChange: (Float) -> Unit
) {
    val pct = (fraction.coerceIn(0f, 1f) * 100f).roundToInt()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = AccentWhite
            )
            Spacer(modifier = Modifier.width(6.dp))
            LongPressResetButton(settingName = label, onReset = onReset)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Slider(
            value = pct.toFloat(),
            onValueChange = { onChange((it.roundToInt().coerceIn(0, 100)) / 100f) },
            valueRange = 0f..100f,
            steps = 99,
            colors = SliderDefaults.colors(
                thumbColor = AccentWhite,
                activeTrackColor = AccentWhite,
                inactiveTrackColor = HairlineBorder
            )
        )
    }
}
