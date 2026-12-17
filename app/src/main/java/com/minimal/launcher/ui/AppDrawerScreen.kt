package com.minimal.launcher.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.DrawerFolderItem
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.PageIndicatorStyle
import com.minimal.launcher.data.TabRailAlignment
import com.minimal.launcher.data.WorkProfileDisplayMode
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.DragGhostPill
import com.minimal.launcher.ui.components.FolderAddAppsButton
import com.minimal.launcher.ui.components.FolderAddAppsDialog
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.LayoutModeIcon
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.LocalAdaptiveLabelSpec
import com.minimal.launcher.ui.theme.LocalComponentSurfaceConfig
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.rememberDrawerAdaptiveLabelSpec
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.resolveComponentBorder
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private class DrawerTouchTracker {
    var isChildHoldingOrDragging: Boolean = false
}

private val LocalDrawerTouchTracker = compositionLocalOf<DrawerTouchTracker?> { null }
private val LocalDrawerDraggingPackages = compositionLocalOf<Set<String>> { emptySet() }
private val LocalDrawerSelectedPackages = compositionLocalOf<Set<String>> { emptySet() }
private val LocalDrawerEditMode = compositionLocalOf { false }
private val LocalDrawerShowLabels = compositionLocalOf { true }
private val LocalDrawerPopupHandler = compositionLocalOf<((InstalledApp, Rect) -> Unit)?> { null }
private val LocalDrawerPopupDismiss = compositionLocalOf<(() -> Unit)?> { null }

private data class AppPopupMenuState(
    val app: InstalledApp,
    val anchorInRoot: Rect
)

private data class DrawerDragState(
    val leadApp: InstalledApp,
    val packagesToMove: Set<String>,
    val startInRoot: Offset,
    val pointerInRoot: Offset
)

