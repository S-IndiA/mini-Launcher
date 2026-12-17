package com.minimal.launcher.data

import android.graphics.drawable.Drawable

/**
 * Represents a user-defined or default use-case category (folder) in the app drawer.
 */
data class AppCategory(
    val id: String,
    val name: String,
    val description: String = ""
)

/**
 * Represents an installed launchable application on the device.
 */
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val androidCategory: Int,
    val isSystemApp: Boolean,
    val icon: Drawable? = null,
    val userHandleSerial: Long? = null,
    val isWorkProfile: Boolean = false
)

/**
 * App theme brightness mode across Launcher screens and Settings.
 */
enum class LauncherThemeMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SYSTEM("system", "System Default", "Follow device light or dark setting"),
    DARK("dark", "Dark", "True black OLED theme"),
    LIGHT("light", "Light", "Clean high-contrast light theme"),
    SCHEDULED("scheduled", "Scheduled", "Dark from 7:00 PM to 7:00 AM");

    companion object {
        fun fromId(id: String?): LauncherThemeMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class HomeMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    STANDARD_GRID("standard_grid", "Standard Grid", "Pages, folders, widgets, and Dock"),
    MINIMAL_TEXT("minimal_text", "Minimal Text", "Clean text favorites with zero clutter");

    companion object {
        fun fromId(id: String?): HomeMode =
            entries.firstOrNull { it.id == id } ?: STANDARD_GRID
    }
}

enum class MinimalHorizontalAlign(val id: String, val title: String) {
    LEFT("left", "Left"),
    CENTER("center", "Center"),
    RIGHT("right", "Right");

    companion object {
        fun fromId(id: String?): MinimalHorizontalAlign =
            entries.firstOrNull { it.id == id } ?: LEFT
    }
}

enum class MinimalTextColorMode(val id: String, val title: String) {
    AUTO("auto", "Auto (Default)"),
    CUSTOM("custom", "Custom");

