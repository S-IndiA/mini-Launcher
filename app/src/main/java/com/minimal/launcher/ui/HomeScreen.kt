package com.minimal.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.compose.ui.zIndex
import androidx.compose.runtime.CompositionLocalProvider
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeFolderStyle
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.media.NowPlayingState
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.ClockNowPlayingWidget
import com.minimal.launcher.ui.components.DragGhostPill
import com.minimal.launcher.ui.components.FolderAddAppsButton
import com.minimal.launcher.ui.components.FolderAddAppsDialog
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperPickerDialog
import com.minimal.launcher.ui.theme.LocalAdaptiveLabelSpec
import com.minimal.launcher.ui.theme.rememberHomeAdaptiveLabelSpec
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private class HomeTouchClaimTracker {
    var claimedPointerId: PointerId? = null
}

private fun Modifier.claimHomeTouch(tracker: HomeTouchClaimTracker): Modifier =
    this.pointerInput(tracker) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            tracker.claimedPointerId = down.id
        }
    }

data class DrawerToHomeDrag(
    val leadApp: InstalledApp,
    val packages: Set<String>,
    val pointerInRoot: Offset
)

private data class DockPopupMenuState(
    val app: InstalledApp,
    val anchorInRoot: Rect
)

private data class DockDropTarget(
    val targetIndex: Int,
    val isOverItemCenter: Boolean,
    val hoveredExistingPackage: String?
)

/**
 * Single source of truth for Dock drop slot geometry used by BOTH the live
 * drag-over drop preview indicator AND the final drop commit handler.
 */
private fun computeDockDropTarget(
    localX: Float,
    localY: Float,
    contentWidthPx: Float,
    contentHeightPx: Float,
    horizontalPaddingPx: Float,
    dockApps: List<InstalledApp>,
    fromDock: Boolean,
    draggedPackages: Set<String>,
    dockCols: Int,
    dockRows: Int,
    maxDockApps: Int
): DockDropTarget {
    val usableWidth = (contentWidthPx - horizontalPaddingPx * 2f).coerceAtLeast(1f)
    val relX = ((localX - horizontalPaddingPx) / usableWidth).coerceIn(0f, 0.9999f)
    val relY = (localY / contentHeightPx.coerceAtLeast(1f)).coerceIn(0f, 0.9999f)
    val effectiveBaseCount = if (fromDock) {
        dockApps.count { it.packageName !in draggedPackages }.coerceAtLeast(0)
    } else {
        dockApps.size
    }

    if (dockRows <= 1) {
        val postInsertCount = (effectiveBaseCount + 1).coerceIn(1, maxDockApps)
        val rawSlotFloat = relX * postInsertCount
        val targetIndex = rawSlotFloat.toInt().coerceIn(0, postInsertCount - 1)
        val existingCount = dockApps.size.coerceAtLeast(1)
        val existingFloat = relX * existingCount
        val nearestExistingIdx = existingFloat.toInt().coerceIn(0, existingCount - 1)
        val fracWithinExisting = abs((existingFloat - nearestExistingIdx) - 0.5f)
        val isOverCenter = dockApps.isNotEmpty() && fracWithinExisting <= 0.18f
        val hoveredPkg = if (isOverCenter) dockApps.getOrNull(nearestExistingIdx)?.packageName else null
        return DockDropTarget(
            targetIndex = targetIndex,
            isOverItemCenter = isOverCenter && hoveredPkg !in draggedPackages,
            hoveredExistingPackage = hoveredPkg
        )
    }

    val col = (relX * dockCols).toInt().coerceIn(0, dockCols - 1)
    val row = (relY * dockRows).toInt().coerceIn(0, dockRows - 1)
    val maxValidIdx = if (fromDock) {
        (dockApps.size - 1).coerceAtLeast(0)
    } else {
        dockApps.size.coerceAtMost(maxDockApps - 1)
    }
    val targetIndex = (row * dockCols + col).coerceIn(0, maxValidIdx)
    val cellCenterRelX = (col + 0.5f) / dockCols.toFloat()
    val cellCenterRelY = (row + 0.5f) / dockRows.toFloat()
    val isOverCenter = abs(relX - cellCenterRelX) * dockCols <= 0.22f &&
        abs(relY - cellCenterRelY) * dockRows <= 0.25f
    val hoveredPkg = if (isOverCenter) dockApps.getOrNull(targetIndex)?.packageName else null
    return DockDropTarget(
        targetIndex = targetIndex,
        isOverItemCenter = isOverCenter && hoveredPkg !in draggedPackages,
        hoveredExistingPackage = hoveredPkg
    )
}