private data class HvFolderDragState(
    val folder: DrawerFolderItem,
    val startInRoot: Offset,
    val pointerInRoot: Offset
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    uiState: LauncherUiState,
    selfPackageName: String,
    onBackHome: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenSettings: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onRenameCategory: (String, String) -> Unit = { _, _ -> },
    onMoveAppsToFolder: (Set<String>, String) -> Unit = { _, _ -> },
    onRemoveAppsFromFolder: (Set<String>) -> Unit = {},
    onCreateFolderWithApps: (String, Set<String>) -> Unit = { _, _ -> },
    onLaunchApp: (InstalledApp) -> Unit,
    onAssignCategory: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onPinAppsToHome: (Set<String>) -> Unit = {},
    onAddAppsToDock: (Set<String>) -> Unit = {},
    onRemoveDockApp: (String) -> Unit = {},
    onDragPinToHome: (String) -> Unit,
    onDropPinToHome: (Set<String>) -> Unit = { pkgs -> pkgs.firstOrNull()?.let(onDragPinToHome) },
    onHandoffDragToHome: (InstalledApp, Set<String>, Offset) -> Unit = { _, _, _ -> },
    onHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onCycleDrawerStyle: () -> Unit = {},
    onTabPageChanged: (Int, String) -> Unit = { _, _ -> },
    onCreateDrawerFolder: (String, Set<String>, String?) -> Unit = { _, _, _ -> },
    onRenameDrawerFolder: (String, String) -> Unit = { _, _ -> },
    onDeleteDrawerFolder: (String) -> Unit = {},
    onAddAppsToDrawerFolder: (String, Set<String>) -> Unit = { _, _ -> },
    onRemoveAppFromDrawerFolder: (String, String) -> Unit = { _, _ -> },
    onDeleteCategory: (String) -> Unit = {},
    onReorderCategoryApps: (String, String, Int) -> Unit = { _, _, _ -> },
    onReorderDrawerFolderApps: (String, String, Int) -> Unit = { _, _, _ -> },
    onConfirmWorkAutoGroup: () -> Unit = {},
    onRevertWorkAutoGroup: () -> Unit = {},
    onHideApps: (Set<String>) -> Unit = {},
    onUnhideApp: (String) -> Unit = {},
    onBatchUninstall: (Set<String>) -> Unit = {},
    onReorderHvItem: (String, Int) -> Unit = { _, _ -> },
    onReorderCategory: (String, Int) -> Unit = { _, _ -> },
    onReorderTabCategory: (String, Int) -> Unit = { _, _ -> },
    onRecentAppsBoundsChanged: (Rect) -> Unit = {},
    suppressRecentAppsForMorph: Boolean = false,
    onDrawerClosePullProgress: (Float) -> Unit = {},
    onDrawerClosePullEnd: (Boolean) -> Unit = {}
) {
    var isDrawerEditMode by remember { mutableStateOf(false) }
    var showCategoryFolderOrderDialog by remember { mutableStateOf(false) }
    var showBulkMoveDialog by remember { mutableStateOf(false) }
    var packagesPendingMoveDrawerFolder by remember { mutableStateOf<Set<String>?>(null) }
    var showEditModeHiddenAppsDialog by remember { mutableStateOf(false) }
    var activeHvFolderDrag by remember { mutableStateOf<HvFolderDragState?>(null) }
    var draggingCategoryId by remember { mutableStateOf<String?>(null) }
    var categoryDragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var selectedAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    var appPopupMenu by remember { mutableStateOf<AppPopupMenuState?>(null) }
    var selectedFolderForMenu by remember { mutableStateOf<AppCategory?>(null) }
    var folderToRename by remember { mutableStateOf<AppCategory?>(null) }
    val isHvLayout = uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID ||
        uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID
    val supportsSplitWorkTab = (isHvLayout && !uiState.workProfileInHvAsFolder) ||
        uiState.drawerStyle == AppDrawerStyle.MINIMAL
    val showHvWorkTabBar = supportsSplitWorkTab && uiState.workProfileApps.isNotEmpty()
    var selectedWorkTab by remember { mutableStateOf(showHvWorkTabBar && uiState.workFirstInHvMode) }
    LaunchedEffect(
        supportsSplitWorkTab,
        uiState.workFirstInHvMode,
        uiState.workProfileApps.isNotEmpty()
    ) {
        selectedWorkTab = showHvWorkTabBar && uiState.workFirstInHvMode
    }
    var openedDrawerFolderId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(
        uiState.drawerStyle,
        uiState.workProfileInHvAsFolder,
        uiState.workProfileApps.size
    ) {
        if (openedDrawerFolderId == "__work_profile_folder__" &&
            (!isHvLayout || !uiState.workProfileInHvAsFolder || uiState.workProfileApps.isEmpty())
        ) {
            openedDrawerFolderId = null
        }
    }
    var showCreateDrawerFolderDialog by remember { mutableStateOf(false) }
    var drawerFolderToRename by remember { mutableStateOf<DrawerFolderItem?>(null) }
    var drawerFolderPendingAddApps by remember { mutableStateOf<DrawerFolderItem?>(null) }
    var appPendingCategoryMove by remember { mutableStateOf<InstalledApp?>(null) }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var packagesPendingCreateFolder by remember { mutableStateOf<Set<String>?>(null) }
    var showCreateFolderOrTabDialog by remember { mutableStateOf(false) }
    var pendingCreatedTabName by remember { mutableStateOf<String?>(null) }
    var packagesPendingMoveFolder by remember { mutableStateOf<Set<String>?>(null) }
    var categoryPendingAddApps by remember { mutableStateOf<AppCategory?>(null) }

    var activeDrag by remember { mutableStateOf<DrawerDragState?>(null) }
    var rootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var rootSizePx by remember { mutableStateOf(Offset.Zero) }
    var drawerViewportBounds by remember { mutableStateOf(Rect.Zero) }
    var drawerInnerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val folderBounds = remember { mutableStateMapOf<String, Rect>() }
    val hvFolderBounds = remember { mutableStateMapOf<String, Rect>() }
    val hvAppBounds = remember { mutableStateMapOf<String, Rect>() }
    val hvSlotBounds = remember { mutableStateMapOf<String, Rect>() }
    val hvOrderedTokensState = remember { mutableStateOf<List<String>>(emptyList()) }
    val tabFolderBounds = remember { mutableStateMapOf<String, Rect>() }
    var openFolderCardBounds by remember { mutableStateOf<Rect?>(null) }
    val openFolderSlotBounds = remember { mutableStateMapOf<Int, Rect>() }
    var createFolderDropBounds by remember { mutableStateOf<Rect?>(null) }
    var looseDropBounds by remember { mutableStateOf<Rect?>(null) }
    var dockDropBounds by remember { mutableStateOf<Rect?>(null) }
    var homeDropBounds by remember { mutableStateOf<Rect?>(null) }
    val touchTracker = remember { DrawerTouchTracker() }

    var activeScrubCategory by remember { mutableStateOf<AppCategory?>(null) }
    var highlightedCategoryId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val drawerScope = rememberCoroutineScope()
    val drawerContext = LocalContext.current
    val density = LocalDensity.current
    val drawerHaptic = LocalHapticFeedback.current

    val zoomProgress by animateFloatAsState(
        targetValue = if ((isDrawerEditMode && uiState.expandedCategoryId == null && openedDrawerFolderId == null) || activeDrag != null) {
            1f
        } else {
            0f
        },
        animationSpec = tween(durationMillis = 200),
        label = "drawer_zoom_out"
    )
    val drawerScale = 1f - 0.16f * zoomProgress
    val drawerShiftYPx = with(density) { (18.dp * zoomProgress).toPx() }

    val tabGroups = remember(
        uiState.visibleApps,
        uiState.categories,
        uiState.assignments,
        uiState.folderSortMode,
        uiState.drawerStyle,
        uiState.tabCategoryOrder,
        uiState.hiddenPackages,
        uiState.workFirstInHvMode
    ) {
        if (uiState.drawerStyle == AppDrawerStyle.TAB) uiState.tabCategoryGroups() else emptyList()
    }
    val initialTabIndex = remember(
        uiState.rememberLastOpenTab,
        uiState.lastOpenTabId,
        uiState.lastOpenTabIndex,
        uiState.workFirstInHvMode,
        tabGroups
    ) {
        if (tabGroups.isEmpty()) {
            0
        } else if (uiState.workFirstInHvMode && tabGroups.firstOrNull()?.category?.id == "work") {
            0
        } else if (!uiState.rememberLastOpenTab) {
            0
        } else {
            val byId = uiState.lastOpenTabId?.let { targetId ->
                tabGroups.indexOfFirst { it.category.id == targetId }
            } ?: -1
            if (byId >= 0) byId else uiState.lastOpenTabIndex.coerceIn(0, tabGroups.lastIndex)
        }
    }
    val tabListStates = remember { mutableMapOf<String, LazyListState>() }
    val tabPagerState = rememberPagerState(
        initialPage = initialTabIndex,
        pageCount = { tabGroups.size.coerceAtLeast(1) }
    )
    var pendingTabCategoryId by remember { mutableStateOf<String?>(null) }
    var initializedRememberedTab by remember(uiState.drawerStyle, uiState.workFirstInHvMode) { mutableStateOf(false) }

    LaunchedEffect(tabGroups, pendingTabCategoryId, pendingCreatedTabName, uiState.rememberLastOpenTab, uiState.workFirstInHvMode) {
        val targetName = pendingCreatedTabName
        val targetId = pendingTabCategoryId
        if (targetName != null) {
            val idxByName = tabGroups.indexOfFirst {
                it.category.name.equals(targetName, ignoreCase = true)
            }
            if (idxByName >= 0) {
                tabPagerState.animateScrollToPage(idxByName)
                pendingCreatedTabName = null
            }
        } else if (targetId != null) {
            val targetIdx = tabGroups.indexOfFirst { it.category.id == targetId }
            if (targetIdx >= 0) {
                tabPagerState.scrollToPage(targetIdx)
            }
            pendingTabCategoryId = null
        } else if (!initializedRememberedTab && tabGroups.isNotEmpty()) {
            initializedRememberedTab = true
            val desiredIdx = if (uiState.workFirstInHvMode && tabGroups.firstOrNull()?.category?.id == "work") {
                0
            } else if (uiState.rememberLastOpenTab) {
                val byId = uiState.lastOpenTabId?.let { id ->
                    tabGroups.indexOfFirst { it.category.id == id }
                } ?: -1
                if (byId >= 0) byId else uiState.lastOpenTabIndex.coerceIn(0, tabGroups.lastIndex)
            } else {
                0
            }
            if (tabPagerState.currentPage != desiredIdx) {
                tabPagerState.scrollToPage(desiredIdx)
            }
        } else if (tabGroups.isNotEmpty() && tabPagerState.currentPage >= tabGroups.size) {
            tabPagerState.scrollToPage(tabGroups.lastIndex)
        }
    }
    LaunchedEffect(tabPagerState.settledPage, tabGroups, uiState.drawerStyle) {
        if (uiState.drawerStyle == AppDrawerStyle.TAB && tabGroups.isNotEmpty()) {
            val idx = tabPagerState.settledPage.coerceIn(0, tabGroups.lastIndex)
            onTabPageChanged(idx, tabGroups[idx].category.id)
        }
    }

    val openedCategory = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
        uiState.categories.firstOrNull { it.id == uiState.expandedCategoryId && it.id != "other" }
    } else {
        null
    }
    val activeDrawerFolder = uiState.resolveHvDrawerFolder(openedDrawerFolderId)
    val anyFolderOverlayOpen = openedCategory != null || openedDrawerFolderId != null
    val isSelectionMode = selectedPackages.isNotEmpty()
    val isHidingOpenFolderForDrag = anyFolderOverlayOpen && activeDrag?.let { drag ->
        val cardBounds = openFolderCardBounds
        cardBounds != null && !cardBounds.contains(drag.pointerInRoot)
    } == true

    val activeDropBounds = when (uiState.drawerStyle) {
        AppDrawerStyle.FOLDERS -> folderBounds
        AppDrawerStyle.TAB -> tabFolderBounds
        AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.HORIZONTAL_GRID -> hvFolderBounds
        AppDrawerStyle.MINIMAL -> emptyMap()
    }

    fun pointerToLocalDrawer(pointerInRoot: Offset): Offset? {
        if (drawerViewportBounds == Rect.Zero) return null
        val (cx, cy) = drawerViewportBounds.center
        val safeScale = drawerScale.coerceAtLeast(0.1f)
        val unscaledRoot = Offset(
            cx + (pointerInRoot.x - cx) / safeScale,
            cy + ((pointerInRoot.y - drawerShiftYPx) - cy) / safeScale
        )
        return unscaledRoot - drawerViewportBounds.topLeft
    }

    val hoveredFolderId: String? = activeDrag?.let { drag ->
        if (anyFolderOverlayOpen && !isHidingOpenFolderForDrag) {
            null
        } else {
            val localPoint = pointerToLocalDrawer(drag.pointerInRoot) ?: return@let null
            activeDropBounds.entries.firstOrNull { (fid, localRect) ->
                fid != "__work_profile_folder__" && localRect.contains(localPoint)
            }?.key
        }
    }
    val hoveredHvAppPackage: String? = activeDrag?.let { drag ->
        if (!isDrawerEditMode) {
            null
        } else if (uiState.drawerStyle != AppDrawerStyle.VERTICAL_GRID && uiState.drawerStyle != AppDrawerStyle.HORIZONTAL_GRID) {
            null
        } else if ((anyFolderOverlayOpen && !isHidingOpenFolderForDrag) || hoveredFolderId != null) {
            null
        } else {
            val localPoint = pointerToLocalDrawer(drag.pointerInRoot) ?: return@let null
            hvAppBounds.entries.firstOrNull { (pkg, localRect) ->
                val centerRx = localRect.width * 0.28f
                val centerRy = localRect.height * 0.28f
                pkg !in drag.packagesToMove &&
                    localRect.contains(localPoint) &&
                    abs(localPoint.x - localRect.center.x) <= centerRx &&
                    abs(localPoint.y - localRect.center.y) <= centerRy
            }?.key
        }
    }
    val hoveredHvReorderIndex: Int? = activeDrag?.let { drag ->
        if (!isDrawerEditMode || selectedWorkTab || isHidingOpenFolderForDrag) {
            null
        } else if (!isHvLayout || hoveredFolderId != null || hoveredHvAppPackage != null) {
            null
        } else if (hvSlotBounds.isEmpty() || openedDrawerFolderId != null) {
            null
        } else {
            val localPoint = pointerToLocalDrawer(drag.pointerInRoot) ?: return@let null
            val orderedTokens = hvOrderedTokensState.value.filterNot { it == "folder:__work_profile_folder__" }
            val nearestToken = orderedTokens
                .filter { tok -> tok in hvSlotBounds }
                .minByOrNull { tok ->
                    val rect = hvSlotBounds.getValue(tok)
                    val dx = rect.center.x - localPoint.x
                    val dy = rect.center.y - localPoint.y
                    dx * dx + dy * dy
                }
            nearestToken?.let { orderedTokens.indexOf(it) }?.takeIf { it >= 0 }
        }
    }
    val hoveredHvFolderReorderIndex: Int? = activeHvFolderDrag?.let { fDrag ->
        val localPoint = pointerToLocalDrawer(fDrag.pointerInRoot) ?: return@let null
        val orderedTokens = hvOrderedTokensState.value.filterNot { it == "folder:__work_profile_folder__" }
        val nearestToken = orderedTokens
            .filter { tok -> tok in hvSlotBounds }
            .minByOrNull { tok ->
                val rect = hvSlotBounds.getValue(tok)
                val dx = rect.center.x - localPoint.x
                val dy = rect.center.y - localPoint.y
                dx * dx + dy * dy
            }
        nearestToken?.let { orderedTokens.indexOf(it) }?.takeIf { it >= 0 }
    }
    val hoveredOpenFolderSlotIdx: Int? = if (anyFolderOverlayOpen && !isHidingOpenFolderForDrag) {
        activeDrag?.let { drag ->
            if (openFolderSlotBounds.isEmpty()) null
            else openFolderSlotBounds.entries.minByOrNull { (_, rect) ->
                val dx = rect.center.x - drag.pointerInRoot.x
                val dy = rect.center.y - drag.pointerInRoot.y
                dx * dx + dy * dy
            }?.key
        }
    } else {
        null
    }
    val hoveringCreateFolder: Boolean = activeDrag?.let {
        createFolderDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringLooseDrop: Boolean = activeDrag?.let {
        looseDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringDockDrop: Boolean = activeDrag?.let {
        dockDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringHomeDrop: Boolean = activeDrag?.let {
        homeDropBounds?.contains(it.pointerInRoot) == true
    } ?: false

    val currentOnHandoffDragToHome by rememberUpdatedState(onHandoffDragToHome)

    LaunchedEffect(activeDrag != null, hoveringHomeDrop, isDrawerEditMode) {
        if (isDrawerEditMode && activeDrag != null && hoveringHomeDrop) {
            delay(240L)
            val currentDrag = activeDrag ?: return@LaunchedEffect
            activeDrag = null
            selectedPackages = emptySet()
            appPopupMenu = null
            touchTracker.isChildHoldingOrDragging = false
            currentOnHandoffDragToHome(
                currentDrag.leadApp,
                currentDrag.packagesToMove,
                currentDrag.pointerInRoot
            )
        }
    }

    val finishDrawerDrag: () -> Unit = {
        val drag = activeDrag
        if (drag != null && isDrawerEditMode) {
            val targetFolder = hoveredFolderId
            val targetHvApp = hoveredHvAppPackage
            val targetHvIdx = hoveredHvReorderIndex
            when {
                anyFolderOverlayOpen && !isHidingOpenFolderForDrag && hoveredOpenFolderSlotIdx != null -> {
                    val slotIdx = hoveredOpenFolderSlotIdx
                    when {
                        openedDrawerFolderId != null && openedDrawerFolderId != "__work_profile_folder__" ->
                            onReorderDrawerFolderApps(openedDrawerFolderId!!, drag.leadApp.packageName, slotIdx)
                        openedCategory != null ->
                            onReorderCategoryApps(openedCategory.id, drag.leadApp.packageName, slotIdx)
                    }
                }
                hoveringHomeDrop -> {
                    onDropPinToHome(drag.packagesToMove)
                    selectedPackages = emptySet()
                    if (openedCategory != null) onToggleCategory(openedCategory.id)
                    openedDrawerFolderId = null
                }
                hoveringDockDrop -> {
                    onAddAppsToDock(drag.packagesToMove)
                    selectedPackages = emptySet()
                    if (openedCategory != null) onToggleCategory(openedCategory.id)
                    openedDrawerFolderId = null
                }
                uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID || uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID -> {
                    when {
                        targetFolder != null && targetFolder != "__work_profile_folder__" -> {
                            val sourceFolderId = openedDrawerFolderId
                            if (sourceFolderId != null && sourceFolderId != targetFolder && sourceFolderId != "__work_profile_folder__") {
                                drag.packagesToMove.forEach { onRemoveAppFromDrawerFolder(sourceFolderId, it) }
                            }
                            val personalPkgs = drag.packagesToMove.filter { pkg ->
                                uiState.workProfileApps.none { it.packageName == pkg }
                            }.toSet()
                            if (personalPkgs.isNotEmpty()) {
                                onAddAppsToDrawerFolder(targetFolder, personalPkgs)
                            }
                            if (sourceFolderId != null && sourceFolderId != targetFolder) {
                                openedDrawerFolderId = null
                            }
                            selectedPackages = emptySet()
                        }
                        targetHvApp != null &&
                            targetHvApp !in drag.packagesToMove &&
                            !selectedWorkTab &&
                            uiState.workProfileApps.none { it.packageName == targetHvApp } -> {
                            val sourceFolderId = openedDrawerFolderId
                            if (sourceFolderId != null && sourceFolderId != "__work_profile_folder__") {
                                drag.packagesToMove.forEach { onRemoveAppFromDrawerFolder(sourceFolderId, it) }
                            }
                            val personalPkgs = drag.packagesToMove.filter { pkg ->
                                uiState.workProfileApps.none { it.packageName == pkg }
                            }.toSet()
                            if (personalPkgs.isNotEmpty()) {
                                val existingNames = uiState.drawerFolders.map { it.name.lowercase() }.toSet()
                                var candidate = "Folder"
                                var index = 2
                                while (candidate.lowercase() in existingNames) {
                                    candidate = "Folder $index"
                                    index++
                                }
                                onCreateDrawerFolder(candidate, personalPkgs + targetHvApp, "app:$targetHvApp")
                            }
                            openedDrawerFolderId = null
                            selectedPackages = emptySet()
                        }
                        openedDrawerFolderId != null && openedDrawerFolderId != "__work_profile_folder__" && isHidingOpenFolderForDrag -> {
                            drag.packagesToMove.forEach { onRemoveAppFromDrawerFolder(openedDrawerFolderId!!, it) }
                            openedDrawerFolderId = null
                            selectedPackages = emptySet()
                        }
                        targetHvIdx != null && drag.packagesToMove.size == 1 -> {
                            onReorderHvItem("app:${drag.leadApp.packageName}", targetHvIdx)
                        }
                    }
                }
                targetFolder != null -> {
                    onMoveAppsToFolder(drag.packagesToMove, targetFolder)
                    selectedPackages = emptySet()
                    if (openedCategory != null && openedCategory.id != targetFolder) {
                        onToggleCategory(openedCategory.id)
                    }
                }
                hoveringCreateFolder -> {
                    packagesPendingCreateFolder = drag.packagesToMove
                    if (openedCategory != null) {
                        onToggleCategory(openedCategory.id)
                    }
                }
                hoveringLooseDrop -> {
                    onRemoveAppsFromFolder(drag.packagesToMove)
                    selectedPackages = emptySet()
                    if (openedCategory != null) {
                        onToggleCategory(openedCategory.id)
                    }
                }
            }
        }
        activeDrag = null
        touchTracker.isChildHoldingOrDragging = false
    }

    val finishHvFolderDrag: () -> Unit = {
        val fDrag = activeHvFolderDrag
        val targetIdx = hoveredHvFolderReorderIndex
        if (fDrag != null && isDrawerEditMode && targetIdx != null) {
            onReorderHvItem("folder:${fDrag.folder.id}", targetIdx)
        }
        activeHvFolderDrag = null
        touchTracker.isChildHoldingOrDragging = false
    }

    val exitEditAndGoHome: () -> Unit = {
        isDrawerEditMode = false
        selectedPackages = emptySet()
        appPopupMenu = null
        onBackHome()
    }

    val handleAppTap: (InstalledApp) -> Unit = { app ->
        if (isDrawerEditMode || isSelectionMode) {
            selectedPackages = if (app.packageName in selectedPackages) {
                selectedPackages - app.packageName
            } else {
                selectedPackages + app.packageName
            }
        } else {
            onLaunchApp(app)
        }
    }

    val handleSelectApp: (InstalledApp) -> Unit = { app ->
        appPopupMenu = null
        if (isDrawerEditMode) {
            selectedPackages = selectedPackages + app.packageName
        }
    }

    val handleStartDrag: (InstalledApp, Offset) -> Unit = { app, startRoot ->
        if (isDrawerEditMode) {
            appPopupMenu = null
            val pkgs = if (isSelectionMode && app.packageName in selectedPackages) {
                selectedPackages
            } else {
                setOf(app.packageName)
            }
            activeDrag = DrawerDragState(
                leadApp = app,
                packagesToMove = pkgs,
                startInRoot = startRoot,
                pointerInRoot = startRoot
            )
        }
    }

    BackHandler(enabled = appPopupMenu != null || openedCategory != null || openedDrawerFolderId != null || isSelectionMode || isDrawerEditMode) {
        if (appPopupMenu != null) {
            appPopupMenu = null
        } else if (openedCategory != null) {
            onToggleCategory(openedCategory.id)
        } else if (openedDrawerFolderId != null) {
            openedDrawerFolderId = null
        } else if (isSelectionMode) {
            selectedPackages = emptySet()
        } else if (isDrawerEditMode) {
            isDrawerEditMode = false
        }
    }

    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)
    val currentActiveDrag by rememberUpdatedState(activeDrag)
    val currentIsDrawerEditMode by rememberUpdatedState(isDrawerEditMode)
    val currentOnDrawerClosePullProgress by rememberUpdatedState(onDrawerClosePullProgress)
    val currentOnDrawerClosePullEnd by rememberUpdatedState(onDrawerClosePullEnd)

    val drawerCloseNestedScroll = remember {
        var accumulatedDown = 0f
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!touchTracker.isChildHoldingOrDragging &&
                    currentActiveDrag == null &&
                    !currentIsSelectionMode &&
                    !currentIsDrawerEditMode &&
                    source == NestedScrollSource.UserInput &&
                    available.y > 0f &&
                    consumed.y == 0f
                ) {
                    accumulatedDown += available.y
                    if (accumulatedDown > 120f) {
                        accumulatedDown = 0f
                        exitEditAndGoHome()
                    }
                } else if (available.y < 0f || consumed.y != 0f || touchTracker.isChildHoldingOrDragging) {
                    accumulatedDown = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                accumulatedDown = 0f
                return Velocity.Zero
            }
        }
    }

    val context = LocalContext.current
    val wallpaper = remember(uiState.wallpaperId) {
        LauncherWallpaper.fromId(uiState.wallpaperId)
    }

    val drawerLabelStyle = uiState.labelStyleForDrawer(uiState.drawerStyle)
    val drawerLabelSpec = rememberDrawerAdaptiveLabelSpec(
        style = drawerLabelStyle,
        backgroundSource = uiState.drawerBackgroundSource,
        backgroundColorArgb = uiState.drawerBackgroundColor,
        drawerImageRevision = uiState.drawerBackgroundImageRevision,
        homeWallpaperId = uiState.wallpaperId,
        homeWallpaperRevision = uiState.wallpaperRevision,
        filter = uiState.drawerBackgroundFilter,
        filterIntensityPercent = uiState.drawerFilterIntensityPercent,
        filterCustomColorArgb = uiState.drawerFilterCustomColor
    )
    val categoryAppsLabelStyle = uiState.categoryAppsLabelStyle
    val categoryAppsLabelSpec = rememberDrawerAdaptiveLabelSpec(
        style = categoryAppsLabelStyle,
        backgroundSource = uiState.drawerBackgroundSource,
        backgroundColorArgb = uiState.drawerBackgroundColor,
        drawerImageRevision = uiState.drawerBackgroundImageRevision,
        homeWallpaperId = uiState.wallpaperId,
        homeWallpaperRevision = uiState.wallpaperRevision,
        filter = uiState.drawerBackgroundFilter,
        filterIntensityPercent = uiState.drawerFilterIntensityPercent,
        filterCustomColorArgb = uiState.drawerFilterCustomColor
    )

    CompositionLocalProvider(
        LocalDrawerTouchTracker provides touchTracker,
        LocalDrawerDraggingPackages provides activeDrag?.packagesToMove.orEmpty(),
        LocalDrawerSelectedPackages provides selectedPackages,
        LocalDrawerEditMode provides isDrawerEditMode,
        LocalDrawerShowLabels provides drawerLabelStyle.showLabels,
        LocalAdaptiveLabelSpec provides drawerLabelSpec,
        LocalDrawerPopupHandler provides { app, anchorRect ->
            appPopupMenu = AppPopupMenuState(app = app, anchorInRoot = anchorRect)
        },
        LocalDrawerPopupDismiss provides {
            appPopupMenu = null
        }
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInRoot = coords.positionInRoot()
                rootSizePx = Offset(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
    ) {
        val openedDrawerFolder = uiState.resolveHvDrawerFolder(openedDrawerFolderId)
        val overlayOpen = (openedCategory != null || openedDrawerFolder != null) && !isHidingOpenFolderForDrag
        val blurBackground = overlayOpen && uiState.enableBlurBehindOverlays && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (blurBackground) Modifier.blur(22.dp, BlurredEdgeTreatment.Rectangle)
                    else Modifier
                )
        ) {
            val currentDrawerStyle by rememberUpdatedState(uiState.drawerStyle)
            val currentTabGroups by rememberUpdatedState(tabGroups)
            val currentQuery by rememberUpdatedState(uiState.searchQuery.trim())

            val zoomedCorner = (24f * zoomProgress).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        drawerViewportBounds = coords.boundsInRoot()
                    }
            ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = drawerScale
                        scaleY = drawerScale
                        translationY = drawerShiftYPx
                    }
                    .clip(RoundedCornerShape(zoomedCorner))
                    .then(
                        if (zoomProgress > 0.05f) {
                            Modifier.border(
                                1.dp,
                                AccentWhite.copy(alpha = 0.35f * zoomProgress),
                                RoundedCornerShape(zoomedCorner)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .onGloballyPositioned { coords ->
                        drawerInnerCoords = coords
                    }
            ) {
            // Initial-pass swipe-down detection so closing the drawer works reliably
            // without interrupting child drag-and-drop gestures.
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (blurBackground) 0f else 1f)
                    .systemBarsPadding()
                    .nestedScroll(drawerCloseNestedScroll)
                    .pointerInput(uiState.expandedCategoryId, isDrawerEditMode) {
                        val thresholdPx = 68.dp.toPx()
                        val fullTravelPx = 280.dp.toPx()
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            var totalDy = 0f
                            var totalDx = 0f
                            var pullingDrawerClose = false
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (pullingDrawerClose) {
                                        val shouldClose = totalDy > thresholdPx
                                        if (shouldClose) {
                                            isDrawerEditMode = false
                                            selectedPackages = emptySet()
                                            appPopupMenu = null
                                        }
                                        currentOnDrawerClosePullEnd(shouldClose)
                                    }
                                    break
                                }
                                if (touchTracker.isChildHoldingOrDragging ||
                                    currentActiveDrag != null ||
                                    currentIsSelectionMode ||
                                    currentIsDrawerEditMode
                                ) {
                                    if (pullingDrawerClose) {
                                        pullingDrawerClose = false
                                        currentOnDrawerClosePullEnd(false)
                                    }
                                    totalDy = 0f
                                    continue
                                }
                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                val atTop = if (currentQuery.isNotEmpty()) {
                                    listState.firstVisibleItemIndex == 0 &&
                                        listState.firstVisibleItemScrollOffset == 0
                                } else {
                                    when (currentDrawerStyle) {
                                        AppDrawerStyle.HORIZONTAL_GRID -> true
                                        AppDrawerStyle.TAB -> {
                                            val activeGroup = currentTabGroups.getOrNull(tabPagerState.currentPage)
                                            val activeState = activeGroup?.let { tabListStates[it.category.id] }
                                            activeState == null ||
                                                (activeState.firstVisibleItemIndex == 0 &&
                                                    activeState.firstVisibleItemScrollOffset == 0)
                                        }
                                        else -> listState.firstVisibleItemIndex == 0 &&
                                            listState.firstVisibleItemScrollOffset == 0
                                    }
                                }
                                if (atTop &&
                                    uiState.expandedCategoryId == null &&
                                    totalDy > 14f &&
                                    totalDy > abs(totalDx) * 1.15f
                                ) {
                                    pullingDrawerClose = true
                                    currentOnDrawerClosePullProgress((totalDy / fullTravelPx).coerceIn(0f, 1f))
                                } else if (pullingDrawerClose && totalDy <= 0f) {
                                    currentOnDrawerClosePullProgress(0f)
                                }
                            }
                        }
                    },
                color = Color.Transparent
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = uiState.spacingConfig.drawer.horizontalMarginDp.dp,
                        vertical = uiState.spacingConfig.drawer.verticalMarginDp.dp
                    )
            ) {
                val searchBar: @Composable () -> Unit = {
                    if (isSelectionMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedPackages = emptySet() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Cancel selection",
                                    tint = AccentWhite
                                )
                            }
                            Text(
                                text = "${selectedPackages.size} selected · Tap apps to add or drag to move",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = exitEditAndGoHome) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Back to Home",
                                    tint = drawerLabelSpec.textColor
                                )
                            }

                            if (isDrawerEditMode) {
                                Text(
                                    text = "Edit App Drawer · Tap Done or Back",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        shadow = drawerLabelSpec.shadow
                                    ),
                                    color = drawerLabelSpec.textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                )
                            } else {
                                OutlinedTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    placeholder = {
                                        Text(
                                            text = "Search apps",
                                            color = TextMuted
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (uiState.searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { onSearchQueryChange("") }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Clear search",
                                                    tint = TextMuted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            val q = uiState.searchQuery.trim()
                                            if (q.isNotEmpty()) {
                                                val topApp = uiState.searchableApps.firstOrNull {
                                                    it.label.contains(q, ignoreCase = true)
                                                }
                                                if (topApp != null) {
                                                    onLaunchApp(topApp)
                                                } else {
                                                    val webSearchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                                                        putExtra("query", q)
                                                    }
                                                    runCatching {
                                                        drawerContext.startActivity(webSearchIntent)
                                                    }.onFailure {
                                                        runCatching {
                                                            drawerContext.startActivity(
                                                                Intent(
                                                                    Intent.ACTION_VIEW,
                                                                    Uri.parse("https://duckduckgo.com/?q=${Uri.encode(q)}")
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    ),
                                    shape = CircleShape,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = resolveComponentContainerColor(),
                                        unfocusedContainerColor = resolveComponentContainerColor(),
                                        focusedBorderColor = AccentWhite,
                                        unfocusedBorderColor = HairlineBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = {
                                    isDrawerEditMode = !isDrawerEditMode
                                    selectedPackages = emptySet()
                                    appPopupMenu = null
                                },
                                shape = CircleShape,
                                color = if (isDrawerEditMode) AccentWhite else resolveComponentContainerColor(),
                                border = if (isDrawerEditMode) {
                                    BorderStroke(1.dp, AccentWhite)
                                } else {
                                    resolveComponentBorder()
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = if (isDrawerEditMode) {
                                            "Done editing app drawer"
                                        } else {
                                            "Edit app drawer"
                                        },
                                        tint = if (isDrawerEditMode) PureBlack else AccentWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                val hvWorkTabBar: @Composable () -> Unit = {
                    if (showHvWorkTabBar) {
                        val workTabOptions = if (uiState.workFirstInHvMode) {
                            listOf(
                                true to "Work (${uiState.workProfileApps.size})",
                                false to "Personal (${uiState.personalApps.size})"
                            )
                        } else {
                            listOf(
                                false to "Personal (${uiState.personalApps.size})",
                                true to "Work (${uiState.workProfileApps.size})"
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            workTabOptions.forEach { (isWork, title) ->
                                val active = selectedWorkTab == isWork
                                Surface(
                                    onClick = { selectedWorkTab = isWork },
                                    shape = CircleShape,
                                    color = if (active) AccentWhite else resolveComponentContainerColor(),
                                    border = if (active) BorderStroke(1.dp, AccentWhite) else resolveComponentBorder(),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isWork) {
                                            Icon(
                                                imageVector = Icons.Outlined.WorkOutline,
                                                contentDescription = "Work tab",
                                                tint = if (active) PureBlack else TextPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                        }
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) PureBlack else TextPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!uiState.effectiveBottomAlignedApps) {
                    searchBar()
                    Spacer(modifier = Modifier.height((8 + uiState.spacingConfig.drawer.topBarClearanceDp).dp))
                    hvWorkTabBar()
                }

                val listAlignment = if (uiState.effectiveBottomAlignedApps) Alignment.Bottom else Alignment.Top
                val drawerCols = uiState.drawerGridCols.coerceIn(2, 8)
                val drawerRows = uiState.drawerGridRows.coerceIn(2, 12)
                val effectiveBaseIconSize = uiState.effectiveDrawerIconSizeDp.dp
                val query = uiState.searchQuery.trim()
                if (query.isNotEmpty()) {
                    val filteredApps = uiState.searchableApps.filter {
                        it.label.contains(query, ignoreCase = true) ||
                            it.packageName.contains(query, ignoreCase = true)
                    }
                    val matchingCategories = when (uiState.drawerStyle) {
                        AppDrawerStyle.TAB -> tabGroups.map { it.category }.filter {
                            it.name.contains(query, ignoreCase = true)
                        }
                        AppDrawerStyle.FOLDERS -> uiState.categories.filter { cat ->
                            cat.id != "other" &&
                                cat.name.contains(query, ignoreCase = true) &&
                                uiState.appsForCategory(cat.id).isNotEmpty()
                        }
                        else -> emptyList()
                    }
                    LazyColumn(
                        state = listState,
                        userScrollEnabled = activeDrag == null,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp, listAlignment)
                    ) {
                        if (matchingCategories.isNotEmpty()) {
                            item {
                                Text(
                                    text = "CATEGORIES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                            items(matchingCategories, key = { "search_cat_${it.id}" }) { cat ->
                                Surface(
                                    onClick = {
                                        onSearchQueryChange("")
                                        if (uiState.drawerStyle == AppDrawerStyle.TAB) {
                                            pendingTabCategoryId = cat.id
                                        } else {
                                            onToggleCategory(cat.id)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = CategoryIcons.iconFor(cat),
                                            contentDescription = cat.name,
                                            tint = AccentWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Open",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredApps.isNotEmpty()) {
                            if (uiState.drawerStyle == AppDrawerStyle.MINIMAL) {
                                val minCols = uiState.effectiveMinimalDrawerColumnCount.coerceIn(1, 2)
                                items(filteredApps.chunked(minCols)) { rowApps ->
                                    MinimalDrawerTextRow(
                                        apps = rowApps,
                                        columns = minCols,
                                        selectedPackages = selectedPackages,
                                        isEditMode = isDrawerEditMode,
                                        onTapApp = handleAppTap,
                                        onLongPressApp = { app, rect ->
                                            if (isSelectionMode) {
                                                selectedPackages = if (app.packageName in selectedPackages) {
                                                    selectedPackages - app.packageName
                                                } else {
                                                    selectedPackages + app.packageName
                                                }
                                            } else {
                                                appPopupMenu = AppPopupMenuState(app = app, anchorInRoot = rect)
                                            }
                                        }
                                    )
                                }
                            } else {
                                val searchColumns = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) 4 else drawerCols
                                items(filteredApps.chunked(searchColumns)) { rowApps ->
                                    AppGridRow(
                                        apps = rowApps,
                                        columns = searchColumns,
                                        iconSize = effectiveBaseIconSize,
                                        showLabels = drawerLabelStyle.showLabels,
                                        selectedPackages = selectedPackages,
                                        isSelectionMode = isSelectionMode,
                                        onTapApp = handleAppTap,
                                        onSelectApp = handleSelectApp,
                                        onDragStart = handleStartDrag,
                                        onDragMove = { rootPos ->
                                            activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                        },
                                        onDragEnd = finishDrawerDrag
                                    )
                                }
                            }
                        } else if (matchingCategories.isEmpty()) {
                            item {
                                Text(
                                    text = "No apps matching \"$query\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "WEB & STORE",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }
                        item {
                            Surface(
                                onClick = {
                                    val webIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                                        putExtra("query", query)
                                    }
                                    runCatching {
                                        drawerContext.startActivity(webIntent)
                                    }.onFailure {
                                        runCatching {
                                            drawerContext.startActivity(
                                                Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://duckduckgo.com/?q=${Uri.encode(query)}")
                                                )
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = AccentWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search web for \"$query\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = {
                                    runCatching {
                                        drawerContext.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("market://search?q=${Uri.encode(query)}")
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FolderOpen,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search app store for \"$query\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (uiState.showRecentApps && uiState.recentApps.isNotEmpty() && !isSelectionMode && !uiState.effectiveBottomAlignedApps) {
                        RecentAppsDrawerRow(
                            apps = uiState.recentApps.take(drawerCols.coerceIn(3, 6)),
                            iconSize = effectiveBaseIconSize.coerceAtMost(54.dp),
                            showLabels = drawerLabelStyle.showLabels,
                            suppressForMorph = suppressRecentAppsForMorph,
                            selectedPackages = selectedPackages,
                            isSelectionMode = isSelectionMode,
                            onBoundsChanged = onRecentAppsBoundsChanged,
                            onTapApp = handleAppTap,
                            onSelectApp = handleSelectApp,
                            onDragStart = handleStartDrag,
                            onDragMove = { rootPos ->
                                activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                            },
                            onDragEnd = finishDrawerDrag
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    LaunchedEffect(uiState.drawerStyle) {
                        folderBounds.clear()
                        tabFolderBounds.clear()
                        hvFolderBounds.clear()
                        hvAppBounds.clear()
                        hvSlotBounds.clear()
                        openFolderSlotBounds.clear()
                    }
                    val hvSlots = remember(
                        uiState.visibleApps,
                        uiState.workProfileApps,
                        uiState.drawerFolders,
                        uiState.hvDrawerOrder,
                        uiState.workProfileInHvAsFolder,
                        uiState.workFirstInHvMode,
                        selectedWorkTab
                    ) {
                        uiState.resolvedHvGridEntries(onlyWork = selectedWorkTab)
                    }
                    val appsByPackage = remember(uiState.visibleApps, uiState.workProfileApps) {
                        (uiState.visibleApps + uiState.workProfileApps).associateBy { it.packageName }
                    }
                    LaunchedEffect(hvSlots) {
                        hvOrderedTokensState.value = hvSlots.map { it.token }
                        val activeFolderIds = hvSlots.filterIsInstance<HvSlotItem.Folder>()
                            .mapTo(mutableSetOf()) { it.folder.id }
                        hvFolderBounds.keys.retainAll(activeFolderIds)
                        val activePackages = hvSlots.filterIsInstance<HvSlotItem.App>()
                            .mapTo(mutableSetOf()) { it.app.packageName }
                        hvAppBounds.keys.retainAll(activePackages)
                        val activeTokens = hvSlots.mapTo(mutableSetOf()) { it.token }
                        hvSlotBounds.keys.retainAll(activeTokens)
                    }
                    val activeHoveredReorderToken: String? = when {
                        hoveredHvReorderIndex != null -> hvOrderedTokensState.value
                            .filterNot { it == "folder:__work_profile_folder__" }
                            .getOrNull(hoveredHvReorderIndex)
                        hoveredHvFolderReorderIndex != null -> hvOrderedTokensState.value
                            .filterNot { it == "folder:__work_profile_folder__" }
                            .getOrNull(hoveredHvFolderReorderIndex)
                        else -> null
                    }
                    when (uiState.drawerStyle) {
                        AppDrawerStyle.VERTICAL_GRID -> {
                            val showFastScroll = uiState.verticalFastScrollbar && !selectedWorkTab && hvSlots.isNotEmpty()
                            val chunkedRows = remember(hvSlots, drawerCols) { hvSlots.chunked(drawerCols) }
                            val fastScrollIndexMap = remember(chunkedRows) {
                                buildMap<Char, Int> {
                                    chunkedRows.forEachIndexed { rowIdx, row ->
                                        val firstLabel = when (val first = row.firstOrNull()) {
                                            is HvSlotItem.App -> first.app.label
                                            is HvSlotItem.Folder -> first.folder.name
                                            null -> ""
                                        }.trim()
                                        val ch = firstLabel.firstOrNull()?.uppercaseChar()
                                        val keyChar = if (ch != null && ch in 'A'..'Z') ch else '#'
                                        if (keyChar !in this) {
                                            put(keyChar, rowIdx)
                                        }
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                    val contentWidth = if (showFastScroll) (maxWidth - 26.dp).coerceAtLeast(120.dp) else maxWidth
                                    val cellWidthDp = contentWidth / drawerCols
                                    val labelReserveDp = if (drawerLabelStyle.showLabels) {
                                        (drawerLabelStyle.labelSizeSp + 18).dp
                                    } else {
                                        8.dp
                                    }
                                    val rowHeightDp = (cellWidthDp + labelReserveDp * 0.45f).coerceAtLeast(68.dp)
                                    val effectiveIconSize = minOf(
                                        effectiveBaseIconSize,
                                        (cellWidthDp - 8.dp).coerceAtLeast(16.dp),
                                        (rowHeightDp - labelReserveDp).coerceAtLeast(16.dp)
                                    )
                                    LazyColumn(
                                        state = listState,
                                        userScrollEnabled = activeDrag == null && activeHvFolderDrag == null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(end = if (showFastScroll) 24.dp else 0.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp, listAlignment)
                                    ) {
                                        items(chunkedRows) { rowEntries ->
                                            DrawerMixedGridRow(
                                                entries = rowEntries,
                                                columns = drawerCols,
                                                iconSize = effectiveIconSize,
                                                rowHeight = rowHeightDp,
                                                showLabels = drawerLabelStyle.showLabels,
                                                colSpacingDp = 6.dp,
                                                selectedPackages = selectedPackages,
                                                isSelectionMode = isSelectionMode,
                                                isEditMode = isDrawerEditMode,
                                                hoveredFolderId = hoveredFolderId,
                                                hoveredAppPackage = hoveredHvAppPackage,
                                                hoveredReorderToken = activeHoveredReorderToken,
                                                draggedFolderId = activeHvFolderDrag?.folder?.id,
                                                onTapApp = handleAppTap,
                                                onSelectApp = handleSelectApp,
                                                onOpenFolder = { folder -> openedDrawerFolderId = folder.id },
                                                onLongPressFolder = { folder ->
                                                    if (isDrawerEditMode && folder.id != "__work_profile_folder__") {
                                                        drawerHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        drawerFolderToRename = folder
                                                    }
                                                },
                                                onFolderDragStart = { folder, rootPos ->
                                                    if (isDrawerEditMode && folder.id != "__work_profile_folder__" && !selectedWorkTab) {
                                                        activeHvFolderDrag = HvFolderDragState(folder, rootPos, rootPos)
                                                    }
                                                },
                                                onFolderDragMove = { rootPos ->
                                                    activeHvFolderDrag = activeHvFolderDrag?.copy(pointerInRoot = rootPos)
                                                },
                                                onFolderDragEnd = finishHvFolderDrag,
                                                onFolderCoordsChanged = { folderId, coords ->
                                                    val inner = drawerInnerCoords
                                                    val rect = if (inner != null) {
                                                        inner.localBoundingBoxOf(coords, clipBounds = false)
                                                    } else {
                                                        coords.boundsInRoot()
                                                    }
                                                    hvFolderBounds[folderId] = rect
                                                    hvSlotBounds["folder:$folderId"] = rect
                                                },
                                                onAppCoordsChanged = { pkg, coords ->
                                                    val inner = drawerInnerCoords
                                                    val rect = if (inner != null) {
                                                        inner.localBoundingBoxOf(coords, clipBounds = false)
                                                    } else {
                                                        coords.boundsInRoot()
                                                    }
                                                    hvAppBounds[pkg] = rect
                                                    hvSlotBounds["app:$pkg"] = rect
                                                },
                                                onDragStart = handleStartDrag,
                                                onDragMove = { rootPos ->
                                                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                },
                                                onDragEnd = finishDrawerDrag
                                            )
                                        }
                                    }
                                }
                                if (showFastScroll) {
                                    val letters = remember { listOf('#') + ('A'..'Z').toList() }
                                    var railOriginY by remember { mutableStateOf(0f) }
                                    var railHeightPx by remember { mutableStateOf(1f) }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .width(22.dp)
                                            .fillMaxHeight(0.86f)
                                            .onGloballyPositioned { coords ->
                                                railOriginY = coords.positionInRoot().y
                                                railHeightPx = coords.size.height.toFloat().coerceAtLeast(1f)
                                            }
                                            .pointerInput(fastScrollIndexMap, chunkedRows.size) {
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    touchTracker.isChildHoldingOrDragging = true
                                                    fun jumpToY(localY: Float) {
                                                        val fraction = (localY / railHeightPx).coerceIn(0f, 0.999f)
                                                        val idx = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
                                                        val ch = letters[idx]
                                                        val targetRow = fastScrollIndexMap[ch]
                                                            ?: ((fraction * chunkedRows.lastIndex.coerceAtLeast(0)).roundToInt())
                                                        drawerScope.launch {
                                                            listState.scrollToItem(targetRow.coerceIn(0, chunkedRows.lastIndex.coerceAtLeast(0)))
                                                        }
                                                    }
                                                    jumpToY(down.position.y)
                                                    while (true) {
                                                        val ev = awaitPointerEvent()
                                                        val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                                                        if (!change.pressed) break
                                                        change.consume()
                                                        jumpToY(change.position.y)
                                                    }
                                                    touchTracker.isChildHoldingOrDragging = false
                                                }
                                            },
                                        verticalArrangement = Arrangement.SpaceEvenly,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        letters.forEach { ch ->
                                            val hasItems = ch in fastScrollIndexMap
                                            Text(
                                                text = ch.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = if (hasItems) drawerLabelSpec.textColor else drawerLabelSpec.textColor.copy(alpha = 0.32f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.HORIZONTAL_GRID -> {
                            val appsPerPage = drawerCols * drawerRows
                            val pages = remember(hvSlots, appsPerPage) {
                                hvSlots.chunked(appsPerPage).ifEmpty { listOf(emptyList()) }
                            }
                            val loopEnabled = uiState.horizontalLoopPages && pages.size > 1 && activeDrag == null && activeHvFolderDrag == null
                            val virtualPageCount = if (loopEnabled) pages.size * 200 else pages.size
                            val initialPage = if (loopEnabled) pages.size * 100 else 0
                            val horizontalPagerState = rememberPagerState(
                                initialPage = initialPage,
                                pageCount = { virtualPageCount }
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    val cellWidthDp = maxWidth / drawerCols
                                    val cellHeightDp = maxHeight / drawerRows
                                    val labelReserveDp = if (drawerLabelStyle.showLabels) {
                                        (drawerLabelStyle.labelSizeSp + 18).dp
                                    } else {
                                        8.dp
                                    }
                                    val effectiveIconSize = minOf(
                                        effectiveBaseIconSize,
                                        (cellWidthDp - 8.dp).coerceAtLeast(16.dp),
                                        (cellHeightDp - labelReserveDp).coerceAtLeast(16.dp)
                                    )
                                    HorizontalPager(
                                        state = horizontalPagerState,
                                        userScrollEnabled = activeDrag == null && activeHvFolderDrag == null,
                                        modifier = Modifier.fillMaxSize()
                                    ) { pageIdx ->
                                        val actualPageIdx = if (pages.isNotEmpty()) pageIdx % pages.size else 0
                                        val pageEntries = pages.getOrElse(actualPageIdx) { emptyList() }
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(4.dp, listAlignment)
                                        ) {
                                            pageEntries.chunked(drawerCols).forEach { rowEntries ->
                                                DrawerMixedGridRow(
                                                    entries = rowEntries,
                                                    columns = drawerCols,
                                                    iconSize = effectiveIconSize,
                                                    rowHeight = cellHeightDp,
                                                    showLabels = drawerLabelStyle.showLabels,
                                                    colSpacingDp = 6.dp,
                                                    selectedPackages = selectedPackages,
                                                    isSelectionMode = isSelectionMode,
                                                    isEditMode = isDrawerEditMode,
                                                    hoveredFolderId = hoveredFolderId,
                                                    hoveredAppPackage = hoveredHvAppPackage,
                                                    hoveredReorderToken = activeHoveredReorderToken,
                                                    draggedFolderId = activeHvFolderDrag?.folder?.id,
                                                    onTapApp = handleAppTap,
                                                    onSelectApp = handleSelectApp,
                                                    onOpenFolder = { folder -> openedDrawerFolderId = folder.id },
                                                    onLongPressFolder = { folder ->
                                                        if (isDrawerEditMode && folder.id != "__work_profile_folder__") {
                                                            drawerHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            drawerFolderToRename = folder
                                                        }
                                                    },
                                                    onFolderDragStart = { folder, rootPos ->
                                                        if (isDrawerEditMode && folder.id != "__work_profile_folder__" && !selectedWorkTab) {
                                                            activeHvFolderDrag = HvFolderDragState(folder, rootPos, rootPos)
                                                        }
                                                    },
                                                    onFolderDragMove = { rootPos ->
                                                        activeHvFolderDrag = activeHvFolderDrag?.copy(pointerInRoot = rootPos)
                                                    },
                                                    onFolderDragEnd = finishHvFolderDrag,
                                                    onFolderCoordsChanged = { folderId, coords ->
                                                        val inner = drawerInnerCoords
                                                        val rect = if (inner != null) {
                                                            inner.localBoundingBoxOf(coords, clipBounds = false)
                                                        } else {
                                                            coords.boundsInRoot()
                                                        }
                                                        hvFolderBounds[folderId] = rect
                                                        hvSlotBounds["folder:$folderId"] = rect
                                                    },
                                                    onAppCoordsChanged = { pkg, coords ->
                                                        val inner = drawerInnerCoords
                                                        val rect = if (inner != null) {
                                                            inner.localBoundingBoxOf(coords, clipBounds = false)
                                                        } else {
                                                            coords.boundsInRoot()
                                                        }
                                                        hvAppBounds[pkg] = rect
                                                        hvSlotBounds["app:$pkg"] = rect
                                                    },
                                                    onDragStart = handleStartDrag,
                                                    onDragMove = { rootPos ->
                                                        activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                    },
                                                    onDragEnd = finishDrawerDrag
                                                )
                                            }
                                        }
                                    }
                                }

                                if (pages.size > 1 && uiState.horizontalPageIndicatorStyle != PageIndicatorStyle.HIDDEN) {
                                    val currentActualPage = (horizontalPagerState.currentPage % pages.size).coerceIn(0, pages.lastIndex)
                                    val dotTint = drawerLabelSpec.textColor
                                    Spacer(modifier = Modifier.height(8.dp))
                                    when (uiState.horizontalPageIndicatorStyle) {
                                        PageIndicatorStyle.DOTS -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                repeat(pages.size) { idx ->
                                                    val active = currentActualPage == idx
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(horizontal = 4.dp)
                                                            .size(if (active) 7.dp else 5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (active) dotTint else dotTint.copy(alpha = 0.42f)
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                        PageIndicatorStyle.LINE -> {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 48.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                repeat(pages.size) { idx ->
                                                    val active = currentActualPage == idx
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(if (active) 4.dp else 2.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (active) dotTint else dotTint.copy(alpha = 0.30f)
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                        PageIndicatorStyle.HIDDEN -> Unit
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.FOLDERS -> {
                            val nonEmptyCategories = remember(
                                uiState.categories,
                                uiState.visibleApps,
                                uiState.assignments,
                                uiState.folderSortMode,
                                uiState.categoryOrder,
                                uiState.categoryAppOrders
                            ) {
                                uiState.orderedCategoriesForFoldersMode()
                            }
                            val looseApps = uiState.looseApps
                            val folderAlpha = 1f - (uiState.folderTransparencyPercent.coerceIn(0, 100) / 100f)
                            val foldersPerRow = 3
                            val matrixSize = 2
                            val hoveredReorderCategoryId = draggingCategoryId?.let { dragCatId ->
                                val localPt = pointerToLocalDrawer(categoryDragPointerInRoot) ?: return@let null
                                folderBounds.entries
                                    .filter { (cid, _) -> cid != dragCatId }
                                    .firstOrNull { (_, rect) -> rect.contains(localPt) }
                                    ?.key
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        LazyColumn(
                                            state = listState,
                                            userScrollEnabled = activeDrag == null && draggingCategoryId == null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            verticalArrangement = Arrangement.spacedBy(16.dp, listAlignment)
                                        ) {
                                            items(nonEmptyCategories.chunked(foldersPerRow)) { rowCategories ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    for (i in 0 until foldersPerRow) {
                                                        val category = rowCategories.getOrNull(i)
                                                        if (category != null) {
                                                            val apps = uiState.appsForCategory(category.id)
                                                            LibraryCabinetCard(
                                                                categoryId = category.id,
                                                                title = category.name,
                                                                apps = apps,
                                                                matrixSize = matrixSize,
                                                                iconSize = effectiveBaseIconSize,
                                                                folderAlpha = folderAlpha,
                                                                isWorkFolder = category.id == "work",
                                                                showLabels = drawerLabelStyle.showLabels,
                                                                isEditMode = isDrawerEditMode,
                                                                isHighlighted = highlightedCategoryId == category.id ||
                                                                    hoveredReorderCategoryId == category.id,
                                                                isBeingDragged = draggingCategoryId == category.id,
                                                                isDropTargetHovered = hoveredFolderId == category.id,
                                                                selectedPackages = selectedPackages,
                                                                isSelectionMode = isSelectionMode,
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .onGloballyPositioned { coords ->
                                                                        val inner = drawerInnerCoords
                                                                        folderBounds[category.id] = if (inner != null) {
                                                                            inner.localBoundingBoxOf(coords, clipBounds = false)
                                                                        } else {
                                                                            coords.boundsInRoot()
                                                                        }
                                                                    },
                                                                onTapApp = handleAppTap,
                                                                onSelectApp = handleSelectApp,
                                                                onDragStart = handleStartDrag,
                                                                onDragMove = { rootPos ->
                                                                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                                },
                                                                onDragEnd = finishDrawerDrag,
                                                                onOpenFolder = { onToggleCategory(category.id) },
                                                                onLongClickFolder = {
                                                                    if (isDrawerEditMode) {
                                                                        selectedFolderForMenu = category
                                                                    }
                                                                },
                                                                onStartCategoryDrag = { startPos ->
                                                                    if (isDrawerEditMode) {
                                                                        draggingCategoryId = category.id
                                                                        categoryDragPointerInRoot = startPos
                                                                    }
                                                                },
                                                                onMoveCategoryDrag = { pos ->
                                                                    categoryDragPointerInRoot = pos
                                                                },
                                                                onEndCategoryDrag = {
                                                                    val dragCat = draggingCategoryId
                                                                    val targetCat = hoveredReorderCategoryId
                                                                    if (dragCat != null && targetCat != null) {
                                                                        val targetIdx = nonEmptyCategories.indexOfFirst { it.id == targetCat }
                                                                        if (targetIdx >= 0) {
                                                                            onReorderCategory(dragCat, targetIdx)
                                                                        }
                                                                    }
                                                                    draggingCategoryId = null
                                                                    touchTracker.isChildHoldingOrDragging = false
                                                                }
                                                            )
                                                        } else {
                                                            Spacer(modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                }
                                            }

                                            if (looseApps.isNotEmpty()) {
                                                if (nonEmptyCategories.isNotEmpty()) {
                                                    item(key = "loose_apps_divider") {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                                                    }
                                                }
                                                items(looseApps.chunked(4)) { rowApps ->
                                                    CompositionLocalProvider(LocalAdaptiveLabelSpec provides categoryAppsLabelSpec) {
                                                        AppGridRow(
                                                            apps = rowApps,
                                                            columns = 4,
                                                            iconSize = effectiveBaseIconSize,
                                                            showLabels = categoryAppsLabelStyle.showLabels,
                                                            selectedPackages = selectedPackages,
                                                            isSelectionMode = isSelectionMode,
                                                            onTapApp = handleAppTap,
                                                            onSelectApp = handleSelectApp,
                                                            onDragStart = handleStartDrag,
                                                            onDragMove = { rootPos ->
                                                                activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                            },
                                                            onDragEnd = finishDrawerDrag
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.TAB -> {
                            val tabColumns = drawerCols
                            val railAlpha = (1f - (uiState.folderTransparencyPercent.coerceIn(0, 100) / 100f))
                                .coerceIn(0.45f, 0.92f)
                            if (tabGroups.isEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No apps to display",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }
                            } else {
                                var railExpanded by remember(uiState.tabRailCollapsible) {
                                    mutableStateOf(!uiState.tabRailCollapsible)
                                }
                                val renderTabRail: @Composable () -> Unit = {
                                    VerticalTabWheelRail(
                                        groups = tabGroups,
                                        selectedIndex = tabPagerState.currentPage.coerceIn(0, tabGroups.lastIndex),
                                        railAlpha = railAlpha,
                                        collapsible = uiState.tabRailCollapsible,
                                        expanded = !uiState.tabRailCollapsible || railExpanded,
                                        isRightSide = uiState.tabRailAlignment == TabRailAlignment.RIGHT,
                                        hoveredCategoryId = hoveredFolderId,
                                        isEditMode = isDrawerEditMode,
                                        onToggleExpanded = { railExpanded = !railExpanded },
                                        onTabCoordsChanged = { catId, coords ->
                                            val inner = drawerInnerCoords
                                            tabFolderBounds[catId] = if (inner != null) {
                                                inner.localBoundingBoxOf(coords, clipBounds = false)
                                            } else {
                                                coords.boundsInRoot()
                                            }
                                        },
                                        onSelectIndex = { idx ->
                                            drawerScope.launch { tabPagerState.animateScrollToPage(idx) }
                                            if (uiState.tabRailCollapsible) railExpanded = false
                                        },
                                        onScrubIndex = { idx ->
                                            if (idx != tabPagerState.currentPage) {
                                                drawerScope.launch { tabPagerState.scrollToPage(idx) }
                                            }
                                        },
                                        onLongClickTab = { group ->
                                            if (isDrawerEditMode) {
                                                drawerHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selectedFolderForMenu = group.category
                                            }
                                        },
                                        onReorderTab = { catId, targetIdx ->
                                            if (isDrawerEditMode) {
                                                onReorderTabCategory(catId, targetIdx)
                                            }
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (uiState.tabRailAlignment == TabRailAlignment.LEFT) {
                                        renderTabRail()
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        HorizontalPager(
                                            state = tabPagerState,
                                            userScrollEnabled = activeDrag == null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        ) { pageIdx ->
                                            val group = tabGroups.getOrNull(pageIdx)
                                            if (group != null) {
                                                val pageListState = rememberLazyListState()
                                                LaunchedEffect(group.category.id, pageListState) {
                                                    tabListStates[group.category.id] = pageListState
                                                }
                                                Column(modifier = Modifier.fillMaxSize()) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(bottom = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        if (group.category.id == "work") {
                                                            Icon(
                                                                imageVector = Icons.Outlined.WorkOutline,
                                                                contentDescription = "Work profile",
                                                                tint = drawerLabelSpec.textColor,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                        }
                                                        Text(
                                                            text = group.category.name,
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                shadow = drawerLabelSpec.shadow
                                                            ),
                                                            color = drawerLabelSpec.textColor,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .then(
                                                                    if (isDrawerEditMode) {
                                                                        Modifier.combinedClickable(
                                                                            onClick = {},
                                                                            onLongClick = {
                                                                                drawerHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                                selectedFolderForMenu = group.category
                                                                            }
                                                                        )
                                                                    } else {
                                                                        Modifier
                                                                    }
                                                                )
                                                                .padding(vertical = 2.dp),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${group.apps.size}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = drawerLabelSpec.textColor.copy(alpha = 0.72f)
                                                        )
                                                        if (isDrawerEditMode) {
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            FolderAddAppsButton(
                                                                onClick = { categoryPendingAddApps = group.category }
                                                            )
                                                        }
                                                    }

                                                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                                                        val cellWidthDp = maxWidth / tabColumns
                                                        val cellHeightDp = maxHeight / drawerRows
                                                        val labelReserveDp = if (drawerLabelStyle.showLabels) {
                                                            (drawerLabelStyle.labelSizeSp + 18).dp
                                                        } else {
                                                            8.dp
                                                        }
                                                        val effectiveTabIconSize = minOf(
                                                            effectiveBaseIconSize,
                                                            (cellWidthDp - 8.dp).coerceAtLeast(16.dp),
                                                            (cellHeightDp - labelReserveDp).coerceAtLeast(16.dp)
                                                        )
                                                        LazyColumn(
                                                            state = pageListState,
                                                            userScrollEnabled = activeDrag == null,
                                                            modifier = Modifier.fillMaxSize(),
                                                            verticalArrangement = Arrangement.spacedBy(2.dp, listAlignment)
                                                        ) {
                                                            items(group.apps.chunked(tabColumns)) { rowApps ->
                                                                AppGridRow(
                                                                    apps = rowApps,
                                                                    columns = tabColumns,
                                                                    iconSize = effectiveTabIconSize,
                                                                    rowHeight = cellHeightDp,
                                                                    showLabels = drawerLabelStyle.showLabels,
                                                                    selectedPackages = selectedPackages,
                                                                    isSelectionMode = isSelectionMode,
                                                                    onTapApp = handleAppTap,
                                                                    onSelectApp = handleSelectApp,
                                                                    onDragStart = handleStartDrag,
                                                                    onDragMove = { rootPos ->
                                                                        activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                                    },
                                                                    onDragEnd = finishDrawerDrag
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                    }
                                    if (uiState.tabRailAlignment == TabRailAlignment.RIGHT) {
                                        renderTabRail()
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.MINIMAL -> {
                            val minimalApps = remember(
                                showHvWorkTabBar,
                                selectedWorkTab,
                                uiState.visibleApps,
                                uiState.personalApps,
                                uiState.workProfileApps
                            ) {
                                val base = if (showHvWorkTabBar) {
                                    if (selectedWorkTab) uiState.workProfileApps else uiState.personalApps
                                } else {
                                    uiState.visibleApps
                                }
                                base.sortedBy { it.label.lowercase() }
                            }
                            val minimalCols = uiState.effectiveMinimalDrawerColumnCount.coerceIn(1, 2)
                            val minimalRows = remember(minimalApps, minimalCols) {
                                minimalApps.chunked(minimalCols)
                            }
                            val showMinimalFastScroll = uiState.verticalFastScrollbar && minimalRows.isNotEmpty()
                            val minimalFastScrollMap = remember(minimalRows) {
                                buildMap<Char, Int> {
                                    minimalRows.forEachIndexed { rowIdx, row ->
                                        val firstLabel = row.firstOrNull()?.label?.trim().orEmpty()
                                        val ch = firstLabel.firstOrNull()?.uppercaseChar()
                                        val keyChar = if (ch != null && ch in 'A'..'Z') ch else '#'
                                        if (keyChar !in this) {
                                            put(keyChar, rowIdx)
                                        }
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                LazyColumn(
                                    state = listState,
                                    userScrollEnabled = activeDrag == null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(end = if (showMinimalFastScroll) 26.dp else 0.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    items(minimalRows) { rowApps ->
                                        MinimalDrawerTextRow(
                                            apps = rowApps,
                                            columns = minimalCols,
                                            selectedPackages = selectedPackages,
                                            isEditMode = isDrawerEditMode,
                                            onTapApp = handleAppTap,
                                            onLongPressApp = { app, rect ->
                                                if (isSelectionMode) {
                                                    selectedPackages = if (app.packageName in selectedPackages) {
                                                        selectedPackages - app.packageName
                                                    } else {
                                                        selectedPackages + app.packageName
                                                    }
                                                } else {
                                                    appPopupMenu = AppPopupMenuState(app = app, anchorInRoot = rect)
                                                }
                                            }
                                        )
                                    }
                                }
                                if (showMinimalFastScroll) {
                                    val letters = remember { listOf('#') + ('A'..'Z').toList() }
                                    var railHeightPx by remember { mutableStateOf(1f) }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .width(22.dp)
                                            .fillMaxHeight(0.86f)
                                            .onGloballyPositioned { coords ->
                                                railHeightPx = coords.size.height.toFloat().coerceAtLeast(1f)
                                            }
                                            .pointerInput(minimalFastScrollMap, minimalRows.size) {
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    touchTracker.isChildHoldingOrDragging = true
                                                    fun jumpToY(localY: Float) {
                                                        val fraction = (localY / railHeightPx).coerceIn(0f, 0.999f)
                                                        val idx = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
                                                        val ch = letters[idx]
                                                        val targetRow = minimalFastScrollMap[ch]
                                                            ?: ((fraction * minimalRows.lastIndex.coerceAtLeast(0)).roundToInt())
                                                        drawerScope.launch {
                                                            listState.scrollToItem(targetRow.coerceIn(0, minimalRows.lastIndex.coerceAtLeast(0)))
                                                        }
                                                    }
                                                    jumpToY(down.position.y)
                                                    while (true) {
                                                        val ev = awaitPointerEvent()
                                                        val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                                                        if (!change.pressed) break
                                                        change.consume()
                                                        jumpToY(change.position.y)
                                                    }
                                                    touchTracker.isChildHoldingOrDragging = false
                                                }
                                            },
                                        verticalArrangement = Arrangement.SpaceEvenly,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        letters.forEach { ch ->
                                            val hasItems = ch in minimalFastScrollMap
                                            Text(
                                                text = ch.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = if (hasItems) AccentWhite else TextMuted.copy(alpha = 0.45f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.effectiveBottomAlignedApps) {
                    if (query.isEmpty() && uiState.showRecentApps && uiState.recentApps.isNotEmpty() && !isSelectionMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        RecentAppsDrawerRow(
                            apps = uiState.recentApps.take(drawerCols.coerceIn(3, 6)),
                            iconSize = effectiveBaseIconSize.coerceAtMost(54.dp),
                            showLabels = drawerLabelStyle.showLabels,
                            suppressForMorph = suppressRecentAppsForMorph,
                            selectedPackages = selectedPackages,
                            isSelectionMode = isSelectionMode,
                            onBoundsChanged = onRecentAppsBoundsChanged,
                            onTapApp = handleAppTap,
                            onSelectApp = handleSelectApp,
                            onDragStart = handleStartDrag,
                            onDragMove = { rootPos ->
                                activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                            },
                            onDragEnd = finishDrawerDrag
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    hvWorkTabBar()
                    searchBar()
                }
                val bottomReservedDp = when {
                    isDrawerEditMode && activeDrag == null -> 86.dp
                    else -> 12.dp
                }
                Spacer(modifier = Modifier.height(bottomReservedDp))
            }
        }
            }
            }
        }

        // Opened category overlay inside the same Box (fades aside cleanly during drag-out so cross-category drop works seamlessly)
        if (openedCategory != null) {
            val folderApps = uiState.appsForCategory(openedCategory.id)
            LaunchedEffect(openedCategory.id, openedDrawerFolderId) {
                openFolderSlotBounds.clear()
            }
            val inCatShowLabels = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
                categoryAppsLabelStyle.showLabels
            } else {
                drawerLabelStyle.showLabels
            }
            val inCatLabelSpec = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
                categoryAppsLabelSpec
            } else {
                drawerLabelSpec
            }
            CompositionLocalProvider(LocalAdaptiveLabelSpec provides inCatLabelSpec) {
            OpenedFolderOverlay(
                category = openedCategory,
                apps = folderApps,
                columns = if (uiState.effectiveDrawerIconSizeDp >= 72) 3 else 4,
                iconSize = uiState.effectiveDrawerIconSizeDp.dp,
                wallpaper = wallpaper,
                wallpaperRevision = uiState.wallpaperRevision,
                showHeaderIcon = true,
                isWorkGroup = openedCategory.id == "work",
                canAddApps = isDrawerEditMode && openedCategory.id != "work",
                isEditMode = isDrawerEditMode,
                showLabels = inCatShowLabels,
                swipeDownToDismiss = uiState.drawerStyle == AppDrawerStyle.FOLDERS,
                transparencyPercent = uiState.drawerTransparencyPercent,
                containerPaddingDp = uiState.spacingConfig.folder.containerPaddingDp.dp,
                gridSpacingDp = uiState.spacingConfig.folder.internalGridSpacingDp.dp,
                iconLabelGapDp = uiState.spacingConfig.folder.iconLabelGapDp.dp,
                hoveredSlotIndex = hoveredOpenFolderSlotIdx,
                draggedPackageName = if (!isHidingOpenFolderForDrag) activeDrag?.leadApp?.packageName else null,
                onSlotBoundsChanged = { idx, rect -> openFolderSlotBounds[idx] = rect },
                selectedPackages = selectedPackages,
                isSelectionMode = isSelectionMode,
                hiddenForDrag = isHidingOpenFolderForDrag,
                onCardBoundsChanged = { openFolderCardBounds = it },
                onDismiss = { onToggleCategory(openedCategory.id) },
                onAddAppsToFolder = {
                    if (isDrawerEditMode) categoryPendingAddApps = openedCategory
                },
                onLongClickTitle = {
                    if (isDrawerEditMode) selectedFolderForMenu = openedCategory
                },
                onTapApp = { app ->
                    if (isDrawerEditMode || isSelectionMode) {
                        handleAppTap(app)
                    } else {
                        onToggleCategory(openedCategory.id)
                        onLaunchApp(app)
                    }
                },
                onSelectApp = handleSelectApp,
                onDragStart = handleStartDrag,
                onDragMove = { rootPos ->
                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                },
                onDragEnd = finishDrawerDrag
            )
            }
        } else if (openedDrawerFolder != null) {
            val isWorkFolder = openedDrawerFolder.id == "__work_profile_folder__"
            val folderApps = if (isWorkFolder) {
                uiState.workProfileApps
            } else {
                val byPkg = uiState.visibleApps.associateBy { it.packageName }
                openedDrawerFolder.packages.mapNotNull { byPkg[it] }
            }
            OpenedFolderOverlay(
                category = AppCategory(id = openedDrawerFolder.id, name = openedDrawerFolder.name),
                apps = folderApps,
                columns = if (uiState.effectiveDrawerIconSizeDp >= 72) 3 else 4,
                iconSize = uiState.effectiveDrawerIconSizeDp.dp,
                wallpaper = wallpaper,
                wallpaperRevision = uiState.wallpaperRevision,
                showHeaderIcon = true,
                isWorkGroup = isWorkFolder,
                canAddApps = isDrawerEditMode && !isWorkFolder,
                isEditMode = isDrawerEditMode,
                showLabels = drawerLabelStyle.showLabels,
                swipeDownToDismiss = false,
                transparencyPercent = uiState.drawerTransparencyPercent,
                containerPaddingDp = uiState.spacingConfig.folder.containerPaddingDp.dp,
                gridSpacingDp = uiState.spacingConfig.folder.internalGridSpacingDp.dp,
                iconLabelGapDp = uiState.spacingConfig.folder.iconLabelGapDp.dp,
                hoveredSlotIndex = hoveredOpenFolderSlotIdx,
                draggedPackageName = if (!isHidingOpenFolderForDrag) activeDrag?.leadApp?.packageName else null,
                onSlotBoundsChanged = { idx, rect -> openFolderSlotBounds[idx] = rect },
                selectedPackages = selectedPackages,
                isSelectionMode = isSelectionMode,
                hiddenForDrag = isHidingOpenFolderForDrag,
                onCardBoundsChanged = { openFolderCardBounds = it },
                onDismiss = { openedDrawerFolderId = null },
                onAddAppsToFolder = {
                    if (isDrawerEditMode && !isWorkFolder) drawerFolderPendingAddApps = openedDrawerFolder
                },
                onLongClickTitle = {
                    if (isDrawerEditMode && !isWorkFolder) drawerFolderToRename = openedDrawerFolder
                },
                onTapApp = { app ->
                    if (isDrawerEditMode || isSelectionMode) {
                        handleAppTap(app)
                    } else {
                        openedDrawerFolderId = null
                        onLaunchApp(app)
                    }
                },
                onSelectApp = handleSelectApp,
                onDragStart = handleStartDrag,
                onDragMove = { rootPos ->
                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                },
                onDragEnd = finishDrawerDrag
            )
        }

        if (showCreateDrawerFolderDialog) {
            var newFolderName by remember { mutableStateOf("") }
            val chosen = remember { mutableStateOf(setOf<String>()) }
            AlertDialog(
                onDismissRequest = { showCreateDrawerFolderDialog = false },
                containerColor = SurfaceDark,
                title = { Text("Create Drawer Folder") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            singleLine = true,
                            placeholder = { Text("Folder name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyColumn(modifier = Modifier.height(220.dp)) {
                            items(uiState.personalApps, key = { it.packageName }) { app ->
                                val checked = app.packageName in chosen.value
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            chosen.value = if (checked) chosen.value - app.packageName else chosen.value + app.packageName
                                        }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = app.label, modifier = Modifier.weight(1f), color = TextPrimary)
                                    if (checked) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, tint = AccentWhite)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newFolderName.isNotBlank()) {
                            onCreateDrawerFolder(newFolderName, chosen.value, null)
                            showCreateDrawerFolderDialog = false
                        }
                    }) {
                        Text("Create", color = AccentWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDrawerFolderDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        drawerFolderToRename?.let { folder ->
            var renamed by remember(folder.id) { mutableStateOf(folder.name) }
            AlertDialog(
                onDismissRequest = { drawerFolderToRename = null },
                containerColor = SurfaceDark,
                title = { Text("Edit Drawer Folder") },
                text = {
                    OutlinedTextField(
                        value = renamed,
                        onValueChange = { renamed = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (renamed.isNotBlank()) {
                            onRenameDrawerFolder(folder.id, renamed)
                            drawerFolderToRename = null
                        }
                    }) {
                        Text("Save", color = AccentWhite)
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            onDeleteDrawerFolder(folder.id)
                            openedDrawerFolderId = null
                            drawerFolderToRename = null
                        }) {
                            Text("Delete Folder/Category", color = TextSecondary)
                        }
                        TextButton(onClick = { drawerFolderToRename = null }) {
                            Text("Cancel", color = TextMuted)
                        }
                    }
                }
            )
        }

        drawerFolderPendingAddApps?.let { folder ->
            val currentPackages = folder.packages.toSet()
            val availableApps = remember(uiState.personalApps, currentPackages) {
                uiState.personalApps
                    .filter { it.packageName !in currentPackages }
                    .sortedBy { it.label.lowercase() }
            }
            FolderAddAppsDialog(
                folderName = folder.name,
                availableApps = availableApps,
                onDismiss = { drawerFolderPendingAddApps = null },
                onAddSelected = { picked ->
                    if (picked.isNotEmpty()) {
                        onAddAppsToDrawerFolder(folder.id, picked)
                    }
                    drawerFolderPendingAddApps = null
                }
            )
        }

        if ((uiState.drawerStyle == AppDrawerStyle.FOLDERS || uiState.drawerStyle == AppDrawerStyle.TAB) &&
            uiState.workAutoGroupStatus == "pending" &&
            uiState.workProfileApps.isNotEmpty()
        ) {
            AlertDialog(
                onDismissRequest = {},
                containerColor = resolveComponentContainerColor(),
                title = { Text("Work Profile Apps Grouped") },
                text = {
                    Text(
                        text = "${uiState.workProfileApps.size} work profile app(s) were automatically grouped into a Work " +
                            "${if (uiState.drawerStyle == AppDrawerStyle.TAB) "tab" else "category folder"}.\n\nKeep this Work group or revert work apps back to their previous ungrouped state?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = onConfirmWorkAutoGroup) {
                        Text("Okay", color = AccentWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onRevertWorkAutoGroup) {
                        Text("Revert", color = TextSecondary)
                    }
                }
            )
        }

        // Normal-Mode Edit Button / Edit-Mode Bottom Toolbar
        if (activeDrag == null &&
            activeHvFolderDrag == null &&
            !isHidingOpenFolderForDrag &&
            uiState.searchQuery.isBlank()
        ) {
            if (isDrawerEditMode) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = resolveComponentContainerColor(),
                    border = resolveComponentBorder(highlighted = isSelectionMode),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .fillMaxWidth()
                ) {
                    if (isSelectionMode) {
                        val singleSelectedApp = if (selectedPackages.size == 1) {
                            uiState.searchableApps.firstOrNull { it.packageName == selectedPackages.first() }
                        } else {
                            null
                        }
                        val removablePackages = remember(selectedPackages, uiState.searchableApps, selfPackageName) {
                            val byPkg = uiState.searchableApps.associateBy { it.packageName }
                            selectedPackages.filter { pkg ->
                                pkg != selfPackageName &&
                                    !pkg.contains("#work_") &&
                                    byPkg[pkg]?.isSystemApp == false
                            }.toSet()
                        }
                        val hideablePackages = remember(selectedPackages, selfPackageName) {
                            selectedPackages.filterNot { it == selfPackageName }.toSet()
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showBulkMoveDialog = true }) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.FolderOpen,
                                        contentDescription = "Move",
                                        tint = AccentWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Move",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AccentWhite
                                    )
                                }
                            }
                            if (removablePackages.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        onBatchUninstall(removablePackages)
                                        selectedPackages = emptySet()
                                    }
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Uninstall selected",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Uninstall",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                            if (hideablePackages.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        onHideApps(hideablePackages)
                                        selectedPackages = emptySet()
                                    }
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Outlined.VisibilityOff,
                                            contentDescription = "Hide selected",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Hide",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                            if (singleSelectedApp != null) {
                                TextButton(
                                    onClick = {
                                        selectedAppForMenu = singleSelectedApp
                                        selectedPackages = emptySet()
                                    }
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = "App options",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Info",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { selectedPackages = emptySet() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear selection",
                                    tint = TextSecondary
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onCycleDrawerStyle,
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = resolveComponentBorder()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LayoutModeIcon(
                                        style = uiState.drawerStyle,
                                        tint = AccentWhite,
                                        size = 18.dp
                                    )
                                    Text(
                                        text = when (uiState.drawerStyle) {
                                            AppDrawerStyle.VERTICAL_GRID -> "Vertical"
                                            AppDrawerStyle.HORIZONTAL_GRID -> "Horizontal"
                                            AppDrawerStyle.FOLDERS -> "Category"
                                            AppDrawerStyle.TAB -> "Tabs"
                                            AppDrawerStyle.MINIMAL -> "Minimal"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (uiState.drawerStyle != AppDrawerStyle.MINIMAL) {
                                    Surface(
                                        onClick = { showCategoryFolderOrderDialog = true },
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = resolveComponentBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.SwapVert,
                                                contentDescription = "Reorder categories and folders",
                                                tint = AccentWhite,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Order",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                                if (uiState.hiddenPackages.isNotEmpty()) {
                                    Surface(
                                        onClick = { showEditModeHiddenAppsDialog = true },
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = resolveComponentBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.VisibilityOff,
                                                contentDescription = "Hidden apps",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "${uiState.hiddenPackages.size}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                                if (uiState.drawerStyle != AppDrawerStyle.MINIMAL) {
                                    IconButton(
                                        onClick = {
                                            if (uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID ||
                                                uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID
                                            ) {
                                                showCreateDrawerFolderDialog = true
                                            } else {
                                                showCreateFolderOrTabDialog = true
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = when (uiState.drawerStyle) {
                                                AppDrawerStyle.TAB -> "Create new tab"
                                                AppDrawerStyle.FOLDERS -> "Create new category"
                                                else -> "Create new folder"
                                            },
                                            tint = AccentWhite
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        isDrawerEditMode = false
                                        selectedPackages = emptySet()
                                    },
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
                                            contentDescription = "Done editing",
                                            tint = PureBlack,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Done",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Exposed Home Page drop area (top) + folder drop pills (bottom) + floating Ghost & App Pop-up Menu
        val drag = activeDrag
        if (drag != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (hoveringHomeDrop) AccentWhite else SurfaceDark.copy(alpha = 0.88f),
                border = BorderStroke(
                    width = if (hoveringHomeDrop) 2.dp else 1.dp,
                    color = if (hoveringHomeDrop) AccentWhite else AccentWhite.copy(alpha = 0.55f)
                ),
                shadowElevation = if (hoveringHomeDrop) 12.dp else 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .height(74.dp)
                    .onGloballyPositioned { homeDropBounds = it.boundsInRoot() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = "Home page drop area",
                        tint = if (hoveringHomeDrop) PureBlack else AccentWhite,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (hoveringHomeDrop) "Release to place on Home" else "Home page",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (hoveringHomeDrop) PureBlack else TextPrimary
                        )
                        Text(
                            text = if (drag.packagesToMove.size > 1) {
                                "Drag ${drag.packagesToMove.size} apps here to take them Home"
                            } else {
                                "Drag here to move app to Home"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hoveringHomeDrop) PureBlack.copy(alpha = 0.78f) else TextSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (hoveringCreateFolder) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, AccentWhite),
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { createFolderDropBounds = it.boundsInRoot() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreateNewFolder,
                            contentDescription = null,
                            tint = if (hoveringCreateFolder) PureBlack else AccentWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (drag.packagesToMove.size > 1) "Create category (${drag.packagesToMove.size})" else "Create category",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hoveringCreateFolder) PureBlack else TextPrimary
                        )
                    }
                }

                if (uiState.showDock) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringDockDrop) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, AccentWhite),
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { dockDropBounds = it.boundsInRoot() }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Add to Dock",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringDockDrop) PureBlack else TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    dockDropBounds = null
                }

                if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringLooseDrop) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, AccentWhite),
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { looseDropBounds = it.boundsInRoot() }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Remove from category",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringLooseDrop) PureBlack else TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    looseDropBounds = null
                }
            }

            val ghostOffset = drag.pointerInRoot - rootOriginInRoot
            val stackedApps = remember(drag.leadApp, drag.packagesToMove, uiState.visibleApps) {
                val byPkg = uiState.visibleApps.associateBy { it.packageName }
                buildList {
                    add(drag.leadApp)
                    drag.packagesToMove.forEach { pkg ->
                        val app = byPkg[pkg]
                        if (app != null && app.packageName != drag.leadApp.packageName && size < 3) {
                            add(app)
                        }
                    }
                }
            }
            DragGhostPill(
                stackedApps = stackedApps,
                totalCount = drag.packagesToMove.size,
                offsetX = ghostOffset.x,
                offsetY = ghostOffset.y
            )
        } else {
            createFolderDropBounds = null
            looseDropBounds = null
            dockDropBounds = null
            homeDropBounds = null
        }

        val popupState = appPopupMenu
        if (popupState != null && activeDrag == null) {
            AppPopupMenuOverlay(
                popupState = popupState,
                rootOriginInRoot = rootOriginInRoot,
                rootSizePx = rootSizePx,
                isPinned = popupState.app.packageName in uiState.pinnedPackages,
                isInDock = popupState.app.packageName in uiState.dockPackages,
                isHidden = popupState.app.packageName in uiState.hiddenPackages,
                isEditMode = isDrawerEditMode,
                showDockOption = uiState.showDock,
                isSelf = popupState.app.packageName == selfPackageName,
                canMoveFolder = uiState.drawerStyle.usesCategories || uiState.categories.isNotEmpty(),
                onDismiss = { appPopupMenu = null },
                onSelectMultiple = {
                    selectedPackages = setOf(popupState.app.packageName)
                    appPopupMenu = null
                },
                onTogglePin = {
                    onTogglePin(popupState.app.packageName)
                    appPopupMenu = null
                },
                onToggleDock = {
                    if (popupState.app.packageName in uiState.dockPackages) {
                        onRemoveDockApp(popupState.app.packageName)
                    } else {
                        onAddAppsToDock(setOf(popupState.app.packageName))
                    }
                    appPopupMenu = null
                },
                onMoveFolder = {
                    appPendingCategoryMove = popupState.app
                    appPopupMenu = null
                },
                onHideApp = {
                    onHideApp(popupState.app.packageName)
                    appPopupMenu = null
                },
                onUnhideApp = {
                    onUnhideApp(popupState.app.packageName)
                    appPopupMenu = null
                },
                onOpenAppInfo = {
                    onOpenAppInfo(popupState.app.packageName)
                    appPopupMenu = null
                },
                onUninstallApp = {
                    onUninstallApp(popupState.app.packageName)
                    appPopupMenu = null
                }
            )
        }
    }
    }

    selectedAppForMenu?.let { app ->
        val isPinned = app.packageName in uiState.pinnedPackages
        val isHidden = app.packageName in uiState.hiddenPackages
        val isSelf = app.packageName == selfPackageName

        ModalBottomSheet(
            onDismissRequest = { selectedAppForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(
                        drawable = app.icon,
                        contentDescription = app.label,
                        size = 36.dp,
                        cacheKey = app.packageName,
                        isWorkApp = app.isWorkProfile
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = app.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (isSelf) "Opens Launcher Settings" else app.packageName,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                if (isDrawerEditMode) {
                    SheetActionRow(
                        icon = Icons.Outlined.CreateNewFolder,
                        label = "Select items / Create folder",
                        onClick = {
                            selectedAppForMenu = null
                            selectedPackages = setOf(app.packageName)
                        }
                    )
                    if (uiState.drawerStyle.usesCategories) {
                        SheetActionRow(
                            icon = Icons.Outlined.FolderOpen,
                            label = "Move to category",
                            onClick = {
                                selectedAppForMenu = null
                                appPendingCategoryMove = app
                            }
                        )
                    }
                    SheetActionRow(
                        icon = Icons.Outlined.PushPin,
                        label = if (isPinned) "Unpin from Home" else "Pin to Home",
                        onClick = {
                            onTogglePin(app.packageName)
                            selectedAppForMenu = null
                        }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isHidden) onUnhideApp(app.packageName) else onHideApp(app.packageName)
                            selectedAppForMenu = null
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "Hide App",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isHidden,
                        onCheckedChange = { checked ->
                            if (checked) onHideApp(app.packageName) else onUnhideApp(app.packageName)
                            selectedAppForMenu = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = AccentWhite,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SurfaceElevated
                        )
                    )
                }
                if (!isSelf) {
                    SheetActionRow(
                        icon = Icons.Outlined.Info,
                        label = "App info",
                        onClick = {
                            onOpenAppInfo(app.packageName)
                            selectedAppForMenu = null
                        }
                    )
                    if (!app.isSystemApp) {
                        SheetActionRow(
                            icon = Icons.Outlined.DeleteOutline,
                            label = "Uninstall",
                            onClick = {
                                onUninstallApp(app.packageName)
                                selectedAppForMenu = null
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    val categoryMoveTargets = remember(uiState.drawerStyle, uiState.categories) {
        if (uiState.drawerStyle == AppDrawerStyle.TAB) {
            uiState.categories.ifEmpty { DefaultCategories.initial }
        } else {
            uiState.categories.filter { it.id != "other" }
        }
    }

    appPendingCategoryMove?.let { app ->
        MoveCategoryDialog(
            title = "Move ${app.label}",
            categories = categoryMoveTargets,
            currentCategoryId = uiState.assignments[app.packageName],
            showLooseOption = uiState.drawerStyle == AppDrawerStyle.FOLDERS &&
                (uiState.assignments[app.packageName]?.let { it != "other" } == true),
            onDismiss = { appPendingCategoryMove = null },
            onSelectCategory = { categoryId ->
                onAssignCategory(app.packageName, categoryId)
                appPendingCategoryMove = null
            },
            onMakeLoose = {
                onRemoveAppsFromFolder(setOf(app.packageName))
                appPendingCategoryMove = null
            }
        )
    }

    packagesPendingMoveFolder?.let { pkgs ->
        MoveCategoryDialog(
            title = "Move ${pkgs.size} app${if (pkgs.size == 1) "" else "s"}",
            categories = categoryMoveTargets,
            currentCategoryId = null,
            showLooseOption = uiState.drawerStyle == AppDrawerStyle.FOLDERS,
            onDismiss = { packagesPendingMoveFolder = null },
            onSelectCategory = { categoryId ->
                onMoveAppsToFolder(pkgs, categoryId)
                packagesPendingMoveFolder = null
                selectedPackages = emptySet()
            },
            onMakeLoose = {
                onRemoveAppsFromFolder(pkgs)
                packagesPendingMoveFolder = null
                selectedPackages = emptySet()
            }
        )
    }

    categoryPendingAddApps?.let { cat ->
        val currentGroupApps = if (uiState.drawerStyle == AppDrawerStyle.TAB) {
            tabGroups.firstOrNull { it.category.id == cat.id }?.apps?.mapTo(mutableSetOf()) { it.packageName }.orEmpty()
        } else {
            uiState.visibleApps.filter { uiState.assignments[it.packageName] == cat.id }.mapTo(mutableSetOf()) { it.packageName }
        }
        val availableApps = remember(uiState.visibleApps, currentGroupApps) {
            uiState.visibleApps.filter { it.packageName !in currentGroupApps }
        }
        FolderAddAppsDialog(
            folderName = cat.name,
            availableApps = availableApps,
            onDismiss = { categoryPendingAddApps = null },
            onAddSelected = { picked ->
                onMoveAppsToFolder(picked, cat.id)
                categoryPendingAddApps = null
            }
        )
    }

    if (showCreateFolderOrTabDialog) {
        CreateDrawerFolderOrTabDialog(
            isTabMode = uiState.drawerStyle == AppDrawerStyle.TAB,
            availableApps = uiState.visibleApps.sortedBy { it.label.lowercase() },
            onDismiss = { showCreateFolderOrTabDialog = false },
            onCreate = { name, selectedApps ->
                val cleanName = name.trim()
                onCreateFolderWithApps(cleanName, selectedApps)
                if (uiState.drawerStyle == AppDrawerStyle.TAB) {
                    pendingCreatedTabName = cleanName
                }
                showCreateFolderOrTabDialog = false
            }
        )
    }

    packagesPendingCreateFolder?.let { pkgs ->
        var folderName by remember(pkgs) { mutableStateOf("") }
        val inHvGrid = uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID ||
            uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID
        AlertDialog(
            onDismissRequest = { packagesPendingCreateFolder = null },
            containerColor = SurfaceDark,
            title = {
                Text(
                    if (inHvGrid) "Create Folder (${pkgs.size} app${if (pkgs.size == 1) "" else "s"})"
                    else "Create Category (${pkgs.size} app${if (pkgs.size == 1) "" else "s"})"
                )
            },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    singleLine = true,
                    placeholder = { Text(if (inHvGrid) "Folder name" else "Category name") },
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
                        if (folderName.isNotBlank()) {
                            if (inHvGrid) {
                                val personalOnly = pkgs.filter { pkg ->
                                    uiState.workProfileApps.none { it.packageName == pkg }
                                }.toSet()
                                if (personalOnly.isNotEmpty()) {
                                    onCreateDrawerFolder(folderName, personalOnly, null)
                                }
                            } else {
                                onCreateFolderWithApps(folderName, pkgs)
                            }
                            packagesPendingCreateFolder = null
                            selectedPackages = emptySet()
                        }
                    }
                ) {
                    Text("Create", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { packagesPendingCreateFolder = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showBulkMoveDialog && isSelectionMode) {
        AlertDialog(
            onDismissRequest = { showBulkMoveDialog = false },
            containerColor = resolveComponentContainerColor(),
            title = { Text("Move ${selectedPackages.size} Selected App${if (selectedPackages.size == 1) "" else "s"}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isHvLayout) {
                        SheetActionRow(
                            icon = Icons.Outlined.CreateNewFolder,
                            label = "New Drawer Folder",
                            onClick = {
                                showBulkMoveDialog = false
                                packagesPendingCreateFolder = selectedPackages
                            }
                        )
                        if (uiState.drawerFolders.isNotEmpty()) {
                            SheetActionRow(
                                icon = Icons.Outlined.FolderOpen,
                                label = "Existing Drawer Folder",
                                onClick = {
                                    showBulkMoveDialog = false
                                    packagesPendingMoveDrawerFolder = selectedPackages
                                }
                            )
                        }
                    } else {
                        SheetActionRow(
                            icon = Icons.Outlined.CreateNewFolder,
                            label = if (uiState.drawerStyle == AppDrawerStyle.TAB) "Create New Tab" else "Create New Category",
                            onClick = {
                                showBulkMoveDialog = false
                                packagesPendingCreateFolder = selectedPackages
                            }
                        )
                        SheetActionRow(
                            icon = Icons.Outlined.FolderOpen,
                            label = if (uiState.drawerStyle == AppDrawerStyle.TAB) "Move to Existing Tab" else "Move to Existing Category",
                            onClick = {
                                showBulkMoveDialog = false
                                packagesPendingMoveFolder = selectedPackages
                            }
                        )
                    }
                    SheetActionRow(
                        icon = Icons.Outlined.Home,
                        label = "Add to Home Screen",
                        onClick = {
                            onPinAppsToHome(selectedPackages)
                            selectedPackages = emptySet()
                            showBulkMoveDialog = false
                        }
                    )
                    if (uiState.showDock) {
                        SheetActionRow(
                            icon = Icons.Outlined.Add,
                            label = "Add to Dock",
                            onClick = {
                                onAddAppsToDock(selectedPackages)
                                selectedPackages = emptySet()
                                showBulkMoveDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBulkMoveDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    packagesPendingMoveDrawerFolder?.let { pkgs ->
        val personalOnly = pkgs.filter { pkg ->
            uiState.workProfileApps.none { it.packageName == pkg }
        }.toSet()
        AlertDialog(
            onDismissRequest = { packagesPendingMoveDrawerFolder = null },
            containerColor = resolveComponentContainerColor(),
            title = { Text("Move to Folder") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(uiState.drawerFolders, key = { it.id }) { folder ->
                        Surface(
                            onClick = {
                                if (personalOnly.isNotEmpty()) {
                                    onAddAppsToDrawerFolder(folder.id, personalOnly)
                                }
                                packagesPendingMoveDrawerFolder = null
                                selectedPackages = emptySet()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceDark,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = AccentWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${folder.packages.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { packagesPendingMoveDrawerFolder = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showEditModeHiddenAppsDialog) {
        val hiddenAppsList = remember(uiState.installedApps, uiState.hiddenPackages) {
            uiState.installedApps
                .filter { it.packageName in uiState.hiddenPackages }
                .sortedBy { it.label.lowercase() }
        }
        AlertDialog(
            onDismissRequest = { showEditModeHiddenAppsDialog = false },
            containerColor = resolveComponentContainerColor(),
            title = { Text("Hidden Apps (${hiddenAppsList.size})") },
            text = {
                if (hiddenAppsList.isEmpty()) {
                    Text(
                        text = "No apps are currently hidden.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(hiddenAppsList, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showEditModeHiddenAppsDialog = false
                                        onLaunchApp(app)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconImage(
                                    drawable = app.icon,
                                    contentDescription = app.label,
                                    size = 32.dp,
                                    cacheKey = app.packageName,
                                    isWorkApp = app.isWorkProfile
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = true,
                                    onCheckedChange = { checked ->
                                        if (!checked) {
                                            onUnhideApp(app.packageName)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureBlack,
                                        checkedTrackColor = AccentWhite,
                                        uncheckedThumbColor = TextSecondary,
                                        uncheckedTrackColor = SurfaceElevated
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEditModeHiddenAppsDialog = false }) {
                    Text("Close", color = AccentWhite)
                }
            }
        )
    }

    selectedFolderForMenu?.let { folder ->
        val folderAppsCount = if (uiState.drawerStyle == AppDrawerStyle.TAB) {
            tabGroups.firstOrNull { it.category.id == folder.id }?.apps?.size ?: uiState.appsForCategory(folder.id).size
        } else {
            uiState.appsForCategory(folder.id).size
        }
        ModalBottomSheet(
            onDismissRequest = { selectedFolderForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.drawerStyle != AppDrawerStyle.FOLDERS) {
                        Icon(
                            imageVector = CategoryIcons.iconFor(folder),
                            contentDescription = folder.name,
                            tint = AccentWhite,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(text = folder.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$folderAppsCount app${if (folderAppsCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                SheetActionRow(
                    icon = Icons.Outlined.FolderOpen,
                    label = if (uiState.drawerStyle == AppDrawerStyle.TAB) "Open tab" else "Open category",
                    onClick = {
                        selectedFolderForMenu = null
                        if (uiState.drawerStyle == AppDrawerStyle.TAB) {
                            pendingTabCategoryId = folder.id
                        } else if (openedCategory?.id != folder.id) {
                            onToggleCategory(folder.id)
                        }
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Add,
                    label = "Add apps",
                    onClick = {
                        selectedFolderForMenu = null
                        categoryPendingAddApps = folder
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Edit,
                    label = "Rename category",
                    onClick = {
                        selectedFolderForMenu = null
                        folderToRename = folder
                    }
                )
                if (folder.id != "other") {
                    SheetActionRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Delete Folder/Category",
                        onClick = {
                            selectedFolderForMenu = null
                            if (openedCategory?.id == folder.id) {
                                onToggleCategory(folder.id)
                            }
                            onDeleteCategory(folder.id)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    folderToRename?.let { folder ->
        var newName by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { folderToRename = null },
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
                            onRenameCategory(folder.id, newName)
                            folderToRename = null
                        }
                    }
                ) {
                    Text("Save", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToRename = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showCategoryFolderOrderDialog) {
        DrawerGroupOrderDialog(
            uiState = uiState,
            onReorderCategory = onReorderCategory,
            onReorderTabCategory = onReorderTabCategory,
            onReorderHvItem = onReorderHvItem,
            onDismiss = { showCategoryFolderOrderDialog = false }
        )
    }
}

@Composable
private fun DrawerGroupOrderDialog(
    uiState: LauncherUiState,
    onReorderCategory: (String, Int) -> Unit,
    onReorderTabCategory: (String, Int) -> Unit,
    onReorderHvItem: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    data class OrderRowItem(val id: String, val label: String, val detail: String)

    val items: List<OrderRowItem> = when (uiState.drawerStyle) {
        AppDrawerStyle.FOLDERS -> uiState.orderedCategoriesForFoldersMode().map { cat ->
            OrderRowItem(cat.id, cat.name, "${uiState.appsForCategory(cat.id).size} apps")
        }
        AppDrawerStyle.TAB -> uiState.tabCategoryGroups().map { group ->
            OrderRowItem(group.category.id, group.category.name, "${group.apps.size} apps")
        }
        AppDrawerStyle.HORIZONTAL_GRID, AppDrawerStyle.VERTICAL_GRID ->
            uiState.resolvedHvGridEntries(onlyWork = false)
                .filterNot { it.token == "folder:__work_profile_folder__" }
                .map { slot ->
                    when (slot) {
                        is HvSlotItem.Folder -> OrderRowItem(
                            id = slot.token,
                            label = slot.folder.name,
                            detail = "Folder · ${slot.apps.size} apps"
                        )
                        is HvSlotItem.App -> OrderRowItem(
                            id = slot.token,
                            label = slot.app.label,
                            detail = "App"
                        )
                    }
                }
        AppDrawerStyle.MINIMAL -> emptyList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = when (uiState.drawerStyle) {
                    AppDrawerStyle.FOLDERS -> "Category Order"
                    AppDrawerStyle.TAB -> "Tab Order"
                    else -> "Grid & Folder Order"
                },
                color = TextPrimary
            )
        },
        text = {
            if (items.isEmpty()) {
                Text(
                    text = "No groups available to reorder yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items.size) { index ->
                        val item = items[index]
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            border = resolveComponentBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.detail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (index > 0) {
                                            when (uiState.drawerStyle) {
                                                AppDrawerStyle.FOLDERS -> onReorderCategory(item.id, index - 1)
                                                AppDrawerStyle.TAB -> onReorderTabCategory(item.id, index - 1)
                                                else -> onReorderHvItem(item.id, index - 1)
                                            }
                                        }
                                    },
                                    enabled = index > 0
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.KeyboardArrowUp,
                                        contentDescription = "Move up",
                                        tint = if (index > 0) AccentWhite else TextMuted.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (index < items.lastIndex) {
                                            when (uiState.drawerStyle) {
                                                AppDrawerStyle.FOLDERS -> onReorderCategory(item.id, index + 1)
                                                AppDrawerStyle.TAB -> onReorderTabCategory(item.id, index + 1)
                                                else -> onReorderHvItem(item.id, index + 1)
                                            }
                                        }
                                    },
                                    enabled = index < items.lastIndex
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.KeyboardArrowDown,
                                        contentDescription = "Move down",
                                        tint = if (index < items.lastIndex) AccentWhite else TextMuted.copy(alpha = 0.35f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = AccentWhite)
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryCabinetCard(
    categoryId: String = "",
    title: String,
    apps: List<InstalledApp>,
    matrixSize: Int,
    iconSize: Dp = 40.dp,
    folderAlpha: Float,
    isWorkFolder: Boolean = false,
    showLabels: Boolean = true,
    isEditMode: Boolean = false,
    isHighlighted: Boolean = false,
    isBeingDragged: Boolean = false,
    isDropTargetHovered: Boolean = false,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    modifier: Modifier = Modifier,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onOpenFolder: () -> Unit,
    onLongClickFolder: () -> Unit = {},
    onStartCategoryDrag: (Offset) -> Unit = {},
    onMoveCategoryDrag: (Offset) -> Unit = {},
    onEndCategoryDrag: () -> Unit = {}
) {
    val totalSlots = matrixSize * matrixSize
    val hasOverflow = apps.size > totalSlots
    val directCount = if (hasOverflow) totalSlots - 1 else totalSlots
    val overflowApps = remember(apps, directCount, hasOverflow) {
        if (hasOverflow) apps.drop(directCount) else emptyList()
    }
    val innerPadding = 8.dp
    val cellSpacing = if (matrixSize == 2) 6.dp else 5.dp
    val haptic = LocalHapticFeedback.current
    val touchTracker = LocalDrawerTouchTracker.current
    val currentIsEditMode by rememberUpdatedState(isEditMode)
    val currentOnOpenFolder by rememberUpdatedState(onOpenFolder)
    val currentOnLongClickFolder by rememberUpdatedState(onLongClickFolder)
    val currentOnStartCatDrag by rememberUpdatedState(onStartCategoryDrag)
    val currentOnMoveCatDrag by rememberUpdatedState(onMoveCategoryDrag)
    val currentOnEndCatDrag by rememberUpdatedState(onEndCategoryDrag)
    var cardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Column(
        modifier = modifier.alpha(if (isBeingDragged) 0.45f else 1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isDropTargetHovered) AccentWhite.copy(alpha = 0.25f) else resolveComponentContainerColor(),
            border = resolveComponentBorder(highlighted = isDropTargetHovered || isHighlighted),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .onGloballyPositioned { cardCoords = it }
                .clickable(onClick = onOpenFolder)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    verticalArrangement = Arrangement.spacedBy(cellSpacing)
                ) {
                for (row in 0 until matrixSize) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until matrixSize) {
                            val index = row * matrixSize + col
                            val isLastSlot = (row == matrixSize - 1 && col == matrixSize - 1)
                            if (isLastSlot && overflowApps.isNotEmpty()) {
                                Surface(
                                    onClick = onOpenFolder,
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated.copy(alpha = (0.7f * folderAlpha).coerceIn(0.15f, 0.7f)),
                                    border = BorderStroke(0.75.dp, HairlineBorder.copy(alpha = (0.8f * folderAlpha).coerceIn(0.15f, 0.8f))),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            MiniClusterIcon(overflowApps.getOrNull(0), Modifier.weight(1f).aspectRatio(1f))
                                            MiniClusterIcon(overflowApps.getOrNull(1), Modifier.weight(1f).aspectRatio(1f))
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            MiniClusterIcon(overflowApps.getOrNull(2), Modifier.weight(1f).aspectRatio(1f))
                                            MiniClusterIcon(overflowApps.getOrNull(3), Modifier.weight(1f).aspectRatio(1f))
                                        }
                                    }
                                }
                            } else if (index < directCount) {
                                CabinetAppSlot(
                                    app = apps.getOrNull(index),
                                    iconSize = iconSize,
                                    selectedPackages = selectedPackages,
                                    isSelectionMode = isSelectionMode,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                    onTapApp = onTapApp,
                                    onSelectApp = onSelectApp,
                                    onDragStart = onDragStart,
                                    onDragMove = onDragMove,
                                    onDragEnd = onDragEnd
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }
                }
                if (isWorkFolder) {
                    Surface(
                        shape = CircleShape,
                        color = PureBlack.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = "Work folder",
                                tint = AccentWhite,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(categoryId, isEditMode) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startTime = System.currentTimeMillis()
                            val longPressMs = viewConfiguration.longPressTimeoutMillis
                            val touchSlop = viewConfiguration.touchSlop
                            var dx = 0f
                            var dy = 0f
                            var movedEarly = false
                            var armed = false
                            var dragging = false
                            try {
                                while (true) {
                                    val event = if (!armed && !movedEarly) {
                                        val rem = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                        val timed = withTimeoutOrNull(rem) { awaitPointerEvent() }
                                        if (timed == null) {
                                            armed = true
                                            if (currentIsEditMode) {
                                                touchTracker?.isChildHoldingOrDragging = true
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            continue
                                        }
                                        timed
                                    } else {
                                        awaitPointerEvent()
                                    }
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) {
                                        if (dragging) {
                                            currentOnEndCatDrag()
                                        } else if (armed && currentIsEditMode) {
                                            currentOnLongClickFolder()
                                        } else if (!movedEarly) {
                                            currentOnOpenFolder()
                                        }
                                        break
                                    }
                                    val delta = change.positionChange()
                                    dx += delta.x
                                    dy += delta.y
                                    if (!armed) {
                                        if (hypot(dx, dy) > touchSlop) {
                                            movedEarly = true
                                            break
                                        }
                                    } else if (currentIsEditMode && !dragging) {
                                        if (hypot(dx, dy) > touchSlop) {
                                            dragging = true
                                            change.consume()
                                            val rootPos = cardCoords?.localToRoot(change.position) ?: change.position
                                            currentOnStartCatDrag(rootPos)
                                        }
                                    } else if (dragging) {
                                        change.consume()
                                        val rootPos = cardCoords?.localToRoot(change.position) ?: change.position
                                        currentOnMoveCatDrag(rootPos)
                                    }
                                }
                            } finally {
                                touchTracker?.isChildHoldingOrDragging = false
                            }
                        }
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val cabinetLabelSpec = LocalAdaptiveLabelSpec.current
                if (isWorkFolder) {
                    Icon(
                        imageVector = Icons.Outlined.WorkOutline,
                        contentDescription = null,
                        tint = if (isDropTargetHovered) AccentWhite else cabinetLabelSpec.textColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = cabinetLabelSpec.fontSizeSp.sp,
                        shadow = cabinetLabelSpec.shadow
                    ),
                    color = if (isDropTargetHovered) AccentWhite else cabinetLabelSpec.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.zIndex(1f)
                )
            }
        }
    }
}

@Composable
private fun CabinetAppSlot(
    app: InstalledApp?,
    iconSize: Dp = 40.dp,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    modifier: Modifier = Modifier,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    if (app != null) {
        val isSelected = app.packageName in selectedPackages
        AppDrawerGestureContainer(
            app = app,
            isSelectionMode = isSelectionMode,
            modifier = modifier,
            onTapApp = onTapApp,
            onSelectApp = onSelectApp,
            onDragStart = onDragStart,
            onDragMove = onDragMove,
            onDragEnd = onDragEnd
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AppIconImage(
                    drawable = app.icon,
                    contentDescription = app.label,
                    size = minOf(iconSize, maxWidth, maxHeight),
                    cacheKey = app.packageName,
                    isWorkApp = app.isWorkProfile
                )
                if (isSelected) {
                    SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                }
            }
        }
    } else {
        Spacer(modifier = modifier)
    }
}

@Composable
private fun AppDrawerGestureContainer(
    app: InstalledApp,
    isSelectionMode: Boolean,
    modifier: Modifier = Modifier,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val touchTracker = LocalDrawerTouchTracker.current
    val draggingPackages = LocalDrawerDraggingPackages.current
    val selectedPackages = LocalDrawerSelectedPackages.current
    val isEditMode = LocalDrawerEditMode.current
    val popupHandler = LocalDrawerPopupHandler.current
    val dismissPopup = LocalDrawerPopupDismiss.current
    val isSelected = app.packageName in selectedPackages
    val isBeingDragged = app.packageName in draggingPackages

    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)
    val currentIsEditMode by rememberUpdatedState(isEditMode)
    val currentIsSelected by rememberUpdatedState(isSelected)
    val currentOnTapApp by rememberUpdatedState(onTapApp)
    val currentOnSelectApp by rememberUpdatedState(onSelectApp)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentPopupHandler by rememberUpdatedState(popupHandler)
    val currentDismissPopup by rememberUpdatedState(dismissPopup)

    var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var slotBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var slotCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Box(
        modifier = modifier
            .alpha(if (isBeingDragged) 0f else 1f)
            .onGloballyPositioned { coords ->
                slotCoords = coords
                slotOriginInRoot = coords.positionInRoot()
                slotBoundsInRoot = coords.boundsInRoot()
            }
            .pointerInput(app.packageName) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val wasSelectedAtDown = currentIsSelected
                    val wasSelectionModeAtDown = currentIsSelectionMode
                    val immediateDragAllowed = currentIsEditMode && wasSelectionModeAtDown && wasSelectedAtDown
                    if (immediateDragAllowed) {
                        down.consume()
                        touchTracker?.isChildHoldingOrDragging = true
                    }

                    val startTime = System.currentTimeMillis()
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    val touchSlop = viewConfiguration.touchSlop
                    var totalDx = 0f
                    var totalDy = 0f
                    var movedBeforeLongPress = false
                    var longPressArmed = immediateDragAllowed
                    var dragging = false

                    try {
                        while (true) {
                            val event = if (!longPressArmed && !movedBeforeLongPress) {
                                val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                if (timed == null) {
                                    longPressArmed = true
                                    if (currentIsEditMode) {
                                        touchTracker?.isChildHoldingOrDragging = true
                                    }
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (currentIsEditMode && wasSelectionModeAtDown) {
                                        currentOnSelectApp(app)
                                    } else {
                                        currentPopupHandler?.invoke(app, slotBoundsInRoot)
                                    }
                                    continue
                                }
                                timed
                            } else {
                                awaitPointerEvent()
                            }

                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                if (dragging) {
                                    currentOnDragEnd()
                                } else if (longPressArmed) {
                                    change?.consume()
                                } else if (!movedBeforeLongPress) {
                                    change?.consume()
                                    currentDismissPopup?.invoke()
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
                                    break
                                }
                            } else if (currentIsEditMode && !dragging) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    dragging = true
                                    change.consume()
                                    currentDismissPopup?.invoke()
                                    val rootPos = slotCoords?.localToRoot(change.position)
                                        ?: (slotOriginInRoot + change.position)
                                    currentOnDragStart(app, rootPos)
                                }
                            } else if (dragging) {
                                change.consume()
                                val rootPos = slotCoords?.localToRoot(change.position)
                                    ?: (slotOriginInRoot + change.position)
                                currentOnDragMove(rootPos)
                            }
                        }
                    } finally {
                        touchTracker?.isChildHoldingOrDragging = false
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SelectionCheckBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = AccentWhite,
        border = BorderStroke(1.dp, PureBlack),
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
private fun MiniClusterIcon(app: InstalledApp?, modifier: Modifier = Modifier) {
    if (app != null) {
        BoxWithConstraints(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                size = maxWidth,
                cacheKey = app.packageName,
                isWorkApp = app.isWorkProfile
            )
        }
    } else {
        Spacer(modifier = modifier)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpenedFolderOverlay(
    category: AppCategory,
    apps: List<InstalledApp>,
    columns: Int = 4,
    iconSize: Dp,
    wallpaper: LauncherWallpaper,
    wallpaperRevision: Int,
    showHeaderIcon: Boolean = true,
    isWorkGroup: Boolean = false,
    canAddApps: Boolean = true,
    isEditMode: Boolean = false,
    showLabels: Boolean = true,
    swipeDownToDismiss: Boolean = false,
    transparencyPercent: Int = 20,
    containerPaddingDp: Dp = 20.dp,
    gridSpacingDp: Dp = 8.dp,
    iconLabelGapDp: Dp = 6.dp,
    hoveredSlotIndex: Int? = null,
    draggedPackageName: String? = null,
    onSlotBoundsChanged: (Int, Rect) -> Unit = { _, _ -> },
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    hiddenForDrag: Boolean,
    onCardBoundsChanged: (Rect) -> Unit,
    onDismiss: () -> Unit,
    onAddAppsToFolder: () -> Unit = {},
    onLongClickTitle: () -> Unit = {},
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDarkTheme = LocalLauncherIsDark.current
    val labelSpec = LocalAdaptiveLabelSpec.current
    val folderListState = rememberLazyListState()
    val overlayAlpha = ((100 - transparencyPercent.coerceIn(0, 100)) / 100f).coerceIn(0.18f, 0.94f)
    val backdropColor = when {
        hiddenForDrag -> Color.Transparent
        isDarkTheme -> Color.Black.copy(alpha = overlayAlpha)
        else -> Color(0xFFF5F5F7).copy(alpha = overlayAlpha)
    }
    val overlayTextColor = when {
        overlayAlpha < 0.45f -> labelSpec.textColor
        isDarkTheme -> Color(0xFFF4F4F5)
        else -> Color(0xFF111111)
    }
    val folderSwipeDismissConnection = remember(swipeDownToDismiss, isEditMode, isSelectionMode) {
        var accumulatedPullDown = 0f
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (swipeDownToDismiss &&
                    !isEditMode &&
                    !isSelectionMode &&
                    source == NestedScrollSource.UserInput &&
                    available.y > 0f &&
                    consumed.y == 0f &&
                    folderListState.firstVisibleItemIndex == 0 &&
                    folderListState.firstVisibleItemScrollOffset == 0
                ) {
                    accumulatedPullDown += available.y
                    if (accumulatedPullDown > 96f) {
                        accumulatedPullDown = 0f
                        onDismiss()
                    }
                } else {
                    accumulatedPullDown = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                accumulatedPullDown = 0f
                return Velocity.Zero
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(if (hiddenForDrag) 0f else 1f)
            .background(backdropColor)
            .systemBarsPadding()
            .then(
                if (swipeDownToDismiss && !hiddenForDrag) {
                    Modifier.nestedScroll(folderSwipeDismissConnection)
                } else {
                    Modifier
                }
            )
            .then(
                if (swipeDownToDismiss && !hiddenForDrag && !isEditMode && !isSelectionMode) {
                    Modifier.pointerInput(category.id) {
                        val thresholdPx = 56.dp.toPx()
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var dy = 0f
                            var dx = 0f
                            val startedAtTop = folderListState.firstVisibleItemIndex == 0 &&
                                folderListState.firstVisibleItemScrollOffset == 0
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (startedAtTop && dy > thresholdPx && dy > abs(dx) * 1.15f) {
                                        onDismiss()
                                    }
                                    break
                                }
                                val d = change.positionChange()
                                dx += d.x
                                dy += d.y
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
            .then(
                if (hiddenForDrag) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                }
            )
            .padding(
                start = containerPaddingDp,
                end = containerPaddingDp,
                top = containerPaddingDp,
                bottom = if ((isSelectionMode || isEditMode) && !hiddenForDrag) 96.dp else 28.dp
            )
    ) {
        if (canAddApps && !hiddenForDrag) {
            FolderAddAppsButton(
                onClick = onAddAppsToFolder,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            )
        }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(0.55f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isWorkGroup) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = "Work folder",
                                tint = overlayTextColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else if (showHeaderIcon) {
                            Icon(
                                imageVector = CategoryIcons.iconFor(category),
                                contentDescription = category.name,
                                tint = overlayTextColor,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.SemiBold,
                                shadow = if (overlayAlpha < 0.45f) labelSpec.shadow else null
                            ),
                            color = overlayTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .then(
                                    if (isEditMode) {
                                        Modifier.combinedClickable(
                                            onClick = {},
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onLongClickTitle()
                                            }
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }

                // Immersive palm-reachable zone: apps anchor toward the bottom thumb reach area.
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxWidth()
                        .onGloballyPositioned { onCardBoundsChanged(it.boundsInRoot()) }
                ) {
                    val effectiveColumns = columns.coerceIn(2, 6)
                    val cellWidthDp = maxWidth / effectiveColumns
                    val overlayIconSize = minOf(
                        iconSize,
                        (cellWidthDp - 8.dp).coerceAtLeast(20.dp)
                    )
                    val rowsChunked = apps.chunked(effectiveColumns)
                    LazyColumn(
                        state = folderListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Bottom)
                    ) {
                        items(rowsChunked.size) { rowIdx ->
                            val rowApps = rowsChunked[rowIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(gridSpacingDp)
                            ) {
                                for (i in 0 until effectiveColumns) {
                                    val app = rowApps.getOrNull(i)
                                    val slotIdx = rowIdx * effectiveColumns + i
                                    if (app != null) {
                                        val isSelected = app.packageName in selectedPackages
                                        val isHoveredTarget = hoveredSlotIndex == slotIdx && draggedPackageName != app.packageName
                                        AppDrawerGestureContainer(
                                            app = app,
                                            isSelectionMode = isSelectionMode,
                                            modifier = Modifier
                                                .weight(1f)
                                                .onGloballyPositioned { coords ->
                                                    onSlotBoundsChanged(slotIdx, coords.boundsInRoot())
                                                }
                                                .then(
                                                    if (isHoveredTarget) {
                                                        Modifier.border(1.5.dp, AccentWhite, RoundedCornerShape(14.dp))
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .alpha(if (draggedPackageName == app.packageName) 0.35f else 1f),
                                            onTapApp = onTapApp,
                                            onSelectApp = onSelectApp,
                                            onDragStart = onDragStart,
                                            onDragMove = onDragMove,
                                            onDragEnd = onDragEnd
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                                                    .semantics { contentDescription = app.label },
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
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
                                                        SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                                    }
                                                }
                                                if (showLabels) {
                                                    Spacer(modifier = Modifier.height(iconLabelGapDp))
                                                    Text(
                                                        text = app.label,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontSize = labelSpec.fontSizeSp.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            shadow = if (overlayAlpha < 0.45f) labelSpec.shadow else null
                                                        ),
                                                        color = overlayTextColor,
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
private fun AppPopupMenuOverlay(
    popupState: AppPopupMenuState,
    rootOriginInRoot: Offset,
    rootSizePx: Offset,
    isPinned: Boolean,
    isInDock: Boolean = false,
    isHidden: Boolean = false,
    isEditMode: Boolean = false,
    showDockOption: Boolean = true,
    isSelf: Boolean,
    canMoveFolder: Boolean,
    onDismiss: () -> Unit,
    onSelectMultiple: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleDock: () -> Unit = {},
    onMoveFolder: () -> Unit,
    onHideApp: () -> Unit,
    onUnhideApp: () -> Unit = {},
    onOpenAppInfo: () -> Unit,
    onUninstallApp: () -> Unit
) {
    val density = LocalDensity.current
    var measuredHeightPx by remember(popupState.app.packageName) { mutableStateOf(0f) }
    val cardWidthDp = 224.dp
    val cardWidthPx = with(density) { cardWidthDp.toPx() }
    val estHeightPx = if (measuredHeightPx > 0f) measuredHeightPx else with(density) { 256.dp.toPx() }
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
            color = resolveComponentContainerColor(),
            border = resolveComponentBorder(),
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
                        cacheKey = popupState.app.packageName,
                        isWorkApp = popupState.app.isWorkProfile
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

                if (isEditMode) {
                    PopupMenuRow(
                        icon = Icons.Outlined.Check,
                        label = "Select",
                        onClick = onSelectMultiple
                    )
                    PopupMenuRow(
                        icon = Icons.Outlined.PushPin,
                        label = if (isPinned) "Remove from Home" else "Add to Home",
                        onClick = onTogglePin
                    )
                    if (showDockOption) {
                        PopupMenuRow(
                            icon = if (isInDock) Icons.Outlined.Close else Icons.Outlined.Add,
                            label = if (isInDock) "Remove from Dock" else "Add to Dock",
                            onClick = onToggleDock
                        )
                    }
                    if (canMoveFolder) {
                        PopupMenuRow(
                            icon = Icons.Outlined.FolderOpen,
                            label = "Move to category",
                            onClick = onMoveFolder
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isHidden) onUnhideApp() else onHideApp()
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Hide App",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isHidden,
                        onCheckedChange = { checked ->
                            if (checked) onHideApp() else onUnhideApp()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = AccentWhite,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SurfaceElevated
                        )
                    )
                }
                if (!isSelf) {
                    PopupMenuRow(
                        icon = Icons.Outlined.Info,
                        label = "App info",
                        onClick = onOpenAppInfo
                    )
                    if (!popupState.app.isSystemApp) {
                        PopupMenuRow(
                            icon = Icons.Outlined.DeleteOutline,
                            label = "Uninstall",
                            onClick = onUninstallApp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopupMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CreateDrawerFolderOrTabDialog(
    isTabMode: Boolean,
    availableApps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onCreate: (String, Set<String>) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var folderName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filteredApps = remember(availableApps, searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.isEmpty()) availableApps
        else availableApps.filter { it.label.contains(trimmed, ignoreCase = true) }
    }
    val canCreate = folderName.isNotBlank() && selectedPackages.isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PureBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTabMode) "Create New Tab" else "Create New Category",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTabMode) {
                                "Name your tab and pick apps to include"
                            } else {
                                "Name your category and pick apps to include"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    if (selectedPackages.isNotEmpty()) {
                        TextButton(onClick = { selectedPackages = emptySet() }) {
                            Text("Clear", color = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = folderName,
                            onValueChange = { folderName = it },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = AccentWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            placeholder = {
                                Text(
                                    text = if (isTabMode) "Tab name" else "Category name",
                                    color = TextMuted
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureBlack,
                                unfocusedContainerColor = PureBlack,
                                focusedBorderColor = AccentWhite,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = AccentWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Clear search",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            placeholder = { Text("Search apps to add...", color = TextMuted) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureBlack,
                                unfocusedContainerColor = PureBlack,
                                focusedBorderColor = AccentWhite,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = AccentWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "APPS (${filteredApps.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = if (selectedPackages.isEmpty()) {
                            "Tap apps to select"
                        } else {
                            "${selectedPackages.size} selected"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedPackages.isNotEmpty()) AccentWhite else TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching apps",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredApps.chunked(4)) { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (i in 0 until 4) {
                                    val app = rowApps.getOrNull(i)
                                    if (app != null) {
                                        val isChecked = app.packageName in selectedPackages
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedPackages = if (isChecked) {
                                                    selectedPackages - app.packageName
                                                } else {
                                                    selectedPackages + app.packageName
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isChecked) SurfaceElevated else Color.Transparent,
                                            border = if (isChecked) {
                                                BorderStroke(1.5.dp, AccentWhite)
                                            } else {
                                                BorderStroke(1.dp, Color.Transparent)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box {
                                                    AppIconImage(
                                                        drawable = app.icon,
                                                        contentDescription = app.label,
                                                        size = 44.dp,
                                                        cacheKey = app.packageName,
                                                        isWorkApp = app.isWorkProfile
                                                    )
                                                    if (isChecked) {
                                                        SelectionCheckBadge(
                                                            modifier = Modifier.align(Alignment.TopEnd)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = app.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isChecked) TextPrimary else TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    enabled = canCreate,
                    onClick = { onCreate(folderName, selectedPackages) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentWhite,
                        contentColor = PureBlack,
                        disabledContainerColor = SurfaceElevated,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    val countSuffix = if (selectedPackages.isNotEmpty()) " (${selectedPackages.size})" else ""
                    Text(
                        text = if (isTabMode) "Create Tab$countSuffix" else "Create Category$countSuffix",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (canCreate) PureBlack else TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VerticalTabWheelRail(
    groups: List<TabCategoryGroup>,
    selectedIndex: Int,
    railAlpha: Float,
    collapsible: Boolean = false,
    expanded: Boolean = true,
    isRightSide: Boolean = true,
    hoveredCategoryId: String?,
    isEditMode: Boolean = false,
    onToggleExpanded: () -> Unit = {},
    onTabCoordsChanged: (String, LayoutCoordinates) -> Unit,
    onSelectIndex: (Int) -> Unit,
    onScrubIndex: (Int) -> Unit,
    onLongClickTab: (TabCategoryGroup) -> Unit = {},
    onReorderTab: (String, Int) -> Unit = { _, _ -> }
) {
    val haptic = LocalHapticFeedback.current
    val touchTracker = LocalDrawerTouchTracker.current
    val scrollState = rememberScrollState()
    val itemBounds = remember { mutableStateMapOf<Int, Rect>() }
    var railOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var draggedTabIndex by remember { mutableStateOf<Int?>(null) }
    var tabDragPointerY by remember { mutableStateOf(0f) }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnScrubIndex by rememberUpdatedState(onScrubIndex)
    val currentIsEditMode by rememberUpdatedState(isEditMode)
    val currentOnReorderTab by rememberUpdatedState(onReorderTab)
    val currentGroups by rememberUpdatedState(groups)

    LaunchedEffect(groups) {
        itemBounds.clear()
        draggedTabIndex = null
    }

    LaunchedEffect(selectedIndex, groups.size, scrollState.maxValue) {
        if (scrollState.maxValue > 0 && groups.size > 1) {
            val target = (scrollState.maxValue * selectedIndex.toFloat() / groups.lastIndex.toFloat())
                .roundToInt()
                .coerceIn(0, scrollState.maxValue)
            scrollState.animateScrollTo(target)
        }
    }

    if (collapsible && !expanded) {
        val currentGroup = groups.getOrNull(selectedIndex)
        Surface(
            onClick = onToggleExpanded,
            shape = RoundedCornerShape(20.dp),
            color = resolveComponentContainerColor(),
            border = resolveComponentBorder(),
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentGroup != null) {
                    Icon(
                        imageVector = CategoryIcons.iconFor(currentGroup.category),
                        contentDescription = currentGroup.category.name,
                        tint = AccentWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = "Expand tabs rail",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        return
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = resolveComponentContainerColor().copy(alpha = (railAlpha.coerceAtLeast(0.42f))),
        border = resolveComponentBorder(),
        modifier = Modifier
            .width(104.dp)
            .fillMaxHeight()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (collapsible) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleExpanded)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = if (isRightSide) Arrangement.Start else Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SwapHoriz,
                        contentDescription = "Collapse tabs rail",
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tabs",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f))
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { coords -> railOriginInRoot = coords.positionInRoot() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .pointerInput(groups.size, isEditMode) {
                            val touchSlop = viewConfiguration.touchSlop
                            val longPressMs = viewConfiguration.longPressTimeoutMillis
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startIdx = itemBounds.entries.firstOrNull { (_, r) ->
                                    r.contains(Offset(r.center.x, railOriginInRoot.y + down.position.y))
                                }?.key
                                var totalDy = 0f
                                var scrubbing = false
                                var reordering = false
                                var armedForReorder = false
                                val startTime = System.currentTimeMillis()
                                try {
                                    while (true) {
                                        val event = if (currentIsEditMode && !armedForReorder && !scrubbing && startIdx != null) {
                                            val rem = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                            val timed = withTimeoutOrNull(rem) { awaitPointerEvent() }
                                            if (timed == null) {
                                                armedForReorder = true
                                                touchTracker?.isChildHoldingOrDragging = true
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                draggedTabIndex = startIdx
                                                tabDragPointerY = railOriginInRoot.y + down.position.y
                                                continue
                                            }
                                            timed
                                        } else {
                                            awaitPointerEvent()
                                        }
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            val dIdx = draggedTabIndex
                                            if (reordering && dIdx != null) {
                                                val sourceCat = currentGroups.getOrNull(dIdx)?.category
                                                val dropIdx = itemBounds.entries.minByOrNull { (_, rect) ->
                                                    abs(rect.center.y - tabDragPointerY)
                                                }?.key
                                                if (sourceCat != null && dropIdx != null && dropIdx != dIdx) {
                                                    currentOnReorderTab(sourceCat.id, dropIdx)
                                                }
                                            }
                                            draggedTabIndex = null
                                            break
                                        }
                                        val dy = change.positionChange().y
                                        totalDy += dy
                                        if (armedForReorder) {
                                            if (!reordering && abs(totalDy) > touchSlop) {
                                                reordering = true
                                            }
                                            if (reordering) {
                                                change.consume()
                                                tabDragPointerY = railOriginInRoot.y + change.position.y
                                            }
                                        } else {
                                            val railOverflowing = scrollState.maxValue > 0
                                            if (!scrubbing && !railOverflowing && abs(totalDy) > touchSlop) {
                                                scrubbing = true
                                                touchTracker?.isChildHoldingOrDragging = true
                                            }
                                            if (scrubbing) {
                                                change.consume()
                                                val pointerRootY = railOriginInRoot.y + change.position.y
                                                val targetIdx = itemBounds.entries
                                                    .minByOrNull { (_, rect) ->
                                                        when {
                                                            pointerRootY < rect.top -> rect.top - pointerRootY
                                                            pointerRootY > rect.bottom -> pointerRootY - rect.bottom
                                                            else -> 0f
                                                        }
                                                    }?.key
                                                if (targetIdx != null && targetIdx != currentSelectedIndex) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    currentOnScrubIndex(targetIdx)
                                                }
                                            }
                                        }
                                    }
                                } finally {
                                    draggedTabIndex = null
                                    touchTracker?.isChildHoldingOrDragging = false
                                }
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val hoveredDropIdx = if (draggedTabIndex != null) {
                        itemBounds.entries.minByOrNull { (_, rect) ->
                            abs(rect.center.y - tabDragPointerY)
                        }?.key
                    } else null
                    groups.forEachIndexed { idx, group ->
                        val isSelected = idx == selectedIndex
                        val isHovered = hoveredCategoryId == group.category.id ||
                            (hoveredDropIdx == idx && draggedTabIndex != idx)
                        val isDragged = draggedTabIndex == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isHovered -> AccentWhite.copy(alpha = 0.28f)
                                isSelected -> AccentWhite
                                else -> Color.Transparent
                            },
                            border = when {
                                isDragged -> BorderStroke(1.5.dp, AccentWhite)
                                isHovered && !isSelected -> BorderStroke(1.5.dp, AccentWhite)
                                else -> null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (isDragged) 0.55f else 1f)
                                .clip(RoundedCornerShape(14.dp))
                                .onGloballyPositioned { coords ->
                                    itemBounds[idx] = coords.boundsInRoot()
                                    onTabCoordsChanged(group.category.id, coords)
                                }
                                .combinedClickable(
                                    onClick = { onSelectIndex(idx) },
                                    onLongClick = { if (isEditMode) onLongClickTab(group) }
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (group.category.id == "work") {
                                    Icon(
                                        imageVector = Icons.Outlined.WorkOutline,
                                        contentDescription = "Work",
                                        tint = if (isSelected) PureBlack else TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = group.category.name,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = when {
                                        isSelected -> PureBlack
                                        isHovered -> AccentWhite
                                        else -> TextPrimary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppGridRow(
    apps: List<InstalledApp>,
    columns: Int = 4,
    iconSize: Dp = 60.dp,
    rowHeight: Dp? = null,
    showLabels: Boolean = true,
    colSpacingDp: Dp = 8.dp,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    val labelSpec = LocalAdaptiveLabelSpec.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (rowHeight != null) Modifier.height(rowHeight) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(if (rowHeight != null) 0.dp else colSpacingDp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until columns) {
            val app = apps.getOrNull(i)
            if (app != null) {
                val isSelected = app.packageName in selectedPackages
                AppDrawerGestureContainer(
                    app = app,
                    isSelectionMode = isSelectionMode,
                    modifier = Modifier
                        .weight(1f)
                        .then(if (rowHeight != null) Modifier.fillMaxHeight() else Modifier)
                        .semantics { contentDescription = app.label },
                    onTapApp = onTapApp,
                    onSelectApp = onSelectApp,
                    onDragStart = onDragStart,
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd
                ) {
                    val effectiveIconSize = if (rowHeight != null) {
                        minOf(
                            iconSize,
                            (rowHeight - if (showLabels) (labelSpec.fontSizeSp + 16).dp else 6.dp).coerceAtLeast(20.dp)
                        )
                    } else {
                        iconSize
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (rowHeight != null) {
                                    Modifier
                                        .fillMaxHeight()
                                        .padding(horizontal = 2.dp)
                                } else {
                                    Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                }
                            ),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(effectiveIconSize),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIconImage(
                                drawable = app.icon,
                                contentDescription = app.label,
                                size = effectiveIconSize,
                                cacheKey = app.packageName,
                                isWorkApp = app.isWorkProfile
                            )
                            if (isSelected) {
                                SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                            }
                        }
                        if (showLabels) {
                            Spacer(modifier = Modifier.height(if (rowHeight != null && rowHeight < 64.dp) 2.dp else 5.dp))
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
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SheetActionRow(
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
private fun MoveCategoryDialog(
    title: String,
    categories: List<AppCategory>,
    currentCategoryId: String?,
    showLooseOption: Boolean,
    onDismiss: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onMakeLoose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showLooseOption) {
                    item(key = "__loose__") {
                        Surface(
                            onClick = onMakeLoose,
                            shape = RoundedCornerShape(10.dp),
                            color = PureBlack,
                            border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Remove from category (Loose)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = AccentWhite,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                items(categories, key = { it.id }) { category ->
                    val isSelected = category.id == currentCategoryId
                    Surface(
                        onClick = { onSelectCategory(category.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) SurfaceElevated else PureBlack,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Text(
                                    text = "Current",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

private const val UNCATEGORIZED_ID = "__uncategorized__"

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerMixedGridRow(
    entries: List<HvSlotItem>,
    columns: Int = 4,
    iconSize: Dp = 60.dp,
    rowHeight: Dp? = null,
    showLabels: Boolean = true,
    colSpacingDp: Dp = 8.dp,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    isEditMode: Boolean = false,
    hoveredFolderId: String? = null,
    hoveredAppPackage: String? = null,
    hoveredReorderToken: String? = null,
    draggedFolderId: String? = null,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onOpenFolder: (DrawerFolderItem) -> Unit,
    onLongPressFolder: (DrawerFolderItem) -> Unit,
    onFolderDragStart: (DrawerFolderItem, Offset) -> Unit = { _, _ -> },
    onFolderDragMove: (Offset) -> Unit = {},
    onFolderDragEnd: () -> Unit = {},
    onFolderCoordsChanged: (String, LayoutCoordinates) -> Unit,
    onAppCoordsChanged: (String, LayoutCoordinates) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    val labelSpec = LocalAdaptiveLabelSpec.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (rowHeight != null) Modifier.height(rowHeight) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(if (rowHeight != null) 0.dp else colSpacingDp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until columns) {
            when (val entry = entries.getOrNull(i)) {
                is HvSlotItem.Folder -> {
                    val isReorderTarget = hoveredReorderToken == entry.token
                    DrawerFolderGridTile(
                        folder = entry.folder,
                        apps = entry.apps,
                        iconSize = iconSize,
                        rowHeight = rowHeight,
                        showLabels = showLabels,
                        isWorkFolder = entry.isWorkFolder,
                        isEditMode = isEditMode,
                        isDragged = draggedFolderId == entry.folder.id,
                        isDropTargetHovered = hoveredFolderId == entry.folder.id || isReorderTarget,
                        modifier = Modifier
                            .weight(1f)
                            .then(if (rowHeight != null) Modifier.fillMaxHeight() else Modifier)
                            .onGloballyPositioned { coords -> onFolderCoordsChanged(entry.folder.id, coords) },
                        onOpenFolder = { onOpenFolder(entry.folder) },
                        onLongPressFolder = { onLongPressFolder(entry.folder) },
                        onDragStart = { rootPos -> onFolderDragStart(entry.folder, rootPos) },
                        onDragMove = onFolderDragMove,
                        onDragEnd = onFolderDragEnd
                    )
                }
                is HvSlotItem.App -> {
                    val app = entry.app
                    val isSelected = app.packageName in selectedPackages
                    val isHoveredTarget = hoveredAppPackage == app.packageName
                    val isReorderTarget = hoveredReorderToken == entry.token
                    AppDrawerGestureContainer(
                        app = app,
                        isSelectionMode = isSelectionMode,
                        modifier = Modifier
                            .weight(1f)
                            .then(if (rowHeight != null) Modifier.fillMaxHeight() else Modifier)
                            .onGloballyPositioned { coords -> onAppCoordsChanged(app.packageName, coords) }
                            .semantics { contentDescription = app.label },
                        onTapApp = onTapApp,
                        onSelectApp = onSelectApp,
                        onDragStart = onDragStart,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd
                    ) {
                        val effectiveIconSize = if (rowHeight != null) {
                            minOf(
                                iconSize,
                                (rowHeight - if (showLabels) (labelSpec.fontSizeSp + 16).dp else 6.dp).coerceAtLeast(20.dp)
                            )
                        } else {
                            iconSize
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (rowHeight != null) {
                                        Modifier
                                            .fillMaxHeight()
                                            .padding(horizontal = 2.dp)
                                    } else {
                                        Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                    }
                                ),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (isHoveredTarget || isReorderTarget) {
                                            Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(
                                                    if (isHoveredTarget) 2.dp else 1.5.dp,
                                                    if (isHoveredTarget) AccentWhite else AccentWhite.copy(alpha = 0.55f),
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .padding(2.dp)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(modifier = Modifier.size(effectiveIconSize), contentAlignment = Alignment.Center) {
                                    AppIconImage(
                                        drawable = app.icon,
                                        contentDescription = app.label,
                                        size = effectiveIconSize,
                                        cacheKey = app.packageName,
                                        isWorkApp = app.isWorkProfile
                                    )
                                    if (isSelected) {
                                        SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                    }
                                }
                            }
                            if (showLabels) {
                                Spacer(modifier = Modifier.height(if (rowHeight != null && rowHeight < 64.dp) 2.dp else 5.dp))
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
                null -> Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerFolderGridTile(
    folder: DrawerFolderItem,
    apps: List<InstalledApp>,
    iconSize: Dp,
    rowHeight: Dp? = null,
    showLabels: Boolean = true,
    isWorkFolder: Boolean = false,
    isEditMode: Boolean = false,
    isDragged: Boolean = false,
    isDropTargetHovered: Boolean = false,
    modifier: Modifier = Modifier,
    onOpenFolder: () -> Unit,
    onLongPressFolder: () -> Unit,
    onDragStart: (Offset) -> Unit = {},
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    val labelSpec = LocalAdaptiveLabelSpec.current
    val haptic = LocalHapticFeedback.current
    val touchTracker = LocalDrawerTouchTracker.current
    val currentIsEditMode by rememberUpdatedState(isEditMode)
    val currentIsWorkFolder by rememberUpdatedState(isWorkFolder)
    val currentOnOpenFolder by rememberUpdatedState(onOpenFolder)
    val currentOnLongPressFolder by rememberUpdatedState(onLongPressFolder)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    var tileCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Column(
        modifier = modifier
            .alpha(if (isDragged) 0.4f else 1f)
            .onGloballyPositioned { tileCoords = it }
            .pointerInput(folder.id, isEditMode, isWorkFolder) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startTime = System.currentTimeMillis()
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    val touchSlop = viewConfiguration.touchSlop
                    var totalDx = 0f
                    var totalDy = 0f
                    var movedEarly = false
                    var longPressArmed = false
                    var dragging = false
                    try {
                        while (true) {
                            val event = if (!longPressArmed && !movedEarly) {
                                val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                if (timed == null) {
                                    longPressArmed = true
                                    if (currentIsEditMode && !currentIsWorkFolder) {
                                        touchTracker?.isChildHoldingOrDragging = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    continue
                                }
                                timed
                            } else {
                                awaitPointerEvent()
                            }
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                if (dragging) {
                                    currentOnDragEnd()
                                } else if (longPressArmed && currentIsEditMode && !currentIsWorkFolder) {
                                    currentOnLongPressFolder()
                                } else if (!movedEarly) {
                                    currentOnOpenFolder()
                                }
                                break
                            }
                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            if (!longPressArmed) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    movedEarly = true
                                    break
                                }
                            } else if (currentIsEditMode && !currentIsWorkFolder && !dragging) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    dragging = true
                                    change.consume()
                                    val rootPos = tileCoords?.localToRoot(change.position) ?: change.position
                                    currentOnDragStart(rootPos)
                                }
                            } else if (dragging) {
                                change.consume()
                                val rootPos = tileCoords?.localToRoot(change.position) ?: change.position
                                currentOnDragMove(rootPos)
                            }
                        }
                    } finally {
                        touchTracker?.isChildHoldingOrDragging = false
                    }
                }
            }
            .then(
                if (rowHeight != null) {
                    Modifier.padding(horizontal = 2.dp)
                } else {
                    Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                }
            )
            .semantics { contentDescription = "${folder.name} folder" },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val previewApps = apps.take(4)
        val effectiveFolderSize = if (rowHeight != null) {
            minOf(
                iconSize,
                (rowHeight - if (showLabels) (labelSpec.fontSizeSp + 16).dp else 6.dp).coerceAtLeast(20.dp)
            )
        } else {
            iconSize
        }
        Box(
            modifier = Modifier.size(effectiveFolderSize),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.size(effectiveFolderSize)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDropTargetHovered) AccentWhite.copy(alpha = 0.25f) else resolveComponentContainerColor(),
                    border = resolveComponentBorder(highlighted = isDropTargetHovered),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (previewApps.isEmpty()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = if (isWorkFolder) Icons.Outlined.WorkOutline else Icons.Outlined.FolderOpen,
                                contentDescription = folder.name,
                                tint = AccentWhite,
                                modifier = Modifier.size((effectiveFolderSize * 0.48f).coerceAtLeast(16.dp))
                            )
                        }
                    } else {
                        val miniIconSize = ((effectiveFolderSize - 12.dp) / 2f).coerceAtLeast(10.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            for (row in 0 until 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (col in 0 until 2) {
                                        val app = previewApps.getOrNull(row * 2 + col)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (app != null) {
                                                AppIconImage(
                                                    drawable = app.icon,
                                                    contentDescription = app.label,
                                                    size = miniIconSize,
                                                    cacheKey = app.packageName,
                                                    isWorkApp = app.isWorkProfile
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (isWorkFolder) {
                    Surface(
                        shape = CircleShape,
                        color = PureBlack.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 3.dp, y = 3.dp)
                            .size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = "Work folder",
                                tint = AccentWhite,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }
        if (showLabels) {
            Spacer(modifier = Modifier.height(if (rowHeight != null && rowHeight < 64.dp) 2.dp else 5.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.zIndex(1f)
            ) {
                Icon(
                    imageVector = if (isWorkFolder) Icons.Outlined.WorkOutline else Icons.Outlined.FolderOpen,
                    contentDescription = null,
                    tint = labelSpec.textColor.copy(alpha = 0.82f),
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = labelSpec.fontSizeSp.sp,
                        shadow = labelSpec.shadow
                    ),
                    color = labelSpec.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentAppsDrawerRow(
    apps: List<InstalledApp>,
    iconSize: Dp,
    showLabels: Boolean,
    suppressForMorph: Boolean,
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    val labelSpec = LocalAdaptiveLabelSpec.current
    val surfaceCfg = LocalComponentSurfaceConfig.current
    val isDark = LocalLauncherIsDark.current
    val recentLabelColor = when {
        surfaceCfg.opaqueFilterPercent <= 40 -> labelSpec.textColor
        isDark -> Color(0xFFF4F4F5)
        else -> Color(0xFF111111)
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (suppressForMorph) 0f else 1f)
            .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "RECENT APPS",
                style = MaterialTheme.typography.labelSmall,
                color = recentLabelColor.copy(alpha = 0.70f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                apps.forEach { app ->
                    val isSelected = app.packageName in selectedPackages
                    AppDrawerGestureContainer(
                        app = app,
                        isSelectionMode = isSelectionMode,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = app.label },
                        onTapApp = onTapApp,
                        onSelectApp = onSelectApp,
                        onDragStart = onDragStart,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp, horizontal = 2.dp),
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
                                if (isSelected) {
                                    SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                }
                            }
                            if (showLabels) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = labelSpec.fontSizeSp.sp
                                    ),
                                    color = recentLabelColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.zIndex(1f)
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
private fun MinimalDrawerTextRow(
    apps: List<InstalledApp>,
    columns: Int,
    selectedPackages: Set<String>,
    isEditMode: Boolean,
    onTapApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp, Rect) -> Unit
) {
    val labelSpec = LocalAdaptiveLabelSpec.current
    val haptic = LocalHapticFeedback.current
    val safeCols = columns.coerceIn(1, 2)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (idx in 0 until safeCols) {
            val app = apps.getOrNull(idx)
            if (app == null) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                val isSelected = app.packageName in selectedPackages
                var rowCoords by remember(app.packageName) { mutableStateOf<LayoutCoordinates?>(null) }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) AccentWhite.copy(alpha = 0.16f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, AccentWhite) else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .onGloballyPositioned { rowCoords = it }
                        .combinedClickable(
                            onClick = { onTapApp(app) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val rect = rowCoords?.boundsInRoot() ?: Rect.Zero
                                onLongPressApp(app, rect)
                            }
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = labelSpec.fontSizeSp.sp,
                                fontWeight = FontWeight.Normal,
                                shadow = labelSpec.shadow
                            ),
                            color = labelSpec.textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            SelectionCheckBadge()
                        } else if (isEditMode) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(labelSpec.textColor.copy(alpha = 0.35f))
                            )
                        }
                    }
                }
            }
        }
    }
}
