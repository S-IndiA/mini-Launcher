package com.minimal.launcher.ui

import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.roundToInt
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimal.launcher.R
import com.minimal.launcher.caffeine.CaffeineController
import com.minimal.launcher.caffeine.CaffeineTileService
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.data.ChangelogCatalog
import com.minimal.launcher.data.ComponentBorderStyle
import com.minimal.launcher.data.ComponentSurfaceColor
import com.minimal.launcher.data.ComponentSurfaceConfig
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerBackgroundSource
import com.minimal.launcher.data.DrawerSpacingConfig
import com.minimal.launcher.data.DrawerTransitionStyle
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.FolderSpacingConfig
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.HomeSpacingConfig
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherFontStyle
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.LauncherThemeMode
import com.minimal.launcher.data.MinimalHorizontalAlign
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.PageIndicatorStyle
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.data.SpacingEditorTarget
import com.minimal.launcher.data.TabRailAlignment
import com.minimal.launcher.data.ThirdPartyIconPack
import com.minimal.launcher.data.WorkProfileDisplayMode
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.LayoutModeIcon
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.resolveComponentBorder
import com.minimal.launcher.ui.theme.resolveComponentContainerColor

enum class SettingsSubMenu(val id: String, val title: String) {
    ROOT("root", "Launcher Settings"),
    HOME_SCREEN("home_screen", "Home Screen"),
    DOCK("dock", "Dock"),
    DOCK_APPS("dock_apps", "Dock Apps"),
    MINIMAL_APPS("minimal_apps", "Pinned Text Apps"),
    LAYOUTS("layouts", "App Drawer"),
    PERSONALIZE("personalize", "Appearance & Theme"),
    WALLPAPER("wallpaper", "Wallpaper"),
    THEME("theme", "Theme & Transparency"),
    LOOK_AND_FEEL("look_and_feel", "Look & Feel"),
    SPACING("spacing", "Spacing"),
    CATEGORIES("categories", "Category Settings"),
    CATEGORY_APPS("category_apps", "Sort Category Apps"),
    CATEGORY_ORDER("category_order", "Category & Folder Order"),
    GESTURES("gestures", "Gestures"),
    GESTURE_ACTION("gesture_action", "Gesture Action"),
    HIDDEN_APPS("hidden_apps", "Hidden Apps"),
    SYSTEM_UPDATES("system_updates", "System"),
    MISCELLANEOUS("miscellaneous", "Miscellaneous");