private data class HomeGridDragState(
    val leadApp: InstalledApp?,
    val folderItem: HomeFolderItem? = null,
    val widgetItem: HomeWidgetItem? = null,
    val fromFolderId: String? = null,
    val fromDock: Boolean = false,
    val packagesToMove: Set<String> = emptySet(),
    val sourceCol: Int,
    val sourceRow: Int,
    val sourcePage: Int,
    val startInRoot: Offset,
    val pointerInRoot: Offset
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    selfPackageName: String = "",
    appWidgetHost: AppWidgetHost,
    externalDrag: DrawerToHomeDrag? = null,
    externalDropTrigger: Int = 0,
    externalCancelTrigger: Int = 0,
    editHomeTrigger: Int = 0,
    onExternalDragConsumed: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit = onOpenSettings,
    onSelectWallpaper: (String) -> Unit = {},
    onPickCustomWallpaperImage: () -> Unit = {},
    onOpenSystemWallpaperPicker: () -> Unit = {},
    onPageChanged: (Int) -> Unit = {},
    onLaunchApp: (InstalledApp) -> Unit,
    onUnpinApp: (String) -> Unit,
    onUnpinApps: (Set<String>) -> Unit = {},
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit = {},
    onMoveHomeApp: (Int, Int) -> Unit,
    onMoveHomeAppToPage: (String, Int) -> Unit,
    onMoveHomeAppsToPage: (Set<String>, Int) -> Unit = { _, _ -> },
    onMoveHomeAppsBatch: (List<String>, Int, Int, Int, Int, Int, Int) -> Unit = { _, _, _, _, _, _, _ -> },
    onSetHomeAppPosition: (String, Float, Float) -> Unit = { _, _, _ -> },
    onCreateHomeFolder: (String, Int, Set<String>, Float, Float, HomeFolderStyle) -> Unit = { _, _, _, _, _, _ -> },
    onMoveAppsToHomeFolder: (Set<String>, String) -> Unit = { _, _ -> },
    onRemoveAppFromHomeFolder: (String, String, Int, Float, Float) -> Unit = { _, _, _, _, _ -> },
    onMoveHomeFolderPosition: (String, Int, Float, Float) -> Unit = { _, _, _, _ -> },
    onRenameHomeFolder: (String, String) -> Unit = { _, _ -> },
    onSetHomeFolderStyle: (String, HomeFolderStyle) -> Unit = { _, _ -> },
    onReorderHomeFolderApps: (String, String, Int) -> Unit = { _, _, _ -> },
    onDeleteHomeFolder: (String) -> Unit = {},
    onToggleDockApp: (String) -> Unit = {},
    onAddAppsToDock: (Set<String>) -> Unit = {},
    onInsertAppsToDock: (List<String>, Int) -> Unit = { pkgs, _ -> onAddAppsToDock(pkgs.toSet()) },
    onRemoveDockApp: (String) -> Unit = {},
    onMoveDockApp: (String, Int) -> Unit = { _, _ -> },
    onMoveDockAppToHome: (String, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onMoveHomeAppToDock: (String, Int) -> Unit = { _, _ -> },
    onReorderPage: (Int, Int) -> Unit = { _, _ -> },
    onToggleFolderMinimalMode: (String) -> Unit = {},
    onSetFolderMinimalTwoColumns: (String, Boolean) -> Unit = { _, _ -> },
    onSetOpenFolderOpacityPercent: (Int) -> Unit = {},
    onToggleShowDock: (Boolean) -> Unit = {},
    onCycleDrawerStyle: () -> Unit = {},
    onMoveWidgetToPage: (Int, Int) -> Unit,
    onMoveHomeWidgetGrid: (Int, Int, Int, Int, Int?, Int?) -> Unit = { _, _, _, _, _, _ -> },
    onStackWidgets: (Int, Int) -> Unit = { _, _ -> },
    onUnstackWidget: (Int) -> Unit = {},
    onAddWidgetForPage: (Int) -> Unit,
    onBindWidgetPlaceholder: (HomeWidgetItem) -> Unit = {},
    onRemoveWidget: (Int) -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: (Int) -> Unit,
    onDownloadUpdate: () -> Unit,
    onGesture: (GestureAction) -> Unit,
    nowPlayingState: NowPlayingState = NowPlayingState(),
    onNowPlayingClick: () -> Unit = {},
    onNowPlayingPlayPause: () -> Unit = {},
    onNowPlayingNext: () -> Unit = {},
    onDockRowBoundsChanged: (Rect) -> Unit = {},
    suppressDockIconsForMorph: Boolean = false,
    onDrawerPullProgress: (Float) -> Unit = {},
    onDrawerPullEnd: (Boolean) -> Unit = {},
    homeReturnTrigger: Int = 0,
    onSetMainHomePage: (Int) -> Unit = {},
    onSwitchToStandardGrid: () -> Unit = {},
    onRefreshWeather: () -> Unit = {}
) {
    var showHomeMenuSheet by remember { mutableStateOf(false) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    var selectedHomeAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    var selectedDockAppForMenu by remember { mutableStateOf<DockPopupMenuState?>(null) }
    var selectedWidgetForMenu by remember { mutableStateOf<HomeWidgetItem?>(null) }
    var activeWidgetResizeId by remember { mutableStateOf<Int?>(null) }
    var editingWidgets by remember { mutableStateOf(false) }
    var arrangingApps by remember { mutableStateOf(false) }
    var isDraggingHomeItem by remember { mutableStateOf(false) }

    var selectedHomePackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var openedHomeFolderId by remember { mutableStateOf<String?>(null) }
    var selectedHomeFolderForMenu by remember { mutableStateOf<HomeFolderItem?>(null) }
    var homeFolderToRename by remember { mutableStateOf<HomeFolderItem?>(null) }
    var packagesPendingCreateHomeFolder by remember { mutableStateOf<Set<String>?>(null) }
    var createHomeFolderTargetCell by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var packagesPendingMoveHomeFolder by remember { mutableStateOf<Set<String>?>(null) }
    var folderPendingAddApps by remember { mutableStateOf<HomeFolderItem?>(null) }

    var activeHomeDrag by remember { mutableStateOf<HomeGridDragState?>(null) }
    var rootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var rootSizePx by remember { mutableStateOf(Offset.Zero) }
    var homeViewportBounds by remember { mutableStateOf<Rect?>(null) }
    var homeInnerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val gridPageCoords = remember { mutableStateMapOf<Int, LayoutCoordinates>() }
    var gridBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    val homeFolderBounds = remember { mutableStateMapOf<String, Rect>() }
    val widgetRootBounds = remember { mutableStateMapOf<Int, Rect>() }
    var openHomeFolderCardBounds by remember { mutableStateOf<Rect?>(null) }
    val openHomeFolderSlotBounds = remember { mutableStateMapOf<Int, Rect>() }
    var createHomeFolderDropBounds by remember { mutableStateOf<Rect?>(null) }
    var removeHomeDropBounds by remember { mutableStateOf<Rect?>(null) }
    var dockDropBounds by remember { mutableStateOf<Rect?>(null) }
    var dockRootBounds by remember { mutableStateOf<Rect?>(null) }
    var dockCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var dockContentBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var dockContentCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val dockItemBounds = remember { mutableStateMapOf<Int, Rect>() }
    val touchTracker = remember { HomeTouchClaimTracker() }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val openedHomeFolder = uiState.homeFolders.firstOrNull { it.id == openedHomeFolderId }
    val isHomeSelectionMode = selectedHomePackages.isNotEmpty()
    val isHomeEditMode = arrangingApps || editingWidgets
    val zoomOutHome = isHomeEditMode && openedHomeFolder == null
    val homeCanvasScale by animateFloatAsState(
        targetValue = if (zoomOutHome) 0.66f else 1f,
        animationSpec = tween(durationMillis = 240),
        label = "home_edit_scale"
    )
    val homeCanvasShiftYPx by animateFloatAsState(
        targetValue = if (zoomOutHome) with(density) { (-62).dp.toPx() } else 0f,
        animationSpec = tween(durationMillis = 240),
        label = "home_edit_shift_y"
    )
    val editFrameAlpha = ((1f - homeCanvasScale) / 0.34f).coerceIn(0f, 1f)

    fun toHomeContentCoords(pointerInRoot: Offset): Offset {
        val vp = homeViewportBounds ?: return pointerInRoot
        val s = homeCanvasScale.takeIf { it > 0.01f } ?: 1f
        return Offset(
            x = ((pointerInRoot.x - vp.center.x) / s) + vp.width / 2f,
            y = ((pointerInRoot.y - homeCanvasShiftYPx - vp.center.y) / s) + vp.height / 2f
        )
    }

    LaunchedEffect(editHomeTrigger) {
        if (editHomeTrigger > 0) {
            openedHomeFolderId = null
            selectedHomePackages = emptySet()
            activeWidgetResizeId = null
            arrangingApps = true
            editingWidgets = true
        }
    }
    val isHidingOpenFolderForDrag = openedHomeFolder != null && activeHomeDrag?.let { drag ->
        val cardBounds = openHomeFolderCardBounds
        cardBounds != null && !cardBounds.contains(drag.pointerInRoot)
    } == true

    BackHandler(enabled = openedHomeFolder != null || isHomeSelectionMode || activeWidgetResizeId != null || editingWidgets || arrangingApps) {
        when {
            openedHomeFolder != null -> openedHomeFolderId = null
            isHomeSelectionMode -> selectedHomePackages = emptySet()
            activeWidgetResizeId != null -> activeWidgetResizeId = null
            else -> {
                editingWidgets = false
                arrangingApps = false
            }
        }
    }

    val wallpaper = remember(uiState.wallpaperId) {
        LauncherWallpaper.fromId(uiState.wallpaperId)
    }

    val mainApps = uiState.pinnedApps
    val gridCols = uiState.homeGridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
    val gridRows = uiState.homeGridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)

    val pageCount = uiState.homePageCount.coerceAtLeast(1)
    val showEditAddPseudoPage = isHomeEditMode && !isHomeSelectionMode && activeHomeDrag == null && openedHomeFolder == null
    val pagerPageCount = if (showEditAddPseudoPage) pageCount + 1 else pageCount
    val mainPageIdx = uiState.effectiveMainHomePageIndex
    val pagerState = rememberPagerState(initialPage = mainPageIdx, pageCount = { pagerPageCount })
    val scope = rememberCoroutineScope()

    LaunchedEffect(showEditAddPseudoPage, pageCount) {
        if (!showEditAddPseudoPage && pagerState.currentPage >= pageCount) {
            pagerState.animateScrollToPage((pageCount - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(homeReturnTrigger, mainPageIdx, pageCount) {
        if (homeReturnTrigger > 0) {
            pagerState.animateScrollToPage(mainPageIdx.coerceIn(0, pageCount - 1))
        }
    }

    val currentActiveWidgetResizeId by rememberUpdatedState(activeWidgetResizeId)
    val currentOnExternalDragConsumed by rememberUpdatedState(onExternalDragConsumed)

    LaunchedEffect(pagerState.currentPage, pageCount) {
        if (pagerState.currentPage < pageCount) {
            onPageChanged(pagerState.currentPage)
        }
    }

    val effectiveHomeDrag: HomeGridDragState? = activeHomeDrag ?: externalDrag?.let { ext ->
        HomeGridDragState(
            leadApp = ext.leadApp,
            packagesToMove = ext.packages,
            sourceCol = -1,
            sourceRow = -1,
            sourcePage = -1,
            startInRoot = ext.pointerInRoot,
            pointerInRoot = ext.pointerInRoot
        )
    }

    val hoveredOpenFolderSlotIdx: Int? = if (openedHomeFolder != null && !isHidingOpenFolderForDrag) {
        effectiveHomeDrag?.takeIf { it.fromFolderId == openedHomeFolder.id }?.let { drag ->
            if (openHomeFolderSlotBounds.isEmpty()) null
            else openHomeFolderSlotBounds.entries.minByOrNull { (_, rect) ->
                val dx = rect.center.x - drag.pointerInRoot.x
                val dy = rect.center.y - drag.pointerInRoot.y
                dx * dx + dy * dy
            }?.key
        }
    } else {
        null
    }

    val hoveredHomeFolderId: String? = effectiveHomeDrag?.let { drag ->
        if (drag.folderItem != null || drag.widgetItem != null || (openedHomeFolder != null && !isHidingOpenFolderForDrag)) {
            null
        } else {
            val homePtr = toHomeContentCoords(drag.pointerInRoot)
            homeFolderBounds.entries.firstOrNull { (fid, rect) ->
                rect.contains(homePtr) && fid != drag.fromFolderId
            }?.key
        }
    }
    val hoveringCreateHomeFolder = effectiveHomeDrag?.let {
        it.folderItem == null && it.widgetItem == null && createHomeFolderDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringRemoveHome = effectiveHomeDrag?.let {
        it.sourcePage >= 0 && removeHomeDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringDockDrop = effectiveHomeDrag?.let { drag ->
        val eligible = drag.folderItem == null && drag.widgetItem == null
        if (!eligible) {
            false
        } else {
            val coords = dockCoords
            if (coords != null && coords.isAttached) {
                val localInDock = coords.windowToLocal(drag.pointerInRoot)
                localInDock.x in 0f..coords.size.width.toFloat() &&
                    localInDock.y in 0f..coords.size.height.toFloat()
            } else {
                dockRootBounds?.contains(drag.pointerInRoot) == true
            }
        }
    } ?: false

    val dockInnerPaddingPx = with(density) { 18.dp.toPx() }
    val currentDockDropTarget: DockDropTarget? = if (!hoveringDockDrop) {
        null
    } else {
        val drag = effectiveHomeDrag!!
        val coords = dockContentCoords ?: dockCoords
        val dockAppsTrimmed = uiState.dockApps.take(uiState.maxDockApps)
        val dockCols = uiState.dockGridCols.coerceIn(1, 8)
        val dockRows = uiState.dockGridRows.coerceIn(1, 3)
        if (coords != null && coords.isAttached) {
            val localPos = coords.windowToLocal(drag.pointerInRoot)
            computeDockDropTarget(
                localX = localPos.x,
                localY = localPos.y,
                contentWidthPx = coords.size.width.toFloat(),
                contentHeightPx = coords.size.height.toFloat(),
                horizontalPaddingPx = if (dockContentCoords != null) dockInnerPaddingPx else 0f,
                dockApps = dockAppsTrimmed,
                fromDock = drag.fromDock,
                draggedPackages = drag.packagesToMove,
                dockCols = dockCols,
                dockRows = dockRows,
                maxDockApps = uiState.maxDockApps
            )
        } else {
            val rect = dockContentBoundsInRoot ?: dockRootBounds
            if (rect == null || rect.width <= 1f) {
                DockDropTarget(0, false, null)
            } else {
                computeDockDropTarget(
                    localX = drag.pointerInRoot.x - rect.left,
                    localY = drag.pointerInRoot.y - rect.top,
                    contentWidthPx = rect.width,
                    contentHeightPx = rect.height,
                    horizontalPaddingPx = if (dockContentBoundsInRoot != null) dockInnerPaddingPx else 0f,
                    dockApps = dockAppsTrimmed,
                    fromDock = drag.fromDock,
                    draggedPackages = drag.packagesToMove,
                    dockCols = dockCols,
                    dockRows = dockRows,
                    maxDockApps = uiState.maxDockApps
                )
            }
        }
    }
    val hoveredDockSlotIndex: Int? = currentDockDropTarget?.targetIndex

    val hoveredGridCell: Pair<Int, Int>? = effectiveHomeDrag?.let { drag ->
        val gBounds = gridBoundsInRoot
        if (gBounds == null || (openedHomeFolder != null && !isHidingOpenFolderForDrag)) {
            null
        } else {
            val homePtr = toHomeContentCoords(drag.pointerInRoot)
            val relX = ((homePtr.x - gBounds.left) / gBounds.width.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
            val relY = ((homePtr.y - gBounds.top) / gBounds.height.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
            val col = (relX * gridCols).toInt().coerceIn(0, gridCols - 1)
            val row = (relY * gridRows).toInt().coerceIn(0, gridRows - 1)
            col to row
        }
    }

    val hoveredSubGridCell: Pair<Float, Float>? = if (uiState.useHomeSubgrid) {
        effectiveHomeDrag?.let { drag ->
            val gBounds = gridBoundsInRoot ?: return@let null
            if (openedHomeFolder != null && !isHidingOpenFolderForDrag) {
                null
            } else {
                val homePtr = toHomeContentCoords(drag.pointerInRoot)
                val relX = ((homePtr.x - gBounds.left) / gBounds.width.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
                val relY = ((homePtr.y - gBounds.top) / gBounds.height.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
                val maxCol = (gridCols - 1).coerceAtLeast(1)
                val maxRow = (gridRows - 1).coerceAtLeast(1)
                val subCol = ((relX * gridCols - 0.5f).coerceIn(0f, maxCol.toFloat()) * 2f).roundToInt() / 2f
                val subRow = ((relY * gridRows - 0.5f).coerceIn(0f, maxRow.toFloat()) * 2f).roundToInt() / 2f
                subCol to subRow
            }
        }
    } else {
        null
    }

    val dragEdgeDir = effectiveHomeDrag?.let { drag ->
        val gBounds = gridBoundsInRoot ?: return@let 0
        if (openedHomeFolder != null && !isHidingOpenFolderForDrag) return@let 0
        val homePtr = toHomeContentCoords(drag.pointerInRoot)
        if (homePtr.y < gBounds.top || homePtr.y > gBounds.bottom) return@let 0
        val edgePx = gBounds.width * 0.08f
        when {
            homePtr.x < gBounds.left + edgePx && pagerState.currentPage > 0 -> -1
            homePtr.x > gBounds.right - edgePx -> 1
            else -> 0
        }
    } ?: 0

    LaunchedEffect(effectiveHomeDrag != null, dragEdgeDir, pagerState.currentPage, pageCount) {
        if (effectiveHomeDrag == null || dragEdgeDir == 0) return@LaunchedEffect
        if (dragEdgeDir < 0) {
            delay(420L)
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        } else if (pagerState.currentPage < pageCount - 1) {
            delay(420L)
            pagerState.animateScrollToPage(pagerState.currentPage + 1)
        } else {
            delay(550L)
            val nextIdx = pageCount
            onAddPage()
            pagerState.animateScrollToPage(nextIdx)
        }
    }

    val finishHomeGridDrag: () -> Unit = finishHomeGridDrag@{
        val drag = effectiveHomeDrag ?: run {
            isDraggingHomeItem = false
            activeHomeDrag = null
            return@finishHomeGridDrag
        }
        try {
            val currentPage = pagerState.currentPage.coerceIn(0, pageCount - 1)
            val gBounds = gridBoundsInRoot
            val fallbackCol = drag.sourceCol.coerceIn(0, gridCols - 1)
            val fallbackRow = drag.sourceRow.coerceIn(0, gridRows - 1)
            val cell = hoveredGridCell ?: (fallbackCol to fallbackRow)

            val orderedPackages = buildList {
                drag.leadApp?.packageName?.takeIf { it in drag.packagesToMove }?.let { add(it) }
                uiState.pinnedPackages.forEach { pkg ->
                    if (pkg in drag.packagesToMove && pkg !in this) add(pkg)
                }
                drag.packagesToMove.forEach { pkg ->
                    if (pkg !in this) add(pkg)
                }
            }

            when {
                hoveringRemoveHome -> {
                    when {
                        drag.widgetItem != null -> onRemoveWidget(drag.widgetItem.appWidgetId)
                        drag.folderItem != null -> onDeleteHomeFolder(drag.folderItem.id)
                        drag.fromDock -> drag.packagesToMove.forEach(onRemoveDockApp)
                        else -> onUnpinApps(drag.packagesToMove)
                    }
                    selectedHomePackages = emptySet()
                    openedHomeFolderId = null
                    activeWidgetResizeId = null
                }

                hoveringCreateHomeFolder && drag.folderItem == null && drag.widgetItem == null -> {
                    createHomeFolderTargetCell = Triple(currentPage, cell.first, cell.second)
                    packagesPendingCreateHomeFolder = drag.packagesToMove
                    openedHomeFolderId = null
                }

                hoveringDockDrop && drag.folderItem == null && drag.widgetItem == null -> {
                    val targetIdx = hoveredDockSlotIndex ?: 0
                    if (drag.fromDock) {
                        val leadPkg = drag.leadApp?.packageName
                        if (leadPkg != null) {
                            onMoveDockApp(leadPkg, targetIdx)
                        }
                    } else if (orderedPackages.size == 1 && drag.fromFolderId == null) {
                        onMoveHomeAppToDock(orderedPackages.first(), targetIdx)
                    } else {
                        onInsertAppsToDock(orderedPackages, targetIdx)
                        if (drag.sourcePage >= 0 && drag.fromFolderId == null) {
                            onUnpinApps(drag.packagesToMove)
                        }
                    }
                    selectedHomePackages = emptySet()
                }

                hoveredHomeFolderId != null && drag.folderItem == null && drag.widgetItem == null -> {
                    if (drag.fromDock) {
                        drag.packagesToMove.forEach(onRemoveDockApp)
                    }
                    onMoveAppsToHomeFolder(drag.packagesToMove, hoveredHomeFolderId)
                    selectedHomePackages = emptySet()
                    if (openedHomeFolderId != null && openedHomeFolderId != hoveredHomeFolderId) {
                        openedHomeFolderId = null
                    }
                }

                drag.fromFolderId != null && !isHidingOpenFolderForDrag -> {
                    val leadPkg = drag.leadApp?.packageName
                    val targetSlot = hoveredOpenFolderSlotIdx
                    if (leadPkg != null && targetSlot != null) {
                        onReorderHomeFolderApps(drag.fromFolderId, leadPkg, targetSlot)
                    }
                }

                drag.sourcePage >= 0 && currentPage == drag.sourcePage && pageCount > 1 && gBounds != null &&
                    run {
                        val homePtrX = toHomeContentCoords(drag.pointerInRoot).x
                        homePtrX < gBounds.left + gBounds.width * 0.08f ||
                            homePtrX > gBounds.right - gBounds.width * 0.08f
                    } -> {
                    val homePtrX = toHomeContentCoords(drag.pointerInRoot).x
                    val delta = if (homePtrX < gBounds.left + gBounds.width * 0.08f) -1 else 1
                    val targetPage = (currentPage + delta).coerceIn(0, pageCount - 1)
                    if (targetPage != currentPage) {
                        val edgeCol = if (delta > 0) 0 else gridCols - 1
                        when {
                            drag.widgetItem != null -> {
                                val w = drag.widgetItem.clampedForGrid(cols = gridCols, rows = gridRows)
                                val wCol = if (delta > 0) 0 else (gridCols - w.colSpan).coerceAtLeast(0)
                                val wRow = (cell.second - (w.rowSpan - 1) / 2).coerceIn(0, gridRows - w.rowSpan)
                                onMoveHomeWidgetGrid(w.appWidgetId, targetPage, wCol, wRow, null, null)
                            }
                            drag.folderItem != null -> {
                                onMoveHomeFolderPosition(
                                    drag.folderItem.id,
                                    targetPage,
                                    gridColToFraction(edgeCol, gridCols),
                                    gridRowToFraction(cell.second, gridRows)
                                )
                            }
                            orderedPackages.isNotEmpty() -> {
                                onMoveHomeAppsBatch(
                                    orderedPackages,
                                    targetPage,
                                    edgeCol,
                                    cell.second,
                                    drag.sourcePage,
                                    fallbackCol,
                                    fallbackRow
                                )
                            }
                        }
                        selectedHomePackages = emptySet()
                        openedHomeFolderId = null
                        scope.launch { pagerState.animateScrollToPage(targetPage) }
                    }
                }

                drag.widgetItem != null -> {
                    val w = drag.widgetItem.clampedForGrid(cols = gridCols, rows = gridRows)
                    val targetStackId = widgetRootBounds.entries.firstOrNull { (targetId, rect) ->
                        targetId != w.appWidgetId && rect.contains(drag.pointerInRoot)
                    }?.key
                    if (targetStackId != null) {
                        onStackWidgets(w.appWidgetId, targetStackId)
                    } else {
                        val targetWCol = (cell.first - (w.colSpan - 1) / 2).coerceIn(0, gridCols - w.colSpan)
                        val targetWRow = (cell.second - (w.rowSpan - 1) / 2).coerceIn(0, gridRows - w.rowSpan)
                        onMoveHomeWidgetGrid(w.appWidgetId, currentPage, targetWCol, targetWRow, null, null)
                    }
                }

                drag.folderItem != null -> {
                    val targetFolders = uiState.homeFolders.filter { it.pageIndex == currentPage }
                    val targetApps = uiState.appsForHomePage(currentPage).take(gridCols * gridRows).map { it.packageName }
                    val targetWidgets = uiState.homeWidgets.filter { it.pageIndex == currentPage }
                    val resolvedTarget = resolveHomePageGrid(
                        pageFolders = targetFolders,
                        pageAppPackages = targetApps,
                        homeAppPositions = uiState.homeAppPositions,
                        pageWidgets = targetWidgets,
                        allowOverlap = uiState.allowHomeOverlap,
                        cols = gridCols,
                        rows = gridRows,
                        closedFolderGridScale = uiState.closedFolderGridScale
                    )
                    val targetXf = gridColToFraction(cell.first, gridCols)
                    val targetYf = gridRowToFraction(cell.second, gridRows)
                    val srcXf = gridColToFraction(fallbackCol, gridCols)
                    val srcYf = gridRowToFraction(fallbackRow, gridRows)
                    if (!uiState.allowHomeOverlap && currentPage == drag.sourcePage) {
                        val occupantFolder = resolvedTarget.folderCells.entries.firstOrNull { (fid, c) ->
                            c == cell && fid != drag.folderItem.id
                        }?.key
                        val occupantApp = resolvedTarget.appCells.entries.firstOrNull { (_, c) ->
                            c == cell
                        }?.key
                        if (occupantFolder != null) {
                            onMoveHomeFolderPosition(occupantFolder, currentPage, srcXf, srcYf)
                        } else if (occupantApp != null) {
                            onSetHomeAppPosition(occupantApp, srcXf, srcYf)
                        }
                    }
                    onMoveHomeFolderPosition(drag.folderItem.id, currentPage, targetXf, targetYf)
                }

                orderedPackages.isNotEmpty() -> {
                    if (drag.fromDock && orderedPackages.size == 1) {
                        onMoveDockAppToHome(orderedPackages.first(), currentPage, cell.first, cell.second)
                    } else {
                        if (drag.fromDock) {
                            drag.packagesToMove.forEach(onRemoveDockApp)
                        }
                        onMoveHomeAppsBatch(
                            orderedPackages,
                            currentPage,
                            cell.first,
                            cell.second,
                            if (drag.sourcePage >= 0 && !drag.fromDock) drag.sourcePage else currentPage,
                            fallbackCol,
                            fallbackRow
                        )
                    }
                    if (uiState.useHomeSubgrid && orderedPackages.size == 1 && hoveredSubGridCell != null) {
                        val pkg = orderedPackages.first()
                        val targetXf = (hoveredSubGridCell.first / (gridCols - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        val targetYf = (hoveredSubGridCell.second / (gridRows - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        onSetHomeAppPosition(pkg, targetXf, targetYf)
                    }
                    selectedHomePackages = emptySet()
                    openedHomeFolderId = null
                }
            }
        } finally {
            isDraggingHomeItem = false
            activeHomeDrag = null
        }
    }

    LaunchedEffect(externalDropTrigger) {
        if (externalDropTrigger > 0 && externalDrag != null) {
            finishHomeGridDrag()
            currentOnExternalDragConsumed()
        }
    }

    LaunchedEffect(externalCancelTrigger) {
        if (externalCancelTrigger > 0) {
            isDraggingHomeItem = false
            activeHomeDrag = null
            currentOnExternalDragConsumed()
        }
    }

    // Two-finger pinch on Initial pass + single-finger gestures on Final pass so dragging/long-pressing
    // an icon or widget never conflicts with Home swipes, and bottom-left -> top-right adds a page.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInRoot = coords.positionInRoot()
                rootSizePx = Offset(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .pointerInput(
                uiState.pinchInAction,
                uiState.pinchOutAction,
                uiState.twoFingerSwipeUpAction,
                uiState.twoFingerSwipeDownAction
            ) {
                val pinchThresholdPx = 48.dp.toPx()
                val twoFingerSwipeThresholdPx = 76.dp.toPx()
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (isDraggingHomeItem || activeHomeDrag != null || openedHomeFolderId != null || isHomeSelectionMode || activeWidgetResizeId != null || selectedDockAppForMenu != null) {
                        return@awaitEachGesture
                    }
                    var pinchTriggered = false
                    var initialPinchDist = -1f
                    var initialMidY = Float.NaN

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (pressedChanges.isEmpty() || isDraggingHomeItem || activeHomeDrag != null) break

                        if (pressedChanges.size >= 2 && !pinchTriggered && activeWidgetResizeId == null && selectedDockAppForMenu == null) {
                            val p0 = pressedChanges[0].position
                            val p1 = pressedChanges[1].position
                            val dist = (p0 - p1).getDistance()
                            val midY = (p0.y + p1.y) * 0.5f
                            if (initialPinchDist < 0f) {
                                initialPinchDist = dist
                                initialMidY = midY
                            } else {
                                val diff = dist - initialPinchDist
                                val dy = midY - initialMidY
                                if (diff < -pinchThresholdPx && dist < initialPinchDist * 0.78f) {
                                    pinchTriggered = true
                                    pressedChanges.forEach { it.consume() }
                                    if (uiState.pinchInAction == GestureAction.EDIT_HOME) {
                                        arrangingApps = true
                                        editingWidgets = true
                                    } else {
                                        onGesture(uiState.pinchInAction)
                                    }
                                } else if (diff > pinchThresholdPx && dist > initialPinchDist * 1.25f) {
                                    pinchTriggered = true
                                    pressedChanges.forEach { it.consume() }
                                    if (uiState.pinchOutAction == GestureAction.EDIT_HOME) {
                                        arrangingApps = true
                                        editingWidgets = true
                                    } else {
                                        onGesture(uiState.pinchOutAction)
                                    }
                                } else if (dy < -twoFingerSwipeThresholdPx && abs(diff) < pinchThresholdPx) {
                                    pinchTriggered = true
                                    pressedChanges.forEach { it.consume() }
                                    onGesture(uiState.twoFingerSwipeUpAction)
                                } else if (dy > twoFingerSwipeThresholdPx && abs(diff) < pinchThresholdPx) {
                                    pinchTriggered = true
                                    pressedChanges.forEach { it.consume() }
                                    onGesture(uiState.twoFingerSwipeDownAction)
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(
                pageCount,
                arrangingApps,
                openedHomeFolderId,
                isHomeSelectionMode,
                uiState.swipeUpAction,
                uiState.swipeDownAction,
                uiState.doubleTapAction,
                uiState.homeMode
            ) {
                if (uiState.homeMode == HomeMode.MINIMAL_TEXT) return@pointerInput
                val thresholdPx = 68.dp.toPx()
                val tapSlopPx = 18.dp.toPx()
                val longPressMs = viewConfiguration.longPressTimeoutMillis
                var lastTapTime = 0L

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                    if (isDraggingHomeItem || activeHomeDrag != null || openedHomeFolderId != null || selectedDockAppForMenu != null) {
                        return@awaitEachGesture
                    }
                    val ownedByChild = touchTracker.claimedPointerId == down.id
                    val downPos = down.position
                    val downRootPos = rootOriginInRoot + downPos
                    val startedInWidget = widgetRootBounds.values.any { it.contains(downRootPos) }
                    val startedInDock = dockRootBounds?.contains(downRootPos) == true
                    val downTime = System.currentTimeMillis()
                    var totalDx = 0f
                    var totalDy = 0f
                    var swipeTriggered = false
                    var pullingDrawer = false
                    var movedBeyondTap = false
                    var longPressHandled = false

                    while (true) {
                        val canLongPressEmpty = !longPressHandled &&
                            !movedBeyondTap &&
                            !swipeTriggered &&
                            !ownedByChild &&
                            !startedInWidget &&
                            !startedInDock &&
                            !pagerState.isScrollInProgress &&
                            !(arrangingApps || editingWidgets) &&
                            currentActiveWidgetResizeId == null &&
                            !isDraggingHomeItem &&
                            activeHomeDrag == null
                        val event = if (canLongPressEmpty) {
                            val remaining = (longPressMs - (System.currentTimeMillis() - downTime)).coerceAtLeast(1L)
                            val timed = withTimeoutOrNull(remaining) { awaitPointerEvent(PointerEventPass.Final) }
                            if (timed == null) {
                                if (touchTracker.claimedPointerId != down.id &&
                                    !movedBeyondTap &&
                                    !swipeTriggered &&
                                    !pagerState.isScrollInProgress &&
                                    !isDraggingHomeItem &&
                                    activeHomeDrag == null
                                ) {
                                    longPressHandled = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    openedHomeFolderId = null
                                    selectedHomePackages = emptySet()
                                    activeWidgetResizeId = null
                                    arrangingApps = true
                                    editingWidgets = true
                                    break
                                }
                                continue
                            }
                            timed
                        } else {
                            awaitPointerEvent(PointerEventPass.Final)
                        }
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (isDraggingHomeItem || activeHomeDrag != null || pressedChanges.size >= 2) {
                            swipeTriggered = true
                            movedBeyondTap = true
                            if (pressedChanges.isEmpty()) break
                            continue
                        }

                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        val claimedNow = ownedByChild || touchTracker.claimedPointerId == down.id
                        if (!change.pressed) {
                            if (pullingDrawer) {
                                val shouldOpen = (-totalDy) > thresholdPx * 0.9f
                                onDrawerPullEnd(shouldOpen)
                                pullingDrawer = false
                                break
                            }
                            val elapsed = System.currentTimeMillis() - downTime
                            if (!longPressHandled && !movedBeyondTap && !swipeTriggered && !isDraggingHomeItem && activeHomeDrag == null && !change.isConsumed) {
                                if (!claimedNow && !startedInWidget && !startedInDock && currentActiveWidgetResizeId != null && elapsed < longPressMs) {
                                    activeWidgetResizeId = null
                                } else if (!claimedNow && !startedInWidget && !startedInDock && (arrangingApps || editingWidgets || isHomeSelectionMode) && elapsed < longPressMs) {
                                    arrangingApps = false
                                    editingWidgets = false
                                    selectedHomePackages = emptySet()
                                } else if (!claimedNow && !startedInWidget && !startedInDock && elapsed >= longPressMs && !(arrangingApps || editingWidgets)) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    openedHomeFolderId = null
                                    selectedHomePackages = emptySet()
                                    activeWidgetResizeId = null
                                    arrangingApps = true
                                    editingWidgets = true
                                } else if (!claimedNow && !startedInWidget && !startedInDock && elapsed < 300L) {
                                    val now = System.currentTimeMillis()
                                    if (now - lastTapTime < 280L) {
                                        lastTapTime = 0L
                                        onGesture(uiState.doubleTapAction)
                                    } else {
                                        lastTapTime = now
                                    }
                                }
                            }
                            break
                        }

                        val delta = change.position - change.previousPosition
                        totalDx += delta.x
                        totalDy += delta.y
                        if (abs(totalDx) > tapSlopPx || abs(totalDy) > tapSlopPx) {
                            movedBeyondTap = true
                        }

                        // Universal gestures work anywhere across the screen, including over icons, dock, folders, and widgets.
                        if (!swipeTriggered &&
                            !pagerState.isScrollInProgress &&
                            !arrangingApps &&
                            !isDraggingHomeItem &&
                            activeHomeDrag == null &&
                            pressedChanges.size == 1
                        ) {
                            val startedBottomLeft = downPos.x < size.width * 0.45f && downPos.y > size.height * 0.55f
                            if (startedBottomLeft && totalDx > thresholdPx && totalDy < -thresholdPx) {
                                swipeTriggered = true
                                val nextIndex = pageCount
                                onAddPage()
                                scope.launch {
                                    pagerState.animateScrollToPage(nextIndex)
                                }
                            } else if (uiState.swipeUpAction == GestureAction.OPEN_DRAWER &&
                                (pullingDrawer || (totalDy < -tapSlopPx * 1.2f && abs(totalDy) > abs(totalDx) * 1.25f))
                            ) {
                                pullingDrawer = true
                                val maxPullPx = (size.height * 0.42f).coerceAtLeast(180f)
                                val progress = (-totalDy / maxPullPx).coerceIn(0f, 1f)
                                onDrawerPullProgress(progress)
                            } else if (abs(totalDy) > thresholdPx && abs(totalDy) > abs(totalDx) * 1.25f) {
                                swipeTriggered = true
                                if (totalDy < 0f) {
                                    onGesture(uiState.swipeUpAction)
                                } else {
                                    onGesture(uiState.swipeDownAction)
                                }
                            }
                        }
                    }
                }
            }
    ) {
        val homeLabelSpec = rememberHomeAdaptiveLabelSpec(
            style = uiState.homeLabelStyle,
            wallpaperId = uiState.wallpaperId,
            wallpaperRevision = uiState.wallpaperRevision
        )
        val dockLabelSpec = rememberHomeAdaptiveLabelSpec(
            style = uiState.dockLabelStyle,
            wallpaperId = uiState.wallpaperId,
            wallpaperRevision = uiState.wallpaperRevision
        )
        CompositionLocalProvider(LocalAdaptiveLabelSpec provides homeLabelSpec) {
        val folderOverlayOpen = openedHomeFolder != null && !isHidingOpenFolderForDrag
        Box(modifier = Modifier.fillMaxSize()) {
            if (uiState.homeMode == HomeMode.MINIMAL_TEXT) {
                MinimalHomeContent(
                    uiState = uiState,
                    appWidgetHost = appWidgetHost,
                    nowPlayingState = nowPlayingState,
                    onNowPlayingClick = onNowPlayingClick,
                    onNowPlayingPlayPause = onNowPlayingPlayPause,
                    onNowPlayingNext = onNowPlayingNext,
                    onOpenWidgetOptions = { selectedWidgetForMenu = it },
                    onUnstackWidget = onUnstackWidget,
                    onBindWidgetPlaceholder = onBindWidgetPlaceholder,
                    homeReturnTrigger = homeReturnTrigger,
                    onLaunchApp = onLaunchApp,
                    onOpenSettings = onOpenSettings,
                    onOpenWidgets = { onAddWidgetForPage(0) },
                    onOpenWallpaperPicker = { showWallpaperPicker = true },
                    onRefreshWeather = onRefreshWeather,
                    onGesture = onGesture,
                    onDrawerPullProgress = onDrawerPullProgress,
                    onDrawerPullEnd = onDrawerPullEnd
                )
            } else {

            if (editFrameAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureBlack.copy(alpha = 0.42f * editFrameAlpha))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (folderOverlayOpen) 0f else 1f)
                    .onGloballyPositioned { homeViewportBounds = it.boundsInRoot() }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = homeCanvasScale
                            scaleY = homeCanvasScale
                            translationY = homeCanvasShiftYPx
                            transformOrigin = TransformOrigin.Center
                        }
                        .then(
                            if (editFrameAlpha > 0.01f) {
                                Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(PureBlack.copy(alpha = 0.16f * editFrameAlpha))
                            } else {
                                Modifier
                            }
                        )
                        .onGloballyPositioned { homeInnerCoords = it }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .systemBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                // Top selection header bar (Settings shortcut removed from Home UI; accessible via empty-space long press or gestures)
                if (isHomeSelectionMode) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedHomePackages = emptySet() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Cancel selection",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "${selectedHomePackages.size} selected · Tap apps or drag",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF4F4F5),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

            // Update available banner
            val availableUpdate = uiState.updateStatus as? UpdateUiStatus.Available
            if (availableUpdate != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onDownloadUpdate,
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDark.copy(alpha = 0.85f),
                    border = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            tint = AccentWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Update available: ${availableUpdate.version}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Install",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentWhite
                        )
                    }
                }
            }

            // Multi-page Home content: widgets, folders, and apps share an unrestricted grid canvas.
            LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress, homeInnerCoords) {
                val currentCoords = gridPageCoords[pagerState.currentPage]
                val inner = homeInnerCoords
                if (currentCoords != null && currentCoords.isAttached) {
                    gridBoundsInRoot = if (inner != null && inner.isAttached) {
                        inner.localBoundingBoxOf(currentCoords, clipBounds = false)
                    } else {
                        currentCoords.boundsInRoot()
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = pagerPageCount.coerceAtLeast(1),
                userScrollEnabled = !isDraggingHomeItem && activeWidgetResizeId == null,
                modifier = Modifier.weight(1f)
            ) { pageIndex ->
                if (showEditAddPseudoPage && pageIndex == pageCount) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            onClick = {
                                val nextIdx = pageCount
                                onAddPage()
                                scope.launch { pagerState.animateScrollToPage(nextIdx) }
                            },
                            shape = RoundedCornerShape(28.dp),
                            color = resolveComponentContainerColor(alphaBoost = 0.06f),
                            border = null,
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .aspectRatio(0.85f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = AccentWhite.copy(alpha = 0.16f),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Add new Home page",
                                            tint = AccentWhite,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Add New Page",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                    return@HorizontalPager
                }
                val pageWidgets = uiState.homeWidgets.filter { it.pageIndex == pageIndex }
                val pageApps = remember(uiState.pinnedApps, uiState.homeAppPages, pageIndex, gridCols, gridRows) {
                    uiState.appsForHomePage(pageIndex).take(gridCols * gridRows)
                }
                val shouldShowApps = uiState.showHomeApps && pageApps.isNotEmpty()
                val homeIconSize = uiState.homeIconSizeDp.dp
                    val pageFolders = remember(uiState.homeFolders, pageIndex) {
                        uiState.homeFolders.filter { it.pageIndex == pageIndex }
                    }
                    val resolvedGrid = remember(
                        pageFolders,
                        pageApps,
                        uiState.homeAppPositions,
                        pageWidgets,
                        uiState.allowHomeOverlap,
                        gridCols,
                        gridRows,
                        uiState.closedFolderGridScale
                    ) {
                        resolveHomePageGrid(
                            pageFolders = pageFolders,
                            pageAppPackages = pageApps.map { it.packageName },
                            homeAppPositions = uiState.homeAppPositions,
                            pageWidgets = pageWidgets,
                            allowOverlap = uiState.allowHomeOverlap,
                            cols = gridCols,
                            rows = gridRows,
                            closedFolderGridScale = uiState.closedFolderGridScale
                        )
                    }
                    val folderCells = resolvedGrid.folderCells
                    val appCells = resolvedGrid.appCells

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { coords ->
                                gridPageCoords[pageIndex] = coords
                                if (pageIndex == pagerState.currentPage) {
                                    val inner = homeInnerCoords
                                    gridBoundsInRoot = if (inner != null && inner.isAttached) {
                                        inner.localBoundingBoxOf(coords, clipBounds = false)
                                    } else {
                                        coords.boundsInRoot()
                                    }
                                }
                            }
                    ) {
                        val density = LocalDensity.current
                        val cellWidthDp = maxWidth / gridCols
                        val cellHeightDp = maxHeight / gridRows
                        val cellWidthPx = with(density) { cellWidthDp.toPx() }
                        val cellHeightPx = with(density) { cellHeightDp.toPx() }

                        // Grid guides and landing cell preview while dragging, arranging, or resizing a widget.
                        val currentDrag = effectiveHomeDrag
                        if (currentDrag != null || arrangingApps || activeWidgetResizeId != null) {
                            val hoveredWidgetCells: Set<Pair<Int, Int>> = if (
                                currentDrag?.widgetItem != null && hoveredGridCell != null && pageIndex == pagerState.currentPage
                            ) {
                                val w = currentDrag.widgetItem.clampedForGrid(cols = gridCols, rows = gridRows)
                                val wc = (hoveredGridCell.first - (w.colSpan - 1) / 2).coerceIn(0, gridCols - w.colSpan)
                                val wr = (hoveredGridCell.second - (w.rowSpan - 1) / 2).coerceIn(0, gridRows - w.rowSpan)
                                buildSet {
                                    for (rr in wr until wr + w.rowSpan) {
                                        for (cc in wc until wc + w.colSpan) {
                                            add(cc to rr)
                                        }
                                    }
                                }
                            } else {
                                emptySet()
                            }

                            for (r in 0 until gridRows) {
                                for (c in 0 until gridCols) {
                                    val isHovered = (hoveredWidgetCells.isNotEmpty() && (c to r) in hoveredWidgetCells) ||
                                        (hoveredWidgetCells.isEmpty() && hoveredGridCell == (c to r) && pageIndex == pagerState.currentPage)
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    (c * cellWidthPx).roundToInt(),
                                                    (r * cellHeightPx).roundToInt()
                                                )
                                            }
                                            .size(cellWidthDp, cellHeightDp)
                                            .padding(4.dp)
                                            .background(
                                                color = if (isHovered) {
                                                    AccentWhite.copy(alpha = 0.20f)
                                                } else {
                                                    AccentWhite.copy(alpha = 0.05f)
                                                },
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                    )
                                }
                            }
                        }

                        // Render freely-placed widgets (including stackable widget groups) on the Home grid.
                        val stackedWidgetGroups = remember(pageWidgets) {
                            pageWidgets.groupBy { it.stackGroupId ?: "single_${it.appWidgetId}" }.values.toList()
                        }
                        stackedWidgetGroups.forEach { widgetStack ->
                            val rawWidget = widgetStack.minByOrNull { it.stackOrder } ?: return@forEach
                            val widget = rawWidget.clampedForGrid(cols = gridCols, rows = gridRows)
                            key("home_widget_${widget.appWidgetId}") {
                            val isDraggedWidget = effectiveHomeDrag?.widgetItem?.appWidgetId == widget.appWidgetId
                            FreeGridHomeWidgetCell(
                                widget = widget,
                                appWidgetHost = appWidgetHost,
                                cellWidth = cellWidthDp,
                                cellHeight = cellHeightDp,
                                cellWidthPx = cellWidthPx,
                                cellHeightPx = cellHeightPx,
                                gridCols = gridCols,
                                gridRows = gridRows,
                                stackedWidgets = widgetStack,
                                nowPlayingState = nowPlayingState,
                                onNowPlayingClick = onNowPlayingClick,
                                onNowPlayingPlayPause = onNowPlayingPlayPause,
                                onNowPlayingNext = onNowPlayingNext,
                                isSelected = activeWidgetResizeId == widget.appWidgetId,
                                editing = editingWidgets,
                                arranging = arrangingApps,
                                touchTracker = touchTracker,
                                modifier = Modifier
                                    .alpha(if (isDraggedWidget) 0f else 1f)
                                    .onGloballyPositioned { coords ->
                                        if (pageIndex == pagerState.currentPage) {
                                            widgetRootBounds[widget.appWidgetId] = coords.boundsInRoot()
                                        }
                                    },
                                onSelectForResize = {
                                    arrangingApps = true
                                    editingWidgets = true
                                    selectedHomePackages = emptySet()
                                    activeWidgetResizeId = widget.appWidgetId
                                },
                                onFinishResize = { activeWidgetResizeId = null },
                                onCommitResize = { newCol, newRow, newColSpan, newRowSpan ->
                                    onMoveHomeWidgetGrid(
                                        widget.appWidgetId,
                                        pageIndex,
                                        newCol,
                                        newRow,
                                        newColSpan,
                                        newRowSpan
                                    )
                                },
                                onOpenOptions = {
                                    activeWidgetResizeId = null
                                    selectedWidgetForMenu = widget
                                },
                                onBindPlaceholder = {
                                    activeWidgetResizeId = null
                                    onBindWidgetPlaceholder(widget)
                                },
                                onRemove = {
                                    if (activeWidgetResizeId == widget.appWidgetId) activeWidgetResizeId = null
                                    onRemoveWidget(widget.appWidgetId)
                                },
                                onStartDrag = { startRoot ->
                                    activeWidgetResizeId = null
                                    isDraggingHomeItem = true
                                    activeHomeDrag = HomeGridDragState(
                                        leadApp = null,
                                        widgetItem = widget,
                                        sourceCol = widget.col,
                                        sourceRow = widget.row,
                                        sourcePage = pageIndex,
                                        startInRoot = startRoot,
                                        pointerInRoot = startRoot
                                    )
                                },
                                onDragMove = { rootPos ->
                                    activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                                },
                                onDragEnd = finishHomeGridDrag,
                                onDragCancel = {
                                    isDraggingHomeItem = false
                                    activeHomeDrag = null
                                }
                            )
                            }
                        }

                        if (shouldShowApps || pageFolders.isNotEmpty()) {
                            // Render Home categories on the grid
                            pageFolders.forEach { folder ->
                                key("home_folder_${folder.id}") {
                                val cell = folderCells[folder.id] ?: (0 to 0)
                                val displayCol = if (uiState.useHomeSubgrid) {
                                    ((folder.xFraction * (gridCols - 1).coerceAtLeast(1) * 2f).roundToInt() / 2f)
                                } else {
                                    cell.first.toFloat()
                                }
                                val displayRow = if (uiState.useHomeSubgrid) {
                                    ((folder.yFraction * (gridRows - 1).coerceAtLeast(1) * 2f).roundToInt() / 2f)
                                } else {
                                    cell.second.toFloat()
                                }
                                val folderApps = uiState.appsInHomeFolder(folder)
                                val isDraggedFolder = effectiveHomeDrag?.folderItem?.id == folder.id
                                GridHomeFolderCell(
                                    folder = folder,
                                    apps = folderApps,
                                    iconSize = homeIconSize,
                                    cellWidth = cellWidthDp,
                                    cellHeight = cellHeightDp,
                                    col = displayCol,
                                    row = displayRow,
                                    cellWidthPx = cellWidthPx,
                                    cellHeightPx = cellHeightPx,
                                    gridCols = gridCols,
                                    gridRows = gridRows,
                                    closedFolderScale = uiState.closedFolderGridScale,
                                    showLabels = uiState.homeLabelStyle.showLabels,
                                    isDropTargetHovered = hoveredHomeFolderId == folder.id,
                                    selectedPackages = selectedHomePackages,
                                    isSelectionMode = isHomeSelectionMode,
                                    arranging = arrangingApps,
                                    touchTracker = touchTracker,
                                    modifier = Modifier.alpha(if (isDraggedFolder) 0f else 1f),
                                    onCoordsChanged = { coords ->
                                        homeFolderBounds[folder.id] = homeInnerCoords?.localBoundingBoxOf(coords, clipBounds = false)
                                            ?: coords.boundsInRoot()
                                    },
                                    onOpenFolder = { openedHomeFolderId = folder.id },
                                    onLongClickFolder = {
                                        arrangingApps = true
                                        editingWidgets = true
                                        activeWidgetResizeId = null
                                        selectedHomeFolderForMenu = folder
                                    },
                                    onLaunchDirectApp = { app ->
                                        if (isHomeEditMode || isHomeSelectionMode) {
                                            selectedHomePackages = if (app.packageName in selectedHomePackages) {
                                                selectedHomePackages - app.packageName
                                            } else {
                                                selectedHomePackages + app.packageName
                                            }
                                        } else {
                                            onLaunchApp(app)
                                        }
                                    },
                                    onSelectDirectApp = { app ->
                                        activeWidgetResizeId = null
                                        selectedHomePackages = selectedHomePackages + app.packageName
                                    },
                                    onStartDragFolder = { startRoot ->
                                        activeWidgetResizeId = null
                                        isDraggingHomeItem = true
                                        activeHomeDrag = HomeGridDragState(
                                            leadApp = folderApps.firstOrNull(),
                                            folderItem = folder,
                                            sourceCol = cell.first,
                                            sourceRow = cell.second,
                                            sourcePage = pageIndex,
                                            startInRoot = startRoot,
                                            pointerInRoot = startRoot
                                        )
                                    },
                                    onDragMove = { rootPos ->
                                        activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                                    },
                                    onDragEnd = finishHomeGridDrag,
                                    onDragCancel = {
                                        isDraggingHomeItem = false
                                        activeHomeDrag = null
                                    }
                                )
                                }
                            }

                            // Render Home apps on the grid
                            if (uiState.showHomeApps) {
                                pageApps.forEach { app ->
                                    key("home_app_${app.packageName}") {
                                    val cell = appCells[app.packageName] ?: (0 to 0)
                                    val savedPos = uiState.homeAppPositions[app.packageName]
                                    val displayCol = if (uiState.useHomeSubgrid && savedPos != null) {
                                        ((savedPos.xFraction * (gridCols - 1).coerceAtLeast(1) * 2f).roundToInt() / 2f)
                                    } else {
                                        cell.first.toFloat()
                                    }
                                    val displayRow = if (uiState.useHomeSubgrid && savedPos != null) {
                                        ((savedPos.yFraction * (gridRows - 1).coerceAtLeast(1) * 2f).roundToInt() / 2f)
                                    } else {
                                        cell.second.toFloat()
                                    }
                                    val isDraggedApp = app.packageName in effectiveHomeDrag?.packagesToMove.orEmpty()
                                    GridHomeAppCell(
                                        app = app,
                                        iconSize = homeIconSize,
                                        cellWidth = cellWidthDp,
                                        cellHeight = cellHeightDp,
                                        col = displayCol,
                                        row = displayRow,
                                        cellWidthPx = cellWidthPx,
                                        cellHeightPx = cellHeightPx,
                                        showLabels = uiState.homeLabelStyle.showLabels,
                                        cellPaddingDp = 4.dp,
                                        iconLabelGapDp = 4.dp,
                                        isSelected = app.packageName in selectedHomePackages,
                                        isSelectionMode = isHomeSelectionMode || isHomeEditMode,
                                        arranging = arrangingApps,
                                        touchTracker = touchTracker,
                                        modifier = Modifier.alpha(if (isDraggedApp) 0f else 1f),
                                        onTapApp = {
                                            activeWidgetResizeId = null
                                            if (isHomeEditMode || isHomeSelectionMode) {
                                                selectedHomePackages = if (app.packageName in selectedHomePackages) {
                                                    selectedHomePackages - app.packageName
                                                } else {
                                                    selectedHomePackages + app.packageName
                                                }
                                            } else {
                                                onLaunchApp(app)
                                            }
                                        },
                                        onLongPressSelect = {
                                            activeWidgetResizeId = null
                                            selectedHomePackages = selectedHomePackages + app.packageName
                                        },
                                        onStartDrag = { startRoot ->
                                            activeWidgetResizeId = null
                                            isDraggingHomeItem = true
                                            val pkgs = if (isHomeSelectionMode && app.packageName in selectedHomePackages) {
                                                selectedHomePackages
                                            } else {
                                                setOf(app.packageName)
                                            }
                                            activeHomeDrag = HomeGridDragState(
                                                leadApp = app,
                                                packagesToMove = pkgs,
                                                sourceCol = cell.first,
                                                sourceRow = cell.second,
                                                sourcePage = pageIndex,
                                                startInRoot = startRoot,
                                                pointerInRoot = startRoot
                                            )
                                        },
                                        onDragMove = { rootPos ->
                                            activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                                        },
                                        onDragEnd = finishHomeGridDrag,
                                        onDragCancel = {
                                            isDraggingHomeItem = false
                                            activeHomeDrag = null
                                        }
                                    )
                                    }
                                }
                            }
                        } else if (pageIndex > 0 && pageWidgets.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Long-press empty space to edit Home or drag items here",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFA1A1AA),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
            }

            if (pageCount > 1) {
                val indicatorTint = LocalAdaptiveLabelSpec.current.textColor
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pageCount) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) indicatorTint else indicatorTint.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
            }

            // Bottom Dock (configurable row × column grid)
            if (uiState.showDock) {
                Spacer(modifier = Modifier.height(8.dp))
                val dockCols = uiState.dockGridCols.coerceIn(1, 8)
                val dockRows = uiState.dockGridRows.coerceIn(1, 3)
                val maxDockApps = uiState.maxDockApps
                val dockApps = uiState.dockApps
                val dockShape = RoundedCornerShape(24.dp)
                val dockHPadding = 16.dp
                val dockVPadding = 10.dp
                val dockIconGap = 6.dp
                val dockContainerColor = if (hoveringDockDrop) {
                    AccentWhite.copy(alpha = 0.28f)
                } else {
                    resolveComponentContainerColor()
                }
                CompositionLocalProvider(LocalAdaptiveLabelSpec provides dockLabelSpec) {
                Surface(
                    shape = dockShape,
                    color = dockContainerColor,
                    border = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .claimHomeTouch(touchTracker)
                        .onGloballyPositioned { coords ->
                            dockCoords = coords
                            val rootRect = coords.boundsInRoot()
                            dockRootBounds = rootRect
                            onDockRowBoundsChanged(rootRect)
                            dockDropBounds = homeInnerCoords?.localBoundingBoxOf(coords, clipBounds = false)
                                ?: rootRect
                        }
                ) {
                    if (dockApps.isEmpty() && !hoveringDockDrop) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    dockContentCoords = coords
                                    dockContentBoundsInRoot = coords.boundsInRoot()
                                }
                                .padding(horizontal = dockHPadding, vertical = (dockVPadding + 4.dp)),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Drag apps here to add to Dock",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val allDockApps = dockApps.take(maxDockApps).distinctBy { it.packageName }
                            val activeDrag = effectiveHomeDrag
                            val targetSlot = hoveredDockSlotIndex
                            val isPreviewingDrop = hoveringDockDrop && targetSlot != null
                            val isFullDockSwap = isPreviewingDrop &&
                                activeDrag?.fromDock == false &&
                                allDockApps.size >= maxDockApps
                            val nonDraggedDockApps = if (isPreviewingDrop && activeDrag?.fromDock == true) {
                                allDockApps.filter { it.packageName !in activeDrag.packagesToMove }
                            } else {
                                allDockApps
                            }
                            val displaySlotCount = when {
                                isFullDockSwap -> allDockApps.size.coerceAtLeast(1)
                                isPreviewingDrop -> (nonDraggedDockApps.size + 1).coerceIn(1, maxDockApps)
                                else -> allDockApps.size.coerceAtLeast(1)
                            }
                            val colsPerRow = if (dockRows <= 1) displaySlotCount else dockCols
                            val rowsCount = if (dockRows <= 1) {
                                1
                            } else {
                                ((displaySlotCount + colsPerRow - 1) / colsPerRow).coerceIn(1, dockRows)
                            }
                            val usableWidthDp = (maxWidth - dockHPadding * 2).coerceAtLeast(40.dp)
                            val totalGapDp = dockIconGap * (colsPerRow - 1).coerceAtLeast(0)
                            val cellWidthDp = ((usableWidthDp - totalGapDp) / colsPerRow.toFloat()).coerceAtLeast(24.dp)
                            val maxDockIconDp = cellWidthDp.value.coerceIn(20f, 80f)
                            val clampedDockSize = uiState.effectiveDockIconSizeDp.toFloat().coerceIn(20f, maxDockIconDp).dp
                            val labelExtraDp = if (uiState.showDockLabels) {
                                (dockLabelSpec.fontSizeSp + 12).dp
                            } else {
                                0.dp
                            }
                            val cellHeightDp = clampedDockSize + 10.dp + labelExtraDp
                            val dockRowGapDp = 8.dp
                            val contentHeightDp = cellHeightDp * rowsCount +
                                dockRowGapDp * (rowsCount - 1).coerceAtLeast(0)
                            val cellWidthPx = with(density) { cellWidthDp.toPx() }
                            val cellGapPx = with(density) { dockIconGap.toPx() }
                            val cellHeightPx = with(density) { cellHeightDp.toPx() }
                            val rowGapPx = with(density) { dockRowGapDp.toPx() }

                            fun slotOffsetForIndex(slotIndex: Int): IntOffset {
                                val r = (slotIndex / colsPerRow).coerceIn(0, rowsCount - 1)
                                val c = (slotIndex % colsPerRow).coerceIn(0, colsPerRow - 1)
                                return IntOffset(
                                    x = (c * (cellWidthPx + cellGapPx)).roundToInt(),
                                    y = (r * (cellHeightPx + rowGapPx)).roundToInt()
                                )
                            }

                            val insertSlot = if (isPreviewingDrop) {
                                targetSlot!!.coerceIn(0, (displaySlotCount - 1).coerceAtLeast(0))
                            } else {
                                0
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (suppressDockIconsForMorph) 0f else 1f)
                                    .onGloballyPositioned { coords ->
                                        dockContentCoords = coords
                                        dockContentBoundsInRoot = coords.boundsInRoot()
                                    }
                                    .padding(horizontal = dockHPadding, vertical = dockVPadding)
                                    .height(contentHeightDp)
                            ) {
                                if (isPreviewingDrop) {
                                    val dropOffset = slotOffsetForIndex(insertSlot)
                                    Box(
                                        modifier = Modifier
                                            .offset { dropOffset }
                                            .size(cellWidthDp, cellHeightDp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        DockDropSlotIndicator(
                                            iconSize = clampedDockSize,
                                            previewApp = activeDrag?.leadApp,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                allDockApps.forEachIndexed { originalIdx, app ->
                                    key("dock_tile_${app.packageName}") {
                                        val isDraggedDock = activeDrag?.fromDock == true &&
                                            app.packageName in activeDrag.packagesToMove
                                        val isReplacedPreview = isFullDockSwap && originalIdx == insertSlot
                                        val visualSlotIdx = when {
                                            !isPreviewingDrop -> originalIdx
                                            isFullDockSwap -> originalIdx
                                            isDraggedDock -> originalIdx
                                            else -> {
                                                val remIdx = nonDraggedDockApps.indexOfFirst {
                                                    it.packageName == app.packageName
                                                }
                                                if (remIdx < 0) originalIdx
                                                else if (remIdx < insertSlot) remIdx else remIdx + 1
                                            }
                                        }
                                        val slotCol = visualSlotIdx % colsPerRow
                                        val slotRow = visualSlotIdx / colsPerRow
                                        val targetIntOffset = slotOffsetForIndex(visualSlotIdx)
                                        val animatedOffset by animateIntOffsetAsState(
                                            targetValue = targetIntOffset,
                                            animationSpec = tween(durationMillis = if (isDraggedDock) 0 else 150),
                                            label = "dock_slot_offset_${app.packageName}"
                                        )
                                        val placedOffset = if (isDraggedDock) targetIntOffset else animatedOffset
                                        DockAppTile(
                                            app = app,
                                            iconSize = clampedDockSize,
                                            slotIndex = visualSlotIdx,
                                            isDragged = isDraggedDock || isReplacedPreview,
                                            showLabels = uiState.showDockLabels,
                                            isEditMode = isHomeEditMode,
                                            modifier = Modifier
                                                .offset { placedOffset }
                                                .size(cellWidthDp, cellHeightDp)
                                                .zIndex(if (isDraggedDock || isReplacedPreview) -1f else 0f),
                                            onBoundsChanged = { dockItemBounds[visualSlotIdx] = it },
                                            onTap = {
                                                if (isHomeEditMode) {
                                                    selectedDockAppForMenu = DockPopupMenuState(
                                                        app,
                                                        dockItemBounds[visualSlotIdx] ?: Rect.Zero
                                                    )
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            },
                                            onLongPressMenu = { rect ->
                                                arrangingApps = true
                                                editingWidgets = true
                                                activeWidgetResizeId = null
                                                selectedDockAppForMenu = DockPopupMenuState(app, rect)
                                            },
                                            onStartDrag = { startRoot ->
                                                activeWidgetResizeId = null
                                                isDraggingHomeItem = true
                                                activeHomeDrag = HomeGridDragState(
                                                    leadApp = app,
                                                    fromDock = true,
                                                    packagesToMove = setOf(app.packageName),
                                                    sourceCol = slotCol,
                                                    sourceRow = slotRow,
                                                    sourcePage = 0,
                                                    startInRoot = startRoot,
                                                    pointerInRoot = startRoot
                                                )
                                            },
                                            onDragMove = { rootPos ->
                                                activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                                            },
                                            onDragEnd = finishHomeGridDrag,
                                            onDragCancel = {
                                                isDraggingHomeItem = false
                                                activeHomeDrag = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
                Spacer(modifier = Modifier.height(6.dp))
            } else {
                dockDropBounds = null
                dockRootBounds = null
                dockCoords = null
                dockContentBoundsInRoot = null
                dockContentCoords = null
            }
        }
        }
        }
        }
        }

        // Home Edit Top Controls (outside zoomed canvas)
        if (uiState.homeMode == HomeMode.STANDARD_GRID && isHomeEditMode && !isHomeSelectionMode && activeHomeDrag == null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceDark.copy(alpha = 0.90f),
                        border = null
                    ) {
                        val shownPageIdx = pagerState.currentPage.coerceIn(0, pageCount - 1)
                        Text(
                            text = if (pagerState.currentPage >= pageCount) "New Page" else "Page ${shownPageIdx + 1} / $pageCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    val shownPageIdx = pagerState.currentPage.coerceIn(0, pageCount - 1)
                    val isMainPage = pagerState.currentPage < pageCount && shownPageIdx == mainPageIdx
                    if (pagerState.currentPage < pageCount) {
                        Surface(
                            onClick = { onSetMainHomePage(shownPageIdx) },
                            shape = CircleShape,
                            color = if (isMainPage) AccentWhite else SurfaceDark.copy(alpha = 0.90f),
                            border = null
                        ) {
                            Icon(
                                imageVector = if (isMainPage) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = if (isMainPage) "Main Home Page" else "Set as Main Home Page",
                                tint = if (isMainPage) PureBlack else TextPrimary,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .size(18.dp)
                            )
                        }
                        if (pageCount > 1 && shownPageIdx > 0) {
                            Surface(
                                onClick = { onRemovePage(shownPageIdx) },
                                shape = CircleShape,
                                color = SurfaceDark.copy(alpha = 0.90f),
                                border = null
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove page",
                                    tint = TextSecondary,
                                    modifier = Modifier
                                        .padding(7.dp)
                                        .size(16.dp)
                                )
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            val nextIndex = pageCount
                            onAddPage()
                            scope.launch { pagerState.animateScrollToPage(nextIndex) }
                        },
                        shape = CircleShape,
                        color = SurfaceDark.copy(alpha = 0.90f),
                        border = null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Add page",
                                tint = AccentWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Page",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentWhite
                            )
                        }
                    }
                }
            }
        }

        // Compact Home Edit Mode Mini Page Scroll Wheel + Bottom Options Bar
        if (uiState.homeMode == HomeMode.STANDARD_GRID && isHomeEditMode && !isHomeSelectionMode && activeHomeDrag == null && activeWidgetResizeId == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeEditMiniPageWheel(
                    uiState = uiState,
                    pageCount = pageCount,
                    currentPage = pagerState.currentPage,
                    mainPageIndex = mainPageIdx,
                    onSelectPage = { idx ->
                        scope.launch { pagerState.animateScrollToPage(idx) }
                    },
                    onReorderPage = { from, to ->
                        onReorderPage(from, to)
                        scope.launch { pagerState.animateScrollToPage(to) }
                    },
                    onAddPage = {
                        val nextIdx = pageCount
                        onAddPage()
                        scope.launch { pagerState.animateScrollToPage(nextIdx) }
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                HomeEditBottomGuiBar(
                    onWallpaper = { showWallpaperPicker = true },
                    onWidgets = { onAddWidgetForPage(pagerState.currentPage.coerceIn(0, pageCount - 1)) },
                    onSettings = {
                        arrangingApps = false
                        editingWidgets = false
                        onOpenSettings()
                    }
                )
            }
        }

        // In-screen Animated Immersive Home Folder Overlay (raw wallpaper + Opacity control + Minimal Mode)
        if (openedHomeFolder != null) {
            val folderApps = uiState.appsInHomeFolder(openedHomeFolder)
            OpenedHomeFolderOverlay(
                folder = openedHomeFolder,
                apps = folderApps,
                iconSize = uiState.drawerIconSizeDp.dp,
                showLabels = uiState.homeLabelStyle.showLabels,
                isMinimalMode = openedHomeFolder.id in uiState.folderMinimalModeIds,
                isMinimalTwoColumns = openedHomeFolder.id in uiState.folderMinimalTwoColumnIds,
                openFolderOpacityPercent = uiState.openFolderOpacityPercent,
                hoveredSlotIndex = hoveredOpenFolderSlotIdx,
                draggedPackageName = if (!isHidingOpenFolderForDrag) effectiveHomeDrag?.leadApp?.packageName else null,
                onSlotBoundsChanged = { idx, rect -> openHomeFolderSlotBounds[idx] = rect },
                selectedPackages = selectedHomePackages,
                isSelectionMode = isHomeSelectionMode || isHomeEditMode,
                hiddenForDrag = isHidingOpenFolderForDrag,
                onCardBoundsChanged = { openHomeFolderCardBounds = it },
                onDismiss = { openedHomeFolderId = null },
                onToggleMinimalMode = { onToggleFolderMinimalMode(openedHomeFolder.id) },
                onSetMinimalTwoColumns = { twoCols -> onSetFolderMinimalTwoColumns(openedHomeFolder.id, twoCols) },
                onOpacityChange = onSetOpenFolderOpacityPercent,
                onAddAppsToFolder = { folderPendingAddApps = openedHomeFolder },
                onLongClickTitle = { selectedHomeFolderForMenu = openedHomeFolder },
                onTapApp = { app ->
                    if (isHomeEditMode || isHomeSelectionMode) {
                        selectedHomePackages = if (app.packageName in selectedHomePackages) {
                            selectedHomePackages - app.packageName
                        } else {
                            selectedHomePackages + app.packageName
                        }
                    } else {
                        openedHomeFolderId = null
                        onLaunchApp(app)
                    }
                },
                onSelectApp = { app ->
                    arrangingApps = true
                    editingWidgets = true
                    selectedHomePackages = selectedHomePackages + app.packageName
                },
                onDragStartApp = { app, startRoot ->
                    isDraggingHomeItem = true
                    val pkgs = if (isHomeSelectionMode && app.packageName in selectedHomePackages) {
                        selectedHomePackages
                    } else {
                        setOf(app.packageName)
                    }
                    activeHomeDrag = HomeGridDragState(
                        leadApp = app,
                        fromFolderId = openedHomeFolder.id,
                        packagesToMove = pkgs,
                        sourceCol = fractionToGridCol(openedHomeFolder.xFraction, cols = gridCols),
                        sourceRow = fractionToGridRow(openedHomeFolder.yFraction, rows = gridRows),
                        sourcePage = openedHomeFolder.pageIndex,
                        startInRoot = startRoot,
                        pointerInRoot = startRoot
                    )
                },
                onDragMove = { rootPos ->
                    activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                },
                onDragEnd = finishHomeGridDrag,
                onDragCancel = {
                    isDraggingHomeItem = false
                    activeHomeDrag = null
                }
            )
        }

        // Home Screen Multi-Select Action Bar (rendered above overlays so selection works in folders too)
        if (isHomeSelectionMode && activeHomeDrag == null && !isHidingOpenFolderForDrag) {
            val singleSelectedApp = if (selectedHomePackages.size == 1) {
                uiState.visibleApps.firstOrNull { it.packageName == selectedHomePackages.first() }
            } else {
                null
            }
            val uninstallableSelected = selectedHomePackages.filter { pkg ->
                val app = uiState.visibleApps.firstOrNull { it.packageName == pkg }
                app != null && !app.isSystemApp && app.packageName != selfPackageName
            }
            val currentPageFolders = uiState.homeFolders.filter { it.pageIndex == pagerState.currentPage }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceDark.copy(alpha = 0.96f),
                border = null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .fillMaxWidth()
                    .claimHomeTouch(touchTracker)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSelectionActionButton(
                        icon = Icons.Outlined.CreateNewFolder,
                        label = "Create category",
                        tint = AccentWhite,
                        onClick = {
                            val firstCell = uiState.homeAppPositions[selectedHomePackages.first()]
                            val col = firstCell?.let { fractionToGridCol(it.xFraction, cols = gridCols) } ?: 0
                            val row = firstCell?.let { fractionToGridRow(it.yFraction, rows = gridRows) } ?: 0
                            createHomeFolderTargetCell = Triple(pagerState.currentPage, col, row)
                            packagesPendingCreateHomeFolder = selectedHomePackages
                            openedHomeFolderId = null
                        }
                    )
                    if (currentPageFolders.isNotEmpty()) {
                        HomeSelectionActionButton(
                            icon = Icons.Outlined.FolderOpen,
                            label = "Move",
                            onClick = {
                                packagesPendingMoveHomeFolder = selectedHomePackages
                                openedHomeFolderId = null
                            }
                        )
                    }
                    HomeSelectionActionButton(
                        icon = Icons.Outlined.Close,
                        label = "Remove",
                        onClick = {
                            onUnpinApps(selectedHomePackages)
                            selectedHomePackages = emptySet()
                        }
                    )
                    if (uninstallableSelected.isNotEmpty()) {
                        HomeSelectionActionButton(
                            icon = Icons.Outlined.DeleteOutline,
                            label = "Uninstall",
                            onClick = {
                                uninstallableSelected.forEach { pkg -> onUninstallApp(pkg) }
                                selectedHomePackages = emptySet()
                            }
                        )
                    }
                    if (singleSelectedApp != null) {
                        HomeSelectionActionButton(
                            icon = Icons.Outlined.Info,
                            label = "Options",
                            onClick = {
                                selectedHomeAppForMenu = singleSelectedApp
                                selectedHomePackages = emptySet()
                            }
                        )
                    }
                }
            }
        }

        // Top Drop Pills + Stacked Floating Drag Ghost while dragging Home items (or handed off from Drawer)
        val drag = effectiveHomeDrag
        if (drag != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (drag.folderItem == null && drag.widgetItem == null) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringCreateHomeFolder) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { createHomeFolderDropBounds = it.boundsInRoot() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = null,
                                tint = if (hoveringCreateHomeFolder) PureBlack else AccentWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Create category",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringCreateHomeFolder) PureBlack else TextPrimary
                            )
                        }
                    }
                } else {
                    createHomeFolderDropBounds = null
                }

                if (drag.sourcePage >= 0) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringRemoveHome) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { removeHomeDropBounds = it.boundsInRoot() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = if (hoveringRemoveHome) PureBlack else TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    drag.widgetItem != null -> "Remove widget"
                                    drag.folderItem != null -> "Dissolve category"
                                    else -> "Remove"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringRemoveHome) PureBlack else TextPrimary
                            )
                        }
                    }
                } else {
                    removeHomeDropBounds = null
                }
            }

            val ghostOffset = drag.pointerInRoot - rootOriginInRoot
            val stackedApps = remember(drag.leadApp, drag.packagesToMove, uiState.visibleApps) {
                val byPkg = uiState.visibleApps.associateBy { it.packageName }
                buildList {
                    drag.leadApp?.let { add(it) }
                    drag.packagesToMove.forEach { pkg ->
                        val app = byPkg[pkg]
                        if (app != null && app.packageName != drag.leadApp?.packageName && size < 3) {
                            add(app)
                        }
                    }
                }
            }
            DragGhostPill(
                stackedApps = stackedApps,
                totalCount = drag.packagesToMove.size,
                offsetX = ghostOffset.x,
                offsetY = ghostOffset.y,
                customContent = when {
                    drag.widgetItem != null -> {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Widgets,
                                contentDescription = "Widget",
                                tint = PureBlack,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${drag.widgetItem.colSpan}×${drag.widgetItem.rowSpan}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureBlack
                            )
                        }
                    }
                    stackedApps.isEmpty() -> {
                        {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = "Category",
                                tint = PureBlack,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    else -> null
                }
            )
        } else {
            createHomeFolderDropBounds = null
            removeHomeDropBounds = null
        }
    }

    if (showHomeMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHomeMenuSheet = false },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Home Screen",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                HomeMenuRow(
                    icon = Icons.Outlined.Widgets,
                    label = "Add widget to this page",
                    onClick = {
                        showHomeMenuSheet = false
                        onAddWidgetForPage(pagerState.currentPage)
                    }
                )
                if (mainApps.isNotEmpty()) {
                    HomeMenuRow(
                        icon = Icons.Outlined.DragIndicator,
                        label = if (arrangingApps) "Finish arranging Home apps" else "Drag & drop Home apps",
                        onClick = {
                            arrangingApps = !arrangingApps
                            showHomeMenuSheet = false
                        }
                    )
                }
                if (uiState.homeWidgets.any { it.pageIndex == pagerState.currentPage }) {
                    HomeMenuRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = if (editingWidgets) "Finish removing widgets" else "Remove widgets on this page",
                        onClick = {
                            editingWidgets = !editingWidgets
                            showHomeMenuSheet = false
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.Apps,
                    label = "Show Dock: ${if (uiState.showDock) "On" else "Off"}",
                    onClick = {
                        onToggleShowDock(!uiState.showDock)
                        showHomeMenuSheet = false
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Add,
                    label = "Add Home page",
                    onClick = {
                        showHomeMenuSheet = false
                        onAddPage()
                        scope.launch {
                            pagerState.animateScrollToPage(pageCount)
                        }
                    }
                )
                if (pageCount > 1 && pagerState.currentPage > 0) {
                    HomeMenuRow(
                        icon = Icons.Outlined.Close,
                        label = "Remove this page",
                        onClick = {
                            val pageToRemove = pagerState.currentPage
                            showHomeMenuSheet = false
                            onRemovePage(pageToRemove)
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.Wallpaper,
                    label = "Home screen settings & wallpaper",
                    onClick = {
                        showHomeMenuSheet = false
                        onOpenHomeSettings()
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = "Launcher Settings",
                    onClick = {
                        showHomeMenuSheet = false
                        onOpenSettings()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    selectedHomeAppForMenu?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedHomeAppForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(
                        drawable = app.icon,
                        contentDescription = app.label,
                        size = 34.dp,
                        cacheKey = app.packageName
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = app.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                HomeMenuRow(
                    icon = Icons.Outlined.Check,
                    label = "Select multiple apps",
                    onClick = {
                        selectedHomeAppForMenu = null
                        selectedHomePackages = selectedHomePackages + app.packageName
                    }
                )
                if (pageCount > 1) {
                    val currentPage = pagerState.currentPage
                    val targetPage = if (currentPage + 1 < pageCount) currentPage + 1 else currentPage - 1
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move to Page ${targetPage + 1}",
                        onClick = {
                            selectedHomeAppForMenu = null
                            onMoveHomeAppToPage(app.packageName, targetPage)
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    )
                }
                if (uiState.showDock) {
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move to Dock",
                        onClick = {
                            selectedHomeAppForMenu = null
                            onAddAppsToDock(setOf(app.packageName))
                            onUnpinApp(app.packageName)
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.Close,
                    label = "Remove from Home screen",
                    onClick = {
                        selectedHomeAppForMenu = null
                        onUnpinApp(app.packageName)
                    }
                )
                if (!app.isSystemApp && app.packageName != selfPackageName) {
                    HomeMenuRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Uninstall",
                        onClick = {
                            selectedHomeAppForMenu = null
                            onUninstallApp(app.packageName)
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = "App info",
                    onClick = {
                        selectedHomeAppForMenu = null
                        onOpenAppInfo(app.packageName)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    selectedDockAppForMenu?.let { popupState ->
        val app = popupState.app
        DockPopupMenuOverlay(
            popupState = popupState,
            rootOriginInRoot = rootOriginInRoot,
            rootSizePx = rootSizePx,
            selfPackageName = selfPackageName,
            onDismiss = { selectedDockAppForMenu = null },
            onMoveToHome = {
                selectedDockAppForMenu = null
                onRemoveDockApp(app.packageName)
                onMoveHomeAppsBatch(
                    listOf(app.packageName),
                    pagerState.currentPage,
                    0,
                    gridRows - 1,
                    pagerState.currentPage,
                    0,
                    gridRows - 1
                )
            },
            onRemoveFromDock = {
                selectedDockAppForMenu = null
                onToggleDockApp(app.packageName)
            },
            onUninstall = {
                selectedDockAppForMenu = null
                onUninstallApp(app.packageName)
            },
            onOpenAppInfo = {
                selectedDockAppForMenu = null
                onOpenAppInfo(app.packageName)
            }
        )
    }

    selectedWidgetForMenu?.let { widget ->
        ModalBottomSheet(
            onDismissRequest = { selectedWidgetForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Widget Options",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                if (widget.stackGroupId != null) {
                    HomeMenuRow(
                        icon = Icons.Outlined.Widgets,
                        label = "Unstack widget",
                        onClick = {
                            selectedWidgetForMenu = null
                            onUnstackWidget(widget.appWidgetId)
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DragIndicator,
                    label = "Resize widget",
                    onClick = {
                        selectedWidgetForMenu = null
                        activeWidgetResizeId = widget.appWidgetId
                    }
                )
                if (pageCount > 1) {
                    val currentPage = pagerState.currentPage
                    val targetPage = if (currentPage + 1 < pageCount) currentPage + 1 else currentPage - 1
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move widget to Page ${targetPage + 1}",
                        onClick = {
                            selectedWidgetForMenu = null
                            onMoveWidgetToPage(widget.appWidgetId, targetPage)
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Remove widget",
                    onClick = {
                        selectedWidgetForMenu = null
                        onRemoveWidget(widget.appWidgetId)
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Widgets,
                    label = "Home screen settings",
                    onClick = {
                        selectedWidgetForMenu = null
                        onOpenHomeSettings()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    selectedHomeFolderForMenu?.let { folder ->
        ModalBottomSheet(
            onDismissRequest = { selectedHomeFolderForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(text = folder.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                HomeMenuRow(
                    icon = Icons.Outlined.FolderOpen,
                    label = "Open category",
                    onClick = {
                        selectedHomeFolderForMenu = null
                        openedHomeFolderId = folder.id
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = "Rename folder",
                    onClick = {
                        selectedHomeFolderForMenu = null
                        homeFolderToRename = folder
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Apps,
                    label = if (folder.style == HomeFolderStyle.LARGE) "Switch to Traditional Folder" else "Switch to Large Folder",
                    onClick = {
                        val next = if (folder.style == HomeFolderStyle.LARGE) HomeFolderStyle.TRADITIONAL else HomeFolderStyle.LARGE
                        selectedHomeFolderForMenu = null
                        onSetHomeFolderStyle(folder.id, next)
                    }
                )
                if (pageCount > 1) {
                    val currentPage = pagerState.currentPage
                    val targetPage = if (currentPage + 1 < pageCount) currentPage + 1 else currentPage - 1
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move category to Page ${targetPage + 1}",
                        onClick = {
                            selectedHomeFolderForMenu = null
                            onMoveHomeFolderPosition(folder.id, targetPage, folder.xFraction, folder.yFraction)
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Delete Folder/Category",
                    onClick = {
                        selectedHomeFolderForMenu = null
                        onDeleteHomeFolder(folder.id)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    homeFolderToRename?.let { folder ->
        var newName by remember(folder.id) { mutableStateOf(folder.name) }
        val closeRenameDialog = {
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            homeFolderToRename = null
        }
        AlertDialog(
            onDismissRequest = closeRenameDialog,
            containerColor = SurfaceDark,
            title = { Text("Rename Category") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    placeholder = { Text("Category name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentWhite,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onRenameHomeFolder(folder.id, newName)
                            closeRenameDialog()
                        }
                    }
                ) {
                    Text("Save", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = closeRenameDialog) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showWallpaperPicker) {
        WallpaperPickerDialog(
            selectedId = uiState.wallpaperId,
            wallpaperRevision = uiState.wallpaperRevision,
            onDismiss = { showWallpaperPicker = false },
            onSelectWallpaper = onSelectWallpaper,
            onPickCustomWallpaperImage = onPickCustomWallpaperImage,
            onOpenSystemWallpaperPicker = onOpenSystemWallpaperPicker
        )
    }

    packagesPendingCreateHomeFolder?.let { pkgs ->
        var folderName by remember(pkgs) { mutableStateOf("") }
        var folderStyle by remember(pkgs) { mutableStateOf(HomeFolderStyle.TRADITIONAL) }
        val closeCreateFolderDialog = {
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            packagesPendingCreateHomeFolder = null
        }
        AlertDialog(
            onDismissRequest = closeCreateFolderDialog,
            containerColor = SurfaceDark,
            title = { Text("Create Home Folder (${pkgs.size} app${if (pkgs.size == 1) "" else "s"})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        singleLine = true,
                        placeholder = { Text("Folder name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentWhite,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HomeFolderStyle.entries.forEach { styleOption ->
                            val selected = folderStyle == styleOption
                            Surface(
                                onClick = { folderStyle = styleOption },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AccentWhite else PureBlack,
                                border = null,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = styleOption.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PureBlack else TextPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            val cell = createHomeFolderTargetCell ?: Triple(pagerState.currentPage.coerceIn(0, pageCount - 1), 0, 0)
                            onCreateHomeFolder(
                                folderName,
                                cell.first,
                                pkgs,
                                gridColToFraction(cell.second, cols = gridCols),
                                gridRowToFraction(cell.third, rows = gridRows),
                                folderStyle
                            )
                            keyboardController?.hide()
                            focusManager.clearFocus(force = true)
                            packagesPendingCreateHomeFolder = null
                            createHomeFolderTargetCell = null
                            selectedHomePackages = emptySet()
                        }
                    }
                ) {
                    Text("Create", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = closeCreateFolderDialog) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    packagesPendingMoveHomeFolder?.let { pkgs ->
        val currentPageFolders = uiState.homeFolders.filter { it.pageIndex == pagerState.currentPage }
        AlertDialog(
            onDismissRequest = { packagesPendingMoveHomeFolder = null },
            containerColor = SurfaceDark,
            title = { Text("Move ${pkgs.size} app${if (pkgs.size == 1) "" else "s"} to category") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(currentPageFolders, key = { it.id }) { folder ->
                        Surface(
                            onClick = {
                                onMoveAppsToHomeFolder(pkgs, folder.id)
                                packagesPendingMoveHomeFolder = null
                                selectedHomePackages = emptySet()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = PureBlack,
                            border = null
                        ) {
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { packagesPendingMoveHomeFolder = null }) {
                    Text("Close", color = TextMuted)
                }
            }
        )
    }

    folderPendingAddApps?.let { folder ->
        val availableApps = remember(uiState.visibleApps, folder.packages) {
            val existing = folder.packages.toSet()
            uiState.visibleApps.filter { it.packageName !in existing }
        }
        FolderAddAppsDialog(
            folderName = folder.name,
            availableApps = availableApps,
            onDismiss = { folderPendingAddApps = null },
            onAddSelected = { picked ->
                onMoveAppsToHomeFolder(picked, folder.id)
                folderPendingAddApps = null
            }
        )
    }
    }
}

private suspend fun PointerInputScope.detectTapLongPressOrDrag(
    pass: PointerEventPass = PointerEventPass.Main,
    immediateDrag: () -> Boolean = { false },
    onTap: (() -> Unit)? = null,
    onLongPressArmed: () -> Unit = {},
    onLongPressRelease: () -> Unit,
    onDragStart: (Offset) -> Unit = {},
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit = onDragEnd
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
        val startTime = System.currentTimeMillis()
        val longPressMs = viewConfiguration.longPressTimeoutMillis
        val touchSlop = viewConfiguration.touchSlop
        var totalDx = 0f
        var totalDy = 0f
        var movedBeforeLongPress = false
        val dragOnMove = immediateDrag()
        var longPressArmed = false
        var dragging = false
        var terminatedNormally = false

        try {
            while (true) {
                val event = if (!longPressArmed && !dragOnMove && !movedBeforeLongPress) {
                    val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                    val timed = withTimeoutOrNull(remaining) { awaitPointerEvent(pass) }
                    if (timed == null) {
                        longPressArmed = true
                        totalDx = 0f
                        totalDy = 0f
                        onLongPressArmed()
                        continue
                    }
                    timed
                } else {
                    awaitPointerEvent(pass)
                }

                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed) {
                    terminatedNormally = true
                    if (dragging) {
                        onDragEnd()
                    } else if (longPressArmed) {
                        change?.consume()
                        onLongPressRelease()
                    } else if (!movedBeforeLongPress) {
                        onTap?.invoke()
                    }
                    break
                }

                val delta = change.positionChange()
                totalDx += delta.x
                totalDy += delta.y

                if (!longPressArmed && !dragOnMove) {
                    if (hypot(totalDx, totalDy) > touchSlop) {
                        movedBeforeLongPress = true
                        terminatedNormally = true
                        break
                    }
                } else if (!dragging) {
                    if (hypot(totalDx, totalDy) > touchSlop) {
                        dragging = true
                        change.consume()
                        onDragStart(change.position)
                    }
                } else {
                    change.consume()
                    onDrag(change.position)
                }
            }
        } finally {
            if (dragging && !terminatedNormally) {
                onDragCancel()
            }
        }
    }
}

@Composable
private fun GridHomeAppCell(
    app: InstalledApp,
    iconSize: Dp,
    cellWidth: Dp,
    cellHeight: Dp,
    col: Float,
    row: Float,
    cellWidthPx: Float,
    cellHeightPx: Float,
    showLabels: Boolean = true,
    cellPaddingDp: Dp = 4.dp,
    iconLabelGapDp: Dp = 4.dp,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    arranging: Boolean,
    touchTracker: HomeTouchClaimTracker,
    modifier: Modifier = Modifier,
    onTapApp: () -> Unit,
    onLongPressSelect: () -> Unit,
    onStartDrag: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var originInRoot by remember { mutableStateOf(Offset.Zero) }
    var cellCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val currentArranging by rememberUpdatedState(arranging)
    val currentIsSelected by rememberUpdatedState(isSelected)
    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)
    val currentOnTapApp by rememberUpdatedState(onTapApp)
    val currentOnLongPressSelect by rememberUpdatedState(onLongPressSelect)
    val currentOnStartDrag by rememberUpdatedState(onStartDrag)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    fun toRootPos(localOffset: Offset): Offset =
        cellCoords?.let { if (it.isAttached) it.localToRoot(localOffset) else null }
            ?: (originInRoot + localOffset)

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    (col * cellWidthPx).roundToInt(),
                    (row * cellHeightPx).roundToInt()
                )
            }
            .size(cellWidth, cellHeight)
            .onGloballyPositioned {
                cellCoords = it
                originInRoot = it.positionInRoot()
            }
            .claimHomeTouch(touchTracker)
            .pointerInput(app.packageName) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    touchTracker.claimedPointerId = down.id
                    val immediateDragAllowed = currentArranging || (currentIsSelectionMode && currentIsSelected)
                    val startTime = System.currentTimeMillis()
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    val touchSlop = viewConfiguration.touchSlop
                    var totalDx = 0f
                    var totalDy = 0f
                    var movedBeforeLongPress = false
                    val dragOnMove = immediateDragAllowed
                    var longPressArmed = false
                    var dragging = false
                    var finishedCleanly = false

                    try {
                        while (true) {
                            val event = if (!longPressArmed && !dragOnMove && !movedBeforeLongPress) {
                                val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                if (timed == null) {
                                    longPressArmed = true
                                    totalDx = 0f
                                    totalDy = 0f
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    currentOnLongPressSelect()
                                    continue
                                }
                                timed
                            } else {
                                awaitPointerEvent()
                            }

                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                finishedCleanly = true
                                if (dragging) {
                                    currentOnDragEnd()
                                } else if (longPressArmed) {
                                    change?.consume()
                                } else if (!movedBeforeLongPress) {
                                    change?.consume()
                                    currentOnTapApp()
                                }
                                break
                            }

                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y

                            if (!longPressArmed && !dragOnMove) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    movedBeforeLongPress = true
                                    finishedCleanly = true
                                    break
                                }
                            } else if (!dragging) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    dragging = true
                                    change.consume()
                                    currentOnStartDrag(toRootPos(change.position))
                                }
                            } else {
                                change.consume()
                                currentOnDragMove(toRootPos(change.position))
                            }
                        }
                    } finally {
                        if (dragging && !finishedCleanly) {
                            currentOnDragCancel()
                        }
                    }
                }
            }
            .padding(cellPaddingDp)
            .semantics { contentDescription = app.label },
        contentAlignment = Alignment.Center
    ) {
        val labelSpec = LocalAdaptiveLabelSpec.current
        val labelAllowance = if (showLabels) (labelSpec.fontSizeSp + 16).dp else 10.dp
        val maxFittingIcon = minOf(cellWidth - 10.dp, cellHeight - labelAllowance).coerceAtLeast(20.dp)
        val displayIconSize = minOf(iconSize, maxFittingIcon)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(displayIconSize),
                contentAlignment = Alignment.Center
            ) {
                AppIconImage(
                    drawable = app.icon,
                    contentDescription = app.label,
                    size = displayIconSize,
                    cacheKey = app.packageName,
                    isWorkApp = app.isWorkProfile
                )
                if (isSelected) {
                    HomeSelectionBadge(modifier = Modifier.align(Alignment.TopEnd))
                }
            }
            if (showLabels) {
                Spacer(modifier = Modifier.height(iconLabelGapDp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = labelSpec.fontSizeSp.sp,
                        shadow = labelSpec.shadow
                    ),
                    color = labelSpec.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.zIndex(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GridHomeFolderCell(
    folder: HomeFolderItem,
    apps: List<InstalledApp>,
    iconSize: Dp = 60.dp,
    cellWidth: Dp,
    cellHeight: Dp,
    col: Float,
    row: Float,
    cellWidthPx: Float,
    cellHeightPx: Float,
    gridCols: Int = HOME_GRID_COLS,
    gridRows: Int = HOME_GRID_ROWS,
    closedFolderScale: Int = 1,
    showLabels: Boolean = true,
    isDropTargetHovered: Boolean,
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    arranging: Boolean,
    touchTracker: HomeTouchClaimTracker,
    modifier: Modifier = Modifier,
    onCoordsChanged: (LayoutCoordinates) -> Unit,
    onOpenFolder: () -> Unit,
    onLongClickFolder: () -> Unit,
    onLaunchDirectApp: (InstalledApp) -> Unit,
    onSelectDirectApp: (InstalledApp) -> Unit,
    onStartDragFolder: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var originInRoot by remember { mutableStateOf(Offset.Zero) }
    var folderBoxCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val currentArranging by rememberUpdatedState(arranging)
    val currentOnOpenFolder by rememberUpdatedState(onOpenFolder)
    val currentOnLongClickFolder by rememberUpdatedState(onLongClickFolder)
    val currentOnStartDragFolder by rememberUpdatedState(onStartDragFolder)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    val effectiveScale = maxOf(
        closedFolderScale.coerceIn(1, 3),
        if (folder.style == HomeFolderStyle.LARGE) 2 else 1
    )
    val spanCols = effectiveScale.coerceIn(1, gridCols.coerceAtLeast(1))
    val spanRows = effectiveScale.coerceIn(1, gridRows.coerceAtLeast(1))
    val isExpandedClosedFolder = effectiveScale >= 2
    val displayWidth = cellWidth * spanCols
    val displayHeight = cellHeight * spanRows
    val previewGridDim = if (effectiveScale >= 3) 3 else if (isExpandedClosedFolder) 2 else 2
    val maxPreviewCount = previewGridDim * previewGridDim
    val hasOverflow = apps.size > maxPreviewCount
    val directCount = if (hasOverflow) maxPreviewCount - 1 else maxPreviewCount
    val overflowApps = if (hasOverflow) apps.drop(directCount) else emptyList()

    fun boxToRoot(localOffset: Offset): Offset =
        folderBoxCoords?.let { if (it.isAttached) it.localToRoot(localOffset) else null }
            ?: (originInRoot + localOffset)

    Column(
        modifier = modifier
            .offset {
                IntOffset(
                    (col * cellWidthPx).roundToInt(),
                    (row * cellHeightPx).roundToInt()
                )
            }
            .size(displayWidth, displayHeight)
            .onGloballyPositioned { coords ->
                originInRoot = coords.positionInRoot()
                onCoordsChanged(coords)
            }
            .claimHomeTouch(touchTracker)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val boxModifier = if (isExpandedClosedFolder) {
            Modifier
                .fillMaxWidth()
                .weight(1f)
        } else {
            Modifier.size(minOf(iconSize, (cellWidth - 8.dp).coerceAtLeast(24.dp)))
        }
        Surface(
            shape = RoundedCornerShape(if (isExpandedClosedFolder) 18.dp else 14.dp),
            color = if (isDropTargetHovered) AccentWhite.copy(alpha = 0.25f) else resolveComponentContainerColor(),
            border = null,
            modifier = boxModifier
                .onGloballyPositioned { folderBoxCoords = it }
                .pointerInput(folder.id) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        touchTracker.claimedPointerId = down.id
                        val startTime = System.currentTimeMillis()
                        val longPressMs = viewConfiguration.longPressTimeoutMillis
                        val touchSlop = viewConfiguration.touchSlop
                        var totalDx = 0f
                        var totalDy = 0f
                        var movedBeforeLongPress = false
                        var longPressArmed = currentArranging
                        var dragging = false
                        var finishedCleanly = false

                        try {
                            while (true) {
                                val event = if (!longPressArmed && !movedBeforeLongPress) {
                                    val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                    val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                    if (timed == null) {
                                        longPressArmed = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        continue
                                    }
                                    timed
                                } else {
                                    awaitPointerEvent()
                                }

                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) {
                                    finishedCleanly = true
                                    if (dragging) {
                                        currentOnDragEnd()
                                    } else if (longPressArmed) {
                                        change?.consume()
                                        if (!movedBeforeLongPress) {
                                            currentOnLongClickFolder()
                                        }
                                    } else if (!movedBeforeLongPress) {
                                        change?.consume()
                                        currentOnOpenFolder()
                                    }
                                    break
                                }

                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y

                                if (!longPressArmed) {
                                    if (hypot(totalDx, totalDy) > touchSlop) {
                                        movedBeforeLongPress = true
                                        finishedCleanly = true
                                        break
                                    }
                                } else if (!dragging) {
                                    if (hypot(totalDx, totalDy) > touchSlop) {
                                        dragging = true
                                        change.consume()
                                        currentOnStartDragFolder(boxToRoot(change.position))
                                    }
                                } else {
                                    change.consume()
                                    currentOnDragMove(boxToRoot(change.position))
                                }
                            }
                        } finally {
                            if (dragging && !finishedCleanly) {
                                currentOnDragCancel()
                            }
                        }
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isExpandedClosedFolder) 8.dp else 5.dp),
                verticalArrangement = Arrangement.spacedBy(if (isExpandedClosedFolder) 6.dp else 3.dp)
            ) {
                for (r in 0 until previewGridDim) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(if (isExpandedClosedFolder) 6.dp else 3.dp)
                    ) {
                        for (c in 0 until previewGridDim) {
                            val idx = r * previewGridDim + c
                            val isLast = (r == previewGridDim - 1 && c == previewGridDim - 1)
                            if (isLast && overflowApps.isNotEmpty()) {
                                Surface(
                                    onClick = onOpenFolder,
                                    shape = RoundedCornerShape(5.dp),
                                    color = SurfaceElevated.copy(alpha = 0.7f),
                                    border = null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "+${overflowApps.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AccentWhite
                                        )
                                    }
                                }
                            } else if (idx < directCount) {
                                val slotApp = apps.getOrNull(idx)
                                if (slotApp != null) {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .combinedClickable(
                                                onClick = {
                                                    if (isExpandedClosedFolder && !arranging && !isSelectionMode) {
                                                        onLaunchDirectApp(slotApp)
                                                    } else {
                                                        onOpenFolder()
                                                    }
                                                },
                                                onLongClick = { onSelectDirectApp(slotApp) }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIconImage(
                                            drawable = slotApp.icon,
                                            contentDescription = slotApp.label,
                                            size = maxWidth,
                                            cacheKey = slotApp.packageName,
                                            isWorkApp = slotApp.isWorkProfile
                                        )
                                        if (isSelectionMode && slotApp.packageName in selectedPackages) {
                                            HomeSelectionBadge(modifier = Modifier.align(Alignment.TopEnd))
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }
        }
        if (showLabels) {
            val folderLabelSpec = LocalAdaptiveLabelSpec.current
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = folderLabelSpec.fontSizeSp.sp,
                    shadow = folderLabelSpec.shadow
                ),
                color = if (isDropTargetHovered) AccentWhite else folderLabelSpec.textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .zIndex(1f)
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { currentOnOpenFolder() },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnLongClickFolder()
                        }
                    )
                    .padding(horizontal = 2.dp, vertical = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpenedHomeFolderOverlay(
    folder: HomeFolderItem,
    apps: List<InstalledApp>,
    iconSize: Dp,
    showLabels: Boolean = true,
    isMinimalMode: Boolean = false,
    isMinimalTwoColumns: Boolean = false,
    openFolderOpacityPercent: Int = 78,
    hoveredSlotIndex: Int? = null,
    draggedPackageName: String? = null,
    onSlotBoundsChanged: (Int, Rect) -> Unit = { _, _ -> },
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    hiddenForDrag: Boolean,
    onCardBoundsChanged: (Rect) -> Unit,
    onDismiss: () -> Unit,
    onToggleMinimalMode: () -> Unit = {},
    onSetMinimalTwoColumns: (Boolean) -> Unit = {},
    onOpacityChange: (Int) -> Unit = {},
    onAddAppsToFolder: () -> Unit = {},
    onLongClickTitle: () -> Unit = {},
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStartApp: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)
    val currentOnTapApp by rememberUpdatedState(onTapApp)
    val currentOnSelectApp by rememberUpdatedState(onSelectApp)
    val currentOnDragStartApp by rememberUpdatedState(onDragStartApp)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    var showOpacitySlider by remember { mutableStateOf(false) }
    val enterAnim = remember { Animatable(0f) }
    LaunchedEffect(folder.id) {
        enterAnim.animateTo(1f, tween(durationMillis = 210))
    }
    val dismissAnimated: () -> Unit = {
        scope.launch {
            enterAnim.animateTo(0f, tween(durationMillis = 160))
            onDismiss()
        }
    }

    val isDarkTheme = LocalLauncherIsDark.current
    val animValue = enterAnim.value.coerceIn(0f, 1f)
    val overlayAlpha = (openFolderOpacityPercent.coerceIn(0, 100) / 100f) * animValue
    val backdropColor = when {
        hiddenForDrag -> Color.Transparent
        isDarkTheme -> Color.Black.copy(alpha = overlayAlpha)
        else -> Color(0xFFF5F5F7).copy(alpha = overlayAlpha)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(if (hiddenForDrag) 0f else animValue)
            .background(backdropColor)
            .systemBarsPadding()
            .then(
                if (hiddenForDrag) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = dismissAnimated
                    )
                }
            )
            .padding(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = if (isSelectionMode && !hiddenForDrag) 96.dp else 28.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 0.90f + 0.10f * animValue
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin.Center
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.45f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FolderAddAppsButton(onClick = onAddAppsToFolder)
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongClickTitle()
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onToggleMinimalMode,
                        shape = CircleShape,
                        color = if (isMinimalMode) AccentWhite else SurfaceElevated.copy(alpha = 0.85f),
                        border = null
                    ) {
                        Text(
                            text = "Minimal",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMinimalMode) PureBlack else TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    if (isMinimalMode) {
                        Surface(
                            onClick = { onSetMinimalTwoColumns(!isMinimalTwoColumns) },
                            shape = CircleShape,
                            color = SurfaceElevated.copy(alpha = 0.85f),
                            border = null
                        ) {
                            Text(
                                text = if (isMinimalTwoColumns) "2 Col" else "1 Col",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = { showOpacitySlider = !showOpacitySlider },
                        shape = CircleShape,
                        color = if (showOpacitySlider) AccentWhite else SurfaceElevated.copy(alpha = 0.85f),
                        border = null,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Background Opacity",
                                tint = if (showOpacitySlider) PureBlack else AccentWhite,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            if (showOpacitySlider) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = resolveComponentContainerColor(alphaBoost = 0.1f),
                    border = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Wallpaper Dimming Opacity", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${openFolderOpacityPercent.coerceIn(0, 95)}%", style = MaterialTheme.typography.labelSmall, color = AccentWhite)
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .combinedClickable(
                                            onClick = {
                                                android.widget.Toast.makeText(
                                                    context,
                                                    "Long-press reset icon to reset opacity",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onOpacityChange(78)
                                            }
                                        )
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "Reset opacity",
                                        tint = AccentWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Slider(
                            value = openFolderOpacityPercent.coerceIn(0, 95).toFloat(),
                            onValueChange = { onOpacityChange(it.roundToInt().coerceIn(0, 95)) },
                            valueRange = 0f..95f,
                            steps = 94,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentWhite,
                                activeTrackColor = AccentWhite,
                                inactiveTrackColor = HairlineBorder
                            )
                        )
                    }
                }
            }

            // Immersive palm-reachable zone
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1.30f)
                    .fillMaxWidth()
                    .onGloballyPositioned { onCardBoundsChanged(it.boundsInRoot()) }
            ) {
                val columns = if (isMinimalMode) {
                    if (isMinimalTwoColumns) 2 else 1
                } else {
                    4
                }
                val cellWidthDp = maxWidth / columns
                val overlayIconSize = minOf(
                    iconSize,
                    (cellWidthDp - 8.dp).coerceAtLeast(20.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isMinimalMode) 10.dp else 18.dp, Alignment.Top)
                ) {
                    val rowsChunked = apps.chunked(columns)
                    items(rowsChunked.size) { rowIdx ->
                        val rowApps = rowsChunked[rowIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (i in 0 until columns) {
                                val app = rowApps.getOrNull(i)
                                val slotIdx = rowIdx * columns + i
                                if (app != null) {
                                    var originInRoot by remember { mutableStateOf(Offset.Zero) }
                                    val isSelected = app.packageName in selectedPackages
                                    val isHoveredTarget = hoveredSlotIndex == slotIdx && draggedPackageName != app.packageName
                                    val currentAppSelected by rememberUpdatedState(isSelected)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .onGloballyPositioned { coords ->
                                                originInRoot = coords.positionInRoot()
                                                onSlotBoundsChanged(slotIdx, coords.boundsInRoot())
                                            }
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isHoveredTarget) AccentWhite.copy(alpha = 0.22f)
                                                else Color.Transparent
                                            )
                                            .alpha(if (draggedPackageName == app.packageName) 0.35f else 1f)
                                            .pointerInput(app.packageName) {
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    val immediateDragAllowed = currentIsSelectionMode && currentAppSelected

                                                    val startTime = System.currentTimeMillis()
                                                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                                                    val touchSlop = viewConfiguration.touchSlop
                                                    var totalDx = 0f
                                                    var totalDy = 0f
                                                    var movedBeforeLongPress = false
                                                    var longPressArmed = immediateDragAllowed
                                                    var dragging = false
                                                    var finishedCleanly = false

                                                    try {
                                                        while (true) {
                                                            val event = if (!longPressArmed && !movedBeforeLongPress) {
                                                                val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                                                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                                                if (timed == null) {
                                                                    longPressArmed = true
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    currentOnSelectApp(app)
                                                                    continue
                                                                }
                                                                timed
                                                            } else {
                                                                awaitPointerEvent()
                                                            }

                                                            val change = event.changes.firstOrNull { it.id == down.id }
                                                            if (change == null || !change.pressed) {
                                                                finishedCleanly = true
                                                                if (dragging) {
                                                                    currentOnDragEnd()
                                                                } else if (longPressArmed) {
                                                                    change?.consume()
                                                                } else if (!movedBeforeLongPress) {
                                                                    change?.consume()
                                                                    currentOnTapApp(app)
                                                                }
                                                                break
                                                            }

                                                            val delta = change.positionChange()
                                                            totalDx += delta.x
                                                            totalDy += delta.y

                                                            if (!longPressArmed) {
                                                                if (hypot(totalDx, totalDy) > touchSlop) {
                                                                    movedBeforeLongPress = true
                                                                    finishedCleanly = true
                                                                    break
                                                                }
                                                            } else if (!dragging) {
                                                                if (hypot(totalDx, totalDy) > touchSlop) {
                                                                    dragging = true
                                                                    change.consume()
                                                                    currentOnDragStartApp(app, originInRoot + change.position)
                                                                }
                                                            } else {
                                                                change.consume()
                                                                currentOnDragMove(originInRoot + change.position)
                                                            }
                                                        }
                                                    } finally {
                                                        if (dragging && !finishedCleanly) {
                                                            currentOnDragCancel()
                                                        }
                                                    }
                                                }
                                            }
                                            .padding(vertical = if (isMinimalMode) 10.dp else 6.dp, horizontal = 6.dp)
                                            .semantics { contentDescription = app.label },
                                        horizontalAlignment = if (isMinimalMode) Alignment.Start else Alignment.CenterHorizontally
                                    ) {
                                        val folderLabelSpec = LocalAdaptiveLabelSpec.current
                                        val folderLabelColor = if (isDarkTheme) Color(0xFFF4F4F5) else Color(0xFF111111)
                                        if (isMinimalMode) {
                                            Text(
                                                text = app.label,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Normal
                                                ),
                                                color = if (isSelected) AccentWhite else folderLabelColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.size(overlayIconSize),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AppIconImage(
                                                    drawable = app.icon,
                                                    contentDescription = app.label,
                                                    size = overlayIconSize,
                                                    cacheKey = app.packageName,
                                                    isWorkApp = app.isWorkProfile
                                                )
                                                if (isSelected) {
                                                    HomeSelectionBadge(modifier = Modifier.align(Alignment.TopEnd))
                                                }
                                            }
                                            if (showLabels) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = app.label,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontSize = folderLabelSpec.fontSizeSp.sp,
                                                        fontWeight = FontWeight.Medium
                                                    ),
                                                    color = folderLabelColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.zIndex(1f)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockAppTile(
    app: InstalledApp,
    iconSize: Dp,
    slotIndex: Int,
    isDragged: Boolean,
    showLabels: Boolean = false,
    isEditMode: Boolean = false,
    modifier: Modifier = Modifier,
    onBoundsChanged: (Rect) -> Unit,
    onTap: () -> Unit,
    onLongPressMenu: (Rect) -> Unit,
    onStartDrag: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val labelSpec = LocalAdaptiveLabelSpec.current
    var originInRoot by remember { mutableStateOf(Offset.Zero) }
    var tileCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var tileBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    val currentIsEditMode by rememberUpdatedState(isEditMode)
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongPressMenu by rememberUpdatedState(onLongPressMenu)
    val currentOnStartDrag by rememberUpdatedState(onStartDrag)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    fun toRootPos(localOffset: Offset): Offset =
        tileCoords?.let { if (it.isAttached) it.localToRoot(localOffset) else null }
            ?: (originInRoot + localOffset)

    Box(
        modifier = modifier
            .alpha(if (isDragged) 0f else 1f)
            .onGloballyPositioned { coords ->
                tileCoords = coords
                originInRoot = coords.positionInRoot()
                tileBoundsInRoot = coords.boundsInRoot()
                onBoundsChanged(tileBoundsInRoot)
            }
            .pointerInput(app.packageName) {
                detectTapLongPressOrDrag(
                    immediateDrag = { currentIsEditMode },
                    onTap = { currentOnTap() },
                    onLongPressArmed = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLongPressRelease = { currentOnLongPressMenu(tileBoundsInRoot) },
                    onDragStart = { localPos ->
                        currentOnStartDrag(toRootPos(localPos))
                    },
                    onDrag = { localPos ->
                        currentOnDragMove(toRootPos(localPos))
                    },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragCancel() }
                )
            }
            .padding(4.dp)
            .semantics { contentDescription = app.label },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(iconSize),
                contentAlignment = Alignment.Center
            ) {
                AppIconImage(
                    drawable = app.icon,
                    contentDescription = app.label,
                    size = iconSize,
                    cacheKey = app.packageName,
                    isWorkApp = app.isWorkProfile
                )
            }
            if (showLabels) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = labelSpec.fontSizeSp.sp,
                        shadow = labelSpec.shadow
                    ),
                    color = labelSpec.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.zIndex(1f)
                )
            }
        }
    }
}

private fun dockGapWidth(cols: Int, gapDp: Float): Float =
    (cols - 1).coerceAtLeast(0) * gapDp

@Composable
private fun HomeSelectionBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = AccentWhite,
        border = null,
        modifier = modifier.size(18.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Selected",
                tint = PureBlack,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun HomeSelectionActionButton(
    icon: ImageVector,
    label: String,
    tint: Color = Color.Unspecified,
    onClick: () -> Unit
) {
    val effectiveTint = if (tint == Color.Unspecified) TextPrimary else tint
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = effectiveTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}

private enum class WidgetResizeEdge {
    LEFT, RIGHT, TOP, BOTTOM
}

@Composable
private fun FreeGridHomeWidgetCell(
    widget: HomeWidgetItem,
    appWidgetHost: AppWidgetHost,
    cellWidth: Dp,
    cellHeight: Dp,
    cellWidthPx: Float,
    cellHeightPx: Float,
    gridCols: Int,
    gridRows: Int,
    stackedWidgets: List<HomeWidgetItem> = listOf(widget),
    nowPlayingState: NowPlayingState = NowPlayingState(),
    onNowPlayingClick: () -> Unit = {},
    onNowPlayingPlayPause: () -> Unit = {},
    onNowPlayingNext: () -> Unit = {},
    isSelected: Boolean,
    editing: Boolean,
    arranging: Boolean,
    touchTracker: HomeTouchClaimTracker,
    modifier: Modifier = Modifier,
    onSelectForResize: () -> Unit,
    onFinishResize: () -> Unit,
    onCommitResize: (col: Int, row: Int, colSpan: Int, rowSpan: Int) -> Unit,
    onOpenOptions: () -> Unit,
    onBindPlaceholder: () -> Unit = {},
    onRemove: () -> Unit,
    onStartDrag: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val orderedStack = remember(stackedWidgets, widget) {
        stackedWidgets.sortedBy { it.stackOrder }.ifEmpty { listOf(widget) }
    }
    val hasValidContent = remember(orderedStack) {
        orderedStack.any { item ->
            item.isBuiltInClockNowPlaying ||
                item.isPlaceholder ||
                AppWidgetManager.getInstance(context).getAppWidgetInfo(item.appWidgetId) != null
        }
    }
    if (!hasValidContent) return

    val clamped = widget.clampedForGrid(cols = gridCols, rows = gridRows)
    var originInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragBoxCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var draftLeftPx by remember(clamped) { mutableFloatStateOf(0f) }
    var draftRightPx by remember(clamped) { mutableFloatStateOf(0f) }
    var draftTopPx by remember(clamped) { mutableFloatStateOf(0f) }
    var draftBottomPx by remember(clamped) { mutableFloatStateOf(0f) }
    var ignoreNextUpAfterLongPress by remember(widget.appWidgetId) { mutableStateOf(false) }

    val previewMinCol = (clamped.col + (draftLeftPx / cellWidthPx).roundToInt())
        .coerceIn(0, clamped.col + clamped.colSpan - 1)
    val previewMaxCol = (clamped.col + clamped.colSpan + (draftRightPx / cellWidthPx).roundToInt())
        .coerceIn(previewMinCol + 1, gridCols)
    val previewMinRow = (clamped.row + (draftTopPx / cellHeightPx).roundToInt())
        .coerceIn(0, clamped.row + clamped.rowSpan - 1)
    val previewMaxRow = (clamped.row + clamped.rowSpan + (draftBottomPx / cellHeightPx).roundToInt())
        .coerceIn(previewMinRow + 1, gridRows)

    val displayCol = if (isSelected) previewMinCol else clamped.col
    val displayRow = if (isSelected) previewMinRow else clamped.row
    val displayColSpan = if (isSelected) (previewMaxCol - previewMinCol) else clamped.colSpan
    val displayRowSpan = if (isSelected) (previewMaxRow - previewMinRow) else clamped.rowSpan

    val currentIsSelected by rememberUpdatedState(isSelected)
    val currentArranging by rememberUpdatedState(arranging)
    val currentEditing by rememberUpdatedState(editing)
    val currentOnSelectForResize by rememberUpdatedState(onSelectForResize)
    val currentOnOpenOptions by rememberUpdatedState(onOpenOptions)
    val currentOnStartDrag by rememberUpdatedState(onStartDrag)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val isWidgetEditLocked = editing || arranging || isSelected || ignoreNextUpAfterLongPress

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    (displayCol * cellWidthPx).roundToInt(),
                    (displayRow * cellHeightPx).roundToInt()
                )
            }
            .size(cellWidth * displayColSpan, cellHeight * displayRowSpan)
            .onGloballyPositioned { originInRoot = it.positionInRoot() }
            .claimHomeTouch(touchTracker)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .onGloballyPositioned { dragBoxCoords = it }
                .pointerInput(widget.appWidgetId) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        touchTracker.claimedPointerId = down.id
                        val startTime = System.currentTimeMillis()
                        val longPressMs = viewConfiguration.longPressTimeoutMillis
                        val touchSlop = viewConfiguration.touchSlop
                        var totalDx = 0f
                        var totalDy = 0f
                        var movedBeforeLongPress = false
                        var longPressArmed = currentArranging || currentEditing || currentIsSelected
                        var dragging = false
                        var finishedCleanly = false

                        try {
                            while (true) {
                                val event = if (!longPressArmed && !movedBeforeLongPress) {
                                    val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                    val timed = withTimeoutOrNull(remaining) {
                                        awaitPointerEvent(PointerEventPass.Initial)
                                    }
                                    if (timed == null) {
                                        longPressArmed = true
                                        ignoreNextUpAfterLongPress = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        currentOnSelectForResize()
                                        continue
                                    }
                                    timed
                                } else {
                                    awaitPointerEvent(PointerEventPass.Initial)
                                }

                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) {
                                    finishedCleanly = true
                                    if (dragging) {
                                        currentOnDragEnd()
                                    } else if (ignoreNextUpAfterLongPress) {
                                        change?.consume()
                                    } else if (longPressArmed && !movedBeforeLongPress && !currentArranging && !currentEditing) {
                                        change?.consume()
                                    } else if ((currentArranging || currentEditing) && !movedBeforeLongPress && !dragging) {
                                        change?.consume()
                                        currentOnOpenOptions()
                                    }
                                    ignoreNextUpAfterLongPress = false
                                    break
                                }

                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y

                                if (!longPressArmed) {
                                    if (hypot(totalDx, totalDy) > touchSlop) {
                                        movedBeforeLongPress = true
                                        finishedCleanly = true
                                        break
                                    }
                                } else if (!dragging) {
                                    if (hypot(totalDx, totalDy) > touchSlop) {
                                        dragging = true
                                        change.consume()
                                        currentOnStartDrag(
                                            dragBoxCoords?.localToRoot(change.position) ?: (originInRoot + change.position)
                                        )
                                    }
                                } else {
                                    change.consume()
                                    currentOnDragMove(
                                        dragBoxCoords?.localToRoot(change.position) ?: (originInRoot + change.position)
                                    )
                                }
                            }
                        } finally {
                            if (dragging && !finishedCleanly) {
                                currentOnDragCancel()
                            }
                        }
                    }
                }
        ) {
            val stackPagerState = rememberPagerState(pageCount = { orderedStack.size })
            Box(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = stackPagerState,
                    userScrollEnabled = orderedStack.size > 1 && !arranging && !editing,
                    modifier = Modifier.fillMaxSize()
                ) { pageIdx ->
                    val stackItem = orderedStack.getOrNull(pageIdx) ?: widget
                    val itemProviderInfo = remember(stackItem.appWidgetId, stackItem.isBuiltInClockNowPlaying, stackItem.isPlaceholder) {
                        if (stackItem.isPlaceholder || stackItem.isBuiltInClockNowPlaying) null
                        else AppWidgetManager.getInstance(context).getAppWidgetInfo(stackItem.appWidgetId)
                    }
                    when {
                        stackItem.isBuiltInClockNowPlaying -> {
                            ClockNowPlayingWidget(
                                nowPlaying = nowPlayingState,
                                isEditMode = isWidgetEditLocked,
                                onOpenClockClick = {
                                    runCatching {
                                        context.startActivity(
                                            android.content.Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).apply {
                                                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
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
                        stackItem.isPlaceholder -> {
                            Surface(
                                onClick = { if (!isWidgetEditLocked) onBindPlaceholder() else currentOnOpenOptions() },
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceDark.copy(alpha = 0.72f),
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
                                    Icon(
                                        imageVector = Icons.Outlined.Widgets,
                                        contentDescription = "Bind widget",
                                        tint = AccentWhite,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stackItem.placeholderLabel.ifBlank { "Tap to bind widget (${displayColSpan}x$displayRowSpan)" },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        itemProviderInfo != null -> {
                            AndroidView(
                                factory = { ctx ->
                                    EditModeWidgetShieldLayout(ctx).apply {
                                        blockChildTouches = isWidgetEditLocked
                                        val hostView = appWidgetHost.createView(ctx, stackItem.appWidgetId, itemProviderInfo).apply {
                                            setAppWidget(stackItem.appWidgetId, itemProviderInfo)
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
                                update = { shield ->
                                    shield.blockChildTouches = isWidgetEditLocked
                                    val hostView = shield.getChildAt(0) as? android.appwidget.AppWidgetHostView
                                    val wDp = (cellWidth.value * displayColSpan).roundToInt().coerceAtLeast(48)
                                    val hDp = (cellHeight.value * displayRowSpan).roundToInt().coerceAtLeast(48)
                                    runCatching {
                                        @Suppress("DEPRECATION")
                                        hostView?.updateAppWidgetSize(null, wDp, hDp, wDp, hDp)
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
            }
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AccentWhite.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            )

            // Four edge handles for snapping widget width and height directly on the grid.
            WidgetResizeEdge.entries.forEach { edge ->
                val alignment = when (edge) {
                    WidgetResizeEdge.LEFT -> Alignment.CenterStart
                    WidgetResizeEdge.RIGHT -> Alignment.CenterEnd
                    WidgetResizeEdge.TOP -> Alignment.TopCenter
                    WidgetResizeEdge.BOTTOM -> Alignment.BottomCenter
                }
                val isHorizontalEdge = edge == WidgetResizeEdge.TOP || edge == WidgetResizeEdge.BOTTOM
                Box(
                    modifier = Modifier
                        .align(alignment)
                        .size(if (isHorizontalEdge) 44.dp else 26.dp, if (isHorizontalEdge) 26.dp else 44.dp)
                        .pointerInput(widget.appWidgetId, edge, cellWidthPx, cellHeightPx) {
                            detectDragGestures(
                                onDrag = { change, amount ->
                                    change.consume()
                                    when (edge) {
                                        WidgetResizeEdge.LEFT -> draftLeftPx += amount.x
                                        WidgetResizeEdge.RIGHT -> draftRightPx += amount.x
                                        WidgetResizeEdge.TOP -> draftTopPx += amount.y
                                        WidgetResizeEdge.BOTTOM -> draftBottomPx += amount.y
                                    }
                                },
                                onDragEnd = {
                                    val cMin = (clamped.col + (draftLeftPx / cellWidthPx).roundToInt())
                                        .coerceIn(0, clamped.col + clamped.colSpan - 1)
                                    val cMax = (clamped.col + clamped.colSpan + (draftRightPx / cellWidthPx).roundToInt())
                                        .coerceIn(cMin + 1, gridCols)
                                    val rMin = (clamped.row + (draftTopPx / cellHeightPx).roundToInt())
                                        .coerceIn(0, clamped.row + clamped.rowSpan - 1)
                                    val rMax = (clamped.row + clamped.rowSpan + (draftBottomPx / cellHeightPx).roundToInt())
                                        .coerceIn(rMin + 1, gridRows)
                                    draftLeftPx = 0f
                                    draftRightPx = 0f
                                    draftTopPx = 0f
                                    draftBottomPx = 0f
                                    onCommitResize(cMin, rMin, cMax - cMin, rMax - rMin)
                                },
                                onDragCancel = {
                                    draftLeftPx = 0f
                                    draftRightPx = 0f
                                    draftTopPx = 0f
                                    draftBottomPx = 0f
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AccentWhite,
                        border = null,
                        modifier = Modifier.size(if (isHorizontalEdge) 22.dp else 8.dp, if (isHorizontalEdge) 8.dp else 22.dp)
                    ) {}
                }
            }

            // Compact inline widget controls when resizing/selected.
            Surface(
                shape = CircleShape,
                color = SurfaceDark.copy(alpha = 0.94f),
                border = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${displayColSpan}×${displayRowSpan}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Widget options",
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onOpenOptions)
                    )
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove widget",
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onRemove)
                    )
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Done resizing",
                        tint = AccentWhite,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onFinishResize)
                    )
                }
            }
        } else if (editing) {
            Surface(
                onClick = onRemove,
                shape = CircleShape,
                color = SurfaceDark,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Remove widget",
                    tint = AccentWhite,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeMenuRow(
    icon: ImageVector,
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
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
    }
}

@Composable
private fun DockPopupMenuOverlay(
    popupState: DockPopupMenuState,
    rootOriginInRoot: Offset,
    rootSizePx: Offset,
    selfPackageName: String,
    onDismiss: () -> Unit,
    onMoveToHome: () -> Unit,
    onRemoveFromDock: () -> Unit,
    onUninstall: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    val density = LocalDensity.current
    var measuredHeightPx by remember(popupState.app.packageName) { mutableFloatStateOf(0f) }

    val cardWidthDp = 224.dp
    val cardWidthPx = with(density) { cardWidthDp.toPx() }
    val estHeightPx = if (measuredHeightPx > 0f) measuredHeightPx else with(density) { 236.dp.toPx() }
    val marginPx = with(density) { 14.dp.toPx() }
    val gapPx = with(density) { 10.dp.toPx() }
    val maxWidthPx = rootSizePx.x.coerceAtLeast(cardWidthPx + marginPx * 2f)
    val maxHeightPx = rootSizePx.y.coerceAtLeast(estHeightPx + marginPx * 2f)

    val relLeft = popupState.anchorInRoot.left - rootOriginInRoot.x
    val relRight = popupState.anchorInRoot.right - rootOriginInRoot.x
    val relCenterX = (relLeft + relRight) / 2f
    val relTop = popupState.anchorInRoot.top - rootOriginInRoot.y
    val relBottom = popupState.anchorInRoot.bottom - rootOriginInRoot.y

    val cardX = (relCenterX - cardWidthPx / 2f)
        .coerceIn(marginPx, (maxWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx))
    val openAbove = relTop > estHeightPx + marginPx * 2f
    val cardY = if (openAbove) {
        (relTop - estHeightPx - gapPx).coerceAtLeast(marginPx)
    } else {
        (relBottom + gapPx).coerceAtMost((maxHeightPx - estHeightPx - marginPx).coerceAtLeast(marginPx))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceDark.copy(alpha = 0.96f),
            border = null,
            shadowElevation = 14.dp,
            modifier = Modifier
                .offset { IntOffset(cardX.roundToInt(), cardY.roundToInt()) }
                .width(cardWidthDp)
                .onGloballyPositioned { coords ->
                    val h = coords.size.height.toFloat()
                    if (h > 0f) measuredHeightPx = h
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconImage(
                        drawable = popupState.app.icon,
                        contentDescription = popupState.app.label,
                        size = 24.dp,
                        cacheKey = popupState.app.packageName
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = popupState.app.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(4.dp))

                DockPopupMenuRow(
                    icon = Icons.Outlined.Add,
                    label = "Move to Home",
                    onClick = onMoveToHome
                )
                DockPopupMenuRow(
                    icon = Icons.Outlined.Close,
                    label = "Remove from Dock",
                    onClick = onRemoveFromDock
                )
                if (!popupState.app.isSystemApp && popupState.app.packageName != selfPackageName) {
                    DockPopupMenuRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Uninstall",
                        onClick = onUninstall
                    )
                }
                DockPopupMenuRow(
                    icon = Icons.Outlined.Info,
                    label = "App info",
                    onClick = onOpenAppInfo
                )
            }
        }
    }
}

@Composable
private fun DockPopupMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun DockDropSlotIndicator(
    iconSize: Dp,
    previewApp: InstalledApp?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AccentWhite.copy(alpha = 0.26f),
            border = null,
            modifier = Modifier.size(iconSize + 6.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                if (previewApp != null) {
                    AppIconImage(
                        drawable = previewApp.icon,
                        contentDescription = previewApp.label,
                        size = (iconSize - 4.dp).coerceAtLeast(18.dp),
                        cacheKey = previewApp.packageName,
                        isWorkApp = previewApp.isWorkProfile,
                        modifier = Modifier.alpha(0.55f)
                    )
                }
            }
        }
    }
}

private class EditModeWidgetShieldLayout(context: Context) : FrameLayout(context) {
    var blockChildTouches: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                if (value) {
                    val now = android.os.SystemClock.uptimeMillis()
                    val cancelEvent = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
                    for (i in 0 until childCount) {
                        getChildAt(i)?.dispatchTouchEvent(cancelEvent)
                    }
                    cancelEvent.recycle()
                }
            }
        }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return blockChildTouches || super.onInterceptTouchEvent(ev)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (blockChildTouches) {
            return true
        }
        return super.dispatchTouchEvent(ev)
    }
}

@Composable
private fun HomeEditMiniPageWheel(
    uiState: LauncherUiState,
    pageCount: Int,
    currentPage: Int,
    mainPageIndex: Int,
    onSelectPage: (Int) -> Unit,
    onReorderPage: (Int, Int) -> Unit,
    onAddPage: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var draggedPageIdx by remember { mutableStateOf<Int?>(null) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    val itemBounds = remember { mutableStateMapOf<Int, Rect>() }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark.copy(alpha = 0.88f),
        border = null,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(pageCount, key = { it }) { pageIdx ->
                val isSelected = pageIdx == currentPage
                val isMain = pageIdx == mainPageIndex
                val isDraggingThis = draggedPageIdx == pageIdx
                val pageApps = uiState.appsForHomePage(pageIdx).take(12)
                val pageWidgets = uiState.homeWidgets.filter { it.pageIndex == pageIdx }
                val pageFolders = uiState.homeFolders.filter { it.pageIndex == pageIdx }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isDraggingThis -> AccentWhite.copy(alpha = 0.34f)
                        isSelected -> AccentWhite.copy(alpha = 0.20f)
                        else -> SurfaceElevated.copy(alpha = 0.72f)
                    },
                    border = null,
                    modifier = Modifier
                        .size(width = 46.dp, height = 64.dp)
                        .graphicsLayer {
                            val s = if (isDraggingThis || isSelected) 1.06f else 0.96f
                            scaleX = s
                            scaleY = s
                        }
                        .onGloballyPositioned { itemBounds[pageIdx] = it.boundsInRoot() }
                        .clickable { onSelectPage(pageIdx) }
                        .pointerInput(pageIdx, pageCount) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    draggedPageIdx = pageIdx
                                    dragAccumX = 0f
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragAccumX += amount.x
                                    val srcIdx = draggedPageIdx ?: return@detectDragGesturesAfterLongPress
                                    val stepPx = 54.dp.toPx()
                                    if (dragAccumX > stepPx && srcIdx < pageCount - 1) {
                                        onReorderPage(srcIdx, srcIdx + 1)
                                        draggedPageIdx = srcIdx + 1
                                        dragAccumX = 0f
                                    } else if (dragAccumX < -stepPx && srcIdx > 0) {
                                        onReorderPage(srcIdx, srcIdx - 1)
                                        draggedPageIdx = srcIdx - 1
                                        dragAccumX = 0f
                                    }
                                },
                                onDragEnd = {
                                    draggedPageIdx = null
                                    dragAccumX = 0f
                                },
                                onDragCancel = {
                                    draggedPageIdx = null
                                    dragAccumX = 0f
                                }
                            )
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (pageWidgets.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(AccentWhite.copy(alpha = 0.45f))
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val dotCount = (pageApps.size + pageFolders.size).coerceIn(0, 4)
                                repeat(dotCount) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(AccentWhite.copy(alpha = 0.55f))
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (isMain) {
                                Icon(
                                    imageVector = Icons.Filled.Home,
                                    contentDescription = "Main page",
                                    tint = AccentWhite,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                            Text(
                                text = "${pageIdx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (isSelected) AccentWhite else TextSecondary
                            )
                        }
                    }
                }
            }
            item(key = "add_mini_page") {
                Surface(
                    onClick = onAddPage,
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated.copy(alpha = 0.55f),
                    border = null,
                    modifier = Modifier.size(width = 42.dp, height = 64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add page",
                            tint = AccentWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeEditBottomGuiBar(
    onWallpaper: () -> Unit,
    onWidgets: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark.copy(alpha = 0.94f),
        border = null,
        modifier = modifier
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onWallpaper,
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Wallpaper,
                        contentDescription = "Wallpaper",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Wallpaper",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            TextButton(
                onClick = onWidgets,
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Widgets,
                        contentDescription = "Widgets and Shortcuts",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Widgets",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            TextButton(
                onClick = onSettings,
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Launcher Settings",
                        tint = AccentWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
