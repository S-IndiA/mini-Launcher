package com.minimal.launcher.ui

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.roundToInt
import com.minimal.launcher.R
import com.minimal.launcher.caffeine.CaffeineController
import com.minimal.launcher.caffeine.CaffeineTileService
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.data.ChangelogCatalog
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerSearchShape
import com.minimal.launcher.data.DrawerTransitionStyle
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherFontStyle
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.LauncherThemeMode
import com.minimal.launcher.data.LiveGridEditorTarget
import com.minimal.launcher.data.MinimalHorizontalAlign
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.PageIndicatorStyle
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.data.TabRailAlignment
import com.minimal.launcher.data.ThirdPartyIconPack
import com.minimal.launcher.data.WorkPlacementOrder
import com.minimal.launcher.data.WorkProfileDisplayMode
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.LayoutModeIcon
import com.minimal.launcher.ui.components.WallpaperBackground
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

enum class SettingsSubMenu(val id: String, val title: String) {
    ROOT("root", "Launcher Settings"),
    HOME_SCREEN("home_screen", "Home Screen"),
    DOCK("dock", "Dock"),
    DOCK_APPS("dock_apps", "Dock Apps"),
    MINIMAL_APPS("minimal_apps", "Pinned Text Apps"),
    LAYOUTS("layouts", "App Drawer"),
    PERSONALIZE("personalize", "Personalization"),
    WALLPAPER("wallpaper", "Wallpaper"),
    LOOK_AND_FEEL("look_and_feel", "Icon Packs & Look"),
    CATEGORIES("categories", "Category Settings"),
    CATEGORY_APPS("category_apps", "Sort Category Apps"),
    CATEGORY_ORDER("category_order", "Category & Folder Order"),
    GESTURES("gestures", "Gestures"),
    GESTURE_ACTION("gesture_action", "Gesture Action"),
    HIDDEN_APPS("hidden_apps", "Hidden Apps"),
    SYSTEM_UPDATES("system_updates", "System & Updates"),
    MISCELLANEOUS("miscellaneous", "Miscellaneous");

    fun parentMenu(): SettingsSubMenu? = when (this) {
        ROOT -> null
        WALLPAPER, LOOK_AND_FEEL -> PERSONALIZE
        DOCK, MINIMAL_APPS -> HOME_SCREEN
        DOCK_APPS -> DOCK
        CATEGORY_ORDER, CATEGORIES, HIDDEN_APPS -> LAYOUTS
        CATEGORY_APPS -> CATEGORIES
        GESTURES -> ROOT
        GESTURE_ACTION -> GESTURES
        MISCELLANEOUS -> ROOT
        else -> ROOT
    }

    companion object {
        fun fromId(id: String?): SettingsSubMenu = when (id) {
            "app_drawer" -> LAYOUTS
            "appearance", "theme" -> PERSONALIZE
            "icon_pack" -> LOOK_AND_FEEL
            "gestures_system" -> SYSTEM_UPDATES
            else -> entries.firstOrNull { it.id == id } ?: ROOT
        }
    }
}

private enum class SettingsBackupFormat(val label: String) {
    JSON("JSON Backup (.json)"),
    ZIP("Archive (.zip)")
}