    fun parentMenu(): SettingsSubMenu? = when (this) {
        ROOT -> null
        WALLPAPER, THEME, LOOK_AND_FEEL, SPACING -> PERSONALIZE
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
            "appearance" -> PERSONALIZE
            "icon_pack" -> LOOK_AND_FEEL
            "gestures_system" -> SYSTEM_UPDATES
            else -> entries.firstOrNull { it.id == id } ?: ROOT
        }
    }
}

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
    onSelectDrawerBackgroundSource: (DrawerBackgroundSource) -> Unit = {},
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
    onUpdateDrawerLabelStyle: (AppDrawerStyle, (SectionLabelStyle) -> SectionLabelStyle) -> Unit = { _, _ -> },
    onUpdateCategoryAppsLabelStyle: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit = {},
    onSelectIconPack: (IconPackMode) -> Unit,
    onSelectThirdPartyIconPack: (String) -> Unit,
    onSelectIconShape: (AppIconShape) -> Unit = {},
    onSelectWorkIconShape: (AppIconShape) -> Unit = {},
    onToggleWorkIconShapeSameAsPersonal: (Boolean) -> Unit = {},
    onSelectFontStyle: (LauncherFontStyle) -> Unit = {},
    onSelectHomeMode: (HomeMode) -> Unit = {},
    onToggleMinimalPinnedPackage: (String) -> Unit = {},
    onMoveMinimalPinnedApp: (Int, Int) -> Unit = { _, _ -> },
    onSetMinimalColumns: (Int) -> Unit = {},
    onSetMinimalDrawerColumns: (Int) -> Unit = {},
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
    onToggleShowDockLabels: (Boolean) -> Unit = {},
    onToggleShowDock: (Boolean) -> Unit,
    onToggleShowRecentApps: (Boolean) -> Unit = {},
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
    onToggleBlurBehindOverlays: (Boolean) -> Unit = {},
    onUpdateSurfaceConfig: ((ComponentSurfaceConfig) -> ComponentSurfaceConfig) -> Unit = {},
    onSelectWorkProfileMode: (WorkProfileDisplayMode) -> Unit = {},
    onToggleWorkProfileInHvAsFolder: (Boolean) -> Unit = {},
    onToggleWorkFirstInHvMode: (Boolean) -> Unit = {},
    onReorderCategory: (String, Int) -> Unit = { _, _ -> },
    onReorderTabCategory: (String, Int) -> Unit = { _, _ -> },
    onReorderHvDrawerItem: (String, Int) -> Unit = { _, _ -> },
    onUpdateHomeSpacing: ((HomeSpacingConfig) -> HomeSpacingConfig) -> Unit = {},
    onResetHomeSpacing: () -> Unit = {},
    onUpdateFolderSpacing: ((FolderSpacingConfig) -> FolderSpacingConfig) -> Unit = {},
    onResetFolderSpacing: () -> Unit = {},
    onUpdateDrawerSpacing: ((DrawerSpacingConfig) -> DrawerSpacingConfig) -> Unit = {},
    onResetDrawerSpacing: () -> Unit = {},
    onOpenLiveSpacingEditor: (SpacingEditorTarget) -> Unit = {},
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
    var showAddCategory by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<AppCategory?>(null) }
    var showFactoryResetConfirm by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    var showGestureAppPickerSlot by remember { mutableStateOf<String?>(null) }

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
    BackHandler(enabled = parentMenu != null) {
        parentMenu?.let(onSubMenuChange)
    }
    BackHandler(enabled = parentMenu == null) {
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
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            val homeSummary = if (uiState.homeMode == HomeMode.MINIMAL_TEXT) {
                                "Minimal Text · ${uiState.minimalPinnedApps.size}/${LauncherInputValidator.MAX_MINIMAL_PINNED_APPS} favorites · ${uiState.effectiveMinimalColumnCount} col"
                            } else {
                                "Standard Grid · ${uiState.homeGridRows}×${uiState.homeGridCols} & Dock"
                            }
                            SubMenuCard(
                                icon = Icons.Outlined.Home,
                                title = "Home Screen",
                                subtitle = homeSummary,
                                onClick = { onSubMenuChange(SettingsSubMenu.HOME_SCREEN) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Widgets,
                                title = "App Drawer",
                                subtitle = "${uiState.drawerStyle.title} · Filter: ${uiState.drawerBackgroundFilter.title} · Live Grid & Spacing",
                                onClick = { onSubMenuChange(SettingsSubMenu.LAYOUTS) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Palette,
                                title = "Appearance & Theme",
                                subtitle = "${uiState.themeMode.title} · ${currentWallpaper.title} · Look & Feel: ${uiState.iconShape.title}",
                                onClick = { onSubMenuChange(SettingsSubMenu.PERSONALIZE) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Gesture,
                                title = "Gestures",
                                subtitle = "Swipe Up/Down, Double Tap, Long Press, Pinch & Quick Settings",
                                onClick = { onSubMenuChange(SettingsSubMenu.GESTURES) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "System",
                                subtitle = "Default: ${uiState.defaultLauncherLabel} · Restart Launcher · Updates · v${uiState.currentVersionName}",
                                onClick = { onSubMenuChange(SettingsSubMenu.SYSTEM_UPDATES) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Coffee,
                                title = "Miscellaneous",
                                subtitle = "Caffeine Mode: ${if (uiState.caffeineEnabled) "On" else "Off"} · Non-launcher utilities",
                                onClick = { onSubMenuChange(SettingsSubMenu.MISCELLANEOUS) }
                            )
                        }
                    }
                }

                SettingsSubMenu.PERSONALIZE -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    Column(modifier = Modifier.fillMaxSize()) {
                        LiveThemePreviewCard(uiState = uiState)
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Palette,
                                    title = "App Theme & Component Transparency",
                                    subtitle = "${uiState.themeMode.title} · Surface ${uiState.surfaceConfig.opaqueFilterPercent}% opaque (raw Home wallpaper)",
                                    onClick = { onSubMenuChange(SettingsSubMenu.THEME) }
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Apps,
                                    title = "Look & Feel",
                                    subtitle = "Shapes: ${uiState.iconShape.title} · Work: ${uiState.effectiveWorkIconShape.title} · ${uiState.fontStyle.title} · $currentIconPackLabel",
                                    onClick = { onSubMenuChange(SettingsSubMenu.LOOK_AND_FEEL) }
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Wallpaper,
                                    title = "Wallpaper",
                                    subtitle = currentWallpaper.title,
                                    onClick = { onSubMenuChange(SettingsSubMenu.WALLPAPER) }
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Tune,
                                    title = "Spacing",
                                    subtitle = "Home · Dock · App Drawer (Live on-surface editors)",
                                    onClick = { onSubMenuChange(SettingsSubMenu.SPACING) }
                                )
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

                SettingsSubMenu.THEME -> {
                    val componentOpaque = uiState.surfaceConfig.opaqueFilterPercent.coerceIn(0, 100)
                    val componentTransp = (100 - componentOpaque).coerceIn(0, 100)
                    Column(modifier = Modifier.fillMaxSize()) {
                        LiveThemePreviewCard(uiState = uiState)
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                        item { SectionHeader("APP THEME") }

                        items(LauncherThemeMode.entries, key = { "theme_${it.id}" }) { mode ->
                            val isSelected = mode == uiState.themeMode
                            Surface(
                                onClick = { onSelectThemeMode(mode) },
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = mode.title, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = mode.subtitle, style = MaterialTheme.typography.bodyMedium)
                                    }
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

                        item { SectionHeader("COMPONENT TRANSPARENCY") }

                        item {
                            SettingToggleCard(
                                title = "Blur behind Drawer, Panels & Folders",
                                subtitle = "Blur background behind overlays (uses translucent scrim on older Android)",
                                checked = uiState.surfaceConfig.blurEnabled,
                                onCheckedChange = onToggleBlurBehindOverlays
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Component Surface Style", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Applies uniformly across Dock, Search/Media pill, Recent Apps, Toolbars & Folders (zero wallpaper tint on Home Screen)",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        ComponentSurfaceColor.entries.forEach { preset ->
                                            val selected = uiState.surfaceConfig.colorPreset == preset
                                            Surface(
                                                onClick = { onUpdateSurfaceConfig { it.copy(colorPreset = preset) } },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = preset.title,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Opaque filter (Transparency: $componentTransp%)", style = MaterialTheme.typography.bodyMedium)
                                        Text("$componentOpaque%", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                    }
                                    Slider(
                                        value = componentOpaque.toFloat(),
                                        onValueChange = { v ->
                                            val nextOpaque = v.roundToInt().coerceIn(0, 100)
                                            onUpdateSurfaceConfig {
                                                it.copy(
                                                    opaqueFilterPercent = nextOpaque,
                                                    transparencyPercent = 100 - nextOpaque
                                                )
                                            }
                                        },
                                        valueRange = 0f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = AccentWhite,
                                            activeTrackColor = AccentWhite,
                                            inactiveTrackColor = HairlineBorder
                                        )
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        ComponentBorderStyle.entries.forEach { borderOpt ->
                                            val selected = uiState.surfaceConfig.borderStyle == borderOpt
                                            Surface(
                                                onClick = { onUpdateSurfaceConfig { it.copy(borderStyle = borderOpt) } },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = borderOpt.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 8.dp)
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

                SettingsSubMenu.DOCK -> {
                    val dockPreviewApps = remember(uiState.dockApps, uiState.visibleApps) {
                        (uiState.dockApps + uiState.visibleApps).distinctBy { it.packageName }.take(4)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SettingToggleCard(
                                title = "Show Dock on Home",
                                subtitle = "Display pinned Dock icons (${uiState.dockGridRows}×${uiState.dockGridCols}) at the bottom of Home",
                                checked = uiState.showDock,
                                onCheckedChange = onToggleShowDock
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Show app labels",
                                subtitle = "Hide to collapse text space and vertically center icons in Dock slots",
                                checked = uiState.showDockLabels,
                                onCheckedChange = onToggleShowDockLabels
                            )
                        }
                        item {
                            GridDimensionInputCard(
                                title = "Dock grid dimensions",
                                subtitle = "Set Dock size as rows (1–3) × columns (1–8)",
                                rows = uiState.dockGridRows.coerceIn(1, 3),
                                cols = uiState.dockGridCols.coerceIn(1, 8),
                                rowRange = 1..3,
                                colRange = 1..8,
                                onDimensionsChange = onSetDockGridDimensions
                            )
                        }
                        item {
                            IconSizeSliderCard(
                                title = "Dock icon size",
                                subtitle = "Live Dock preview (${uiState.effectiveDockIconSizeDp}dp)",
                                previewApps = dockPreviewApps,
                                sizeDp = uiState.effectiveDockIconSizeDp,
                                minDp = 20,
                                maxDp = 80,
                                showLabels = uiState.showDockLabels,
                                dockPillStyle = true,
                                sameAsHome = uiState.dockIconSizeSameAsHome,
                                onSameAsHomeChange = onDockIconSizeSameAsHomeChange,
                                onSizeChange = onDockIconSizeChange
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Tune,
                                title = "Dock Spacing",
                                subtitle = "Open interactive live padding editor directly over Dock",
                                onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.DOCK) }
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Show Recent Apps when empty",
                                subtitle = "Display recently launched apps in Dock when no Dock favorites are pinned",
                                checked = uiState.dockUseRecentAppsWhenEmpty,
                                onCheckedChange = onToggleDockUseRecentAppsWhenEmpty
                            )
                        }
                        item {
                            Surface(
                                onClick = { onSubMenuChange(SettingsSubMenu.DOCK_APPS) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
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
                    val drawerPreviewApps = remember(uiState.visibleApps) { uiState.visibleApps.take(3) }
                    val intensityPercent = uiState.drawerFilterIntensityPercent.coerceIn(0, 100)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            var layoutDropdownExpanded by remember { mutableStateOf(false) }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "Drawer layout", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = uiState.drawerStyle.subtitle,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Surface(
                                            onClick = { layoutDropdownExpanded = true },
                                            shape = RoundedCornerShape(10.dp),
                                            color = PureBlack,
                                            border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                LayoutModeIcon(
                                                    style = uiState.drawerStyle,
                                                    tint = AccentWhite,
                                                    size = 18.dp
                                                )
                                                Text(
                                                    text = uiState.drawerStyle.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                                    contentDescription = "Choose drawer layout",
                                                    tint = AccentWhite,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = layoutDropdownExpanded,
                                            onDismissRequest = { layoutDropdownExpanded = false },
                                            modifier = Modifier.background(SurfaceDark)
                                        ) {
                                            AppDrawerStyle.entries.forEach { style ->
                                                val selected = uiState.drawerStyle == style
                                                DropdownMenuItem(
                                                    text = {
                                                        Column {
                                                            Text(
                                                                text = style.title,
                                                                style = MaterialTheme.typography.bodyLarge,
                                                                color = if (selected) AccentWhite else TextPrimary
                                                            )
                                                            Text(
                                                                text = style.subtitle,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = TextMuted
                                                            )
                                                        }
                                                    },
                                                    leadingIcon = {
                                                        LayoutModeIcon(
                                                            style = style,
                                                            tint = if (selected) AccentWhite else TextSecondary,
                                                            size = 18.dp
                                                        )
                                                    },
                                                    trailingIcon = if (selected) {
                                                        {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Check,
                                                                contentDescription = "Selected",
                                                                tint = AccentWhite,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    } else null,
                                                    onClick = {
                                                        layoutDropdownExpanded = false
                                                        onSelectDrawerStyle(style)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Tune,
                                title = "Live App Drawer Spacing & Grid",
                                subtitle = when (uiState.drawerStyle) {
                                    AppDrawerStyle.MINIMAL -> "${uiState.effectiveMinimalDrawerColumnCount} column(s) · Adjust columns & margins live"
                                    AppDrawerStyle.VERTICAL_GRID -> "${uiState.drawerGridCols} columns · Adjust columns, margins & clearance live"
                                    else -> "${uiState.drawerGridRows}×${uiState.drawerGridCols} grid · Adjust columns, rows & margins live"
                                },
                                onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.APP_DRAWER) }
                            )
                        }

                        when (uiState.drawerStyle) {
                            AppDrawerStyle.HORIZONTAL_GRID -> {
                                item { SectionHeader("HORIZONTAL MODE SETTINGS") }
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = resolveComponentContainerColor(),
                                        border = resolveComponentBorder()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("Page indicator style", style = MaterialTheme.typography.bodyLarge)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                PageIndicatorStyle.entries.forEach { indicator ->
                                                    val selected = uiState.horizontalPageIndicatorStyle == indicator
                                                    Surface(
                                                        onClick = { onSelectHorizontalPageIndicatorStyle(indicator) },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (selected) AccentWhite else PureBlack,
                                                        border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = indicator.title,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (selected) PureBlack else TextPrimary,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    SettingToggleCard(
                                        title = "Loop pages",
                                        subtitle = "Wrap seamlessly from the last page back to page 1",
                                        checked = uiState.horizontalLoopPages,
                                        onCheckedChange = onToggleHorizontalLoopPages
                                    )
                                }
                            }
                            AppDrawerStyle.VERTICAL_GRID -> {
                                item { SectionHeader("VERTICAL MODE SETTINGS") }
                                item {
                                    SettingToggleCard(
                                        title = "Fast scrollbar / A–Z index",
                                        subtitle = "Show an A–Z index scrubber rail on the right edge of Vertical grid",
                                        checked = uiState.verticalFastScrollbar,
                                        onCheckedChange = onToggleVerticalFastScrollbar
                                    )
                                }
                            }
                            AppDrawerStyle.FOLDERS -> {
                                item { SectionHeader("CATEGORIES MODE SETTINGS") }
                                item {
                                    SettingToggleCard(
                                        title = "Align Drawer from Bottom",
                                        subtitle = "Anchor categories and search row toward the bottom (ON by default)",
                                        checked = uiState.categoriesAlignBottom,
                                        onCheckedChange = onToggleCategoriesAlignBottom
                                    )
                                }
                            }
                            AppDrawerStyle.TAB -> {
                                item { SectionHeader("TAB MODE SETTINGS") }
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = resolveComponentContainerColor(),
                                        border = resolveComponentBorder()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("Vertical tab rail alignment", style = MaterialTheme.typography.bodyLarge)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                TabRailAlignment.entries.forEach { alignOpt ->
                                                    val selected = uiState.tabRailAlignment == alignOpt
                                                    Surface(
                                                        onClick = { onSelectTabRailAlignment(alignOpt) },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (selected) AccentWhite else PureBlack,
                                                        border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = alignOpt.title,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (selected) PureBlack else TextPrimary,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            HorizontalDivider(color = HairlineBorder)
                                            Text("Tab rail state", style = MaterialTheme.typography.bodyLarge)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(
                                                    false to "Always Expanded",
                                                    true to "Collapsible"
                                                ).forEach { (isCollapsible, label) ->
                                                    val selected = uiState.tabRailCollapsible == isCollapsible
                                                    Surface(
                                                        onClick = { onToggleTabRailCollapsible(isCollapsible) },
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
                                            }
                                        }
                                    }
                                }
                                item {
                                    SettingToggleCard(
                                        title = "Remember last open tab",
                                        subtitle = "Restore the last viewed category tab when reopening the drawer",
                                        checked = uiState.rememberLastOpenTab,
                                        onCheckedChange = onToggleRememberLastOpenTab
                                    )
                                }
                                item {
                                    SettingToggleCard(
                                        title = "Align Drawer from Bottom",
                                        subtitle = "Anchor apps and top bar toward the bottom in Tab Mode (ON by default)",
                                        checked = uiState.tabsAlignBottom,
                                        onCheckedChange = onToggleTabsAlignBottom
                                    )
                                }
                            }
                            AppDrawerStyle.MINIMAL -> {
                                item { SectionHeader("MINIMAL DRAWER SETTINGS") }
                                item {
                                    val minCols = uiState.effectiveMinimalDrawerColumnCount
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = resolveComponentContainerColor(),
                                        border = resolveComponentBorder()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Minimal drawer columns", style = MaterialTheme.typography.bodyLarge)
                                                Text(
                                                    text = "$minCols column${if (minCols == 1) "" else "s"}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = AccentWhite
                                                )
                                            }
                                            Slider(
                                                value = minCols.toFloat(),
                                                onValueChange = { onSetMinimalDrawerColumns(it.roundToInt().coerceIn(1, 2)) },
                                                valueRange = 1f..2f,
                                                steps = 0,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = AccentWhite,
                                                    activeTrackColor = AccentWhite,
                                                    inactiveTrackColor = HairlineBorder
                                                )
                                            )
                                        }
                                    }
                                }
                                item {
                                    SettingToggleCard(
                                        title = "Fast scrollbar / A–Z index",
                                        subtitle = "Show an A–Z index scrubber rail on the right edge of Minimal Drawer",
                                        checked = uiState.verticalFastScrollbar,
                                        onCheckedChange = onToggleVerticalFastScrollbar
                                    )
                                }
                            }
                        }

                        if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
                            item {
                                LabelSettingsCard(
                                    title = "Category folder labels",
                                    style = uiState.categoriesLabelStyle,
                                    sizeRange = 10..18,
                                    includeShowToggle = true,
                                    onUpdate = { transform ->
                                        onUpdateDrawerLabelStyle(AppDrawerStyle.FOLDERS, transform)
                                    }
                                )
                            }
                            item {
                                LabelSettingsCard(
                                    title = "In-category app labels",
                                    style = uiState.categoryAppsLabelStyle,
                                    sizeRange = 10..18,
                                    includeShowToggle = true,
                                    onUpdate = onUpdateCategoryAppsLabelStyle
                                )
                            }
                        } else {
                            item {
                                val activeLabelStyle = uiState.labelStyleForDrawer()
                                val isMinimalDrawer = uiState.drawerStyle == AppDrawerStyle.MINIMAL
                                LabelSettingsCard(
                                    title = "${uiState.drawerStyle.title} labels",
                                    style = activeLabelStyle,
                                    sizeRange = if (isMinimalDrawer) 12..28 else 10..18,
                                    includeShowToggle = !isMinimalDrawer,
                                    onUpdate = { transform ->
                                        onUpdateDrawerLabelStyle(uiState.drawerStyle, transform)
                                    }
                                )
                            }
                        }

                        item { SectionHeader("BACKGROUND SOURCE & FILTERS (DRAWER ONLY)") }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Drawer background source", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = uiState.drawerBackgroundSource.subtitle,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    DrawerBackgroundSource.entries.forEach { source ->
                                        val selected = uiState.drawerBackgroundSource == source
                                        Surface(
                                            onClick = { onSelectDrawerBackgroundSource(source) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) AccentWhite else PureBlack,
                                            border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = source.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = "Selected",
                                                        tint = PureBlack,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (uiState.drawerBackgroundSource == DrawerBackgroundSource.SOLID_COLOR) {
                                        HorizontalDivider(color = HairlineBorder)
                                        Text("Drawer solid background color", style = MaterialTheme.typography.bodyLarge)
                                        CuratedColorPickerRow(
                                            selectedColorArgb = uiState.drawerBackgroundColor,
                                            onSelectColor = onSetDrawerBackgroundColor
                                        )
                                    } else if (uiState.drawerBackgroundSource == DrawerBackgroundSource.CUSTOM_IMAGE) {
                                        HorizontalDivider(color = HairlineBorder)
                                        Surface(
                                            onClick = onPickCustomDrawerBackgroundImage,
                                            shape = RoundedCornerShape(8.dp),
                                            color = PureBlack,
                                            border = BorderStroke(1.dp, AccentWhite),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Choose Custom Drawer Image",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AccentWhite,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Background filter", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Applies exclusively when the App Drawer is open; Home Screen stays raw",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    DrawerBackgroundFilter.entries.chunked(2).forEach { rowFilters ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowFilters.forEach { filter ->
                                                val selected = uiState.drawerBackgroundFilter == filter
                                                Surface(
                                                    onClick = { onSelectDrawerBackgroundFilter(filter) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (selected) AccentWhite else PureBlack,
                                                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = filter.title,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (selected) PureBlack else TextPrimary,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                                                    )
                                                }
                                            }
                                            if (rowFilters.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }

                                    if (uiState.drawerBackgroundFilter != DrawerBackgroundFilter.NONE) {
                                        HorizontalDivider(color = HairlineBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Filter intensity", style = MaterialTheme.typography.bodyLarge)
                                            Text("$intensityPercent%", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                        }
                                        Slider(
                                            value = intensityPercent.toFloat(),
                                            onValueChange = { onDrawerFilterIntensityChange(it.roundToInt().coerceIn(0, 100)) },
                                            valueRange = 0f..100f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = AccentWhite,
                                                activeTrackColor = AccentWhite,
                                                inactiveTrackColor = HairlineBorder
                                            )
                                        )
                                    }

                                    if (uiState.drawerBackgroundFilter.supportsCustomColor) {
                                        HorizontalDivider(color = HairlineBorder)
                                        Text("Filter custom color", style = MaterialTheme.typography.bodyLarge)
                                        CuratedColorPickerRow(
                                            selectedColorArgb = uiState.drawerFilterCustomColor,
                                            onSelectColor = onSetDrawerFilterCustomColor
                                        )
                                    }
                                }
                            }
                        }

                        item { SectionHeader("ORGANIZATION & GROUPS") }

                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SwapVert,
                                title = "Category & Folder Order",
                                subtitle = "Reorder categories, tabs, and H/V grid items (also via Edit icon next to Search)",
                                onClick = { onSubMenuChange(SettingsSubMenu.CATEGORY_ORDER) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.FolderOpen,
                                title = "Categories & Apps",
                                subtitle = "${uiState.categories.size} categories · Add, rename, or assign apps",
                                onClick = { onSubMenuChange(SettingsSubMenu.CATEGORIES) }
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Work Profile grouping (Category & Tab)",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        WorkProfileDisplayMode.entries.forEach { mode ->
                                            val selected = uiState.workProfileMode == mode
                                            Surface(
                                                onClick = { onSelectWorkProfileMode(mode) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = mode.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SettingToggleCard(
                                title = "Work Profile Folder (H & V)",
                                subtitle = if (uiState.workProfileInHvAsFolder) {
                                    "ON: Group work profile apps inside a Work Folder in Horizontal & Vertical grids"
                                } else {
                                    "OFF (Default): Show work profile apps in a dedicated Work Tab"
                                },
                                checked = uiState.workProfileInHvAsFolder,
                                onCheckedChange = onToggleWorkProfileInHvAsFolder
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Work First Mode",
                                subtitle = "Prioritize Work Profile tabs, folders, and categories first across all drawer layouts",
                                checked = uiState.workFirstInHvMode,
                                onCheckedChange = onToggleWorkFirstInHvMode
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.VisibilityOff,
                                title = "Hidden Apps",
                                subtitle = if (hiddenApps.isEmpty()) "None hidden" else "${hiddenApps.size} hidden app(s)",
                                onClick = { onSubMenuChange(SettingsSubMenu.HIDDEN_APPS) }
                            )
                        }

                        item { SectionHeader("RECENT APPS, ICONS & MOTION") }

                        item {
                            SettingToggleCard(
                                title = "Show Recent Apps",
                                subtitle = "Display recent apps row at the top of the App Drawer across all layouts",
                                checked = uiState.showRecentApps,
                                onCheckedChange = onToggleShowRecentApps
                            )
                        }
                        item {
                            val activeLabelStyle = uiState.labelStyleForDrawer()
                            IconSizeSliderCard(
                                title = "App drawer icon size",
                                subtitle = "Live Drawer preview (${uiState.effectiveDrawerIconSizeDp}dp)",
                                previewApps = drawerPreviewApps,
                                sizeDp = uiState.effectiveDrawerIconSizeDp,
                                minDp = 20,
                                maxDp = 80,
                                showLabels = activeLabelStyle.showLabels,
                                sameAsHome = uiState.drawerIconSizeSameAsHome,
                                onSameAsHomeChange = onDrawerIconSizeSameAsHomeChange,
                                onSizeChange = onDrawerIconSizeChange
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "Drawer transition animation", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = uiState.drawerTransitionStyle.subtitle,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    DrawerTransitionStyle.entries.forEach { transition ->
                                        val selected = uiState.drawerTransitionStyle == transition
                                        Surface(
                                            onClick = { onSelectDrawerTransitionStyle(transition) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) AccentWhite else PureBlack,
                                            border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = transition.title,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (selected) PureBlack else TextPrimary
                                                    )
                                                    Text(
                                                        text = transition.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) PureBlack.copy(alpha = 0.75f) else TextMuted
                                                    )
                                                }
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = "Selected",
                                                        tint = PureBlack,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "Category & tab sorting mode", style = MaterialTheme.typography.bodyLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        FolderSortMode.entries.forEach { sortMode ->
                                            val selected = uiState.folderSortMode == sortMode
                                            Surface(
                                                onClick = { onSelectFolderSortMode(sortMode) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = sortMode.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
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
                    val orderItems: List<OrderEntry> = when (selectedScope) {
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

                    LazyColumn(
                        state = listState,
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
                                    AppDrawerStyle.FOLDERS to "Categories",
                                    AppDrawerStyle.TAB to "Tabs",
                                    AppDrawerStyle.HORIZONTAL_GRID to "H/V Grid"
                                ).forEach { (scopeStyle, title) ->
                                    val active = selectedScope == scopeStyle
                                    Surface(
                                        onClick = { selectedScope = scopeStyle },
                                        shape = CircleShape,
                                        color = if (active) AccentWhite else resolveComponentContainerColor(),
                                        border = resolveComponentBorder(highlighted = active),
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
                                text = "Use arrows to arrange items in custom order (switches ordering to Custom automatically).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(orderItems.size) { index ->
                            val item = orderItems[index]
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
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
                                    IconButton(
                                        onClick = {
                                            if (index > 0) {
                                                when (selectedScope) {
                                                    AppDrawerStyle.FOLDERS -> onReorderCategory(item.id, index - 1)
                                                    AppDrawerStyle.TAB -> onReorderTabCategory(item.id, index - 1)
                                                    else -> onReorderHvDrawerItem(item.id, index - 1)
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
                                            if (index < orderItems.lastIndex) {
                                                when (selectedScope) {
                                                    AppDrawerStyle.FOLDERS -> onReorderCategory(item.id, index + 1)
                                                    AppDrawerStyle.TAB -> onReorderTabCategory(item.id, index + 1)
                                                    else -> onReorderHvDrawerItem(item.id, index + 1)
                                                }
                                            }
                                        },
                                        enabled = index < orderItems.lastIndex
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.KeyboardArrowDown,
                                            contentDescription = "Move down",
                                            tint = if (index < orderItems.lastIndex) AccentWhite else TextMuted.copy(alpha = 0.35f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.SPACING -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { SectionHeader("LIVE ON-SURFACE PADDING EDITORS") }
                        if (uiState.homeMode == HomeMode.MINIMAL_TEXT) {
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Home,
                                    title = "Minimal Home · Apps Alignment",
                                    subtitle = "${uiState.effectiveMinimalColumnCount} col(s) · Tap to edit Apps & Columns live",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.MINIMAL_HOME) }
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Tune,
                                    title = "Minimal Home · Clock Alignment",
                                    subtitle = "Adjust Clock position separately · Tap to edit live",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.MINIMAL_CLOCK) }
                                )
                            }
                        } else {
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Home,
                                    title = "Home",
                                    subtitle = "Grid ${uiState.homeGridRows}×${uiState.homeGridCols} · Margins ${uiState.spacingConfig.home.horizontalMarginDp}×${uiState.spacingConfig.home.verticalMarginDp}dp · Tap to edit live",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.HOME) }
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Apps,
                                    title = "Dock",
                                    subtitle = "Bottom ${uiState.spacingConfig.home.dockBottomMarginDp}dp · Padding ${uiState.spacingConfig.home.dockHorizontalPaddingDp}×${uiState.spacingConfig.home.dockVerticalPaddingDp}dp · Tap to edit live",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.DOCK) }
                                )
                            }
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Widgets,
                                title = "App Drawer",
                                subtitle = if (uiState.drawerStyle == AppDrawerStyle.MINIMAL) {
                                    "${uiState.effectiveMinimalDrawerColumnCount} col(s) · Margins ${uiState.spacingConfig.drawer.horizontalMarginDp}×${uiState.spacingConfig.drawer.verticalMarginDp}dp · Tap to edit live"
                                } else {
                                    "Columns ${uiState.drawerGridCols} · Margins ${uiState.spacingConfig.drawer.horizontalMarginDp}×${uiState.spacingConfig.drawer.verticalMarginDp}dp · Tap to edit live"
                                },
                                onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.APP_DRAWER) }
                            )
                        }
                        item { SectionHeader("QUICK RESET") }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Home & Dock defaults", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                        TextButton(onClick = onResetHomeSpacing) {
                                            Text("Reset Spacing to Default", color = AccentWhite)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("App Drawer defaults", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                        TextButton(onClick = onResetDrawerSpacing) {
                                            Text("Reset Spacing to Default", color = AccentWhite)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Folder spacing defaults", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                        TextButton(onClick = onResetFolderSpacing) {
                                            Text("Reset Spacing to Default", color = AccentWhite)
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { SectionHeader("ADAPTIVE ICON SHAPES") }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("App Icon Shape", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Shapes adaptive app icons across Home, Dock, Folders & App Drawer",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    AppIconShape.entries.chunked(2).forEach { rowShapes ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowShapes.forEach { shapeOpt ->
                                                val selected = uiState.iconShape == shapeOpt
                                                Surface(
                                                    onClick = { onSelectIconShape(shapeOpt) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (selected) AccentWhite else PureBlack,
                                                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = shapeOpt.title,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (selected) PureBlack else TextPrimary,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                                                    )
                                                }
                                            }
                                            if (rowShapes.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.WorkOutline,
                                                contentDescription = null,
                                                tint = AccentWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text("Work Folder App Icon Shape", style = MaterialTheme.typography.bodyLarge)
                                                Text(
                                                    text = "Keeps the Work Profile badge overlay over any selected shape",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = HairlineBorder)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Same as other icons", style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                text = "Match personal icon shape (${uiState.iconShape.title}); keeps system work badge",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        Switch(
                                            checked = uiState.workIconShapeSameAsPersonal,
                                            onCheckedChange = onToggleWorkIconShapeSameAsPersonal
                                        )
                                    }
                                    if (!uiState.workIconShapeSameAsPersonal) {
                                        HorizontalDivider(color = HairlineBorder)
                                        AppIconShape.entries.chunked(2).forEach { rowShapes ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowShapes.forEach { shapeOpt ->
                                                    val selected = uiState.workIconShape == shapeOpt
                                                    Surface(
                                                        onClick = { onSelectWorkIconShape(shapeOpt) },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (selected) AccentWhite else PureBlack,
                                                        border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = shapeOpt.title,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (selected) PureBlack else TextPrimary,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                                                        )
                                                    }
                                                }
                                                if (rowShapes.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeader("TYPOGRAPHY") }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Font Style", style = MaterialTheme.typography.bodyLarge)
                                    LauncherFontStyle.entries.chunked(2).forEach { rowFonts ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowFonts.forEach { fontOpt ->
                                                val selected = uiState.fontStyle == fontOpt
                                                Surface(
                                                    onClick = { onSelectFontStyle(fontOpt) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (selected) AccentWhite else PureBlack,
                                                    border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = fontOpt.title,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (selected) PureBlack else TextPrimary,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                                                    )
                                                }
                                            }
                                            if (rowFonts.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            SectionHeader("ICON PACKS")
                        }
                        item {
                            val isDefaultPack = uiState.thirdPartyIconPackPackage == null
                            Surface(
                                onClick = { onSelectIconPack(IconPackMode.DEFAULT) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isDefaultPack) AccentWhite else HairlineBorder
                                )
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
                        }
                        if (uiState.installedIconPacks.isEmpty()) {
                            item {
                                Text(
                                    text = "No third-party icon packs detected on this device.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        } else {
                            items(uiState.installedIconPacks, key = { it.packageName }) { pack ->
                                val isSelected = uiState.thirdPartyIconPackPackage == pack.packageName
                                Surface(
                                    onClick = { onSelectThirdPartyIconPack(pack.packageName) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) AccentWhite else HairlineBorder
                                    )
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

                SettingsSubMenu.HOME_SCREEN -> {
                    val homePreviewApps = remember(uiState.pinnedApps, uiState.visibleApps) {
                        (uiState.pinnedApps + uiState.visibleApps).distinctBy { it.packageName }.take(3)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "Home Mode", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Home Screen exclusive — App Drawer keeps its icon layouts",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HomeMode.entries.forEach { mode ->
                                            val selected = uiState.homeMode == mode
                                            Surface(
                                                onClick = { onSelectHomeMode(mode) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = mode.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.homeMode == HomeMode.STANDARD_GRID) {
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Tune,
                                    title = "Live Grid Padding & Layout",
                                    subtitle = "${uiState.homeGridRows}×${uiState.homeGridCols} grid · Adjust columns, rows, margins & spacing live on Home",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.HOME) }
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Apps,
                                    title = "Dock",
                                    subtitle = "${if (uiState.showDock) "${uiState.dockApps.size}/${uiState.maxDockApps} apps" else "Disabled"} · Configure Dock & Spacing",
                                    onClick = { onSubMenuChange(SettingsSubMenu.DOCK) }
                                )
                            }
                            item {
                                IconSizeSliderCard(
                                    title = "Home icon size",
                                    subtitle = "Live Home preview (${uiState.homeIconSizeDp.coerceIn(20, 80)}dp)",
                                    previewApps = homePreviewApps,
                                    sizeDp = uiState.homeIconSizeDp,
                                    minDp = 20,
                                    maxDp = 80,
                                    showLabels = uiState.homeLabelStyle.showLabels,
                                    onSizeChange = onHomeIconSizeChange
                                )
                            }
                            item {
                                LabelSettingsCard(
                                    title = "Home app labels",
                                    style = uiState.homeLabelStyle,
                                    sizeRange = 10..18,
                                    includeShowToggle = true,
                                    onUpdate = onUpdateHomeLabelStyle
                                )
                            }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Widgets,
                                    title = "Add widget to Home",
                                    subtitle = "Place & resize widgets anywhere on the Home grid",
                                    onClick = onAddWidgetToHome
                                )
                            }
                            item {
                                SettingToggleCard(
                                    title = "Show apps on Home page",
                                    subtitle = "Turn off to hide the main apps list/grid on Home",
                                    checked = uiState.showHomeApps,
                                    onCheckedChange = onToggleShowHomeApps
                                )
                            }
                            item {
                                SettingToggleCard(
                                    title = "Home sub-grid",
                                    subtitle = "Allow half-cell positioning between grid slots",
                                    checked = uiState.useHomeSubgrid,
                                    onCheckedChange = onToggleUseHomeSubgrid
                                )
                            }
                            item {
                                SettingToggleCard(
                                    title = "Allow overlapping apps & widgets",
                                    subtitle = "Layer Home apps and widgets over each other",
                                    checked = uiState.allowHomeOverlap,
                                    onCheckedChange = onToggleAllowHomeOverlap
                                )
                            }
                            item {
                                SettingToggleCard(
                                    title = "Auto-add new apps to Home",
                                    subtitle = "Automatically place newly downloaded apps on Home",
                                    checked = uiState.autoAddNewAppsToHome,
                                    onCheckedChange = onToggleAutoAddNewApps
                                )
                            }
                        } else {
                            item { SectionHeader("MINIMAL LAYOUT & ALIGNMENT") }
                            item {
                                SubMenuCard(
                                    icon = Icons.Outlined.Edit,
                                    title = "Pinned Text Apps",
                                    subtitle = "${uiState.minimalPinnedApps.size} / ${LauncherInputValidator.MAX_MINIMAL_PINNED_APPS} favorite apps · Leave empty to keep screen clean",
                                    onClick = { onSubMenuChange(SettingsSubMenu.MINIMAL_APPS) }
                                )
                            }
                            item {
                                SettingToggleCard(
                                    title = "Show Recent Apps when empty",
                                    subtitle = "Show recently launched apps only if Pinned Text Apps list is empty",
                                    checked = uiState.minimalUseRecentAppsWhenEmpty,
                                    onCheckedChange = onToggleMinimalUseRecentAppsWhenEmpty
                                )
                            }
                            item {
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
                                    subtitle = "${uiState.effectiveMinimalColumnCount} col(s) · $hLabel / $vLabel · Tap to edit live on Home",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.MINIMAL_HOME) }
                                )
                            }
                            item {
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
                                    subtitle = "$chLabel / $cvLabel · Separate from apps · Tap to edit live on Home",
                                    onClick = { onOpenLiveSpacingEditor(SpacingEditorTarget.MINIMAL_CLOCK) }
                                )
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = resolveComponentContainerColor(),
                                    border = resolveComponentBorder()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = "Header Elements", style = MaterialTheme.typography.bodyLarge)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Clock", style = MaterialTheme.typography.bodyMedium)
                                            Switch(
                                                checked = uiState.minimalShowClock,
                                                onCheckedChange = onToggleMinimalShowClock
                                            )
                                        }
                                        HorizontalDivider(color = HairlineBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Date", style = MaterialTheme.typography.bodyMedium)
                                            Switch(
                                                checked = uiState.minimalShowDate,
                                                onCheckedChange = onToggleMinimalShowDate
                                            )
                                        }
                                        HorizontalDivider(color = HairlineBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Weather", style = MaterialTheme.typography.bodyMedium)
                                            Switch(
                                                checked = uiState.minimalShowWeather,
                                                onCheckedChange = onToggleMinimalShowWeather
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                LabelSettingsCard(
                                    title = "Minimal Text Appearance",
                                    style = SectionLabelStyle(
                                        showLabels = true,
                                        labelSizeSp = uiState.minimalLabelSizeSp,
                                        colorMode = uiState.minimalTextColorMode,
                                        customColorArgb = uiState.minimalCustomTextColor
                                    ),
                                    sizeRange = 12..28,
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
                                    color = resolveComponentContainerColor(),
                                    border = resolveComponentBorder()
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
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder(highlighted = isPinned)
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
                                    color = resolveComponentContainerColor(),
                                    border = resolveComponentBorder()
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
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { SectionHeader("LAUNCHER") }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Home,
                                title = "Default Launcher",
                                subtitle = "Active: ${uiState.defaultLauncherLabel} · Tap to switch",
                                onClick = onSetDefaultLauncher
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Refresh,
                                title = "Restart Launcher",
                                subtitle = "Flush preferences, clear icon cache, and relaunch safely",
                                onClick = onRestartLauncher
                            )
                        }
                        item { SectionHeader("UPDATES (GITHUB)") }
                        item {
                            val status = uiState.updateStatus
                            val (title, subtitle, onClick) = when (status) {
                                is UpdateUiStatus.Idle -> Triple(
                                    "Check for updates",
                                    "Installed: v${uiState.currentVersionName}",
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
                                color = SurfaceDark,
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
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("BACKUP & HANDOVER")
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "Export Backup (.json)",
                                subtitle = "Save full layout, folders, spacing, layouts, and gestures",
                                onClick = onExportBackupJson
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "Export Backup Archive (.zip)",
                                subtitle = "Save compressed versioned launcher backup archive",
                                onClick = onExportBackupZip
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.FolderOpen,
                                title = "Restore Backup (.json / .zip)",
                                subtitle = "Restore your saved mini-Launcher configuration",
                                onClick = onImportBackup
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Import External Layout (.zip / .db / .xml)",
                                subtitle = "Preview and import pages, dock, folders, and widget frames",
                                onClick = onImportHandoverLayout
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Info,
                                title = "Update Changelog",
                                subtitle = "View what's new in v${uiState.currentVersionName}",
                                onClick = { showChangelogDialog = true }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("SYSTEM")
                        }
                        item {
                            Surface(
                                onClick = onRerunSetup,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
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
                        }
                        item {
                            Surface(
                                onClick = { showFactoryResetConfirm = true },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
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

                SettingsSubMenu.MISCELLANEOUS -> {
                    val context = LocalContext.current
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { SectionHeader("SCREEN KEEP-AWAKE (NON-LAUNCHER UTILITY)") }
                        item {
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
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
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
                                }
                            }
                        }
                        item { SectionHeader("QUICK SETTINGS TILE") }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = resolveComponentContainerColor(),
                                border = resolveComponentBorder()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Quick Settings Toggle", style = MaterialTheme.typography.bodyLarge)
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
            onDismiss = { showAddCategory = false },
            onConfirm = { name, desc ->
                onAddCategory(name, desc)
                showAddCategory = false
            }
        )
    }

    categoryToRename?.let { cat ->
        RenameCategoryDialog(
            currentName = cat.name,
            onDismiss = { categoryToRename = null },
            onConfirm = { newName ->
                onRenameCategory(cat.id, newName)
                categoryToRename = null
            }
        )
    }
}

@Composable
private fun IconSizeSliderCard(
    title: String,
    subtitle: String,
    previewApps: List<InstalledApp>,
    sizeDp: Int,
    minDp: Int = 20,
    maxDp: Int = 80,
    showLabels: Boolean = true,
    dockPillStyle: Boolean = false,
    sameAsHome: Boolean? = null,
    onSameAsHomeChange: ((Boolean) -> Unit)? = null,
    onSizeChange: (Int) -> Unit
) {
    val clamped = sizeDp.coerceIn(minDp, maxDp)
    val locked = sameAsHome == true
    val previewCount = if (dockPillStyle) 4 else 3
    val fallbackNames = listOf("Phone", "Messages", "Browser", "Camera")
    val resolvedItems: List<Pair<InstalledApp?, String>> = remember(previewApps, previewCount) {
        if (previewApps.isNotEmpty()) {
            previewApps.take(previewCount).map { it to it.label }
        } else {
            fallbackNames.take(previewCount).map { null to it }
        }
    }
    val previewBoxHeight = (maxDp + if (showLabels) 46 else if (dockPillStyle) 36 else 28).dp

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (sameAsHome != null && onSameAsHomeChange != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSameAsHomeChange(!sameAsHome) }
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Same as Home", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text(
                            text = if (sameAsHome) "Locked to Home icon size (${clamped}dp)" else "Customize independently",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Switch(checked = sameAsHome, onCheckedChange = onSameAsHomeChange)
                }
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.bodyLarge)
                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureBlack,
                    border = BorderStroke(1.dp, AccentWhite)
                ) {
                    Text(
                        text = "${clamped}dp",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewBoxHeight)
                    .background(PureBlack.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val previewRow: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        resolvedItems.forEach { (app, label) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                            ) {
                                AppIconImage(
                                    drawable = app?.icon,
                                    contentDescription = label,
                                    size = clamped.dp,
                                    cacheKey = "size_preview_${app?.packageName ?: label}",
                                    isWorkApp = app?.isWorkProfile == true
                                )
                                if (showLabels) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (dockPillStyle) {
                    Surface(
                        shape = CircleShape,
                        color = resolveComponentContainerColor(),
                        border = resolveComponentBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            previewRow()
                        }
                    }
                } else {
                    previewRow()
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                enabled = !locked,
                value = clamped.toFloat(),
                onValueChange = { onSizeChange(it.toInt()) },
                valueRange = minDp.toFloat()..maxDp.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = AccentWhite,
                    activeTrackColor = AccentWhite,
                    inactiveTrackColor = HairlineBorder,
                    disabledThumbColor = TextMuted,
                    disabledActiveTrackColor = TextMuted
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "${minDp}dp", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(text = "${maxDp}dp", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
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
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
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
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder(),
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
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
private fun GridDimensionInputCard(
    title: String,
    subtitle: String,
    rows: Int,
    cols: Int,
    rowRange: IntRange,
    colRange: IntRange,
    onDimensionsChange: (Int, Int) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var rowsText by remember(rows) { mutableStateOf(rows.toString()) }
    var colsText by remember(cols) { mutableStateOf(cols.toString()) }
    var latestRows by remember(rows) { mutableStateOf(rows) }
    var latestCols by remember(cols) { mutableStateOf(cols) }
    var rowsFocused by remember { mutableStateOf(false) }
    var colsFocused by remember { mutableStateOf(false) }

    fun commitRows() {
        val resolved = (rowsText.toIntOrNull() ?: rows).coerceIn(rowRange)
        rowsText = resolved.toString()
        if (resolved != latestRows) {
            latestRows = resolved
            onDimensionsChange(latestCols, resolved)
        }
    }

    fun commitCols() {
        val resolved = (colsText.toIntOrNull() ?: cols).coerceIn(colRange)
        colsText = resolved.toString()
        if (resolved != latestCols) {
            latestCols = resolved
            onDimensionsChange(resolved, latestRows)
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rowsText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        rowsText = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in rowRange) {
                            latestRows = parsed
                            onDimensionsChange(latestCols, parsed)
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = AccentWhite,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            commitRows()
                            focusManager.clearFocus()
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureBlack,
                        unfocusedContainerColor = PureBlack,
                        focusedBorderColor = AccentWhite,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = AccentWhite,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { state ->
                            if (rowsFocused && !state.isFocused) {
                                commitRows()
                            }
                            rowsFocused = state.isFocused
                        }
                )
                Text(
                    text = "row",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "×",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                OutlinedTextField(
                    value = colsText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        colsText = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in colRange) {
                            latestCols = parsed
                            onDimensionsChange(parsed, latestRows)
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = AccentWhite,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            commitCols()
                            focusManager.clearFocus()
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureBlack,
                        unfocusedContainerColor = PureBlack,
                        focusedBorderColor = AccentWhite,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = AccentWhite,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { state ->
                            if (colsFocused && !state.isFocused) {
                                commitCols()
                            }
                            colsFocused = state.isFocused
                        }
                )
                Text(
                    text = "column",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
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
    val componentOpaque = uiState.surfaceConfig.opaqueFilterPercent.coerceIn(0, 100)
    val isDark = LocalLauncherIsDark.current
    Surface(
        shape = RoundedCornerShape(16.dp),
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
                        text = "${uiState.themeMode.title} · ${uiState.surfaceConfig.colorPreset.title} ($componentOpaque%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                    Text(
                        text = "${uiState.iconShape.title} (Work: ${uiState.effectiveWorkIconShape.title}) · ${uiState.fontStyle.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = resolveComponentContainerColor(),
                    border = resolveComponentBorder(),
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
                            repeat(4) { idx ->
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
                                        color = if (componentOpaque <= 40 || isDark) Color.White else Color(0xFF111111),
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
    includeShowToggle: Boolean,
    onUpdate: ((SectionLabelStyle) -> SectionLabelStyle) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (includeShowToggle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                    Switch(
                        checked = style.showLabels,
                        onCheckedChange = { checked ->
                            onUpdate { it.copy(showLabels = checked) }
                        }
                    )
                }
            }
            if (!includeShowToggle || style.showLabels) {
                HorizontalDivider(color = HairlineBorder)
                val clampedSize = style.labelSizeSp.coerceIn(sizeRange.first, sizeRange.last)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Label size", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "${clampedSize}sp", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                }
                Slider(
                    value = clampedSize.toFloat(),
                    onValueChange = { v ->
                        val nextSize = v.roundToInt().coerceIn(sizeRange.first, sizeRange.last)
                        onUpdate { it.copy(labelSizeSp = nextSize) }
                    },
                    valueRange = sizeRange.first.toFloat()..sizeRange.last.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = AccentWhite,
                        activeTrackColor = AccentWhite,
                        inactiveTrackColor = HairlineBorder
                    )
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
}