    companion object {
        fun fromId(id: String?): MinimalTextColorMode =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class PageIndicatorStyle(val id: String, val title: String) {
    DOTS("dots", "Dots"),
    LINE("line", "Line"),
    HIDDEN("hidden", "Hidden");

    companion object {
        fun fromId(id: String?): PageIndicatorStyle =
            entries.firstOrNull { it.id == id } ?: DOTS
    }
}

enum class TabRailAlignment(val id: String, val title: String) {
    RIGHT("right", "Right (Default)"),
    LEFT("left", "Left");

    companion object {
        fun fromId(id: String?): TabRailAlignment =
            entries.firstOrNull { it.id == id } ?: RIGHT
    }
}

enum class DrawerBackgroundSource(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SYSTEM_WALLPAPER("system", "System Wallpaper", "Use live/device wallpaper behind the App Drawer"),
    SOLID_COLOR("solid", "Solid Color", "Pick a custom solid background color"),
    CUSTOM_IMAGE("image", "Custom Image", "Pick a custom photo behind the App Drawer");

    companion object {
        fun fromId(id: String?): DrawerBackgroundSource =
            entries.firstOrNull { it.id == id } ?: SYSTEM_WALLPAPER
    }
}

data class SectionLabelStyle(
    val showLabels: Boolean = true,
    val labelSizeSp: Int = 12,
    val colorMode: MinimalTextColorMode = MinimalTextColorMode.AUTO,
    val customColorArgb: Long = 0xFFFFFFFFL
)

enum class DrawerBackgroundFilter(
    val id: String,
    val title: String,
    val supportsCustomColor: Boolean
) {
    NONE("none", "None", false),
    MONOCHROME("monochrome", "Monochrome", false),
    FROSTED_GLASS("frosted_glass", "Frosted Glass", true),
    GRADIENT("gradient", "Gradient", true),
    VIGNETTE("vignette", "Vignette", true);

    companion object {
        fun fromId(id: String?): DrawerBackgroundFilter =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class AppIconShape(val id: String, val title: String) {
    SYSTEM_DEFAULT("system", "System Default"),
    CIRCLE("circle", "Circle"),
    SQUIRCLE("squircle", "Squircle"),
    ROUNDED_SQUARE("rounded_square", "Rounded Square"),
    TEARDROP("teardrop", "Teardrop");

    companion object {
        fun fromId(id: String?): AppIconShape =
            entries.firstOrNull { it.id == id } ?: SYSTEM_DEFAULT
    }
}

enum class LauncherFontStyle(val id: String, val title: String) {
    SYSTEM("system", "System"),
    SANS_CLEAN("sans", "Geometric Sans"),
    SERIF("serif", "Serif"),
    MONOSPACE("mono", "Monospace");

    companion object {
        fun fromId(id: String?): LauncherFontStyle =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

/**
 * Background color modes for the app drawer overlay (combined with 0-100% transparency).
 */
enum class DrawerBackgroundMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    DARK("dark", "Classic", "Adapts to Dark or Light theme"),
    MATERIAL_YOU("material_you", "Material You", "Wallpaper-based dynamic color tint");

    companion object {
        fun fromId(id: String?): DrawerBackgroundMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

/**
 * Minimalist icon pack rendering styles.
 */
enum class IconPackMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    DEFAULT("default", "System Icons", "Original app icons"),
    MINIMAL_CUSTOM("minimal_custom", "Minimal Custom", "Customizable Material You & monochrome range");

    companion object {
        fun fromId(id: String?): IconPackMode =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * Available home-screen gesture actions.
 */
enum class GestureAction(val id: String, val label: String) {
    OPEN_DRAWER("open_drawer", "Open App Drawer"),
    OPEN_SEARCH("open_search", "Open Search"),
    OPEN_NOTIFICATIONS("open_notifications", "Expand Notifications"),
    OPEN_QUICK_SETTINGS("open_quick_settings", "Expand Quick Settings"),
    OPEN_SETTINGS("open_settings", "Open Settings"),
    EDIT_HOME("edit_home", "Edit Home Screen"),
    TOGGLE_MINIMAL_MODE("toggle_minimal_mode", "Toggle Minimal Home"),
    LAUNCH_APP("launch_app", "Launch Selected App"),
    NONE("none", "None");

    companion object {
        fun fromId(id: String?, default: GestureAction): GestureAction =
            entries.firstOrNull { it.id == id } ?: default
    }
}

/**
 * Layout and organization styles for the App Drawer.
 */
enum class AppDrawerStyle(
    val id: String,
    val title: String,
    val subtitle: String
) {
    HORIZONTAL_GRID("horizontal_grid", "Horizontal", "Paged alphabetical app grid"),
    VERTICAL_GRID("vertical_grid", "Vertical", "Continuous alphabetical app grid"),
    FOLDERS("folders", "Categories", "Smart and custom category folders"),
    TAB("tab", "Tab Mode", "Vertical scroll-wheel category rail"),
    MINIMAL("minimal", "Minimal Drawer", "Alphabetical A–Z text-only app list");

    val usesCategories: Boolean
        get() = this == FOLDERS || this == TAB

    companion object {
        fun fromId(id: String?): AppDrawerStyle = when (id?.lowercase()) {
            "minimal", "minimal_text", "minimal_mode" -> MINIMAL
            else -> entries.firstOrNull { it.id == id } ?: VERTICAL_GRID
        }
    }
}

/**
 * Folder ordering options in the App Drawer.
 */
enum class FolderSortMode(val id: String, val title: String) {
    ALPHABETICAL("alphabetical", "A–Z"),
    MOST_APPS("most_apps", "Most apps"),
    CUSTOM("custom", "Custom Order");

    companion object {
        fun fromId(id: String?): FolderSortMode =
            entries.firstOrNull { it.id == id } ?: ALPHABETICAL
    }
}

/**
 * Selectable transition animations when opening or closing the App Drawer.
 */
enum class DrawerTransitionStyle(val id: String, val title: String, val subtitle: String) {
    SLIDE_UP("slide_up", "Slide Up", "Smooth physical vertical slide transition"),
    MORPH_SLIDE("morph_slide", "Morph & Slide", "Dock morphs seamlessly into Recent Apps"),
    SCALE_ZOOM("scale_zoom", "Scale & Zoom", "Expand smoothly from Home center"),
    FADE_RISE("fade_rise", "Fade & Rise", "Gentle vertical rise with fade"),
    DEPTH_STACK("depth_stack", "Depth Stack", "Layered depth card entrance above Home");

    companion object {
        fun fromId(id: String?): DrawerTransitionStyle =
            entries.firstOrNull { it.id == id } ?: MORPH_SLIDE
    }
}

/**
 * Normalized (0f..1f) free-placement coordinates for a Home screen app icon or folder.
 */
data class HomeAppPosition(
    val xFraction: Float,
    val yFraction: Float
)

enum class HomeFolderStyle(val id: String, val title: String, val subtitle: String) {
    TRADITIONAL("traditional", "Traditional Folder", "Compact 2x2 preview grid icon"),
    LARGE("large", "Large Folder", "Expanded multi-icon container on Home");

    companion object {
        fun fromId(id: String?): HomeFolderStyle =
            entries.firstOrNull { it.id == id } ?: TRADITIONAL
    }
}

enum class WorkProfileDisplayMode(val id: String, val title: String, val subtitle: String) {
    TAB("tab", "Dedicated Work Tab", "Show work profile apps in a separate tab"),
    FOLDER("folder", "Work Folder", "Pin work profile apps in a Work folder");

    companion object {
        fun fromId(id: String?): WorkProfileDisplayMode =
            entries.firstOrNull { it.id == id } ?: TAB
    }
}

enum class ComponentSurfaceColor(val id: String, val title: String, val darkArgb: Long, val lightArgb: Long) {
    CLASSIC("classic", "Classic", 0xFF0E0E0F, 0xFFFFFFFF),
    SLATE("slate", "Slate", 0xFF181C24, 0xFFEAEEF5),
    CARBON("carbon", "Carbon", 0xFF141416, 0xFFF0F0F3),
    DEEP_BLUE("deep_blue", "Deep Tint", 0xFF0D1726, 0xFFE6EEFA),
    PURE_MONO("pure_mono", "High Contrast", 0xFF050507, 0xFFFAFAFC);

    companion object {
        fun fromId(id: String?): ComponentSurfaceColor =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class ComponentBorderStyle(val id: String, val title: String, val widthDp: Float) {
    HAIRLINE("hairline", "Hairline", 1f),
    ACCENT("accent", "Accent", 1.5f),
    NONE("none", "None", 0f);

    companion object {
        fun fromId(id: String?): ComponentBorderStyle =
            entries.firstOrNull { it.id == id } ?: HAIRLINE
    }
}

data class ComponentSurfaceConfig(
    val colorPreset: ComponentSurfaceColor = ComponentSurfaceColor.CLASSIC,
    val transparencyPercent: Int = 18,
    val opaqueFilterPercent: Int = 82,
    val blurEnabled: Boolean = true,
    val borderStyle: ComponentBorderStyle = ComponentBorderStyle.HAIRLINE
)

data class HomeSpacingConfig(
    val horizontalMarginDp: Int = 16,
    val verticalMarginDp: Int = 12,
    val dockBottomMarginDp: Int = 6,
    val dockHorizontalPaddingDp: Int = 18,
    val dockVerticalPaddingDp: Int = 10,
    val dockIconSpacingDp: Int = 6
)

data class FolderSpacingConfig(
    val internalGridSpacingDp: Int = 8,
    val containerPaddingDp: Int = 16,
    val iconLabelGapDp: Int = 6
)

data class DrawerSpacingConfig(
    val horizontalMarginDp: Int = 16,
    val verticalMarginDp: Int = 12,
    val topBarClearanceDp: Int = 8
)

data class LauncherSpacingConfig(
    val home: HomeSpacingConfig = HomeSpacingConfig(),
    val folder: FolderSpacingConfig = FolderSpacingConfig(),
    val drawer: DrawerSpacingConfig = DrawerSpacingConfig()
)

data class DrawerFolderItem(
    val id: String,
    val name: String,
    val packages: List<String> = emptyList()
)

/**
 * A folder placed on a specific Home screen page.
 */
data class HomeFolderItem(
    val id: String,
    val name: String,
    val pageIndex: Int,
    val packages: List<String>,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.5f,
    val style: HomeFolderStyle = HomeFolderStyle.TRADITIONAL
)

/**
 * Represents an AppWidget placed on a specific Home screen page.
 */
data class HomeWidgetItem(
    val appWidgetId: Int,
    val pageIndex: Int,
    val col: Int = 0,
    val row: Int = 0,
    val colSpan: Int = 4,
    val rowSpan: Int = 2,
    val isPlaceholder: Boolean = false,
    val placeholderLabel: String = "",
    val isBuiltInClockNowPlaying: Boolean = false,
    val stackGroupId: String? = null,
    val stackOrder: Int = 0
)

/**
 * Persisted launcher configuration and user preferences.
 */
data class LauncherStateData(
    val setupCompleted: Boolean,
    val categories: List<AppCategory>,
    val assignments: Map<String, String>,
    val pinnedPackages: List<String>,
    val dockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String>,
    val categoriesAlignBottom: Boolean = true,
    val tabsAlignBottom: Boolean = true,
    val folderMatrixSize: Int = 2,
    val drawerTransparencyPercent: Int = 20,
    val folderTransparencyPercent: Int = 22,
    val folderSortMode: FolderSortMode = FolderSortMode.ALPHABETICAL,
    val themeMode: LauncherThemeMode = LauncherThemeMode.DARK,
    val drawerBackgroundMode: DrawerBackgroundMode = DrawerBackgroundMode.DARK,
    val drawerBackgroundSource: DrawerBackgroundSource = DrawerBackgroundSource.SYSTEM_WALLPAPER,
    val drawerBackgroundColor: Long = 0xFF0E0E10L,
    val drawerBackgroundImageUri: String? = null,
    val iconPackMode: IconPackMode = IconPackMode.DEFAULT,
    val iconPackTonePercent: Int = 8,
    val iconPackUseMaterialYou: Boolean = false,
    val thirdPartyIconPackPackage: String? = null,
    val dockIconSizeDp: Int = 60,
    val homeIconSizeDp: Int = 60,
    val drawerIconSizeDp: Int = 60,
    val dockIconSizeSameAsHome: Boolean = false,
    val drawerIconSizeSameAsHome: Boolean = false,
    val showDockLabels: Boolean = false,
    val homeLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val horizontalLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val verticalLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val categoriesLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val categoryAppsLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val tabLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val minimalDrawerLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 18),
    val minimalDrawerTwoColumns: Boolean = false,
    val showDock: Boolean = true,
    val dockUseRecentAppsWhenEmpty: Boolean = false,
    val showRecentApps: Boolean = true,
    val recentAppPackages: List<String> = emptyList(),
    val drawerTransitionStyle: DrawerTransitionStyle = DrawerTransitionStyle.MORPH_SLIDE,
    val wallpaperId: String = "system",
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_NOTIFICATIONS,
    val doubleTapAction: GestureAction = GestureAction.OPEN_SEARCH,
    val longPressAction: GestureAction = GestureAction.NONE,
    val pinchInAction: GestureAction = GestureAction.EDIT_HOME,
    val pinchOutAction: GestureAction = GestureAction.EDIT_HOME,
    val twoFingerSwipeUpAction: GestureAction = GestureAction.OPEN_SETTINGS,
    val twoFingerSwipeDownAction: GestureAction = GestureAction.TOGGLE_MINIMAL_MODE,
    val gestureAppTargets: Map<String, String> = emptyMap(),
    val homePageCount: Int = 1,
    val homeAppPages: Map<String, Int> = emptyMap(),
    val homeWidgets: List<HomeWidgetItem> = emptyList(),
    val freshStartClockWidgetInitialized: Boolean = false,
    val showHomeApps: Boolean = true,
    val useHomeSubgrid: Boolean = false,
    val allowHomeOverlap: Boolean = false,
    val autoAddNewAppsToHome: Boolean = true,
    val homeFreeMode: Boolean = true,
    val homeAppPositions: Map<String, HomeAppPosition> = emptyMap(),
    val homeFolders: List<HomeFolderItem> = emptyList(),
    val homeGridCols: Int = 4,
    val homeGridRows: Int = 5,
    val drawerGridCols: Int = 4,
    val drawerGridRows: Int = 6,
    val dockGridCols: Int = 5,
    val dockGridRows: Int = 1,
    val drawerStyle: AppDrawerStyle = AppDrawerStyle.VERTICAL_GRID,
    val useDrawerFolders: Boolean = false,
    val horizontalPageIndicatorStyle: PageIndicatorStyle = PageIndicatorStyle.DOTS,
    val horizontalLoopPages: Boolean = false,
    val verticalFastScrollbar: Boolean = true,
    val tabRailAlignment: TabRailAlignment = TabRailAlignment.RIGHT,
    val tabRailCollapsible: Boolean = false,
    val rememberLastOpenTab: Boolean = true,
    val lastOpenTabIndex: Int = 0,
    val lastOpenTabId: String? = null,
    val hiddenTabCategoryIds: Set<String> = emptySet(),
    val homeMode: HomeMode = HomeMode.STANDARD_GRID,
    val mainHomePageIndex: Int = 0,
    val minimalPinnedPackages: List<String> = emptyList(),
    val minimalUseRecentAppsWhenEmpty: Boolean = false,
    val minimalShowClock: Boolean = true,
    val minimalShowDate: Boolean = true,
    val minimalShowWeather: Boolean = true,
    val minimalTwoColumns: Boolean = false,
    val minimalHorizontalAlign: MinimalHorizontalAlign = MinimalHorizontalAlign.LEFT,
    val minimalAlignFromBottom: Boolean = false,
    val minimalHorizontalAlignFraction: Float = 0f,
    val minimalVerticalAlignFraction: Float = 0f,
    val minimalClockHorizontalAlignFraction: Float = 0f,
    val minimalClockVerticalAlignFraction: Float = 0f,
    val minimalLabelSizeSp: Int = 18,
    val minimalTextColorMode: MinimalTextColorMode = MinimalTextColorMode.AUTO,
    val minimalCustomTextColor: Long = 0xFFFFFFFFL,
    val drawerBackgroundFilter: DrawerBackgroundFilter = DrawerBackgroundFilter.NONE,
    val drawerFilterIntensityPercent: Int = 60,
    val drawerFilterCustomColor: Long = 0xFF141824L,
    val iconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val workIconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val workIconShapeSameAsPersonal: Boolean = false,
    val useThemedIcons: Boolean = false,
    val fontStyle: LauncherFontStyle = LauncherFontStyle.SYSTEM,
    val enableBlurBehindOverlays: Boolean = true,
    val surfaceConfig: ComponentSurfaceConfig = ComponentSurfaceConfig(),
    val showLayoutSwitchQuickSetting: Boolean = true,
    val workProfileMode: WorkProfileDisplayMode = WorkProfileDisplayMode.TAB,
    val workProfileInHvAsFolder: Boolean = false,
    val workFirstInHvMode: Boolean = false,
    val workAutoGroupStatus: String = "none",
    val workPreGroupAssignments: Map<String, String> = emptyMap(),
    val spacingConfig: LauncherSpacingConfig = LauncherSpacingConfig(),
    val drawerFolders: List<DrawerFolderItem> = emptyList(),
    val hvDrawerOrder: List<String> = emptyList(),
    val categoryOrder: List<String> = emptyList(),
    val tabCategoryOrder: List<String> = emptyList(),
    val categoryAppOrders: Map<String, List<String>> = emptyMap(),
    val lastSeenChangelogVersionCode: Int = 0
) {
    fun labelStyleForDrawer(style: AppDrawerStyle): SectionLabelStyle = when (style) {
        AppDrawerStyle.HORIZONTAL_GRID -> horizontalLabelStyle
        AppDrawerStyle.VERTICAL_GRID -> verticalLabelStyle
        AppDrawerStyle.FOLDERS -> categoriesLabelStyle
        AppDrawerStyle.TAB -> tabLabelStyle
        AppDrawerStyle.MINIMAL -> minimalDrawerLabelStyle
    }
}

enum class SpacingEditorTarget {
    HOME,
    DOCK,
    APP_DRAWER,
    MINIMAL_HOME,
    MINIMAL_CLOCK
}