private data class SettingsSearchEntry(
    val title: String,
    val subtitle: String,
    val keywords: String,
    val targetMenu: SettingsSubMenu,
    val openWorkDialog: Boolean = false
)

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    activeSubMenu: SettingsSubMenu = SettingsSubMenu.ROOT,
    editingCategoryId: String? = null,
    editingGestureSlot: Pair<String, String>? = null,
    getScrollPosition: (SettingsSubMenu) -> Pair<Int, Int> = { 0 to 0 },
    onSubMenuChange: (SettingsSubMenu) -> Unit = {},
    onOpenCategoryAppsEditor: (String) -> Unit = {},
    onOpenGestureActionEditor: (String, String) -> Unit = { _, _ -> },
    onScrollPositionChange: (SettingsSubMenu, Int, Int) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
    onAddWidgetToHome: () -> Unit = {},
    onSelectThemeMode: (LauncherThemeMode) -> Unit = {},
    onSelectDrawerStyle: (AppDrawerStyle) -> Unit,
    onToggleCategoriesAlignBottom: (Boolean) -> Unit = {},
    onToggleTabsAlignBottom: (Boolean) -> Unit = {},
    onSelectFolderSortMode: (FolderSortMode) -> Unit,
    onSetDrawerBackgroundColor: (Long) -> Unit = {},
    onPickCustomDrawerBackgroundImage: () -> Unit = {},
    onSelectDrawerBackgroundFilter: (DrawerBackgroundFilter) -> Unit = {},
    onDrawerFilterIntensityChange: (Int) -> Unit = {},
    onSetDrawerFilterCustomColor: (Long) -> Unit = {},
    onSelectHorizontalPageIndicatorStyle: (PageIndicatorStyle) -> Unit = {},
    onToggleHorizontalLoopPages: (Boolean) -> Unit = {},
    onToggleVerticalFastScrollbar: (Boolean) -> Unit = {},
    onSelectTabRailAlignment: (TabRailAlignment) -> Unit = {},
    onToggleTabRailCollapsible: (Boolean) -> Unit = {},
    onToggleRememberLastOpenTab: (Boolean) -> Unit = {},
    onToggleTabCategoryVisibility: (String) -> Unit = {},
    onUpdateHomeLabelStyle: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit = {},
    onUpdateDockLabelStyle: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit = {},
    onUpdateUnifiedDrawerLabelStyle: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit = {},
    onUpdateDrawerLabelStyle: (AppDrawerStyle, (SectionLabelStyle) -> SectionLabelStyle) -> Unit = { _, _ -> },
    onUpdateCategoryAppsLabelStyle: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit = {},
    onSelectIconPack: (IconPackMode) -> Unit,
    onSelectThirdPartyIconPack: (String) -> Unit,
    onSelectIconShape: (AppIconShape) -> Unit = {},
    onSelectWorkIconShape: (AppIconShape) -> Unit = {},
    onToggleWorkIconShapeSameAsPersonal: (Boolean) -> Unit = {},
    onToggleUseThemedIcons: (Boolean) -> Unit = {},
    onSelectFontStyle: (LauncherFontStyle) -> Unit = {},
    onSelectHomeMode: (HomeMode) -> Unit = {},
    onToggleMinimalPinnedPackage: (String) -> Unit = {},
    onMoveMinimalPinnedApp: (Int, Int) -> Unit = { _, _ -> },
    onSetMinimalColumns: (Int) -> Unit = {},
    onSetMinimalClockSizeSp: (Int) -> Unit = {},
    onSetMinimalHorizontalAlignFraction: (Float) -> Unit = {},
    onSetMinimalVerticalAlignFraction: (Float) -> Unit = {},
    onToggleMinimalTwoColumns: (Boolean) -> Unit = {},
    onToggleMinimalUseRecentAppsWhenEmpty: (Boolean) -> Unit = {},
    onToggleDockUseRecentAppsWhenEmpty: (Boolean) -> Unit = {},
    onSetMinimalLabelSizeSp: (Int) -> Unit = {},
    onToggleMinimalShowClock: (Boolean) -> Unit = {},
    onToggleMinimalShowDate: (Boolean) -> Unit = {},
    onToggleMinimalShowWeather: (Boolean) -> Unit = {},
    onSelectMinimalHorizontalAlign: (MinimalHorizontalAlign) -> Unit = {},
    onToggleMinimalAlignFromBottom: (Boolean) -> Unit = {},
    onSelectMinimalTextColorMode: (MinimalTextColorMode) -> Unit = {},
    onSetMinimalCustomTextColor: (Long) -> Unit = {},
    onSetCaffeineEnabled: (Boolean) -> Unit = {},
    onSetCaffeineTimeoutMinutes: (Int) -> Unit = {},
    onDockIconSizeChange: (Int) -> Unit,
    onHomeIconSizeChange: (Int) -> Unit,
    onDrawerIconSizeChange: (Int) -> Unit,
    onDockIconSizeSameAsHomeChange: (Boolean) -> Unit = {},
    onDrawerIconSizeSameAsHomeChange: (Boolean) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onToggleShowDockLabels: (Boolean) -> Unit = {},
    onToggleShowDock: (Boolean) -> Unit,
    onToggleShowRecentApps: (Boolean) -> Unit = {},
    onToggleRecentAppsAlignBottom: (Boolean) -> Unit = {},
    onToggleDrawerSearchAlignBottom: (Boolean) -> Unit = {},
    onSelectDrawerSearchShape: (DrawerSearchShape) -> Unit = {},
    onDrawerSearchSizeChange: (Int) -> Unit = {},
    onClosedFolderGridScaleChange: (Int) -> Unit = {},
    onOpenFolderOpacityChange: (Int) -> Unit = {},
    onToggleDrawerFoldersFirst: (Boolean) -> Unit = {},
    onSelectDrawerTransitionStyle: (DrawerTransitionStyle) -> Unit = {},
    onToggleDockApp: (String) -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onPickCustomWallpaperImage: () -> Unit,
    onOpenSystemWallpaperPicker: () -> Unit,
    onToggleShowHomeApps: (Boolean) -> Unit,
    onToggleUseHomeSubgrid: (Boolean) -> Unit = {},
    onToggleAllowHomeOverlap: (Boolean) -> Unit,
    onToggleAutoAddNewApps: (Boolean) -> Unit,
    onSetHomeGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDrawerGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDockGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetGestureAction: (String, GestureAction) -> Unit,
    onSetGestureAppTarget: (String, String?) -> Unit = { _, _ -> },
    onSelectWorkProfileMode: (WorkProfileDisplayMode) -> Unit = {},
    onToggleWorkProfileInHvAsFolder: (Boolean) -> Unit = {},
    onSelectWorkPlacementOrder: (WorkPlacementOrder) -> Unit = {},
    onReorderCategory: (String, Int) -> Unit = { _, _ -> },
    onReorderTabCategory: (String, Int) -> Unit = { _, _ -> },
    onReorderHvDrawerItem: (String, Int) -> Unit = { _, _ -> },
    onSetCategoryCustomOrder: (List<String>) -> Unit = {},
    onSetTabCategoryCustomOrder: (List<String>) -> Unit = {},
    onSetHvDrawerCustomOrder: (List<String>) -> Unit = {},
    onOpenLiveGridEditor: (LiveGridEditorTarget) -> Unit = {},
    onExportBackupJson: () -> Unit = {},
    onExportBackupZip: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onImportHandoverLayout: () -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
    onAddCategory: (String, String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAssignAppsToCategory: (Set<String>, String) -> Unit,
    onUnhideApp: (String) -> Unit,
    onHideApp: (String) -> Unit = {},
    onRestartLauncher: () -> Unit = {},
    onRerunSetup: () -> Unit,
    onFactoryReset: () -> Unit = {},
    onSetDefaultLauncher: () -> Unit
) {
    var settingsSearchQuery by remember { mutableStateOf("") }
    var showAddCategory by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<AppCategory?>(null) }
    var showFactoryResetConfirm by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    var showWorkProfileDialog by remember { mutableStateOf(false) }
    var showRestorePickerDialog by remember { mutableStateOf(false) }
    var selectedBackupFormat by remember { mutableStateOf(SettingsBackupFormat.JSON) }
    var showGestureAppPickerSlot by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        runCatching {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            val activity = context as? Activity
            val token = activity?.currentFocus?.windowToken ?: activity?.window?.decorView?.windowToken
            if (token != null) imm?.hideSoftInputFromWindow(token, 0)
        }
    }

    val searchIndex = remember {
        listOf(
            SettingsSearchEntry("Home Screen Mode & Layout", "Standard Grid or Minimal Text, Clock Size, Widgets", "home mode minimal clock size widgets subgrid overlap", SettingsSubMenu.HOME_SCREEN),
            SettingsSearchEntry("Live Home Grid", "Columns & Rows live overlay (${LauncherInputValidator.DEFAULT_HOME_GRID_COLS}x${LauncherInputValidator.DEFAULT_HOME_GRID_ROWS})", "home grid columns rows live overlay", SettingsSubMenu.HOME_SCREEN),
            SettingsSearchEntry("Dock Settings & Enable Dock", "1-tap Enable Dock checkbox, Dock grid & pinned apps", "dock enable checkbox grid columns rows recent apps", SettingsSubMenu.DOCK),
            SettingsSearchEntry("Minimal Home & Clock Size", "Clock size slider, Widgets page, Pinned favorites, Alignment", "minimal clock size widgets favorites columns text color", SettingsSubMenu.HOME_SCREEN),
            SettingsSearchEntry("App Drawer Layout", "Pages, Scroll, Folders, Tabs, Grid Columns & Rows", "drawer layout pages scroll folders tabs grid columns rows", SettingsSubMenu.LAYOUTS),
            SettingsSearchEntry("Search Bar Shape & Size", "Alignment Top/Bottom, Minimal/Pill/Search Icon, correlated size", "search bar shape minimal pill icon alignment size 3 dot menu", SettingsSubMenu.LAYOUTS),
            SettingsSearchEntry("Recent Apps in Drawer", "Show Recent Apps checkbox and Top/Bottom alignment", "recent apps top bottom divider", SettingsSubMenu.LAYOUTS),
            SettingsSearchEntry("Folders & Open Folder Opacity", "Closed Folder scale 1x1 2x2 3x3, Opacity, Folder First", "folder scale closed open opacity minimal first sort", SettingsSubMenu.LAYOUTS),
            SettingsSearchEntry("Work Profile Placement", "Unified Work Profile Tab/Folder and First/Alphabetical/Last order", "work profile tab folder first alphabetical last placement", SettingsSubMenu.LAYOUTS, openWorkDialog = true),
            SettingsSearchEntry("Categories & Drag Reorder", "Manage categories, tab order & hidden drawer apps", "categories tabs drag reorder order hidden apps", SettingsSubMenu.CATEGORY_ORDER),
            SettingsSearchEntry("Personalization & App Theme", "System, Light, Dark, Scheduled theme dropdown", "personalization theme light dark system scheduled appearance", SettingsSubMenu.PERSONALIZE),
            SettingsSearchEntry("Background Filters & Transitions", "None, Monochrome, Gradient, Vignette, Drawer transitions", "background filter monochrome gradient vignette transition morph slide", SettingsSubMenu.PERSONALIZE),
            SettingsSearchEntry("Home, Drawer & Dock Icons / Labels", "Grouped Icon Size, Label Size + Checkbox & Label Color", "icon size label size color auto custom home drawer dock themed monochrome", SettingsSubMenu.PERSONALIZE),
            SettingsSearchEntry("Wallpaper & Custom Image", "Built-in wallpapers, custom photo & Android wallpaper picker", "wallpaper background image photo", SettingsSubMenu.WALLPAPER),
            SettingsSearchEntry("Icon Packs", "Select installed third-party icon packs", "icon packs default themed shapes font", SettingsSubMenu.LOOK_AND_FEEL),
            SettingsSearchEntry("Gestures", "Swipe Up/Down, Double Tap, Long Press, Pinch & Two-Finger", "gestures swipe double tap long press pinch", SettingsSubMenu.GESTURES),
            SettingsSearchEntry("Backup & Restore / Import", "Export .json/.zip and unified Restore / Import", "backup restore import export json zip handover xml db", SettingsSubMenu.SYSTEM_UPDATES),
            SettingsSearchEntry("GitHub Updates & Changelog", "Check for updates and view v0.0.50-beta changelog", "update github release changelog restart launcher reset", SettingsSubMenu.SYSTEM_UPDATES),
            SettingsSearchEntry("Caffeine Mode & Quick Tile", "Screen keep-awake timeout and Quick Settings tile", "caffeine screen awake quick settings tile", SettingsSubMenu.MISCELLANEOUS)
        )
    }

    val hiddenApps = remember(uiState.installedApps, uiState.hiddenPackages) {
        uiState.installedApps.filter { it.packageName in uiState.hiddenPackages }
    }

    val editingCategory = remember(uiState.categories, editingCategoryId) {
        editingCategoryId?.let { id -> uiState.categories.firstOrNull { it.id == id } }
    }

    LaunchedEffect(activeSubMenu, editingCategory, editingGestureSlot) {
        if (activeSubMenu == SettingsSubMenu.CATEGORY_APPS && editingCategory == null) {
            onSubMenuChange(SettingsSubMenu.CATEGORIES)
        } else if (activeSubMenu == SettingsSubMenu.GESTURE_ACTION && editingGestureSlot == null) {
            onSubMenuChange(SettingsSubMenu.GESTURES)
        }
    }

    val currentIconPackLabel = remember(uiState.thirdPartyIconPackPackage, uiState.installedIconPacks) {
        val pkg = uiState.thirdPartyIconPackPackage
        if (!pkg.isNullOrBlank()) {
            uiState.installedIconPacks.firstOrNull { it.packageName == pkg }?.label ?: pkg
        } else {
            "System Default Icons"
        }
    }

    val initialScroll = remember(activeSubMenu) { getScrollPosition(activeSubMenu) }
    val listState = remember(activeSubMenu) {
        LazyListState(
            firstVisibleItemIndex = initialScroll.first,
            firstVisibleItemScrollOffset = initialScroll.second
        )
    }
    LaunchedEffect(activeSubMenu, listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            onScrollPositionChange(activeSubMenu, index, offset)
        }
    }

    val parentMenu = activeSubMenu.parentMenu()
    BackHandler(enabled = settingsSearchQuery.isNotEmpty() || parentMenu != null) {
        dismissKeyboard()
        if (settingsSearchQuery.isNotEmpty()) {
            settingsSearchQuery = ""
        } else {
            parentMenu?.let(onSubMenuChange)
        }
    }
    BackHandler(enabled = settingsSearchQuery.isEmpty() && parentMenu == null) {
        dismissKeyboard()
        onBack()
    }

    val headerTitle = when (activeSubMenu) {
        SettingsSubMenu.CATEGORY_APPS -> editingCategory?.name ?: activeSubMenu.title
        SettingsSubMenu.GESTURE_ACTION -> editingGestureSlot?.second ?: activeSubMenu.title
        else -> activeSubMenu.title
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PureBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        dismissKeyboard()
                        if (parentMenu != null) {
                            onSubMenuChange(parentMenu)
                        } else {
                            onBack()
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (activeSubMenu == SettingsSubMenu.CATEGORIES) {
                    TextButton(onClick = { showAddCategory = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AccentWhite
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", color = AccentWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (activeSubMenu) {
                SettingsSubMenu.ROOT -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    val trimmedSearch = settingsSearchQuery.trim()
                    val filteredSearchEntries = remember(trimmedSearch, searchIndex) {
                        if (trimmedSearch.isEmpty()) emptyList()
                        else searchIndex.filter { entry ->
                            entry.title.contains(trimmedSearch, ignoreCase = true) ||
                                entry.subtitle.contains(trimmedSearch, ignoreCase = true) ||
                                entry.keywords.contains(trimmedSearch, ignoreCase = true)
                        }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = settingsSearchQuery,
                                onValueChange = { settingsSearchQuery = it },
                                placeholder = { Text("Search settings...", color = TextMuted) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (settingsSearchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                settingsSearchQuery = ""
                                                dismissKeyboard()
                                            }
                                        ) {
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
                                        dismissKeyboard()
                                        filteredSearchEntries.firstOrNull()?.let { first ->
                                            settingsSearchQuery = ""
                                            if (first.openWorkDialog) showWorkProfileDialog = true
                                            onSubMenuChange(first.targetMenu)
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceDark,
                                    unfocusedContainerColor = SurfaceDark,
                                    focusedBorderColor = AccentWhite,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (trimmedSearch.isNotEmpty()) {
                            if (filteredSearchEntries.isEmpty()) {
                                item {
                                    SettingsSectionBox {
                                        Text(
                                            text = "No settings match \"$trimmedSearch\".",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted
                                        )
                                    }
                                }
                            } else {
                                items(filteredSearchEntries, key = { it.title }) { entry ->
                                    SettingsSectionBox(
                                        onClick = {
                                            dismissKeyboard()
                                            settingsSearchQuery = ""
                                            if (entry.openWorkDialog) showWorkProfileDialog = true
                                            onSubMenuChange(entry.targetMenu)
                                        }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = entry.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(text = entry.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = AccentWhite
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                val homeSummary = if (uiState.homeMode == HomeMode.MINIMAL_TEXT) {
                                    "Minimal Text · Clock ${uiState.minimalClockSizeSp}sp · Widgets page & ${uiState.minimalPinnedApps.size}/${LauncherInputValidator.MAX_MINIMAL_PINNED_APPS} favorites"
                                } else {
                                    "Standard Grid (${uiState.homeGridCols}×${uiState.homeGridRows}) · Dock (${if (uiState.showDock) "Enabled" else "Off"}) & Widgets"
                                }
                                RootSettingsGiantBox(
                                    icon = Icons.Outlined.Home,
                                    title = "Home Screen",
                                    subtitle = homeSummary,
                                    onClick = {
                                        dismissKeyboard()
                                        onSubMenuChange(SettingsSubMenu.HOME_SCREEN)
                                    }
                                )
                            }
                            item {
                                RootSettingsGiantBox(
                                    icon = Icons.Outlined.Widgets,
                                    title = "App Drawer",
                                    subtitle = "${uiState.drawerStyle.title} (${uiState.drawerGridCols}×${uiState.drawerGridRows}) · Search, Recent Apps, Folders & Work Profile",
                                    onClick = {
                                        dismissKeyboard()
                                        onSubMenuChange(SettingsSubMenu.LAYOUTS)
                                    }
                                )
                            }
                            item {
                                RootSettingsGiantBox(
                                    icon = Icons.Outlined.Palette,
                                    title = "Personalization",
                                    subtitle = "${uiState.themeMode.title} · ${currentWallpaper.title} · Filter: ${uiState.drawerBackgroundFilter.title} · Home / Drawer / Dock Icons & Labels",
                                    onClick = {
                                        dismissKeyboard()
                                        onSubMenuChange(SettingsSubMenu.PERSONALIZE)
                                    }
                                )
                            }
                            item {
                                RootSettingsGiantBox(
                                    icon = Icons.Outlined.Gesture,
                                    title = "Gestures",
                                    subtitle = "Swipe Up/Down, Double Tap, Long Press, Pinch & Quick Actions",
                                    onClick = {
                                        dismissKeyboard()
                                        onSubMenuChange(SettingsSubMenu.GESTURES)
                                    }
                                )
                            }
                            item {
                                RootSettingsGiantBox(
                                    icon = Icons.Outlined.SystemUpdate,
                                    title = "System & Updates",
                                    subtitle = "Restart Launcher, Backup & Restore (.json / .zip), GitHub Updates & v${uiState.currentVersionName}",
                                    onClick = {
                                        dismissKeyboard()
                                        onSubMenuChange(SettingsSubMenu.SYSTEM_UPDATES)
                                    }
                                )
                            }
                            item {
                                RootSettingsGiantBox(
                                    icon = Icons.Outlined.Coffee,
                                    title = "Miscellaneous",
                                    subtitle = "Caffeine Mode: ${if (uiState.caffeineEnabled) "On" else "Off"} · Keep-awake tile",
                                    onClick = {
                                        dismissKeyboard()
                                        onSubMenuChange(SettingsSubMenu.MISCELLANEOUS)
                                    }
                                )
                            }
                        }
                    }
                }

                SettingsSubMenu.PERSONALIZE -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    val intensityPercent = uiState.drawerFilterIntensityPercent.coerceIn(0, 100)
                    val homePreviewApps = remember(uiState.pinnedApps, uiState.visibleApps) {
                        (uiState.pinnedApps + uiState.visibleApps).distinctBy { it.packageName }.take(3)
                    }
                    val drawerPreviewApps = remember(uiState.visibleApps) { uiState.visibleApps.take(3) }
                    val dockPreviewApps = remember(uiState.dockApps, uiState.visibleApps) {
                        (uiState.dockApps + uiState.visibleApps).distinctBy { it.packageName }.take(4)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item { LiveThemePreviewCard(uiState = uiState) }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("THEME & WALLPAPER")
                                    SettingsDropdownSelector(
                                        title = "App Theme",
                                        subtitle = uiState.themeMode.subtitle,
                                        selectedLabel = uiState.themeMode.title,
                                        options = LauncherThemeMode.entries.map { it to it.title },
                                        onSelect = onSelectThemeMode
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.Wallpaper,
                                        title = "Wallpaper",
                                        subtitle = currentWallpaper.title,
                                        onClick = { onSubMenuChange(SettingsSubMenu.WALLPAPER) }
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("DRAWER BACKGROUND FILTERS & TRANSITIONS")
                                    SettingsDropdownSelector(
                                        title = "Background Filter",
                                        subtitle = "Non-blur filter over your wallpaper inside App Drawer (Folders show raw wallpaper)",
                                        selectedLabel = uiState.drawerBackgroundFilter.title,
                                        options = DrawerBackgroundFilter.entries.map { it to it.title },
                                        onSelect = onSelectDrawerBackgroundFilter
                                    )
                                    if (uiState.drawerBackgroundFilter != DrawerBackgroundFilter.NONE) {
                                        PreciseSliderWithReset(
                                            title = "Filter Intensity",
                                            value = intensityPercent,
                                            defaultValue = 60,
                                            valueRange = 0..100,
                                            valueSuffix = "%",
                                            onValueChange = onDrawerFilterIntensityChange,
                                            onReset = { onDrawerFilterIntensityChange(60) }
                                        )
                                    }
                                    if (uiState.drawerBackgroundFilter.supportsCustomColor) {
                                        HorizontalDivider(color = HairlineBorder)
                                        Text("Filter Custom Color", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                        CuratedColorPickerRow(
                                            selectedColorArgb = uiState.drawerFilterCustomColor,
                                            onSelectColor = onSetDrawerFilterCustomColor
                                        )
                                    }
                                    HorizontalDivider(color = HairlineBorder)
                                    SettingsDropdownSelector(
                                        title = "Drawer Transition",
                                        subtitle = uiState.drawerTransitionStyle.subtitle,
                                        selectedLabel = uiState.drawerTransitionStyle.title,
                                        options = DrawerTransitionStyle.entries.map { it to it.title },
                                        onSelect = onSelectDrawerTransitionStyle
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("HOME APPEARANCE")
                                    PerSurfaceAppearanceGroup(
                                        surfaceTitle = "Home",
                                        previewApps = homePreviewApps,
                                        iconSizeDp = uiState.homeIconSizeDp,
                                        defaultIconSizeDp = 60,
                                        onIconSizeChange = onHomeIconSizeChange,
                                        onResetIconSize = { onHomeIconSizeChange(60) },
                                        labelStyle = uiState.homeLabelStyle,
                                        defaultShowLabels = true,
                                        onUpdateLabelStyle = onUpdateHomeLabelStyle
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("APP DRAWER APPEARANCE")
                                    PerSurfaceAppearanceGroup(
                                        surfaceTitle = "Drawer",
                                        previewApps = drawerPreviewApps,
                                        iconSizeDp = uiState.effectiveDrawerIconSizeDp,
                                        defaultIconSizeDp = 60,
                                        sameAsHome = uiState.drawerIconSizeSameAsHome,
                                        onSameAsHomeChange = onDrawerIconSizeSameAsHomeChange,
                                        onIconSizeChange = onDrawerIconSizeChange,
                                        onResetIconSize = { onDrawerIconSizeChange(60) },
                                        labelStyle = uiState.labelStyleForDrawer(),
                                        defaultShowLabels = true,
                                        onUpdateLabelStyle = onUpdateUnifiedDrawerLabelStyle
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("DOCK APPEARANCE")
                                    PerSurfaceAppearanceGroup(
                                        surfaceTitle = "Dock",
                                        previewApps = dockPreviewApps,
                                        iconSizeDp = uiState.effectiveDockIconSizeDp,
                                        defaultIconSizeDp = 60,
                                        dockPillStyle = true,
                                        sameAsHome = uiState.dockIconSizeSameAsHome,
                                        onSameAsHomeChange = onDockIconSizeSameAsHomeChange,
                                        onIconSizeChange = onDockIconSizeChange,
                                        onResetIconSize = { onDockIconSizeChange(60) },
                                        labelStyle = uiState.dockLabelStyle,
                                        defaultShowLabels = false,
                                        onUpdateLabelStyle = onUpdateDockLabelStyle
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("ICONS, SHAPES & FONTS")
                                    SettingsDropdownSelector(
                                        title = "App Icon Shape",
                                        subtitle = "Adaptive icon mask across Home, Drawer, Dock & Folders",
                                        selectedLabel = uiState.iconShape.title,
                                        options = AppIconShape.entries.map { it to it.title },
                                        onSelect = onSelectIconShape
                                    )
                                    SettingToggleCard(
                                        title = "Match Work Icons to Personal Shape",
                                        subtitle = "Uses ${uiState.iconShape.title} while preserving the Work badge",
                                        checked = uiState.workIconShapeSameAsPersonal,
                                        onCheckedChange = onToggleWorkIconShapeSameAsPersonal
                                    )
                                    if (!uiState.workIconShapeSameAsPersonal) {
                                        SettingsDropdownSelector(
                                            title = "Work Icon Shape",
                                            subtitle = "Independent mask for Work Profile icons",
                                            selectedLabel = uiState.workIconShape.title,
                                            options = AppIconShape.entries.map { it to it.title },
                                            onSelect = onSelectWorkIconShape
                                        )
                                    }
                                    SettingsDropdownSelector(
                                        title = "Font Style",
                                        subtitle = "Launcher typography across Home, Drawer & Settings",
                                        selectedLabel = uiState.fontStyle.title,
                                        options = LauncherFontStyle.entries.map { it to it.title },
                                        onSelect = onSelectFontStyle
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        SettingToggleCard(
                                            title = "Themed Monochrome Icons",
                                            subtitle = "Use Android 13+ Material You monochrome app icons when available",
                                            checked = uiState.useThemedIcons,
                                            onCheckedChange = onToggleUseThemedIcons
                                        )
                                    }
                                    SubMenuCard(
                                        icon = Icons.Outlined.Apps,
                                        title = "Icon Packs",
                                        subtitle = currentIconPackLabel,
                                        onClick = { onSubMenuChange(SettingsSubMenu.LOOK_AND_FEEL) }
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.WALLPAPER -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    WallpaperBackground(
                                        wallpaper = currentWallpaper,
                                        revision = uiState.wallpaperRevision
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Black.copy(alpha = 0.12f),
                                                        Color.Black.copy(alpha = 0.58f)
                                                    )
                                                )
                                            )
                                            .padding(18.dp)
                                    ) {
                                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                            Text(
                                                text = currentWallpaper.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White
                                            )
                                            Text(
                                                text = currentWallpaper.subtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFFE4E4E7)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeader("BUILT-IN & CUSTOM") }

                        items(LauncherWallpaper.entries, key = { it.id }) { wp ->
                            val isSelected = wp.id == uiState.wallpaperId
                            Surface(
                                onClick = {
                                    if (wp == LauncherWallpaper.CUSTOM_IMAGE) {
                                        onSelectWallpaper(wp.id)
                                        onPickCustomWallpaperImage()
                                    } else {
                                        onSelectWallpaper(wp.id)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) AccentWhite else HairlineBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 60.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(0.75.dp, HairlineBorder, RoundedCornerShape(10.dp))
                                    ) {
                                        WallpaperBackground(
                                            wallpaper = wp,
                                            revision = uiState.wallpaperRevision
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = wp.title, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = wp.subtitle, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected",
                                            tint = AccentWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item { SectionHeader("DEVICE") }

                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Wallpaper,
                                title = "Pick Custom Image",
                                subtitle = "Choose any photo from device gallery",
                                onClick = onPickCustomWallpaperImage
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Settings,
                                title = "System Wallpaper Picker",
                                subtitle = "Open Android system wallpaper & live wallpaper chooser",
                                onClick = onOpenSystemWallpaperPicker
                            )
                        }
                    }
                }

                SettingsSubMenu.DOCK -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader("DOCK")
                                    SettingCheckboxCard(
                                        title = "Enable Dock",
                                        subtitle = "Single tap to show or hide the Dock (${uiState.dockGridRows}×${uiState.dockGridCols}) at the bottom of Home",
                                        checked = uiState.showDock,
                                        onCheckedChange = onToggleShowDock
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.Tune,
                                        title = "Live Mode Grid",
                                        subtitle = "Adjust Dock grid columns & rows directly over Home (${uiState.dockGridCols}×${uiState.dockGridRows})",
                                        onClick = { onOpenLiveGridEditor(LiveGridEditorTarget.DOCK) }
                                    )
                                    PreciseSliderWithReset(
                                        title = "Dock Columns",
                                        value = uiState.dockGridCols.coerceIn(1, 8),
                                        defaultValue = LauncherInputValidator.DEFAULT_DOCK_GRID_COLS,
                                        valueRange = 1..8,
                                        onValueChange = { cols ->
                                            onSetDockGridDimensions(cols, uiState.dockGridRows)
                                        },
                                        onReset = {
                                            onSetDockGridDimensions(
                                                LauncherInputValidator.DEFAULT_DOCK_GRID_COLS,
                                                uiState.dockGridRows
                                            )
                                        }
                                    )
                                    PreciseSliderWithReset(
                                        title = "Dock Rows",
                                        value = uiState.dockGridRows.coerceIn(1, 3),
                                        defaultValue = LauncherInputValidator.DEFAULT_DOCK_GRID_ROWS,
                                        valueRange = 1..3,
                                        onValueChange = { rows ->
                                            onSetDockGridDimensions(uiState.dockGridCols, rows)
                                        },
                                        onReset = {
                                            onSetDockGridDimensions(
                                                uiState.dockGridCols,
                                                LauncherInputValidator.DEFAULT_DOCK_GRID_ROWS
                                            )
                                        }
                                    )
                                    SettingToggleCard(
                                        title = "Show Recent Apps when empty",
                                        subtitle = "Display recently launched apps in Dock when no Dock favorites are pinned",
                                        checked = uiState.dockUseRecentAppsWhenEmpty,
                                        onCheckedChange = onToggleDockUseRecentAppsWhenEmpty
                                    )
                                    Surface(
                                        onClick = { onSubMenuChange(SettingsSubMenu.DOCK_APPS) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureBlack,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = "Choose Dock apps", style = MaterialTheme.typography.bodyLarge)
                                                Text(
                                                    text = "${uiState.dockApps.size} / ${uiState.maxDockApps} apps selected",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                            Text(text = "Edit", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.DOCK_APPS -> {
                    val maxAllowed = uiState.maxDockApps
                    val activePackages = uiState.dockPackages.take(maxAllowed)
                    val selectedCount = uiState.dockApps.size
                    var query by remember { mutableStateOf("") }
                    val filteredApps = remember(uiState.visibleApps, query) {
                        val trimmed = query.trim()
                        if (trimmed.isEmpty()) uiState.visibleApps
                        else uiState.visibleApps.filter { it.label.contains(trimmed, ignoreCase = true) }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select up to $maxAllowed apps (${uiState.dockGridRows}×${uiState.dockGridCols})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "$selectedCount / $maxAllowed",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentWhite
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Filter apps...", color = TextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentWhite,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                val isSelected = app.packageName in activePackages
                                val canToggle = isSelected || activePackages.size < maxAllowed
                                Surface(
                                    onClick = { if (canToggle) onToggleDockApp(app.packageName) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.dp else 0.75.dp,
                                        color = if (isSelected) AccentWhite else HairlineBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIconImage(
                                            drawable = app.icon,
                                            contentDescription = app.label,
                                            size = 30.dp,
                                            cacheKey = app.packageName,
                                            isWorkApp = app.isWorkProfile
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { if (canToggle) onToggleDockApp(app.packageName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.LAYOUTS -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("LAYOUT & LIVE GRID")
                                    SettingsDropdownSelector(
                                        title = "Drawer Layout",
                                        subtitle = uiState.drawerStyle.subtitle,
                                        selectedLabel = uiState.drawerStyle.title,
                                        options = AppDrawerStyle.entries.map { it to it.title },
                                        onSelect = onSelectDrawerStyle
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.Tune,
                                        title = "Live Mode Grid",
                                        subtitle = if (uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID) {
                                            "${uiState.drawerGridCols} columns · Adjust live directly over App Drawer"
                                        } else {
                                            "${uiState.drawerGridCols} columns × ${uiState.drawerGridRows} rows · Adjust live directly over App Drawer"
                                        },
                                        onClick = { onOpenLiveGridEditor(LiveGridEditorTarget.APP_DRAWER) }
                                    )
                                    PreciseSliderWithReset(
                                        title = "Drawer Columns",
                                        value = uiState.drawerGridCols.coerceIn(2, 8),
                                        defaultValue = LauncherInputValidator.DEFAULT_DRAWER_GRID_COLS,
                                        valueRange = 2..8,
                                        onValueChange = { cols ->
                                            onSetDrawerGridDimensions(cols, uiState.drawerGridRows)
                                        },
                                        onReset = {
                                            onSetDrawerGridDimensions(
                                                LauncherInputValidator.DEFAULT_DRAWER_GRID_COLS,
                                                uiState.drawerGridRows
                                            )
                                        }
                                    )
                                    if (uiState.drawerStyle != AppDrawerStyle.VERTICAL_GRID) {
                                        PreciseSliderWithReset(
                                            title = "Drawer Rows",
                                            value = uiState.drawerGridRows.coerceIn(2, 12),
                                            defaultValue = LauncherInputValidator.DEFAULT_DRAWER_GRID_ROWS,
                                            valueRange = 2..12,
                                            onValueChange = { rows ->
                                                onSetDrawerGridDimensions(uiState.drawerGridCols, rows)
                                            },
                                            onReset = {
                                                onSetDrawerGridDimensions(
                                                    uiState.drawerGridCols,
                                                    LauncherInputValidator.DEFAULT_DRAWER_GRID_ROWS
                                                )
                                            }
                                        )
                                    }
                                    HorizontalDivider(color = HairlineBorder)
                                    when (uiState.drawerStyle) {
                                        AppDrawerStyle.HORIZONTAL_GRID -> {
                                            SettingsDropdownSelector(
                                                title = "Page Indicator Style",
                                                subtitle = "Visual indicator under Pages layout",
                                                selectedLabel = uiState.horizontalPageIndicatorStyle.title,
                                                options = PageIndicatorStyle.entries.map { it to it.title },
                                                onSelect = onSelectHorizontalPageIndicatorStyle
                                            )
                                            SettingToggleCard(
                                                title = "Loop pages",
                                                subtitle = "Wrap seamlessly from the last page back to page 1",
                                                checked = uiState.horizontalLoopPages,
                                                onCheckedChange = onToggleHorizontalLoopPages
                                            )
                                        }
                                        AppDrawerStyle.VERTICAL_GRID -> {
                                            SettingToggleCard(
                                                title = "Fast scrollbar / A–Z index",
                                                subtitle = "Show an A–Z index scrubber rail on the right edge of Scroll grid",
                                                checked = uiState.verticalFastScrollbar,
                                                onCheckedChange = onToggleVerticalFastScrollbar
                                            )
                                        }
                                        AppDrawerStyle.FOLDERS -> {
                                            SettingToggleCard(
                                                title = "Align Drawer from Bottom",
                                                subtitle = "Anchor folders and loose apps toward the bottom",
                                                checked = uiState.categoriesAlignBottom,
                                                onCheckedChange = onToggleCategoriesAlignBottom
                                            )
                                        }
                                        AppDrawerStyle.TAB -> {
                                            SettingsDropdownSelector(
                                                title = "Tab Rail Alignment",
                                                subtitle = "Anchor vertical tab rail to Left or Right side",
                                                selectedLabel = uiState.tabRailAlignment.title,
                                                options = TabRailAlignment.entries.map { it to it.title },
                                                onSelect = onSelectTabRailAlignment
                                            )
                                            SettingsDropdownSelector(
                                                title = "Tab Rail State",
                                                subtitle = "Keep tabs expanded or collapsible",
                                                selectedLabel = if (uiState.tabRailCollapsible) "Collapsible" else "Always Expanded",
                                                options = listOf(false to "Always Expanded", true to "Collapsible"),
                                                onSelect = onToggleTabRailCollapsible
                                            )
                                            SettingToggleCard(
                                                title = "Remember last open tab",
                                                subtitle = "Restore the last viewed tab when reopening the drawer",
                                                checked = uiState.rememberLastOpenTab,
                                                onCheckedChange = onToggleRememberLastOpenTab
                                            )
                                            SettingToggleCard(
                                                title = "Align Drawer from Bottom",
                                                subtitle = "Anchor apps toward the bottom in Tabs layout",
                                                checked = uiState.tabsAlignBottom,
                                                onCheckedChange = onToggleTabsAlignBottom
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("SEARCH BAR")
                                    SettingsSegmentedTwoChoice(
                                        title = "Search Bar Alignment",
                                        leftLabel = "Top",
                                        rightLabel = "Bottom",
                                        isRightSelected = uiState.drawerSearchAlignBottom,
                                        onSelectRight = onToggleDrawerSearchAlignBottom
                                    )
                                    SettingsDropdownSelector(
                                        title = "Search Bar Shape",
                                        subtitle = "Style for the App Drawer search input",
                                        selectedLabel = uiState.drawerSearchShape.title,
                                        options = DrawerSearchShape.entries.map { it to it.title },
                                        onSelect = onSelectDrawerSearchShape
                                    )
                                    PreciseSliderWithReset(
                                        title = "Search & Menu Bar Size",
                                        value = uiState.drawerSearchSizePercent.coerceIn(75, 135),
                                        defaultValue = 100,
                                        valueRange = 75..135,
                                        valueSuffix = "%",
                                        onValueChange = onDrawerSearchSizeChange,
                                        onReset = { onDrawerSearchSizeChange(100) }
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("RECENT APPS")
                                    SettingCheckboxCard(
                                        title = "Recent Apps",
                                        subtitle = "Show recently opened apps separated by a thin divider line",
                                        checked = uiState.showRecentApps,
                                        onCheckedChange = onToggleShowRecentApps
                                    )
                                    SettingsSegmentedTwoChoice(
                                        title = "Recent Alignment",
                                        leftLabel = "Top",
                                        rightLabel = "Bottom",
                                        isRightSelected = uiState.recentAppsAlignBottom,
                                        onSelectRight = onToggleRecentAppsAlignBottom
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("FOLDERS & ORGANIZATION")
                                    SettingToggleCard(
                                        title = "Folder First",
                                        subtitle = if (uiState.drawerFoldersFirst) {
                                            "Folders First · Folders listed ahead of loose apps"
                                        } else {
                                            "Alphabetical · Folders & apps sorted alphabetically"
                                        },
                                        checked = uiState.drawerFoldersFirst,
                                        onCheckedChange = onToggleDrawerFoldersFirst
                                    )
                                    PreciseSliderWithReset(
                                        title = "Closed Folder Grid Scale",
                                        value = uiState.closedFolderGridScale.coerceIn(1, 3),
                                        defaultValue = 1,
                                        valueRange = 1..3,
                                        valueFormatter = { "${it}×${it}" },
                                        onValueChange = onClosedFolderGridScaleChange,
                                        onReset = { onClosedFolderGridScaleChange(1) }
                                    )
                                    PreciseSliderWithReset(
                                        title = "Open Folder Wallpaper Opacity",
                                        value = uiState.openFolderOpacityPercent.coerceIn(0, 95),
                                        defaultValue = 78,
                                        valueRange = 0..95,
                                        valueSuffix = "%",
                                        onValueChange = onOpenFolderOpacityChange,
                                        onReset = { onOpenFolderOpacityChange(78) }
                                    )
                                    SettingsDropdownSelector(
                                        title = "Sort Mode",
                                        subtitle = "Order folders and category tabs",
                                        selectedLabel = uiState.folderSortMode.title,
                                        options = FolderSortMode.entries.map { it to it.title },
                                        onSelect = onSelectFolderSortMode
                                    )
                                    HorizontalDivider(color = HairlineBorder)
                                    SubMenuCard(
                                        icon = Icons.Outlined.WorkOutline,
                                        title = "Work Profile",
                                        subtitle = "Placement (${uiState.workPlacementOrder.title}) & Pages/Scroll folder or tab style",
                                        onClick = { showWorkProfileDialog = true }
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.SwapVert,
                                        title = "Category & Folder Order",
                                        subtitle = "Drag-and-drop custom order & tab visibility",
                                        onClick = { onSubMenuChange(SettingsSubMenu.CATEGORY_ORDER) }
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.FolderOpen,
                                        title = "Categories & Apps",
                                        subtitle = "${uiState.categories.size} categories · Add, rename, or assign apps",
                                        onClick = { onSubMenuChange(SettingsSubMenu.CATEGORIES) }
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.VisibilityOff,
                                        title = "Hidden Apps",
                                        subtitle = if (hiddenApps.isEmpty()) "None hidden" else "${hiddenApps.size} hidden app(s)",
                                        onClick = { onSubMenuChange(SettingsSubMenu.HIDDEN_APPS) }
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.CATEGORY_ORDER -> {
                    data class OrderEntry(
                        val id: String,
                        val label: String,
                        val detail: String,
                        val isHiddenTab: Boolean = false
                    )
                    var selectedScope by remember(uiState.drawerStyle) {
                        mutableStateOf(
                            when (uiState.drawerStyle) {
                                AppDrawerStyle.TAB -> AppDrawerStyle.TAB
                                AppDrawerStyle.FOLDERS -> AppDrawerStyle.FOLDERS
                                else -> AppDrawerStyle.HORIZONTAL_GRID
                            }
                        )
                    }
                    val sourceEntries: List<OrderEntry> = when (selectedScope) {
                        AppDrawerStyle.FOLDERS -> uiState.orderedCategoriesForFoldersMode().map { cat ->
                            OrderEntry(cat.id, cat.name, "${uiState.appsForCategory(cat.id).size} apps")
                        }
                        AppDrawerStyle.TAB -> uiState.tabCategoryGroups(includeHidden = true).map { group ->
                            val hidden = group.category.id in uiState.hiddenTabCategoryIds
                            OrderEntry(
                                id = group.category.id,
                                label = group.category.name,
                                detail = if (hidden) "Hidden · ${group.apps.size} apps" else "${group.apps.size} apps",
                                isHiddenTab = hidden
                            )
                        }
                        else -> uiState.resolvedHvGridEntries(onlyWork = false)
                            .filterNot { it.token == "folder:__work_profile_folder__" }
                            .map { slot ->
                                when (slot) {
                                    is HvSlotItem.Folder -> OrderEntry(slot.token, slot.folder.name, "Folder · ${slot.apps.size} apps")
                                    is HvSlotItem.App -> OrderEntry(slot.token, slot.app.label, "App")
                                }
                            }
                    }
                    val reorderList = remember(sourceEntries, selectedScope) {
                        mutableStateListOf<OrderEntry>().apply { addAll(sourceEntries) }
                    }
                    val rowBounds = remember(selectedScope) { mutableStateMapOf<Int, Rect>() }
                    var draggingIdx by remember(selectedScope) { mutableStateOf<Int?>(null) }
                    var dragOffsetY by remember(selectedScope) { mutableStateOf(0f) }
                    val haptic = LocalHapticFeedback.current
                    val commitOrder = {
                        val ids = reorderList.map { it.id }
                        when (selectedScope) {
                            AppDrawerStyle.FOLDERS -> onSetCategoryCustomOrder(ids)
                            AppDrawerStyle.TAB -> onSetTabCategoryCustomOrder(ids)
                            else -> onSetHvDrawerCustomOrder(ids)
                        }
                    }

                    LazyColumn(
                        state = listState,
                        userScrollEnabled = draggingIdx == null,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    AppDrawerStyle.FOLDERS to "Folders",
                                    AppDrawerStyle.TAB to "Tabs",
                                    AppDrawerStyle.HORIZONTAL_GRID to "Pages / Scroll"
                                ).forEach { (scopeStyle, title) ->
                                    val active = selectedScope == scopeStyle
                                    Surface(
                                        onClick = { selectedScope = scopeStyle },
                                        shape = CircleShape,
                                        color = if (active) AccentWhite else resolveComponentContainerColor(),
                                        border = BorderStroke(1.dp, if (active) AccentWhite else HairlineBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) PureBlack else TextPrimary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Text(
                                text = "Long-press and drag any row to reorder cleanly (switches to Custom order).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(reorderList.size, key = { idx -> "${selectedScope.name}_${reorderList[idx].id}" }) { index ->
                            val item = reorderList[index]
                            val isDragged = draggingIdx == index
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDragged) SurfaceElevated else SurfaceDark,
                                border = BorderStroke(1.dp, if (isDragged) AccentWhite else HairlineBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(if (isDragged) 1f else 0f)
                                    .graphicsLayer {
                                        translationY = if (isDragged) dragOffsetY else 0f
                                    }
                                    .onGloballyPositioned { coords ->
                                        rowBounds[index] = coords.boundsInRoot()
                                    }
                                    .pointerInput(item.id, selectedScope, reorderList.size) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                draggingIdx = index
                                                dragOffsetY = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val currentIdx = draggingIdx ?: return@detectDragGesturesAfterLongPress
                                                dragOffsetY += dragAmount.y
                                                val currentRect = rowBounds[currentIdx] ?: return@detectDragGesturesAfterLongPress
                                                val movedCenterY = currentRect.center.y + dragOffsetY
                                                val targetIdx = rowBounds.entries
                                                    .minByOrNull { (_, r) -> abs(r.center.y - movedCenterY) }
                                                    ?.key
                                                if (targetIdx != null && targetIdx != currentIdx && targetIdx in reorderList.indices) {
                                                    val targetRect = rowBounds[targetIdx]
                                                    val movedItem = reorderList.removeAt(currentIdx)
                                                    reorderList.add(targetIdx, movedItem)
                                                    if (targetRect != null) {
                                                        dragOffsetY -= (targetRect.center.y - currentRect.center.y)
                                                    }
                                                    draggingIdx = targetIdx
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            },
                                            onDragEnd = {
                                                draggingIdx = null
                                                dragOffsetY = 0f
                                                commitOrder()
                                            },
                                            onDragCancel = {
                                                draggingIdx = null
                                                dragOffsetY = 0f
                                                commitOrder()
                                            }
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DragHandle,
                                        contentDescription = "Drag to reorder",
                                        tint = if (isDragged) AccentWhite else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.detail,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (selectedScope == AppDrawerStyle.TAB) {
                                        IconButton(onClick = { onToggleTabCategoryVisibility(item.id) }) {
                                            Icon(
                                                imageVector = if (item.isHiddenTab) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = if (item.isHiddenTab) "Show tab" else "Hide tab",
                                                tint = if (item.isHiddenTab) TextMuted else AccentWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.LOOK_AND_FEEL -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("ADAPTIVE ICON SHAPES & TYPOGRAPHY")
                                    SettingsDropdownSelector(
                                        title = "App Icon Shape",
                                        subtitle = "Adaptive mask across Home, Dock, Folders & App Drawer",
                                        selectedLabel = uiState.iconShape.title,
                                        options = AppIconShape.entries.map { it to it.title },
                                        onSelect = onSelectIconShape
                                    )
                                    SettingToggleCard(
                                        title = "Match Work Icons to Personal Shape",
                                        subtitle = "Match personal icon shape (${uiState.iconShape.title}); keeps system work badge",
                                        checked = uiState.workIconShapeSameAsPersonal,
                                        onCheckedChange = onToggleWorkIconShapeSameAsPersonal
                                    )
                                    if (!uiState.workIconShapeSameAsPersonal) {
                                        SettingsDropdownSelector(
                                            title = "Work Folder App Icon Shape",
                                            subtitle = "Independent mask for Work Profile icons",
                                            selectedLabel = uiState.workIconShape.title,
                                            options = AppIconShape.entries.map { it to it.title },
                                            onSelect = onSelectWorkIconShape
                                        )
                                    }
                                    SettingsDropdownSelector(
                                        title = "Font Style",
                                        subtitle = "System-wide typography for launcher labels and headers",
                                        selectedLabel = uiState.fontStyle.title,
                                        options = LauncherFontStyle.entries.map { it to it.title },
                                        onSelect = onSelectFontStyle
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        SettingToggleCard(
                                            title = "Themed Monochrome Icons",
                                            subtitle = "Use Android 13+ monochrome app icons when available",
                                            checked = uiState.useThemedIcons,
                                            onCheckedChange = onToggleUseThemedIcons
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader("ICON PACKS")
                                    val isDefaultPack = uiState.thirdPartyIconPackPackage == null
                                    Surface(
                                        onClick = { onSelectIconPack(IconPackMode.DEFAULT) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureBlack,
                                        border = BorderStroke(1.dp, if (isDefaultPack) AccentWhite else HairlineBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        ) {
                                            Text(text = "System Default Icons", style = MaterialTheme.typography.bodyLarge)
                                            Text(
                                                text = "Use original device app icons with selected shape masks",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    if (uiState.installedIconPacks.isEmpty()) {
                                        Text(
                                            text = "No third-party icon packs detected on this device.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    } else {
                                        uiState.installedIconPacks.forEach { pack ->
                                            val isSelected = uiState.thirdPartyIconPackPackage == pack.packageName
                                            Surface(
                                                onClick = { onSelectThirdPartyIconPack(pack.packageName) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = PureBlack,
                                                border = BorderStroke(1.dp, if (isSelected) AccentWhite else HairlineBorder)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    AppIconImage(
                                                        drawable = pack.icon,
                                                        contentDescription = pack.label,
                                                        size = 32.dp,
                                                        cacheKey = "pack_${pack.packageName}"
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Text(
                                                        text = pack.label,
                                                        style = MaterialTheme.typography.bodyLarge,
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
                }

                SettingsSubMenu.HOME_SCREEN -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("HOME MODE")
                                    SettingsDropdownSelector(
                                        title = "Home Layout Style",
                                        subtitle = "Home Screen exclusive — App Drawer keeps Pages, Scroll, Folders & Tabs",
                                        selectedLabel = uiState.homeMode.title,
                                        options = HomeMode.entries.map { it to it.title },
                                        onSelect = onSelectHomeMode
                                    )
                                }
                            }
                        }

                        if (uiState.homeMode == HomeMode.STANDARD_GRID) {
                            item {
                                SettingsSectionBox {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        SectionHeader("HOME GRID & DOCK")
                                        SubMenuCard(
                                            icon = Icons.Outlined.Tune,
                                            title = "Live Mode Grid",
                                            subtitle = "${uiState.homeGridCols}×${uiState.homeGridRows} grid · Adjust columns & rows directly over Home",
                                            onClick = { onOpenLiveGridEditor(LiveGridEditorTarget.HOME) }
                                        )
                                        PreciseSliderWithReset(
                                            title = "Home Columns",
                                            value = uiState.homeGridCols.coerceIn(2, 8),
                                            defaultValue = LauncherInputValidator.DEFAULT_HOME_GRID_COLS,
                                            valueRange = 2..8,
                                            onValueChange = { cols ->
                                                onSetHomeGridDimensions(cols, uiState.homeGridRows)
                                            },
                                            onReset = {
                                                onSetHomeGridDimensions(
                                                    LauncherInputValidator.DEFAULT_HOME_GRID_COLS,
                                                    uiState.homeGridRows
                                                )
                                            }
                                        )
                                        PreciseSliderWithReset(
                                            title = "Home Rows",
                                            value = uiState.homeGridRows.coerceIn(3, 12),
                                            defaultValue = LauncherInputValidator.DEFAULT_HOME_GRID_ROWS,
                                            valueRange = 3..12,
                                            onValueChange = { rows ->
                                                onSetHomeGridDimensions(uiState.homeGridCols, rows)
                                            },
                                            onReset = {
                                                onSetHomeGridDimensions(
                                                    uiState.homeGridCols,
                                                    LauncherInputValidator.DEFAULT_HOME_GRID_ROWS
                                                )
                                            }
                                        )
                                        SubMenuCard(
                                            icon = Icons.Outlined.Apps,
                                            title = "Dock",
                                            subtitle = "${if (uiState.showDock) "Enabled (${uiState.dockGridCols}×${uiState.dockGridRows})" else "Disabled"} · Enable checkbox, Grid & Dock apps",
                                            onClick = { onSubMenuChange(SettingsSubMenu.DOCK) }
                                        )
                                        SubMenuCard(
                                            icon = Icons.Outlined.Palette,
                                            title = "Home Icons & Labels",
                                            subtitle = "Customize Home icon size, label size & colors under Personalization",
                                            onClick = { onSubMenuChange(SettingsSubMenu.PERSONALIZE) }
                                        )
                                    }
                                }
                            }

                            item {
                                SettingsSectionBox {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        SectionHeader("WIDGETS & BEHAVIOR")
                                        SubMenuCard(
                                            icon = Icons.Outlined.Widgets,
                                            title = "Add widget to Home",
                                            subtitle = "Place, stack & resize widgets across Home pages",
                                            onClick = onAddWidgetToHome
                                        )
                                        SettingToggleCard(
                                            title = "Show apps on Home page",
                                            subtitle = "Turn off to hide the main apps grid on Home",
                                            checked = uiState.showHomeApps,
                                            onCheckedChange = onToggleShowHomeApps
                                        )
                                        SettingToggleCard(
                                            title = "Home sub-grid",
                                            subtitle = "Allow half-cell positioning between grid slots",
                                            checked = uiState.useHomeSubgrid,
                                            onCheckedChange = onToggleUseHomeSubgrid
                                        )
                                        SettingToggleCard(
                                            title = "Allow overlapping apps & widgets",
                                            subtitle = "Layer Home apps and widgets over each other",
                                            checked = uiState.allowHomeOverlap,
                                            onCheckedChange = onToggleAllowHomeOverlap
                                        )
                                        SettingToggleCard(
                                            title = "Auto-add new apps to Home",
                                            subtitle = "Automatically place newly downloaded apps on Home",
                                            checked = uiState.autoAddNewAppsToHome,
                                            onCheckedChange = onToggleAutoAddNewApps
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                SettingsSectionBox {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        SectionHeader("MINIMAL LAYOUT, CLOCK & WIDGETS")
                                        SubMenuCard(
                                            icon = Icons.Outlined.Edit,
                                            title = "Pinned Text Apps",
                                            subtitle = "${uiState.minimalPinnedApps.size} / ${LauncherInputValidator.MAX_MINIMAL_PINNED_APPS} favorite apps",
                                            onClick = { onSubMenuChange(SettingsSubMenu.MINIMAL_APPS) }
                                        )
                                        SettingToggleCard(
                                            title = "Show Recent Apps when empty",
                                            subtitle = "Show recently launched apps only if Pinned Text Apps list is empty",
                                            checked = uiState.minimalUseRecentAppsWhenEmpty,
                                            onCheckedChange = onToggleMinimalUseRecentAppsWhenEmpty
                                        )
                                        PreciseSliderWithReset(
                                            title = "Clock Size",
                                            value = uiState.minimalClockSizeSp.coerceIn(
                                                LauncherInputValidator.MIN_MINIMAL_CLOCK_SP,
                                                LauncherInputValidator.MAX_MINIMAL_CLOCK_SP
                                            ),
                                            defaultValue = LauncherInputValidator.DEFAULT_CLOCK_SIZE_SP,
                                            valueRange = LauncherInputValidator.MIN_MINIMAL_CLOCK_SP..LauncherInputValidator.MAX_MINIMAL_CLOCK_SP,
                                            valueSuffix = "sp",
                                            onValueChange = onSetMinimalClockSizeSp,
                                            onReset = { onSetMinimalClockSizeSp(LauncherInputValidator.DEFAULT_CLOCK_SIZE_SP) }
                                        )
                                        val hPct = (uiState.minimalHorizontalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                        val vPct = (uiState.minimalVerticalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                        val hLabel = when {
                                            hPct < 33 -> "Left"
                                            hPct <= 67 -> "Center"
                                            else -> "Right"
                                        }
                                        val vLabel = when {
                                            vPct < 33 -> "Top"
                                            vPct <= 67 -> "Center"
                                            else -> "Bottom"
                                        }
                                        SubMenuCard(
                                            icon = Icons.Outlined.Tune,
                                            title = "Apps Alignment & Columns (Live GUI)",
                                            subtitle = "${uiState.effectiveMinimalColumnCount} col(s) · $hLabel / $vLabel · Tap to edit live",
                                            onClick = { onOpenLiveGridEditor(LiveGridEditorTarget.MINIMAL_HOME) }
                                        )
                                        val chPct = (uiState.minimalClockHorizontalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                        val cvPct = (uiState.minimalClockVerticalAlignFraction.coerceIn(0f, 1f) * 100f).roundToInt()
                                        val chLabel = when {
                                            chPct < 33 -> "Left"
                                            chPct <= 67 -> "Center"
                                            else -> "Right"
                                        }
                                        val cvLabel = when {
                                            cvPct <= 15 -> "Top"
                                            cvPct <= 55 -> "Upper"
                                            else -> "Bottom"
                                        }
                                        SubMenuCard(
                                            icon = Icons.Outlined.Tune,
                                            title = "Clock Alignment (Live GUI)",
                                            subtitle = "$chLabel / $cvLabel · Tap to edit live on Home",
                                            onClick = { onOpenLiveGridEditor(LiveGridEditorTarget.MINIMAL_CLOCK) }
                                        )
                                        SubMenuCard(
                                            icon = Icons.Outlined.Widgets,
                                            title = "Add Widget (Widgets Page)",
                                            subtitle = "Swipe to the dedicated Widgets page in Minimal Home for stacked widgets",
                                            onClick = onAddWidgetToHome
                                        )
                                    }
                                }
                            }
                            item {
                                SettingsSectionBox {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SectionHeader("HEADER ELEMENTS")
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Clock", style = MaterialTheme.typography.bodyMedium)
                                            Switch(checked = uiState.minimalShowClock, onCheckedChange = onToggleMinimalShowClock)
                                        }
                                        HorizontalDivider(color = HairlineBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Date", style = MaterialTheme.typography.bodyMedium)
                                            Switch(checked = uiState.minimalShowDate, onCheckedChange = onToggleMinimalShowDate)
                                        }
                                        HorizontalDivider(color = HairlineBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Weather", style = MaterialTheme.typography.bodyMedium)
                                            Switch(checked = uiState.minimalShowWeather, onCheckedChange = onToggleMinimalShowWeather)
                                        }
                                    }
                                }
                            }
                            item {
                                SettingsSectionBox {
                                    LabelSettingsCard(
                                        title = "Minimal Text Appearance",
                                        style = SectionLabelStyle(
                                            showLabels = true,
                                            labelSizeSp = uiState.minimalLabelSizeSp,
                                            colorMode = uiState.minimalTextColorMode,
                                            customColorArgb = uiState.minimalCustomTextColor
                                        ),
                                        sizeRange = 12..28,
                                        defaultSizeSp = 18,
                                        includeShowToggle = false,
                                        onUpdate = { transform ->
                                            val current = SectionLabelStyle(
                                                showLabels = true,
                                                labelSizeSp = uiState.minimalLabelSizeSp,
                                                colorMode = uiState.minimalTextColorMode,
                                                customColorArgb = uiState.minimalCustomTextColor
                                            )
                                            val next = transform(current)
                                            if (next.labelSizeSp != current.labelSizeSp) {
                                                onSetMinimalLabelSizeSp(next.labelSizeSp)
                                            }
                                            if (next.colorMode != current.colorMode) {
                                                onSelectMinimalTextColorMode(next.colorMode)
                                            }
                                            if (next.customColorArgb != current.customColorArgb) {
                                                onSetMinimalCustomTextColor(next.customColorArgb)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.MINIMAL_APPS -> {
                    var appQuery by remember { mutableStateOf("") }
                    val pinnedApps = uiState.minimalPinnedApps
                    val allApps = remember(uiState.searchableApps, appQuery) {
                        val trimmed = appQuery.trim()
                        val list = if (trimmed.isEmpty()) {
                            uiState.searchableApps
                        } else {
                            uiState.searchableApps.filter {
                                it.label.contains(trimmed, ignoreCase = true) ||
                                    it.packageName.contains(trimmed, ignoreCase = true)
                            }
                        }
                        list.sortedBy { it.label.lowercase() }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { SectionHeader("PINNED FAVORITES (${pinnedApps.size}/${LauncherInputValidator.MAX_MINIMAL_PINNED_APPS})") }
                        if (pinnedApps.isEmpty()) {
                            item {
                                Text(
                                    text = "No apps pinned yet. Select up to ${LauncherInputValidator.MAX_MINIMAL_PINNED_APPS} favorite apps below.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        } else {
                            items(pinnedApps.size) { index ->
                                val app = pinnedApps[index]
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IconButton(
                                            onClick = { if (index > 0) onMoveMinimalPinnedApp(index, index - 1) },
                                            enabled = index > 0
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.KeyboardArrowUp,
                                                contentDescription = "Move up",
                                                tint = if (index > 0) AccentWhite else TextMuted.copy(alpha = 0.35f)
                                            )
                                        }
                                        IconButton(
                                            onClick = { if (index < pinnedApps.lastIndex) onMoveMinimalPinnedApp(index, index + 1) },
                                            enabled = index < pinnedApps.lastIndex
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                                contentDescription = "Move down",
                                                tint = if (index < pinnedApps.lastIndex) AccentWhite else TextMuted.copy(alpha = 0.35f)
                                            )
                                        }
                                        IconButton(onClick = { onToggleMinimalPinnedPackage(app.packageName) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Remove ${app.label}",
                                                tint = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("ALL APPS")
                            OutlinedTextField(
                                value = appQuery,
                                onValueChange = { appQuery = it },
                                singleLine = true,
                                placeholder = { Text("Filter apps", color = TextMuted) },
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            )
                        }
                        items(allApps, key = { "min_pick_${it.packageName}" }) { app ->
                            val isPinned = app.packageName in uiState.minimalPinnedPackages
                            val canToggle = isPinned || uiState.minimalPinnedPackages.size < LauncherInputValidator.MAX_MINIMAL_PINNED_APPS
                            Surface(
                                onClick = { if (canToggle) onToggleMinimalPinnedPackage(app.packageName) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, if (isPinned) AccentWhite else HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppIconImage(
                                        drawable = app.icon,
                                        contentDescription = app.label,
                                        size = 30.dp,
                                        cacheKey = "min_sel_${app.packageName}",
                                        isWorkApp = app.isWorkProfile
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (canToggle) TextPrimary else TextMuted,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Checkbox(
                                        checked = isPinned,
                                        enabled = canToggle,
                                        onCheckedChange = { if (canToggle) onToggleMinimalPinnedPackage(app.packageName) }
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.CATEGORIES -> {
                    val sortedCategories = remember(uiState.categories) {
                        uiState.categories.sortedWith(
                            compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
                        )
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { SectionHeader("ACTIONS") }
                        item {
                            SettingToggleCard(
                                title = "Show category folder labels",
                                subtitle = "Show folder titles below category cards in Categories view",
                                checked = uiState.categoriesLabelStyle.showLabels,
                                onCheckedChange = { show ->
                                    onUpdateDrawerLabelStyle(AppDrawerStyle.FOLDERS) {
                                        it.copy(showLabels = show)
                                    }
                                }
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Show app labels inside categories",
                                subtitle = "Show app labels inside opened categories (independent of category labels)",
                                checked = uiState.categoryAppsLabelStyle.showLabels,
                                onCheckedChange = { show ->
                                    onUpdateCategoryAppsLabelStyle {
                                        it.copy(showLabels = show)
                                    }
                                }
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Category sort order", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = "Order categories and tabs in the App Drawer",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FolderSortMode.entries.forEach { mode ->
                                            val selected = uiState.folderSortMode == mode
                                            Surface(
                                                onClick = { onSelectFolderSortMode(mode) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, HairlineBorder)
                                            ) {
                                                Text(
                                                    text = mode.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("CATEGORIES (${sortedCategories.size})")
                        }
                        items(sortedCategories, key = { it.id }) { category ->
                            Surface(
                                onClick = { onOpenCategoryAppsEditor(category.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = CategoryIcons.iconFor(category),
                                        contentDescription = category.name,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = category.name, style = MaterialTheme.typography.bodyLarge)
                                        val count = uiState.appsForCategory(category.id).size
                                        Text(
                                            text = "$count app${if (count == 1) "" else "s"} · Tap to sort apps",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextMuted
                                        )
                                    }
                                    IconButton(onClick = { categoryToRename = category }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Rename ${category.name}",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (uiState.categories.size > 1) {
                                        IconButton(onClick = { onDeleteCategory(category.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Delete ${category.name}",
                                                tint = TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.CATEGORY_APPS -> {
                    val cat = editingCategory
                    if (cat != null) {
                        val initialSelected = remember(cat.id, uiState.assignments) {
                            uiState.appsForCategory(cat.id).map { it.packageName }.toSet()
                        }
                        var selectedPackages by remember(cat.id) { mutableStateOf(initialSelected) }
                        var search by remember { mutableStateOf("") }
                        val categoryNamesById = remember(uiState.categories) {
                            uiState.categories.associate { it.id to it.name }
                        }
                        val filteredApps = remember(uiState.visibleApps, search) {
                            val q = search.trim()
                            if (q.isEmpty()) uiState.visibleApps
                            else uiState.visibleApps.filter { it.label.contains(q, ignoreCase = true) }
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text("Filter apps...", color = TextMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentWhite,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedPackages.size} selected",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                                Row {
                                    TextButton(
                                        onClick = {
                                            selectedPackages = selectedPackages + filteredApps.map { it.packageName }
                                        }
                                    ) {
                                        Text("Select all", color = AccentWhite)
                                    }
                                    TextButton(
                                        onClick = {
                                            selectedPackages = selectedPackages - filteredApps.map { it.packageName }.toSet()
                                        }
                                    ) {
                                        Text("Clear", color = TextMuted)
                                    }
                                    TextButton(
                                        onClick = {
                                            onAssignAppsToCategory(selectedPackages, cat.id)
                                            onSubMenuChange(SettingsSubMenu.CATEGORIES)
                                        }
                                    ) {
                                        Text("Save", color = AccentWhite)
                                    }
                                }
                            }
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(filteredApps, key = { it.packageName }) { app ->
                                    val checked = app.packageName in selectedPackages
                                    val currentFolder = categoryNamesById[uiState.assignments[app.packageName]] ?: "Uncategorized"
                                    Surface(
                                        onClick = {
                                            selectedPackages = if (checked) {
                                                selectedPackages - app.packageName
                                            } else {
                                                selectedPackages + app.packageName
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceDark,
                                        border = BorderStroke(
                                            width = if (checked) 1.dp else 0.75.dp,
                                            color = if (checked) AccentWhite else HairlineBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { isChecked ->
                                                    selectedPackages = if (isChecked) {
                                                        selectedPackages + app.packageName
                                                    } else {
                                                        selectedPackages - app.packageName
                                                    }
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            AppIconImage(
                                                drawable = app.icon,
                                                contentDescription = app.label,
                                                size = 28.dp,
                                                cacheKey = app.packageName,
                                                isWorkApp = app.isWorkProfile
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = app.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                                                Text(text = currentFolder, style = MaterialTheme.typography.labelMedium, color = TextMuted, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.GESTURES -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            GestureRow("Swipe Up", uiState.swipeUpAction) {
                                onOpenGestureActionEditor("swipe_up", "Swipe Up")
                            }
                        }
                        item {
                            GestureRow("Swipe Down", uiState.swipeDownAction) {
                                onOpenGestureActionEditor("swipe_down", "Swipe Down")
                            }
                        }
                        item {
                            GestureRow("Double Tap", uiState.doubleTapAction) {
                                onOpenGestureActionEditor("double_tap", "Double Tap")
                            }
                        }
                        item {
                            GestureRow("Long Press", uiState.longPressAction) {
                                onOpenGestureActionEditor("long_press", "Long Press")
                            }
                        }
                        item {
                            GestureRow("Pinch In", uiState.pinchInAction) {
                                onOpenGestureActionEditor("pinch_in", "Pinch In")
                            }
                        }
                        item {
                            GestureRow("Pinch Out", uiState.pinchOutAction) {
                                onOpenGestureActionEditor("pinch_out", "Pinch Out")
                            }
                        }
                        item {
                            GestureRow("Two-Finger Swipe Up", uiState.twoFingerSwipeUpAction) {
                                onOpenGestureActionEditor("two_finger_swipe_up", "Two-Finger Swipe Up")
                            }
                        }
                        item {
                            GestureRow("Two-Finger Swipe Down", uiState.twoFingerSwipeDownAction) {
                                onOpenGestureActionEditor("two_finger_swipe_down", "Two-Finger Swipe Down")
                            }
                        }
                    }
                }

                SettingsSubMenu.GESTURE_ACTION -> {
                    val slot = editingGestureSlot
                    if (slot != null) {
                        val (slotKey, _) = slot
                        val currentAction = when (slotKey) {
                            "swipe_up" -> uiState.swipeUpAction
                            "swipe_down" -> uiState.swipeDownAction
                            "double_tap" -> uiState.doubleTapAction
                            "long_press" -> uiState.longPressAction
                            "pinch_in" -> uiState.pinchInAction
                            "pinch_out" -> uiState.pinchOutAction
                            "two_finger_swipe_up" -> uiState.twoFingerSwipeUpAction
                            "two_finger_swipe_down" -> uiState.twoFingerSwipeDownAction
                            else -> GestureAction.NONE
                        }
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(GestureAction.entries, key = { it.id }) { action ->
                                val isSelected = action == currentAction
                                Surface(
                                    onClick = {
                                        onSetGestureAction(slotKey, action)
                                        if (action == GestureAction.LAUNCH_APP) {
                                            showGestureAppPickerSlot = slotKey
                                        } else {
                                            onSubMenuChange(SettingsSubMenu.GESTURES)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) AccentWhite else HairlineBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = action.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Selected",
                                                tint = AccentWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.HIDDEN_APPS -> {
                    val allAppsSorted = remember(uiState.installedApps) {
                        uiState.installedApps.sortedBy { it.label.lowercase() }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            SectionHeader("HIDDEN (${hiddenApps.size})")
                        }
                        if (hiddenApps.isEmpty()) {
                            item {
                                Text(
                                    text = "No apps are currently hidden.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        } else {
                            items(hiddenApps, key = { "hidden_${it.packageName}" }) { app ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = true,
                                            onCheckedChange = { checked ->
                                                if (!checked) onUnhideApp(app.packageName)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("ALL APPS (HIDE APP TOGGLE)")
                        }
                        items(allAppsSorted, key = { "all_vis_${it.packageName}" }) { app ->
                            val isHidden = app.packageName in uiState.hiddenPackages
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (isHidden) onUnhideApp(app.packageName) else onHideApp(app.packageName)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppIconImage(
                                        drawable = app.icon,
                                        contentDescription = app.label,
                                        size = 28.dp,
                                        cacheKey = app.packageName,
                                        isWorkApp = app.isWorkProfile
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = isHidden,
                                        onCheckedChange = { checked ->
                                            if (checked) onHideApp(app.packageName) else onUnhideApp(app.packageName)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.SYSTEM_UPDATES -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader("LAUNCHER PROCESS & HOME")
                                    SubMenuCard(
                                        icon = Icons.Outlined.Home,
                                        title = "Default Launcher",
                                        subtitle = "Active: ${uiState.defaultLauncherLabel} · Tap to switch",
                                        onClick = onSetDefaultLauncher
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.Refresh,
                                        title = "Restart Launcher",
                                        subtitle = "Restarts the launcher process cleanly to clear freezes without deleting any customizations or data",
                                        onClick = onRestartLauncher
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("BACKUP & RESTORE")
                                    SettingsDropdownSelector(
                                        title = "Backup Format",
                                        subtitle = "Select export file format",
                                        selectedLabel = selectedBackupFormat.label,
                                        options = SettingsBackupFormat.entries.map { it to it.label },
                                        onSelect = { selectedBackupFormat = it }
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.SystemUpdate,
                                        title = "Export Backup (${if (selectedBackupFormat == SettingsBackupFormat.JSON) ".json" else ".zip"})",
                                        subtitle = "Save full layout, folders, grid dimensions, gestures & preferences",
                                        onClick = {
                                            when (selectedBackupFormat) {
                                                SettingsBackupFormat.JSON -> onExportBackupJson()
                                                SettingsBackupFormat.ZIP -> onExportBackupZip()
                                            }
                                        }
                                    )
                                    SubMenuCard(
                                        icon = Icons.Outlined.FolderOpen,
                                        title = "Restore / Import",
                                        subtitle = "Restore .json / .zip launcher backups or import external launcher layouts (.xml / .db / .zip)",
                                        onClick = { showRestorePickerDialog = true }
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader("UPDATE")
                                    val status = uiState.updateStatus
                                    val (title, subtitle, onClick) = when (status) {
                                        is UpdateUiStatus.Idle -> Triple(
                                            "Check for updates",
                                            "GitHub Releases · Installed: v${uiState.currentVersionName}",
                                            onCheckForUpdates
                                        )
                                        is UpdateUiStatus.Checking -> Triple(
                                            "Checking GitHub Releases...",
                                            "Installed: v${uiState.currentVersionName}",
                                            {}
                                        )
                                        is UpdateUiStatus.UpToDate -> Triple(
                                            "You're up to date",
                                            "v${uiState.currentVersionName} is the latest release",
                                            onCheckForUpdates
                                        )
                                        is UpdateUiStatus.Available -> Triple(
                                            "Update available: ${status.version}",
                                            "Tap to download and install from GitHub",
                                            onDownloadAndInstallUpdate
                                        )
                                        is UpdateUiStatus.Downloading -> Triple(
                                            "Downloading update... ${status.progressPercent}%",
                                            "Preparing mini-Launcher.apk",
                                            {}
                                        )
                                        is UpdateUiStatus.NeedsInstallPermission -> Triple(
                                            "Allow app installs",
                                            "Enable \"Install unknown apps\" for mini-Launcher, then tap again",
                                            onCheckForUpdates
                                        )
                                        is UpdateUiStatus.Error -> Triple(
                                            "Update check failed",
                                            "${status.message} · Tap to retry",
                                            onCheckForUpdates
                                        )
                                    }

                                    Surface(
                                        onClick = onClick,
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureBlack,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (status is UpdateUiStatus.Available) AccentWhite.copy(alpha = 0.6f) else HairlineBorder
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Text(text = title, style = MaterialTheme.typography.bodyLarge)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
                                            if (status is UpdateUiStatus.Downloading) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                LinearProgressIndicator(
                                                    progress = { status.progressPercent / 100f },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(3.dp),
                                                    color = AccentWhite,
                                                    trackColor = HairlineBorder
                                                )
                                            }
                                        }
                                    }
                                    SubMenuCard(
                                        icon = Icons.Outlined.Info,
                                        title = "Update Changelog",
                                        subtitle = "View what's new in v${uiState.currentVersionName}",
                                        onClick = { showChangelogDialog = true }
                                    )
                                }
                            }
                        }

                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader("SETUP & RESET")
                                    Surface(
                                        onClick = onRerunSetup,
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureBlack,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Text(text = "Re-run setup", style = MaterialTheme.typography.bodyLarge)
                                            Text(
                                                text = "Re-pick wallpaper, categories, and main Home apps",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { showFactoryResetConfirm = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureBlack,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Text(
                                                text = "Reset launcher to factory settings",
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Text(
                                                text = "Clear all Home layouts, categories, dock, gestures, and settings",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.MISCELLANEOUS -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SettingsSectionBox {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader("SCREEN KEEP-AWAKE")
                                    SettingToggleCard(
                                        title = "Caffeine Mode",
                                        subtitle = if (uiState.caffeineEnabled) {
                                            "Active · Keeping display awake (${if (uiState.caffeineTimeoutMinutes > 0) "${uiState.caffeineTimeoutMinutes} min" else "Until screen off"})"
                                        } else {
                                            "Keep the screen from timing out or sleeping until turned off"
                                        },
                                        checked = uiState.caffeineEnabled,
                                        onCheckedChange = onSetCaffeineEnabled
                                    )
                                    Text("Caffeine Duration", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Automatically turns off when duration expires or when locking screen",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    val timeoutOptions = CaffeineController.VALID_TIMEOUT_OPTIONS
                                    timeoutOptions.chunked(3).forEach { rowOpts ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowOpts.forEach { mins ->
                                                val selected = uiState.caffeineTimeoutMinutes == mins
                                                val label = if (mins == 0) "Until Off" else "${mins}m"
                                                Surface(
                                                    onClick = { onSetCaffeineTimeoutMinutes(mins) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (selected) AccentWhite else PureBlack,
                                                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (selected) PureBlack else TextPrimary,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 8.dp)
                                                    )
                                                }
                                            }
                                            repeat(3 - rowOpts.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = HairlineBorder)
                                    SectionHeader("QUICK SETTINGS TILE")
                                    Text(
                                        text = "Toggle Caffeine Mode anywhere from your Android Quick Settings shade.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        Surface(
                                            onClick = {
                                                val sbm = context.getSystemService(StatusBarManager::class.java)
                                                if (sbm != null) {
                                                    sbm.requestAddTileService(
                                                        ComponentName(context, CaffeineTileService::class.java),
                                                        "Caffeine",
                                                        Icon.createWithResource(context, R.drawable.ic_caffeine_tile),
                                                        context.mainExecutor
                                                    ) { result ->
                                                        if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                                                            Toast.makeText(context, "Caffeine tile already added to Quick Settings", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = AccentWhite
                                        ) {
                                            Text(
                                                text = "Add Caffeine Tile to Quick Settings",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureBlack,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 10.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Pull down the notification shade twice, tap Edit tiles, and drag \"Caffeine\" into your active Quick Settings.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWorkProfileDialog) {
        val isHvDrawer = uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID ||
            uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID
        AlertDialog(
            onDismissRequest = { showWorkProfileDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Work Profile Settings", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = when {
                            uiState.drawerStyle == AppDrawerStyle.TAB ->
                                "Tabs layout automatically shows a dedicated Work Tab."
                            uiState.drawerStyle == AppDrawerStyle.FOLDERS ->
                                "Folders layout automatically groups Work apps into a Work Folder."
                            uiState.homeMode == HomeMode.MINIMAL_TEXT ->
                                "Minimal Home automatically presents a dedicated Work Tab alongside Pages/Scroll choices."
                            else ->
                                "Automatic in Tabs (Tab), Minimal (Tab), and Folders (Folder)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    if (isHvDrawer) {
                        HorizontalDivider(color = HairlineBorder)
                        Text(
                            text = "Pages & Scroll Display Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                true to "Work Folder",
                                false to "Work Tab"
                            ).forEach { (asFolder, label) ->
                                val selected = uiState.workProfileInHvAsFolder == asFolder
                                Surface(
                                    onClick = { onToggleWorkProfileInHvAsFolder(asFolder) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) AccentWhite else PureBlack,
                                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PureBlack else TextPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = HairlineBorder)
                    val placementEntries = WorkPlacementOrder.entries
                    val currentPos = placementEntries.indexOf(uiState.workPlacementOrder).coerceIn(0, 2)
                    PreciseSliderWithReset(
                        title = "Work Profile Ordering",
                        value = currentPos,
                        defaultValue = WorkPlacementOrder.ALPHABETICAL.ordinal,
                        valueRange = 0..2,
                        valueFormatter = { idx -> placementEntries.getOrElse(idx) { WorkPlacementOrder.ALPHABETICAL }.title },
                        onValueChange = { idx ->
                            onSelectWorkPlacementOrder(placementEntries.getOrElse(idx) { WorkPlacementOrder.ALPHABETICAL })
                        },
                        onReset = { onSelectWorkPlacementOrder(WorkPlacementOrder.ALPHABETICAL) }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        placementEntries.forEach { opt ->
                            Text(
                                text = opt.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (opt == uiState.workPlacementOrder) AccentWhite else TextMuted
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWorkProfileDialog = false }) {
                    Text("Done", color = AccentWhite)
                }
            }
        )
    }

    if (showRestorePickerDialog) {
        AlertDialog(
            onDismissRequest = { showRestorePickerDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Restore / Import", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Choose which backup or launcher export format to restore:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    SubMenuCard(
                        icon = Icons.Outlined.FolderOpen,
                        title = "mini-Launcher Backup (.json / .zip)",
                        subtitle = "Restore full saved settings, folders, dock & layout",
                        onClick = {
                            showRestorePickerDialog = false
                            onImportBackup()
                        }
                    )
                    SubMenuCard(
                        icon = Icons.Outlined.Apps,
                        title = "External Launcher Layout (.zip / .db / .xml)",
                        subtitle = "Preview & import Nova, Lawnchair or third-party backups",
                        onClick = {
                            showRestorePickerDialog = false
                            onImportHandoverLayout()
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRestorePickerDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            containerColor = SurfaceDark,
            title = { Text("What's New") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ChangelogCatalog.entries, key = { it.versionCode }) { entry ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "v${entry.versionName} (Build ${entry.versionCode})",
                                style = MaterialTheme.typography.titleSmall,
                                color = AccentWhite
                            )
                            entry.highlights.forEach { bullet ->
                                Text(
                                    text = "• $bullet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) {
                    Text("Close", color = AccentWhite)
                }
            }
        )
    }

    showGestureAppPickerSlot?.let { slotKey ->
        AlertDialog(
            onDismissRequest = { showGestureAppPickerSlot = null },
            containerColor = SurfaceDark,
            title = { Text("Choose App for Gesture") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                    items(uiState.visibleApps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetGestureAppTarget(slotKey, app.packageName)
                                    showGestureAppPickerSlot = null
                                    onSubMenuChange(SettingsSubMenu.GESTURES)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconImage(
                                drawable = app.icon,
                                contentDescription = app.label,
                                size = 28.dp,
                                cacheKey = app.packageName,
                                isWorkApp = app.isWorkProfile
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = app.label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGestureAppPickerSlot = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showFactoryResetConfirm) {
        AlertDialog(
            onDismissRequest = { showFactoryResetConfirm = false },
            containerColor = SurfaceDark,
            title = { Text("Reset to factory settings?") },
            text = {
                Text(
                    text = "This will erase all Home screen apps, categories, widgets, Dock apps, App Drawer categories, gestures, and settings and restart setup.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFactoryResetConfirm = false
                        onFactoryReset()
                    }
                ) {
                    Text("Reset", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFactoryResetConfirm = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showAddCategory) {
        AddCategoryDialog(
            onDismiss = {
                dismissKeyboard()
                showAddCategory = false
            },
            onConfirm = { name, desc ->
                onAddCategory(name, desc)
                dismissKeyboard()
                showAddCategory = false
            }
        )
    }

    categoryToRename?.let { cat ->
        RenameCategoryDialog(
            currentName = cat.name,
            onDismiss = {
                dismissKeyboard()
                categoryToRename = null
            },
            onConfirm = { newName ->
                onRenameCategory(cat.id, newName)
                dismissKeyboard()
                categoryToRename = null
            }
        )
    }
}

@Composable
private fun SettingsSectionBox(
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun RootSettingsGiantBox(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = PureBlack,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = AccentWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun <T> SettingsDropdownSelector(
    title: String,
    subtitle: String,
    selectedLabel: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(12.dp),
                color = PureBlack,
                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Open dropdown",
                        tint = AccentWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(SurfaceDark)
            ) {
                options.forEach { (itemVal, label) ->
                    val isSelected = label == selectedLabel
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) AccentWhite else TextPrimary
                            )
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = AccentWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            expanded = false
                            onSelect(itemVal)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSegmentedTwoChoice(
    title: String,
    leftLabel: String,
    rightLabel: String,
    isRightSelected: Boolean,
    onSelectRight: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(false to leftLabel, true to rightLabel).forEach { (rightVal, label) ->
                val selected = isRightSelected == rightVal
                Surface(
                    onClick = { onSelectRight(rightVal) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) AccentWhite else PureBlack,
                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) PureBlack else TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingCheckboxCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PureBlack,
        border = BorderStroke(1.dp, if (checked) AccentWhite.copy(alpha = 0.55f) else HairlineBorder),
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = AccentWhite,
                    checkmarkColor = PureBlack,
                    uncheckedColor = TextSecondary
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PreciseSliderWithReset(
    title: String,
    value: Int,
    defaultValue: Int,
    valueRange: IntRange,
    valueSuffix: String = "",
    valueFormatter: ((Int) -> String)? = null,
    enabled: Boolean = true,
    onValueChange: (Int) -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val clamped = value.coerceIn(valueRange.first, valueRange.last)
    val span = (valueRange.last - valueRange.first).coerceAtLeast(1)
    val displayText = valueFormatter?.invoke(clamped) ?: "$clamped$valueSuffix"
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) TextPrimary else TextMuted,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PureBlack,
                border = BorderStroke(1.dp, if (enabled) HairlineBorder else HairlineBorder.copy(alpha = 0.4f))
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (enabled) AccentWhite else TextMuted,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = CircleShape,
                color = PureBlack,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        enabled = enabled,
                        onClick = {
                            Toast.makeText(
                                context,
                                "Long-press reset icon to reset $title",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReset()
                            val defaultStr = valueFormatter?.invoke(defaultValue) ?: "$defaultValue$valueSuffix"
                            Toast.makeText(
                                context,
                                "$title reset to $defaultStr",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Long-press to reset $title",
                        tint = if (clamped != defaultValue && enabled) AccentWhite else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Slider(
            enabled = enabled,
            value = clamped.toFloat(),
            onValueChange = { next ->
                onValueChange(next.roundToInt().coerceIn(valueRange.first, valueRange.last))
            },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            steps = (span - 1).coerceAtLeast(0),
            colors = SliderDefaults.colors(
                thumbColor = AccentWhite,
                activeTrackColor = AccentWhite,
                inactiveTrackColor = HairlineBorder,
                disabledThumbColor = TextMuted,
                disabledActiveTrackColor = TextMuted
            )
        )
    }
}

@Composable
private fun PerSurfaceAppearanceGroup(
    surfaceTitle: String,
    previewApps: List<InstalledApp>,
    iconSizeDp: Int,
    defaultIconSizeDp: Int,
    dockPillStyle: Boolean = false,
    sameAsHome: Boolean? = null,
    onSameAsHomeChange: ((Boolean) -> Unit)? = null,
    onIconSizeChange: (Int) -> Unit,
    onResetIconSize: () -> Unit,
    labelStyle: SectionLabelStyle,
    defaultShowLabels: Boolean,
    onUpdateLabelStyle: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit
) {
    val clampedIconDp = iconSizeDp.coerceIn(20, 80)
    val lockedToHome = sameAsHome == true
    val previewCount = if (dockPillStyle) 4 else 3
    val fallbackNames = listOf("Phone", "Messages", "Browser", "Camera")
    val resolvedItems: List<Pair<InstalledApp?, String>> = remember(previewApps, previewCount) {
        if (previewApps.isNotEmpty()) previewApps.take(previewCount).map { it to it.label }
        else fallbackNames.take(previewCount).map { null to it }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((80 + if (labelStyle.showLabels) 40 else 28).dp)
                .background(PureBlack.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                resolvedItems.forEach { (app, label) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        AppIconImage(
                            drawable = app?.icon,
                            contentDescription = label,
                            size = clampedIconDp.dp,
                            cacheKey = "surf_${surfaceTitle}_${app?.packageName ?: label}",
                            isWorkApp = app?.isWorkProfile == true
                        )
                        if (labelStyle.showLabels) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = labelStyle.labelSizeSp.coerceIn(10, 18).sp
                                ),
                                color = if (labelStyle.colorMode == MinimalTextColorMode.CUSTOM) {
                                    Color(LauncherInputValidator.sanitizeOpaqueColorArgb(labelStyle.customColorArgb))
                                } else {
                                    TextPrimary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        if (sameAsHome != null && onSameAsHomeChange != null) {
            SettingToggleCard(
                title = "Use Home Icon Size",
                subtitle = if (lockedToHome) "Locked to Home (${clampedIconDp}dp)" else "Customize $surfaceTitle icon size independently",
                checked = lockedToHome,
                onCheckedChange = onSameAsHomeChange
            )
        }
        PreciseSliderWithReset(
            title = "$surfaceTitle Icon Size",
            value = clampedIconDp,
            defaultValue = defaultIconSizeDp,
            valueRange = 20..80,
            valueSuffix = "dp",
            enabled = !lockedToHome,
            onValueChange = onIconSizeChange,
            onReset = onResetIconSize
        )
        HorizontalDivider(color = HairlineBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onUpdateLabelStyle { it.copy(showLabels = !it.showLabels) } },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "$surfaceTitle Show Labels", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Text(text = "Show app names below $surfaceTitle icons", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Checkbox(
                checked = labelStyle.showLabels,
                onCheckedChange = { checked -> onUpdateLabelStyle { it.copy(showLabels = checked) } },
                colors = CheckboxDefaults.colors(
                    checkedColor = AccentWhite,
                    checkmarkColor = PureBlack,
                    uncheckedColor = TextSecondary
                )
            )
        }
        PreciseSliderWithReset(
            title = "$surfaceTitle Label Size",
            value = labelStyle.labelSizeSp.coerceIn(10, 18),
            defaultValue = 12,
            valueRange = 10..18,
            valueSuffix = "sp",
            enabled = labelStyle.showLabels,
            onValueChange = { nextSize -> onUpdateLabelStyle { it.copy(labelSizeSp = nextSize) } },
            onReset = { onUpdateLabelStyle { it.copy(showLabels = defaultShowLabels, labelSizeSp = 12) } }
        )
        Text(
            text = "$surfaceTitle Label Color",
            style = MaterialTheme.typography.bodyMedium,
            color = if (labelStyle.showLabels) TextPrimary else TextMuted
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MinimalTextColorMode.entries.forEach { colorMode ->
                val selected = labelStyle.colorMode == colorMode
                Surface(
                    onClick = { if (labelStyle.showLabels) onUpdateLabelStyle { it.copy(colorMode = colorMode) } },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) AccentWhite else PureBlack,
                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (colorMode == MinimalTextColorMode.AUTO) "Auto (Adaptive)" else "Custom",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) PureBlack else TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
        if (labelStyle.showLabels && labelStyle.colorMode == MinimalTextColorMode.CUSTOM) {
            CuratedColorPickerRow(
                selectedColorArgb = labelStyle.customColorArgb,
                onSelectColor = { argb -> onUpdateLabelStyle { it.copy(customColorArgb = argb) } }
            )
        }
    }
}

@Composable
private fun SubMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PureBlack,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted
    )
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PureBlack,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun GestureRow(
    label: String,
    action: GestureAction,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = action.label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun RenameCategoryDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Rename Category") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("Save", color = AccentWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun CuratedColorPickerRow(
    selectedColorArgb: Long,
    onSelectColor: (Long) -> Unit
) {
    val normalizedSelected = LauncherInputValidator.sanitizeOpaqueColorArgb(selectedColorArgb)
    val palette = listOf(
        0xFFFFFFFFL to "White",
        0xFFE2E8F0L to "Ice",
        0xFF93C5FDL to "Sky",
        0xFFA7F3D0L to "Mint",
        0xFFFEF3C7L to "Cream",
        0xFFFCD34DL to "Amber",
        0xFFFDA4AFL to "Rose",
        0xFFD8B4FEL to "Lavender",
        0xFF1E1B4BL to "Indigo",
        0xFF0F172AL to "Slate",
        0xFF18181BL to "Charcoal",
        0xFF000000L to "Black"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        palette.chunked(6).forEach { rowSwatches ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowSwatches.forEach { (argb, label) ->
                    val selected = normalizedSelected == argb
                    val swatchColor = Color(argb)
                    val luminance = ((argb shr 16 and 0xFF) * 299 + (argb shr 8 and 0xFF) * 587 + (argb and 0xFF) * 114) / 1000
                    Surface(
                        onClick = { onSelectColor(argb) },
                        shape = CircleShape,
                        color = swatchColor,
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) AccentWhite else HairlineBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = label,
                                    tint = if (luminance > 140) PureBlack else AccentWhite,
                                    modifier = Modifier.size(16.dp)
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
private fun LiveThemePreviewCard(uiState: LauncherUiState) {
    val previewApps = remember(uiState.visibleApps) { uiState.visibleApps.take(4) }
    val isDark = LocalLauncherIsDark.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackground(
                wallpaper = LauncherWallpaper.fromId(uiState.wallpaperId),
                revision = uiState.wallpaperRevision,
                rawWallpaper = true
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.themeMode.title} · Filter: ${uiState.drawerBackgroundFilter.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                    Text(
                        text = "${uiState.iconShape.title} · ${uiState.fontStyle.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = resolveComponentContainerColor(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (previewApps.isEmpty()) {
                            repeat(4) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(AccentWhite.copy(alpha = 0.18f))
                                )
                            }
                        } else {
                            previewApps.forEach { app ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AppIconImage(
                                        drawable = app.icon,
                                        contentDescription = app.label,
                                        size = 36.dp,
                                        cacheKey = app.packageName,
                                        isWorkApp = app.isWorkProfile
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (isDark) Color.White else Color(0xFF111111),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(56.dp),
                                        textAlign = TextAlign.Center
                                    )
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
private fun LabelSettingsCard(
    title: String,
    style: SectionLabelStyle,
    sizeRange: IntRange,
    defaultSizeSp: Int = 12,
    includeShowToggle: Boolean,
    onUpdate: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        if (includeShowToggle) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdate { it.copy(showLabels = !it.showLabels) } },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Show app labels", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Hide to collapse label text while keeping app icons visible",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Checkbox(
                    checked = style.showLabels,
                    onCheckedChange = { checked -> onUpdate { it.copy(showLabels = checked) } },
                    colors = CheckboxDefaults.colors(
                        checkedColor = AccentWhite,
                        checkmarkColor = PureBlack,
                        uncheckedColor = TextSecondary
                    )
                )
            }
        }
        if (!includeShowToggle || style.showLabels) {
            val clampedSize = style.labelSizeSp.coerceIn(sizeRange.first, sizeRange.last)
            PreciseSliderWithReset(
                title = "Label Size",
                value = clampedSize,
                defaultValue = defaultSizeSp,
                valueRange = sizeRange,
                valueSuffix = "sp",
                onValueChange = { nextSize -> onUpdate { it.copy(labelSizeSp = nextSize) } },
                onReset = { onUpdate { it.copy(labelSizeSp = defaultSizeSp) } }
            )
            HorizontalDivider(color = HairlineBorder)
            Text(text = "Label color", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MinimalTextColorMode.entries.forEach { colorMode ->
                    val selected = style.colorMode == colorMode
                    Surface(
                        onClick = { onUpdate { it.copy(colorMode = colorMode) } },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) AccentWhite else PureBlack,
                        border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = colorMode.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) PureBlack else TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
            if (style.colorMode == MinimalTextColorMode.CUSTOM) {
                CuratedColorPickerRow(
                    selectedColorArgb = style.customColorArgb,
                    onSelectColor = { argb -> onUpdate { it.copy(customColorArgb = argb) } }
                )
            }
        }
    }
}
