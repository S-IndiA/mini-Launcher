package com.minimal.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.DrawerSpacingConfig
import com.minimal.launcher.data.FolderSpacingConfig
import com.minimal.launcher.data.HomeSpacingConfig
import com.minimal.launcher.data.LauncherSpacingConfig
import com.minimal.launcher.data.SpacingEditorTarget
import com.minimal.launcher.ui.MAX_HOME_GRID_COLS
import com.minimal.launcher.ui.MAX_HOME_GRID_ROWS
import com.minimal.launcher.ui.MIN_HOME_GRID_COLS
import com.minimal.launcher.ui.MIN_HOME_GRID_ROWS
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.resolveComponentBorder
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import kotlin.math.roundToInt

/**
 * Interactive live GUI spacing editor rendered directly over Home, Dock, or App Drawer
 * so outer margins, gaps, and internal padding reflow visibly in real time.
 */
@Composable
fun SpacingOverlayEditor(
    target: SpacingEditorTarget,
    spacingConfig: LauncherSpacingConfig,
    homeGridCols: Int = 4,
    homeGridRows: Int = 5,
    drawerGridCols: Int = 4,
    drawerGridRows: Int = 6,
    onSetHomeGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDrawerGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onUpdateHomeSpacing: ((HomeSpacingConfig) -> HomeSpacingConfig) -> Unit,
    onResetHomeSpacing: () -> Unit,
    onUpdateFolderSpacing: ((FolderSpacingConfig) -> FolderSpacingConfig) -> Unit,
    onResetFolderSpacing: () -> Unit,
    onUpdateDrawerSpacing: ((DrawerSpacingConfig) -> DrawerSpacingConfig) -> Unit,
    onResetDrawerSpacing: () -> Unit,
    onClose: () -> Unit
) {
    // Dock editor defaults to top placement so the live Dock and search pill at bottom stay unobstructed.
    var dockPanelAtTop by remember(target) { mutableStateOf(target == SpacingEditorTarget.DOCK) }
    var activeSectionIndex by remember(target) { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val sections = remember(target) {
        when (target) {
            SpacingEditorTarget.HOME -> listOf("Home Grid", "Folders")
            SpacingEditorTarget.DOCK -> listOf("Dock Padding & Margins")
            SpacingEditorTarget.APP_DRAWER -> listOf("App Drawer", "Folders")
        }
    }
    val safeSectionIdx = activeSectionIndex.coerceIn(0, sections.lastIndex)
    val guideHPx = with(density) {
        (if (target == SpacingEditorTarget.APP_DRAWER) {
            spacingConfig.drawer.horizontalMarginDp
        } else {
            spacingConfig.home.horizontalMarginDp
        }).dp.toPx()
    }
    val guideVPx = with(density) {
        (if (target == SpacingEditorTarget.APP_DRAWER) {
            spacingConfig.drawer.verticalMarginDp
        } else {
            spacingConfig.home.verticalMarginDp
        }).dp.toPx()
    }
    val guideDockTopPx = with(density) { spacingConfig.home.dockTopMarginDp.dp.toPx() }
    val guideDockBottomPx = with(density) { spacingConfig.home.dockBottomMarginDp.dp.toPx() }
    val guideColor = AccentWhite.copy(alpha = 0.45f)
    val dockGuideColor = AccentWhite.copy(alpha = 0.72f)

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val hPx = guideHPx
            val vPx = guideVPx
            val innerW = (size.width - hPx * 2f).coerceAtLeast(16f)
            val innerH = (size.height - vPx * 2f).coerceAtLeast(16f)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)

            drawRect(
                color = guideColor,
                topLeft = Offset(hPx, vPx),
                size = Size(innerW, innerH),
                style = Stroke(width = 2.5f, pathEffect = dashEffect)
            )

            if (target == SpacingEditorTarget.DOCK) {
                val guideY = (size.height - vPx - guideDockBottomPx - 120f).coerceIn(vPx, size.height)
                drawLine(
                    color = dockGuideColor,
                    start = Offset(hPx, guideY - guideDockTopPx),
                    end = Offset(size.width - hPx, guideY - guideDockTopPx),
                    strokeWidth = 3f,
                    pathEffect = dashEffect
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = resolveComponentContainerColor(),
            border = resolveComponentBorder(highlighted = true),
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
                                SpacingEditorTarget.HOME -> "Live Padding · Home"
                                SpacingEditorTarget.DOCK -> "Live Padding · Dock"
                                SpacingEditorTarget.APP_DRAWER -> "Live Padding · App Drawer"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Changes apply live directly on this surface",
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
                    IconButton(
                        onClick = {
                            when {
                                target == SpacingEditorTarget.DOCK -> onResetHomeSpacing()
                                target == SpacingEditorTarget.HOME && safeSectionIdx == 0 -> onResetHomeSpacing()
                                target == SpacingEditorTarget.APP_DRAWER && safeSectionIdx == 0 -> onResetDrawerSpacing()
                                else -> onResetFolderSpacing()
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reset spacing to default",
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
                                color = if (selected) AccentWhite else PureBlack.copy(alpha = 0.55f),
                                border = resolveComponentBorder(highlighted = selected),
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
                    when {
                        target == SpacingEditorTarget.HOME && safeSectionIdx == 0 -> {
                            LiveSpacingSlider(
                                label = "Home grid columns",
                                value = homeGridCols,
                                range = MIN_HOME_GRID_COLS..MAX_HOME_GRID_COLS,
                                unitSuffix = " cols",
                                onChange = { cols -> onSetHomeGridDimensions(cols, homeGridRows) }
                            )
                            LiveSpacingSlider(
                                label = "Home grid rows",
                                value = homeGridRows,
                                range = MIN_HOME_GRID_ROWS..MAX_HOME_GRID_ROWS,
                                unitSuffix = " rows",
                                onChange = { rows -> onSetHomeGridDimensions(homeGridCols, rows) }
                            )
                            LiveSpacingSlider(
                                label = "Horizontal margin",
                                value = spacingConfig.home.horizontalMarginDp,
                                range = 0..48,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(horizontalMarginDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Vertical margin",
                                value = spacingConfig.home.verticalMarginDp,
                                range = 0..48,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(verticalMarginDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Grid cell gap",
                                value = spacingConfig.home.cellSpacingDp,
                                range = 0..24,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(cellSpacingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Icon-to-label gap",
                                value = spacingConfig.home.iconLabelGapDp,
                                range = 0..16,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(iconLabelGapDp = v) } }
                            )
                        }

                        target == SpacingEditorTarget.DOCK -> {
                            LiveSpacingSlider(
                                label = "Dock top margin",
                                value = spacingConfig.home.dockTopMarginDp,
                                range = 0..36,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(dockTopMarginDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Dock bottom margin",
                                value = spacingConfig.home.dockBottomMarginDp,
                                range = 0..48,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(dockBottomMarginDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Dock inner horizontal padding",
                                value = spacingConfig.home.dockHorizontalPaddingDp,
                                range = 4..36,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(dockHorizontalPaddingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Dock inner vertical padding",
                                value = spacingConfig.home.dockVerticalPaddingDp,
                                range = 4..24,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(dockVerticalPaddingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Dock icon spacing",
                                value = spacingConfig.home.dockIconSpacingDp,
                                range = 0..20,
                                onChange = { v -> onUpdateHomeSpacing { it.copy(dockIconSpacingDp = v) } }
                            )
                        }

                        target == SpacingEditorTarget.APP_DRAWER && safeSectionIdx == 0 -> {
                            LiveSpacingSlider(
                                label = "Drawer columns",
                                value = drawerGridCols,
                                range = 2..8,
                                unitSuffix = " cols",
                                onChange = { cols -> onSetDrawerGridDimensions(cols, drawerGridRows) }
                            )
                            LiveSpacingSlider(
                                label = "Drawer rows",
                                value = drawerGridRows,
                                range = 2..12,
                                unitSuffix = " rows",
                                onChange = { rows -> onSetDrawerGridDimensions(drawerGridCols, rows) }
                            )
                            LiveSpacingSlider(
                                label = "Horizontal edge margin",
                                value = spacingConfig.drawer.horizontalMarginDp,
                                range = 0..48,
                                onChange = { v -> onUpdateDrawerSpacing { it.copy(horizontalMarginDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Vertical edge margin",
                                value = spacingConfig.drawer.verticalMarginDp,
                                range = 0..48,
                                onChange = { v -> onUpdateDrawerSpacing { it.copy(verticalMarginDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Row spacing",
                                value = spacingConfig.drawer.itemRowSpacingDp,
                                range = 0..28,
                                onChange = { v -> onUpdateDrawerSpacing { it.copy(itemRowSpacingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Column spacing",
                                value = spacingConfig.drawer.itemColSpacingDp,
                                range = 0..24,
                                onChange = { v -> onUpdateDrawerSpacing { it.copy(itemColSpacingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Cell padding",
                                value = spacingConfig.drawer.cellPaddingDp,
                                range = 0..16,
                                onChange = { v -> onUpdateDrawerSpacing { it.copy(cellPaddingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Top bar clearance",
                                value = spacingConfig.drawer.topBarClearanceDp,
                                range = 0..36,
                                onChange = { v -> onUpdateDrawerSpacing { it.copy(topBarClearanceDp = v) } }
                            )
                        }

                        else -> {
                            LiveSpacingSlider(
                                label = "Folder internal grid gap",
                                value = spacingConfig.folder.internalGridSpacingDp,
                                range = 2..24,
                                onChange = { v -> onUpdateFolderSpacing { it.copy(internalGridSpacingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Folder container padding",
                                value = spacingConfig.folder.containerPaddingDp,
                                range = 8..36,
                                onChange = { v -> onUpdateFolderSpacing { it.copy(containerPaddingDp = v) } }
                            )
                            LiveSpacingSlider(
                                label = "Folder icon-to-label gap",
                                value = spacingConfig.folder.iconLabelGapDp,
                                range = 0..16,
                                onChange = { v -> onUpdateFolderSpacing { it.copy(iconLabelGapDp = v) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveSpacingSlider(
    label: String,
    value: Int,
    range: IntRange,
    unitSuffix: String = "dp",
    onChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(text = "$value$unitSuffix", style = MaterialTheme.typography.labelSmall, color = AccentWhite)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Slider(
            value = value.coerceIn(range.first, range.last).toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(range.first, range.last)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = AccentWhite,
                activeTrackColor = AccentWhite,
                inactiveTrackColor = HairlineBorder
            )
        )
    }
}
