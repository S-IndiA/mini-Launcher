package com.minimal.launcher.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import com.minimal.launcher.caffeine.CaffeineController
import com.minimal.launcher.data.AppCategorizer
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.data.AppRepository
import com.minimal.launcher.data.AppUpdater
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.DrawerFolderItem
import com.minimal.launcher.data.DrawerSearchShape
import com.minimal.launcher.data.DrawerTransitionStyle
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeFolderStyle
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.IconPackManager
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherBackupManager
import com.minimal.launcher.data.LauncherFontStyle
import com.minimal.launcher.data.LauncherHandoverImporter
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.LauncherStateData
import com.minimal.launcher.data.LauncherStorage
import com.minimal.launcher.data.LauncherThemeMode
import com.minimal.launcher.data.LiveGridEditorTarget
import com.minimal.launcher.data.MinimalHorizontalAlign
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.MinimalWeatherProvider
import com.minimal.launcher.data.PageIndicatorStyle
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.data.TabRailAlignment
import com.minimal.launcher.data.ThirdPartyIconPack
import com.minimal.launcher.data.UpdateCheckResult
import com.minimal.launcher.data.WorkPlacementOrder
import com.minimal.launcher.data.WorkProfileDisplayMode
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface UpdateUiStatus {
    data object Idle : UpdateUiStatus
    data object Checking : UpdateUiStatus
    data object UpToDate : UpdateUiStatus
    data class Available(
        val version: String,
        val downloadUrl: String,
        val releaseNotes: String
    ) : UpdateUiStatus
    data class Downloading(val progressPercent: Int) : UpdateUiStatus
    data object NeedsInstallPermission : UpdateUiStatus
    data class Error(val message: String) : UpdateUiStatus
}

data class TabCategoryGroup(
    val category: AppCategory,
    val apps: List<InstalledApp>
)

sealed interface HvSlotItem {
    val token: String

    data class Folder(
        val folder: DrawerFolderItem,
        val apps: List<InstalledApp>,
        val isWorkFolder: Boolean = false
    ) : HvSlotItem {
        override val token: String = "folder:${folder.id}"
    }

    data class App(val app: InstalledApp) : HvSlotItem {
        override val token: String = "app:${app.packageName}"
    }
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val setupCompleted: Boolean = false,
    val categories: List<AppCategory> = emptyList(),
    val installedApps: List<InstalledApp> = emptyList(),
    val assignments: Map<String, String> = emptyMap(),
    val pinnedPackages: List<String> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val categoriesAlignBottom: Boolean = true,
    val tabsAlignBottom: Boolean = true,
    val folderMatrixSize: Int = 2,
    val drawerTransparencyPercent: Int = 20,
    val folderTransparencyPercent: Int = 22,
    val folderSortMode: FolderSortMode = FolderSortMode.ALPHABETICAL,
    val themeMode: LauncherThemeMode = LauncherThemeMode.DARK,
    val drawerBackgroundMode: DrawerBackgroundMode = DrawerBackgroundMode.DARK,
    val iconPackMode: IconPackMode = IconPackMode.DEFAULT,
    val iconPackTonePercent: Int = 8,
    val iconPackUseMaterialYou: Boolean = false,
    val thirdPartyIconPackPackage: String? = null,
    val installedIconPacks: List<ThirdPartyIconPack> = emptyList(),
    val dockIconSizeDp: Int = 60,
    val homeIconSizeDp: Int = 60,
    val drawerIconSizeDp: Int = 60,
    val dockIconSizeSameAsHome: Boolean = false,
    val drawerIconSizeSameAsHome: Boolean = false,
    val dockLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = false, labelSizeSp = 12),
    val drawerLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val homeLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val horizontalLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val verticalLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val categoriesLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val categoryAppsLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val tabLabelStyle: SectionLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 12),
    val showDock: Boolean = true,
    val dockUseRecentAppsWhenEmpty: Boolean = false,
    val showRecentApps: Boolean = true,
    val recentAppsAlignBottom: Boolean = false,
    val recentAppPackages: List<String> = emptyList(),
    val drawerSearchAlignBottom: Boolean = false,
    val drawerSearchShape: DrawerSearchShape = DrawerSearchShape.PILL,
    val drawerSearchSizePercent: Int = 100,
    val drawerTransitionStyle: DrawerTransitionStyle = DrawerTransitionStyle.MORPH_SLIDE,
    val wallpaperId: String = "system",
    val wallpaperRevision: Int = 0,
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
    val homeGridCols: Int = HOME_GRID_COLS,
    val homeGridRows: Int = HOME_GRID_ROWS,
    val drawerGridCols: Int = 4,
    val drawerGridRows: Int = 7,
    val dockGridCols: Int = 4,
    val dockGridRows: Int = 1,
    val drawerStyle: AppDrawerStyle = AppDrawerStyle.VERTICAL_GRID,
    val drawerFoldersFirst: Boolean = false,
    val closedFolderGridScale: Int = 1,
    val openFolderOpacityPercent: Int = 78,
    val folderMinimalModeIds: Set<String> = emptySet(),
    val folderMinimalTwoColumnIds: Set<String> = emptySet(),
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
    val minimalClockSizeSp: Int = 54,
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
    val minimalWeatherText: String = "",
    val drawerBackgroundFilter: DrawerBackgroundFilter = DrawerBackgroundFilter.NONE,
    val drawerFilterIntensityPercent: Int = 60,
    val drawerFilterCustomColor: Long = 0xFF141824L,
    val iconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val workIconShape: AppIconShape = AppIconShape.SYSTEM_DEFAULT,
    val workIconShapeSameAsPersonal: Boolean = false,
    val useThemedIcons: Boolean = false,
    val fontStyle: LauncherFontStyle = LauncherFontStyle.SYSTEM,
    val caffeineEnabled: Boolean = false,
    val caffeineTimeoutMinutes: Int = 0,
    val showLayoutSwitchQuickSetting: Boolean = true,
    val workProfileMode: WorkProfileDisplayMode = WorkProfileDisplayMode.TAB,
    val workProfileInHvAsFolder: Boolean = false,
    val workPlacementOrder: WorkPlacementOrder = WorkPlacementOrder.ALPHABETICAL,
    val workProfileQuiet: Boolean = false,
    val workAutoGroupStatus: String = "none",
    val workPreGroupAssignments: Map<String, String> = emptyMap(),
    val drawerFolders: List<DrawerFolderItem> = emptyList(),
    val hvDrawerOrder: List<String> = emptyList(),
    val categoryOrder: List<String> = emptyList(),
    val tabCategoryOrder: List<String> = emptyList(),
    val categoryAppOrders: Map<String, List<String>> = emptyMap(),
    val lastSeenChangelogVersionCode: Int = 0,
    val currentVersionCode: Int = 50,
    val currentVersionName: String = "0.0.50-beta",
    val updateStatus: UpdateUiStatus = UpdateUiStatus.Idle,
    val isDefaultLauncher: Boolean = false,
    val defaultLauncherLabel: String = "System Default",
    val searchQuery: String = "",
    val expandedCategoryId: String? = null
) {
    val showDockLabels: Boolean
        get() = dockLabelStyle.showLabels

    val effectiveDockIconSizeDp: Int
        get() = LauncherInputValidator.clampIconSizeDp(
            if (dockIconSizeSameAsHome) homeIconSizeDp else dockIconSizeDp
        )

    val effectiveDrawerIconSizeDp: Int
        get() = LauncherInputValidator.clampIconSizeDp(
            if (drawerIconSizeSameAsHome) homeIconSizeDp else drawerIconSizeDp
        )

    val effectiveWorkIconShape: AppIconShape
        get() = if (workIconShapeSameAsPersonal) iconShape else workIconShape

    val effectiveMinimalColumnCount: Int
        get() = if (minimalTwoColumns) 2 else 1

    val showHomeLabels: Boolean
        get() = homeLabelStyle.showLabels

    fun labelStyleForDrawer(style: AppDrawerStyle = drawerStyle): SectionLabelStyle = when (style) {
        AppDrawerStyle.HORIZONTAL_GRID -> horizontalLabelStyle
        AppDrawerStyle.VERTICAL_GRID -> verticalLabelStyle
        AppDrawerStyle.FOLDERS -> categoriesLabelStyle
        AppDrawerStyle.TAB -> tabLabelStyle
    }

    val activeDrawerLabelStyle: SectionLabelStyle
        get() = labelStyleForDrawer(drawerStyle)

    val showDrawerLabels: Boolean
        get() = activeDrawerLabelStyle.showLabels

    val effectiveBottomAlignedApps: Boolean
        get() = when (drawerStyle) {
            AppDrawerStyle.FOLDERS -> categoriesAlignBottom
            AppDrawerStyle.TAB -> tabsAlignBottom
            AppDrawerStyle.HORIZONTAL_GRID, AppDrawerStyle.VERTICAL_GRID -> false
        }

    val effectiveMainHomePageIndex: Int
        get() = mainHomePageIndex.coerceIn(0, (homePageCount - 1).coerceAtLeast(0))

    val minimalPinnedApps: List<InstalledApp>
        get() {
            val byPkg = visibleApps.associateBy { it.packageName }
            val resolved = minimalPinnedPackages.mapNotNull { byPkg[it] }.distinctBy { it.packageName }
            if (resolved.isNotEmpty()) {
                return resolved.take(LauncherInputValidator.MAX_MINIMAL_PINNED_APPS)
            }
            return if (minimalUseRecentAppsWhenEmpty) {
                recentAppPackages
                    .mapNotNull { byPkg[it] }
                    .distinctBy { it.packageName }
                    .take(LauncherInputValidator.MAX_MINIMAL_PINNED_APPS)
            } else {
                emptyList()
            }
        }

    val visibleApps: List<InstalledApp>
        get() = installedApps.filter { app ->
            app.packageName !in hiddenPackages && !(app.isWorkProfile && workProfileQuiet)
        }.sortedBy { it.label.lowercase() }

    val searchableApps: List<InstalledApp>
        get() = installedApps.filter { app ->
            !(app.isWorkProfile && workProfileQuiet)
        }.sortedBy { it.label.lowercase() }

    val personalApps: List<InstalledApp>
        get() = visibleApps.filter { !it.isWorkProfile }

    val workProfileApps: List<InstalledApp>
        get() = visibleApps.filter { it.isWorkProfile }

    val recentApps: List<InstalledApp>
        get() {
            if (!showRecentApps) return emptyList()
            val byPkg = visibleApps.associateBy { it.packageName }
            return recentAppPackages.mapNotNull { pkg -> byPkg[pkg] }.distinctBy { it.packageName }.take(8)
        }

    val uncategorizedApps: List<InstalledApp>
        get() {
            val validCategoryIds = categories.map { it.id }.toSet()
            return visibleApps.filter { app ->
                val assigned = assignments[app.packageName]
                assigned == null || assigned !in validCategoryIds
            }
        }

    val unknownCategoryApps: List<InstalledApp>
        get() {
            val validCategoryIds = categories.map { it.id }.toSet()
            return visibleApps.filter { app ->
                val assigned = assignments[app.packageName]
                assigned == "unknown" || assigned == null || assigned !in validCategoryIds
            }
        }

    val looseApps: List<InstalledApp>
        get() {
            val folderIds = categories.filter { it.id != "other" }.map { it.id }.toSet()
            return visibleApps.filter { app ->
                val assigned = assignments[app.packageName]
                assigned == null || assigned !in folderIds
            }.sortedBy { it.label.lowercase() }
        }

    val pinnedApps: List<InstalledApp>
        get() {
            val byPkg = visibleApps.associateBy { it.packageName }
            return pinnedPackages.mapNotNull { byPkg[it] }
        }

    val maxDockApps: Int
        get() = dockGridCols.coerceIn(1, 8) * dockGridRows.coerceIn(1, 3)

    val dockApps: List<InstalledApp>
        get() {
            val byPkg = visibleApps.associateBy { it.packageName }
            val pinned = dockPackages.mapNotNull { byPkg[it] }.take(maxDockApps)
            if (pinned.isNotEmpty()) return pinned
            return if (dockUseRecentAppsWhenEmpty) {
                recentAppPackages
                    .mapNotNull { byPkg[it] }
                    .distinctBy { it.packageName }
                    .take(maxDockApps)
            } else {
                emptyList()
            }
        }

    fun appsForCategory(categoryId: String): List<InstalledApp> {
        val raw = visibleApps.filter { assignments[it.packageName] == categoryId }
        val customOrder = categoryAppOrders[categoryId] ?: return raw
        val rank = customOrder.withIndex().associate { (i, pkg) -> pkg to i }
        return raw.sortedWith(compareBy<InstalledApp> { rank[it.packageName] ?: Int.MAX_VALUE }.thenBy { it.label.lowercase() })
    }

    fun orderedCategoriesForFoldersMode(): List<AppCategory> {
        val candidates = categories.filter { it.id != "other" && appsForCategory(it.id).isNotEmpty() }
        val sorted = when (folderSortMode) {
            FolderSortMode.ALPHABETICAL -> candidates.sortedBy { it.name.lowercase() }
            FolderSortMode.MOST_APPS -> candidates.sortedWith(
                compareByDescending<AppCategory> { appsForCategory(it.id).size }
                    .thenBy { it.name.lowercase() }
            )
            FolderSortMode.CUSTOM -> {
                val rank = categoryOrder.withIndex().associate { (i, id) -> id to i }
                candidates.sortedWith(
                    compareBy<AppCategory> { rank[it.id] ?: Int.MAX_VALUE }
                        .thenBy { it.name.lowercase() }
                )
            }
        }
        return when (workPlacementOrder) {
            WorkPlacementOrder.FIRST -> {
                val work = sorted.firstOrNull { it.id == "work" }
                if (work != null) listOf(work) + sorted.filterNot { it.id == "work" } else sorted
            }
            WorkPlacementOrder.LAST -> {
                val work = sorted.firstOrNull { it.id == "work" }
                if (work != null) sorted.filterNot { it.id == "work" } + listOf(work) else sorted
            }
            WorkPlacementOrder.ALPHABETICAL -> sorted
        }
    }

    fun tabCategoryGroups(includeHidden: Boolean = false): List<TabCategoryGroup> {
        val apps = visibleApps.sortedBy { it.label.lowercase() }
        if (apps.isEmpty()) return emptyList()

        val baseCategories = categories.ifEmpty { DefaultCategories.initial }
        val byId = baseCategories.associateBy { it.id }
        val fallbackCategory = byId["other"] ?: byId["unknown"] ?: AppCategory(
            id = "other",
            name = "Other",
            description = "Apps that don't fit another category"
        )
        val effectiveCategories = if (fallbackCategory.id in byId) baseCategories else baseCategories + fallbackCategory
        val validCategoryIds = effectiveCategories.map { it.id }.toSet()
        val nonFallbackIds = validCategoryIds - setOf("other", "unknown")

        val grouped = LinkedHashMap<String, MutableList<InstalledApp>>()
        effectiveCategories.forEach { cat -> grouped[cat.id] = mutableListOf() }

        for (app in apps) {
            val explicitId = assignments[app.packageName]?.takeIf { it in validCategoryIds }
            val targetId = explicitId ?: AppCategorizer.suggestCategoryId(
                packageName = app.packageName,
                label = app.label,
                androidCategory = app.androidCategory,
                availableCategoryIds = nonFallbackIds
            ) ?: fallbackCategory.id
            grouped.getOrPut(targetId) { mutableListOf() }.add(app)
        }

        val nonEmpty = effectiveCategories.mapNotNull { category ->
            val raw = grouped[category.id].orEmpty()
            if (raw.isEmpty()) null else {
                val customOrder = categoryAppOrders[category.id]
                val ordered = if (customOrder == null) {
                    raw
                } else {
                    val rank = customOrder.withIndex().associate { (i, pkg) -> pkg to i }
                    raw.sortedWith(compareBy<InstalledApp> { rank[it.packageName] ?: Int.MAX_VALUE }.thenBy { it.label.lowercase() })
                }
                TabCategoryGroup(category = category, apps = ordered)
            }
        }

        val filtered = if (includeHidden || hiddenTabCategoryIds.isEmpty()) {
            nonEmpty
        } else {
            nonEmpty.filterNot { it.category.id in hiddenTabCategoryIds }.ifEmpty { nonEmpty }
        }

        val baseSorted = if (tabCategoryOrder.isNotEmpty()) {
            val rank = tabCategoryOrder.withIndex().associate { (i, id) -> id to i }
            filtered.sortedWith(
                compareBy<TabCategoryGroup> { rank[it.category.id] ?: Int.MAX_VALUE }
                    .thenBy { it.category.name.lowercase() }
            )
        } else {
            when (folderSortMode) {
                FolderSortMode.ALPHABETICAL -> filtered.sortedWith(
                    compareBy<TabCategoryGroup> { it.category.id == "other" || it.category.id == "unknown" }
                        .thenBy { it.category.name.lowercase() }
                )
                FolderSortMode.MOST_APPS -> filtered.sortedWith(
                    compareBy<TabCategoryGroup> { it.category.id == "other" || it.category.id == "unknown" }
                        .thenByDescending { it.apps.size }
                        .thenBy { it.category.name.lowercase() }
                )
                FolderSortMode.CUSTOM -> {
                    val rank = categoryOrder.withIndex().associate { (i, id) -> id to i }
                    filtered.sortedWith(
                        compareBy<TabCategoryGroup> { rank[it.category.id] ?: Int.MAX_VALUE }
                            .thenBy { it.category.name.lowercase() }
                    )
                }
            }
        }

        return when (workPlacementOrder) {
            WorkPlacementOrder.FIRST -> {
                val workGroup = baseSorted.firstOrNull { it.category.id == "work" }
                if (workGroup != null) {
                    listOf(workGroup) + baseSorted.filterNot { it.category.id == "work" }
                } else {
                    baseSorted
                }
            }
            WorkPlacementOrder.LAST -> {
                val workGroup = baseSorted.firstOrNull { it.category.id == "work" }
                if (workGroup != null) {
                    baseSorted.filterNot { it.category.id == "work" } + listOf(workGroup)
                } else {
                    baseSorted
                }
            }
            WorkPlacementOrder.ALPHABETICAL -> baseSorted
        }
    }

    fun resolvedHvGridEntries(onlyWork: Boolean): List<HvSlotItem> {
        if (onlyWork) {
            return workProfileApps.sortedBy { it.label.lowercase() }.map { HvSlotItem.App(it) }
        }
        val personal = personalApps.sortedBy { it.label.lowercase() }
        val byPkg = personal.associateBy { it.packageName }
        val assignedToFolder = HashSet<String>()
        val folderItems = drawerFolders.mapNotNull { folder ->
            val resolvedApps = folder.packages.mapNotNull { byPkg[it] }.distinctBy { it.packageName }
            if (resolvedApps.isEmpty()) {
                null
            } else {
                resolvedApps.forEach { assignedToFolder.add(it.packageName) }
                HvSlotItem.Folder(folder = folder, apps = resolvedApps, isWorkFolder = false)
            }
        }
        val looseAppItems = personal
            .filter { it.packageName !in assignedToFolder }
            .map { HvSlotItem.App(it) }

        val workFolderItem = if (workProfileApps.isNotEmpty() && workProfileInHvAsFolder) {
            HvSlotItem.Folder(
                folder = DrawerFolderItem(
                    id = "__work_profile_folder__",
                    name = "Work",
                    packages = workProfileApps.map { it.packageName }
                ),
                apps = workProfileApps,
                isWorkFolder = true
            )
        } else {
            null
        }

        val orderRank = hvDrawerOrder.withIndex().associate { (i, token) -> token to i }
        val sortable = buildList {
            if (workFolderItem != null && workPlacementOrder == WorkPlacementOrder.ALPHABETICAL) {
                add(workFolderItem)
            }
            addAll(folderItems)
            addAll(looseAppItems)
        }.sortedWith { a, b ->
            val rankDiff = (orderRank[a.token] ?: Int.MAX_VALUE).compareTo(orderRank[b.token] ?: Int.MAX_VALUE)
            if (rankDiff != 0) return@sortedWith rankDiff
            if (drawerFoldersFirst) {
                val folderDiff = (a is HvSlotItem.App).compareTo(b is HvSlotItem.App)
                if (folderDiff != 0) return@sortedWith folderDiff
            }
            val aName = when (a) {
                is HvSlotItem.Folder -> a.folder.name.lowercase()
                is HvSlotItem.App -> a.app.label.lowercase()
            }
            val bName = when (b) {
                is HvSlotItem.Folder -> b.folder.name.lowercase()
                is HvSlotItem.App -> b.app.label.lowercase()
            }
            aName.compareTo(bName)
        }

        return when {
            workFolderItem != null && workPlacementOrder == WorkPlacementOrder.FIRST ->
                listOf(workFolderItem) + sortable
            workFolderItem != null && workPlacementOrder == WorkPlacementOrder.LAST ->
                sortable + listOf(workFolderItem)
            else -> sortable
        }
    }

    fun resolveHvDrawerFolder(folderId: String?): DrawerFolderItem? {
        if (folderId.isNullOrBlank()) return null
        if (folderId == "__work_profile_folder__") {
            if (workProfileApps.isEmpty()) return null
            return DrawerFolderItem(
                id = "__work_profile_folder__",
                name = "Work",
                packages = workProfileApps.map { it.packageName }
            )
        }
        return drawerFolders.firstOrNull { it.id == folderId }
    }

    fun appsForHomePage(pageIndex: Int): List<InstalledApp> {
        val packagesInFolders = homeFolders.flatMap { it.packages }.toSet()
        return pinnedApps.filter {
            (homeAppPages[it.packageName] ?: 0) == pageIndex && it.packageName !in packagesInFolders
        }
    }

    fun appsInHomeFolder(folder: HomeFolderItem): List<InstalledApp> {
        val byPkg = visibleApps.associateBy { it.packageName }
        return folder.packages.mapNotNull { byPkg[it] }
    }

    fun suggestCategoryFor(app: InstalledApp): AppCategory? {
        val ids = categories.map { it.id }.toSet()
        val suggestedId = AppCategorizer.suggestCategoryId(
            packageName = app.packageName,
            label = app.label,
            androidCategory = app.androidCategory,
            availableCategoryIds = ids
        ) ?: return null
        return categories.firstOrNull { it.id == suggestedId }
    }
}

/**
 * Process-wide singleton controller shared between MainActivity and SettingsActivity
 * so settings edits reflect live in RAM without reopening or reloading.
 */
class LauncherController private constructor(private val appContext: Application) {

    private val storage = LauncherStorage(appContext)
    private val repository = AppRepository(appContext)
    private val iconPackManager = IconPackManager(appContext)
    private val updater = AppUpdater(appContext)
    private val controllerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _activeSettingsSubMenu = MutableStateFlow(SettingsSubMenu.ROOT)
    val activeSettingsSubMenu: StateFlow<SettingsSubMenu> = _activeSettingsSubMenu.asStateFlow()

    private val _editingCategoryId = MutableStateFlow<String?>(null)
    val editingCategoryId: StateFlow<String?> = _editingCategoryId.asStateFlow()

    private val _editingGestureSlot = MutableStateFlow<Pair<String, String>?>(null)
    val editingGestureSlot: StateFlow<Pair<String, String>?> = _editingGestureSlot.asStateFlow()

    private val settingsScrollPositions = mutableMapOf<String, Pair<Int, Int>>()

    private val _pendingWidgetPickerSignal = MutableStateFlow(false)
    val pendingWidgetPickerSignal: StateFlow<Boolean> = _pendingWidgetPickerSignal.asStateFlow()

    private val _pendingFactoryResetSignal = MutableStateFlow(false)
    val pendingFactoryResetSignal: StateFlow<Boolean> = _pendingFactoryResetSignal.asStateFlow()

    private val _pendingLiveGridEditorSignal = MutableStateFlow<LiveGridEditorTarget?>(null)
    val pendingLiveGridEditorSignal: StateFlow<LiveGridEditorTarget?> = _pendingLiveGridEditorSignal.asStateFlow()

    init {
        val caff = CaffeineController.ensureInitialized(appContext)
        _uiState.update { it.copy(caffeineEnabled = caff.enabled, caffeineTimeoutMinutes = caff.timeoutMinutes) }
        controllerScope.launch {
            CaffeineController.state.collect { c ->
                _uiState.update { it.copy(caffeineEnabled = c.enabled, caffeineTimeoutMinutes = c.timeoutMinutes) }
            }
        }
        loadAll()
    }

    fun setActiveSettingsSubMenu(subMenu: SettingsSubMenu) {
        _activeSettingsSubMenu.value = subMenu
        storage.setLastSettingsSubMenu(subMenu.id)
    }

    fun openCategoryAppsEditor(categoryId: String) {
        _editingCategoryId.value = categoryId
        setActiveSettingsSubMenu(SettingsSubMenu.CATEGORY_APPS)
    }

    fun openGestureActionEditor(slotKey: String, slotLabel: String) {
        _editingGestureSlot.value = slotKey to slotLabel
        setActiveSettingsSubMenu(SettingsSubMenu.GESTURE_ACTION)
    }

    fun getSettingsScrollPosition(subMenu: SettingsSubMenu): Pair<Int, Int> =
        settingsScrollPositions[subMenu.id] ?: (0 to 0)

    fun updateSettingsScrollPosition(subMenu: SettingsSubMenu, index: Int, offset: Int) {
        settingsScrollPositions[subMenu.id] = index to offset
    }

    fun requestAddWidgetFromSettings() {
        _pendingWidgetPickerSignal.value = true
    }

    fun consumeAddWidgetRequest(): Boolean {
        if (!_pendingWidgetPickerSignal.value) return false
        _pendingWidgetPickerSignal.value = false
        return true
    }

    fun requestFactoryResetFromSettings() {
        _pendingFactoryResetSignal.value = true
    }

    fun consumeFactoryResetRequest(): Boolean {
        if (!_pendingFactoryResetSignal.value) return false
        _pendingFactoryResetSignal.value = false
        return true
    }

    fun requestOpenLiveGridEditor(target: LiveGridEditorTarget) {
        _pendingLiveGridEditorSignal.value = target
    }

    fun consumeOpenLiveGridEditor(): LiveGridEditorTarget? {
        val current = _pendingLiveGridEditorSignal.value ?: return null
        _pendingLiveGridEditorSignal.value = null
        return current
    }

    fun loadAll() {
        controllerScope.launch {
            val saved = withContext(Dispatchers.IO) { storage.load() }
            val packs = withContext(Dispatchers.IO) { iconPackManager.getInstalledIconPacks() }
            val rawApps = withContext(Dispatchers.IO) { repository.loadInstalledApps() }
            val apps = withContext(Dispatchers.IO) {
                applyThirdPartyIcons(rawApps, saved.thirdPartyIconPackPackage)
            }
            val known = withContext(Dispatchers.IO) { storage.getKnownInstalledPackages() }
            if (known.isEmpty() && rawApps.isNotEmpty()) {
                withContext(Dispatchers.IO) {
                    storage.setKnownInstalledPackages(rawApps.map { it.packageName }.toSet())
                }
            }
            val isDefault = repository.isDefaultLauncher()
            val defaultLabel = repository.getDefaultLauncherLabel()
            val workQuiet = repository.isWorkProfileQuiet()
            val usageRecents = withContext(Dispatchers.IO) { repository.loadRecentUsagePackages(8) }
            val mergedRecents = (saved.recentAppPackages + usageRecents).distinct().take(12)

            _uiState.update {
                val loadedState = it.copy(
                    isLoading = false,
                    setupCompleted = saved.setupCompleted,
                    categories = saved.categories,
                    installedApps = apps,
                    assignments = saved.assignments,
                    pinnedPackages = saved.pinnedPackages,
                    dockPackages = saved.dockPackages,
                    hiddenPackages = saved.hiddenPackages - appContext.packageName,
                    categoriesAlignBottom = saved.categoriesAlignBottom,
                    tabsAlignBottom = saved.tabsAlignBottom,
                    folderMatrixSize = saved.folderMatrixSize,
                    drawerTransparencyPercent = saved.drawerTransparencyPercent,
                    folderTransparencyPercent = saved.folderTransparencyPercent,
                    folderSortMode = saved.folderSortMode,
                    themeMode = saved.themeMode,
                    drawerBackgroundMode = saved.drawerBackgroundMode,
                    iconPackMode = saved.iconPackMode,
                    iconPackTonePercent = saved.iconPackTonePercent,
                    iconPackUseMaterialYou = saved.iconPackUseMaterialYou,
                    thirdPartyIconPackPackage = saved.thirdPartyIconPackPackage,
                    installedIconPacks = packs,
                    dockIconSizeDp = saved.dockIconSizeDp,
                    homeIconSizeDp = saved.homeIconSizeDp,
                    drawerIconSizeDp = saved.drawerIconSizeDp,
                    dockIconSizeSameAsHome = saved.dockIconSizeSameAsHome,
                    drawerIconSizeSameAsHome = saved.drawerIconSizeSameAsHome,
                    dockLabelStyle = saved.dockLabelStyle,
                    drawerLabelStyle = saved.drawerLabelStyle,
                    homeLabelStyle = saved.homeLabelStyle,
                    horizontalLabelStyle = saved.horizontalLabelStyle,
                    verticalLabelStyle = saved.verticalLabelStyle,
                    categoriesLabelStyle = saved.categoriesLabelStyle,
                    categoryAppsLabelStyle = saved.categoryAppsLabelStyle,
                    tabLabelStyle = saved.tabLabelStyle,
                    showDock = saved.showDock,
                    dockUseRecentAppsWhenEmpty = saved.dockUseRecentAppsWhenEmpty,
                    showRecentApps = saved.showRecentApps,
                    recentAppsAlignBottom = saved.recentAppsAlignBottom,
                    recentAppPackages = mergedRecents,
                    drawerSearchAlignBottom = saved.drawerSearchAlignBottom,
                    drawerSearchShape = saved.drawerSearchShape,
                    drawerSearchSizePercent = saved.drawerSearchSizePercent,
                    drawerTransitionStyle = saved.drawerTransitionStyle,
                    wallpaperId = saved.wallpaperId,
                    swipeUpAction = saved.swipeUpAction,
                    swipeDownAction = saved.swipeDownAction,
                    doubleTapAction = saved.doubleTapAction,
                    longPressAction = saved.longPressAction,
                    pinchInAction = saved.pinchInAction,
                    pinchOutAction = saved.pinchOutAction,
                    twoFingerSwipeUpAction = saved.twoFingerSwipeUpAction,
                    twoFingerSwipeDownAction = saved.twoFingerSwipeDownAction,
                    gestureAppTargets = saved.gestureAppTargets,
                    homePageCount = saved.homePageCount,
                    homeAppPages = saved.homeAppPages,
                    homeWidgets = saved.homeWidgets,
                    freshStartClockWidgetInitialized = saved.freshStartClockWidgetInitialized,
                    showHomeApps = saved.showHomeApps,
                    useHomeSubgrid = saved.useHomeSubgrid,
                    allowHomeOverlap = saved.allowHomeOverlap,
                    autoAddNewAppsToHome = saved.autoAddNewAppsToHome,
                    homeFreeMode = saved.homeFreeMode,
                    homeAppPositions = saved.homeAppPositions,
                    homeFolders = saved.homeFolders,
                    homeGridCols = saved.homeGridCols,
                    homeGridRows = saved.homeGridRows,
                    drawerGridCols = saved.drawerGridCols,
                    drawerGridRows = saved.drawerGridRows,
                    dockGridCols = saved.dockGridCols,
                    dockGridRows = saved.dockGridRows,
                    drawerStyle = saved.drawerStyle,
                    drawerFoldersFirst = saved.drawerFoldersFirst,
                    closedFolderGridScale = saved.closedFolderGridScale,
                    openFolderOpacityPercent = saved.openFolderOpacityPercent,
                    folderMinimalModeIds = saved.folderMinimalModeIds,
                    folderMinimalTwoColumnIds = saved.folderMinimalTwoColumnIds,
                    useDrawerFolders = saved.useDrawerFolders,
                    horizontalPageIndicatorStyle = saved.horizontalPageIndicatorStyle,
                    horizontalLoopPages = saved.horizontalLoopPages,
                    verticalFastScrollbar = saved.verticalFastScrollbar,
                    tabRailAlignment = saved.tabRailAlignment,
                    tabRailCollapsible = saved.tabRailCollapsible,
                    rememberLastOpenTab = saved.rememberLastOpenTab,
                    lastOpenTabIndex = saved.lastOpenTabIndex,
                    lastOpenTabId = saved.lastOpenTabId,
                    hiddenTabCategoryIds = saved.hiddenTabCategoryIds,
                    homeMode = saved.homeMode,
                    mainHomePageIndex = saved.mainHomePageIndex,
                    minimalPinnedPackages = saved.minimalPinnedPackages,
                    minimalUseRecentAppsWhenEmpty = saved.minimalUseRecentAppsWhenEmpty,
                    minimalShowClock = saved.minimalShowClock,
                    minimalShowDate = saved.minimalShowDate,
                    minimalShowWeather = saved.minimalShowWeather,
                    minimalClockSizeSp = saved.minimalClockSizeSp,
                    minimalTwoColumns = saved.minimalTwoColumns,
                    minimalHorizontalAlign = saved.minimalHorizontalAlign,
                    minimalAlignFromBottom = saved.minimalAlignFromBottom,
                    minimalHorizontalAlignFraction = saved.minimalHorizontalAlignFraction,
                    minimalVerticalAlignFraction = saved.minimalVerticalAlignFraction,
                    minimalClockHorizontalAlignFraction = saved.minimalClockHorizontalAlignFraction,
                    minimalClockVerticalAlignFraction = saved.minimalClockVerticalAlignFraction,
                    minimalLabelSizeSp = saved.minimalLabelSizeSp,
                    minimalTextColorMode = saved.minimalTextColorMode,
                    minimalCustomTextColor = saved.minimalCustomTextColor,
                    minimalWeatherText = MinimalWeatherProvider.loadCached(appContext).displayText,
                    drawerBackgroundFilter = saved.drawerBackgroundFilter,
                    drawerFilterIntensityPercent = saved.drawerFilterIntensityPercent,
                    drawerFilterCustomColor = saved.drawerFilterCustomColor,
                    iconShape = saved.iconShape,
                    workIconShape = saved.workIconShape,
                    workIconShapeSameAsPersonal = saved.workIconShapeSameAsPersonal,
                    useThemedIcons = saved.useThemedIcons,
                    fontStyle = saved.fontStyle,
                    showLayoutSwitchQuickSetting = saved.showLayoutSwitchQuickSetting,
                    workProfileMode = saved.workProfileMode,
                    workProfileInHvAsFolder = saved.workProfileInHvAsFolder,
                    workPlacementOrder = saved.workPlacementOrder,
                    workProfileQuiet = workQuiet,
                    workAutoGroupStatus = saved.workAutoGroupStatus,
                    workPreGroupAssignments = saved.workPreGroupAssignments,
                    drawerFolders = saved.drawerFolders,
                    hvDrawerOrder = saved.hvDrawerOrder,
                    categoryOrder = saved.categoryOrder,
                    tabCategoryOrder = saved.tabCategoryOrder,
                    categoryAppOrders = saved.categoryAppOrders,
                    lastSeenChangelogVersionCode = saved.lastSeenChangelogVersionCode,
                    currentVersionName = updater.currentVersionName(),
                    isDefaultLauncher = isDefault,
                    defaultLauncherLabel = defaultLabel
                )
                val withWork = applyWorkProfileAutoGrouping(loadedState)
                val withUnknown = applyUnknownCategoryGrouping(withWork, newlyInstalled = emptySet())
                val pruned = pruneEmptyContainers(withUnknown)
                ensureFreshStartClockWidget(pruned)
            }
            if (_uiState.value.freshStartClockWidgetInitialized && !saved.freshStartClockWidgetInitialized) {
                persistCurrentState()
            }
            refreshMinimalWeather(force = false)
        }
    }

    fun refreshApps() {
        controllerScope.launch {
            val packs = withContext(Dispatchers.IO) { iconPackManager.getInstalledIconPacks() }
            val rawApps = withContext(Dispatchers.IO) { repository.loadInstalledApps() }
            val packPkg = _uiState.value.thirdPartyIconPackPackage
            val apps = withContext(Dispatchers.IO) {
                applyThirdPartyIcons(rawApps, packPkg)
            }
            val known = withContext(Dispatchers.IO) { storage.getKnownInstalledPackages() }
            val currentPackages = rawApps.map { it.packageName }.toSet()
            val newlyInstalled = if (known.isNotEmpty()) {
                currentPackages - known
            } else {
                emptySet()
            }
            if (newlyInstalled.isNotEmpty() || known.isEmpty()) {
                withContext(Dispatchers.IO) {
                    storage.setKnownInstalledPackages(currentPackages)
                }
            }

            val isDefault = repository.isDefaultLauncher()
            val defaultLabel = repository.getDefaultLauncherLabel()
            val workQuiet = repository.isWorkProfileQuiet()
            val usageRecents = withContext(Dispatchers.IO) { repository.loadRecentUsagePackages(8) }
            var shouldPersist = false
            _uiState.update { state ->
                val mergedRecents = if (usageRecents.isEmpty()) {
                    state.recentAppPackages
                } else {
                    (state.recentAppPackages + usageRecents).distinct().take(12)
                }
                val updatedState = state.copy(
                    installedApps = apps,
                    installedIconPacks = packs,
                    isDefaultLauncher = isDefault,
                    defaultLauncherLabel = defaultLabel,
                    workProfileQuiet = workQuiet,
                    recentAppPackages = mergedRecents
                )
                val withNewApps = if (state.autoAddNewAppsToHome && newlyInstalled.isNotEmpty()) {
                    shouldPersist = true
                    addAppsBottomRightToTopLeftState(
                        state = updatedState,
                        packageNames = newlyInstalled,
                        preferredStartPage = 0
                    )
                } else {
                    updatedState
                }
                val withWorkGroup = applyWorkProfileAutoGrouping(withNewApps)
                if (withWorkGroup != withNewApps) shouldPersist = true
                val withUnknown = applyUnknownCategoryGrouping(withWorkGroup, newlyInstalled)
                if (withUnknown != withWorkGroup) shouldPersist = true
                val pruned = pruneEmptyContainers(withUnknown)
                if (pruned != withUnknown) shouldPersist = true
                pruned
            }
            if (shouldPersist) {
                persistCurrentState()
            }
        }
    }

    private fun applyThirdPartyIcons(
        apps: List<InstalledApp>,
        packPackage: String?
    ): List<InstalledApp> {
        if (packPackage.isNullOrBlank()) return apps
        return apps.map { app ->
            val customIcon = iconPackManager.loadIconForApp(
                iconPackPackage = packPackage,
                appPackage = app.packageName,
                appActivity = app.activityName
            )
            if (customIcon != null) app.copy(icon = customIcon) else app
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleCategoryExpanded(categoryId: String) {
        _uiState.update { state ->
            val next = if (state.expandedCategoryId == categoryId) null else categoryId
            state.copy(expandedCategoryId = next)
        }
    }

    private fun applyWorkProfileAutoGrouping(state: LauncherUiState): LauncherUiState {
        val workPkgs = state.installedApps
            .filter { it.isWorkProfile }
            .map { it.packageName }
            .toSet()
        if (workPkgs.isEmpty()) return state
        return when (state.workAutoGroupStatus) {
            "none" -> {
                val preSnapshot = buildMap {
                    workPkgs.forEach { pkg ->
                        put(pkg, state.assignments[pkg] ?: "__loose__")
                    }
                }
                val updatedCategories = if (state.categories.any { it.id == "work" }) {
                    state.categories
                } else {
                    state.categories + AppCategory(
                        id = "work",
                        name = "Work",
                        description = "Work profile applications"
                    )
                }
                val updatedAssignments = state.assignments.toMutableMap().apply {
                    workPkgs.forEach { put(it, "work") }
                }
                state.copy(
                    categories = updatedCategories,
                    assignments = updatedAssignments,
                    workAutoGroupStatus = "pending",
                    workPreGroupAssignments = preSnapshot
                )
            }
            "confirmed" -> {
                val unassignedWork = workPkgs.filter { it !in state.assignments }
                if (unassignedWork.isEmpty()) return state
                val updatedCategories = if (state.categories.any { it.id == "work" }) {
                    state.categories
                } else {
                    state.categories + AppCategory(
                        id = "work",
                        name = "Work",
                        description = "Work profile applications"
                    )
                }
                val updatedAssignments = state.assignments.toMutableMap().apply {
                    unassignedWork.forEach { put(it, "work") }
                }
                state.copy(
                    categories = updatedCategories,
                    assignments = updatedAssignments
                )
            }
            else -> state
        }
    }

    private fun applyUnknownCategoryGrouping(
        state: LauncherUiState,
        newlyInstalled: Set<String>
    ): LauncherUiState {
        if (!state.setupCompleted || state.installedApps.isEmpty()) return state
        val validCategoryIds = state.categories.map { it.id }.toSet()
        val appsNeedingUnknown = state.visibleApps.filter { app ->
            val currentCat = state.assignments[app.packageName]
            val unassigned = currentCat == null || currentCat !in validCategoryIds
            val fresh = app.packageName in newlyInstalled && unassigned
            unassigned || fresh
        }
        if (appsNeedingUnknown.isEmpty()) return state
        val updatedCategories = if (state.categories.any { it.id == "unknown" }) {
            state.categories
        } else {
            state.categories + AppCategory(
                id = "unknown",
                name = "Unknown",
                description = "Newly installed and uncategorized apps"
            )
        }
        val updatedAssignments = state.assignments.toMutableMap()
        appsNeedingUnknown.forEach { app ->
            updatedAssignments[app.packageName] = "unknown"
        }
        return state.copy(
            categories = updatedCategories,
            assignments = updatedAssignments
        )
    }

    private fun pruneEmptyContainers(state: LauncherUiState): LauncherUiState {
        if (!state.setupCompleted || state.installedApps.isEmpty()) return state
        val visibleSet = state.visibleApps.map { it.packageName }.toSet()
        val updatedDrawerFolders = state.drawerFolders.mapNotNull { folder ->
            val rem = folder.packages.filter { it in visibleSet }.distinct()
            if (rem.isEmpty()) null else folder.copy(packages = rem)
        }
        val updatedHomeFolders = state.homeFolders.mapNotNull { folder ->
            val rem = folder.packages.filter { it in visibleSet }.distinct()
            if (rem.isEmpty()) null else folder.copy(packages = rem)
        }
        val validCategoryIds = state.categories.map { it.id }.toSet()
        val countsByCat = mutableMapOf<String, Int>()
        state.assignments.forEach { (pkg, catId) ->
            if (pkg in visibleSet && catId in validCategoryIds) {
                countsByCat[catId] = (countsByCat[catId] ?: 0) + 1
            }
        }
        val updatedCategories = if (state.assignments.isEmpty()) {
            state.categories
        } else {
            state.categories.filter { cat ->
                (countsByCat[cat.id] ?: 0) > 0
            }.ifEmpty { state.categories }
        }
        val remainingCatIds = updatedCategories.map { it.id }.toSet()
        val updatedAssignments = state.assignments.filterKeys { it in visibleSet }
            .filterValues { it in remainingCatIds }
        val updatedExpanded = if (state.expandedCategoryId != null && state.expandedCategoryId !in remainingCatIds) {
            null
        } else {
            state.expandedCategoryId
        }
        return state.copy(
            drawerFolders = updatedDrawerFolders,
            homeFolders = updatedHomeFolders,
            categories = updatedCategories,
            assignments = updatedAssignments,
            categoryOrder = state.categoryOrder.filter { it in remainingCatIds },
            tabCategoryOrder = state.tabCategoryOrder.filter { it in remainingCatIds },
            expandedCategoryId = updatedExpanded
        )
    }

    fun assignAppToCategory(packageName: String, categoryId: String) {
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap().apply {
                put(packageName, categoryId)
            }
            pruneEmptyContainers(
                state.copy(
                    assignments = updated,
                    hiddenPackages = state.hiddenPackages - packageName
                )
            )
        }
        persistCurrentState()
    }

    /**
     * Batch-assigns the checked [selectedPackages] to [categoryId], and removes any apps
     * that were previously in [categoryId] but unchecked so they remain free/loose.
     */
    fun assignAppsToCategory(selectedPackages: Set<String>, categoryId: String) {
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap()
            for ((pkg, assigned) in state.assignments) {
                if (assigned == categoryId && pkg !in selectedPackages) {
                    updated.remove(pkg)
                }
            }
            for (pkg in selectedPackages) {
                updated[pkg] = categoryId
            }
            pruneEmptyContainers(
                state.copy(
                    assignments = updated,
                    hiddenPackages = state.hiddenPackages - selectedPackages
                )
            )
        }
        persistCurrentState()
    }

    /**
     * Moves one or more apps into [categoryId].
     */
    fun moveAppsToFolder(packageNames: Set<String>, categoryId: String) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap()
            for (pkg in packageNames) {
                updated[pkg] = categoryId
            }
            pruneEmptyContainers(
                state.copy(
                    assignments = updated,
                    hiddenPackages = state.hiddenPackages - packageNames
                )
            )
        }
        persistCurrentState()
    }

    /**
     * Removes one or more apps from any folder so they stay freely below folders in Dynamic Folders mode.
     */
    fun removeAppsFromFolder(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap()
            for (pkg in packageNames) {
                updated.remove(pkg)
            }
            pruneEmptyContainers(state.copy(assignments = updated))
        }
        persistCurrentState()
    }

    fun reorderCategoryApps(categoryId: String, packageName: String, targetIndex: Int) {
        _uiState.update { state ->
            val currentList = state.appsForCategory(categoryId).map { it.packageName }.toMutableList()
            val fromIdx = currentList.indexOf(packageName)
            if (fromIdx < 0) return@update state
            val clamped = targetIndex.coerceIn(0, currentList.lastIndex)
            if (fromIdx == clamped) return@update state
            currentList.removeAt(fromIdx)
            currentList.add(clamped, packageName)
            state.copy(
                categoryAppOrders = state.categoryAppOrders.toMutableMap().apply {
                    put(categoryId, currentList)
                }
            )
        }
        persistCurrentState()
    }

    /**
     * Creates a new folder named [name], moves [packageNames] into it, and enables Dynamic Folders mode.
     */
    fun createFolderWithApps(name: String, packageNames: Set<String>) {
        val cleanName = LauncherInputValidator.sanitizeName(name)
        if (cleanName.isEmpty() || packageNames.isEmpty()) return
        val newCategory = AppCategory(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            description = "Custom category"
        )
        _uiState.update { state ->
            val sortedCategories = (state.categories + newCategory).sortedWith(
                compareBy<AppCategory> { it.id == "other" || it.id == "unknown" }.thenBy { it.name.lowercase() }
            )
            val updatedAssignments = state.assignments.toMutableMap()
            for (pkg in packageNames) {
                updatedAssignments[pkg] = newCategory.id
            }
            val nextStyle = if (state.drawerStyle == AppDrawerStyle.TAB) {
                AppDrawerStyle.TAB
            } else {
                AppDrawerStyle.FOLDERS
            }
            pruneEmptyContainers(
                state.copy(
                    categories = sortedCategories,
                    assignments = updatedAssignments,
                    drawerStyle = nextStyle,
                    useDrawerFolders = nextStyle == AppDrawerStyle.FOLDERS,
                    hiddenPackages = state.hiddenPackages - packageNames
                )
            )
        }
        persistCurrentState()
    }

    fun pinAppsToHome(packageNames: Set<String>, targetPage: Int = 0) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            addAppsBottomRightToTopLeftState(
                state = state,
                packageNames = packageNames,
                preferredStartPage = targetPage
            )
        }
        persistCurrentState()
    }

    fun autoCategorizeRemaining() {
        _uiState.update { state ->
            val availableIds = state.categories.filter { it.id != "other" }.map { it.id }.toSet()
            val updated = state.assignments.toMutableMap()
            for (app in state.uncategorizedApps) {
                val suggested = AppCategorizer.suggestCategoryId(
                    packageName = app.packageName,
                    label = app.label,
                    androidCategory = app.androidCategory,
                    availableCategoryIds = availableIds
                )
                if (suggested != null) {
                    updated[app.packageName] = suggested
                }
            }
            state.copy(assignments = updated)
        }
        persistCurrentState()
    }

    /**
     * Auto-sorts visible apps into matching folders; unmatched apps remain unassigned (loose)
     * below all folders rather than inside an "Other" folder.
     */
    private fun autoSortFolders() {
        _uiState.update { state ->
            val availableIds = state.categories.filter { it.id != "other" }.map { it.id }.toSet()
            val updated = state.assignments.toMutableMap()
            for (app in state.visibleApps) {
                val suggested = AppCategorizer.suggestCategoryId(
                    packageName = app.packageName,
                    label = app.label,
                    androidCategory = app.androidCategory,
                    availableCategoryIds = availableIds
                )
                if (suggested != null) {
                    updated[app.packageName] = suggested
                } else if (updated[app.packageName] == "other") {
                    updated.remove(app.packageName)
                }
            }
            state.copy(assignments = updated)
        }
        persistCurrentState()
    }

    fun addCategory(name: String, description: String = "") {
        val cleanName = LauncherInputValidator.sanitizeName(name)
        if (cleanName.isEmpty()) return
        val newCategory = AppCategory(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            description = LauncherInputValidator.sanitizeName(description, "", 64)
        )
        _uiState.update { state ->
            val sorted = (state.categories + newCategory).sortedWith(
                compareBy<AppCategory> { it.id == "other" || it.id == "unknown" }.thenBy { it.name.lowercase() }
            )
            state.copy(categories = sorted)
        }
        persistCurrentState()
    }

    fun renameCategory(categoryId: String, newName: String) {
        val cleanName = LauncherInputValidator.sanitizeName(newName)
        if (cleanName.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                categories = state.categories.map { cat ->
                    if (cat.id == categoryId) cat.copy(name = cleanName) else cat
                }
            )
        }
        persistCurrentState()
    }

    fun deleteCategory(categoryId: String) {
        _uiState.update { state ->
            state.copy(
                categories = state.categories.filterNot { it.id == categoryId },
                assignments = state.assignments.filterValues { it != categoryId },
                expandedCategoryId = if (state.expandedCategoryId == categoryId) null else state.expandedCategoryId
            )
        }
        persistCurrentState()
    }

    fun togglePin(packageName: String) {
        _uiState.update { state ->
            val isOnHome =
                packageName in state.pinnedPackages || state.homeFolders.any { packageName in it.packages }
            if (isOnHome) {
                val updatedFolders = state.homeFolders.mapNotNull { folder ->
                    val remaining = folder.packages.filterNot { it == packageName }
                    if (remaining.isEmpty()) null else folder.copy(packages = remaining)
                }
                state.copy(
                    pinnedPackages = state.pinnedPackages.filterNot { it == packageName },
                    homeFolders = updatedFolders
                )
            } else {
                addAppsBottomRightToTopLeftState(
                    state = state,
                    packageNames = listOf(packageName),
                    preferredStartPage = 0
                )
            }
        }
        persistCurrentState()
    }

    fun hideApp(packageName: String) {
        hideApps(setOf(packageName))
    }

    fun hideApps(packageNames: Set<String>) {
        val allowedToHide = packageNames - appContext.packageName
        if (allowedToHide.isEmpty()) return
        _uiState.update { state ->
            pruneEmptyContainers(
                state.copy(
                    hiddenPackages = (state.hiddenPackages + allowedToHide) - appContext.packageName,
                    pinnedPackages = state.pinnedPackages - allowedToHide,
                    dockPackages = state.dockPackages.filterNot { it in allowedToHide }
                )
            )
        }
        persistCurrentState()
    }

    fun unhideApp(packageName: String) {
        _uiState.update { state ->
            val unhidden = state.copy(hiddenPackages = state.hiddenPackages - packageName)
            applyUnknownCategoryGrouping(unhidden, setOf(packageName))
        }
        persistCurrentState()
    }

    fun autoOrganizeUnknownApps() {
        _uiState.update { state ->
            val nonUnknownAvailable = state.categories
                .filter { it.id != "other" && it.id != "unknown" }
                .map { it.id }
                .toSet()
            val updated = state.assignments.toMutableMap()
            var changed = false
            for (app in state.unknownCategoryApps) {
                val suggested = AppCategorizer.suggestCategoryId(
                    packageName = app.packageName,
                    label = app.label,
                    androidCategory = app.androidCategory,
                    availableCategoryIds = nonUnknownAvailable
                )
                if (suggested != null) {
                    updated[app.packageName] = suggested
                    changed = true
                }
            }
            if (!changed) state else pruneEmptyContainers(state.copy(assignments = updated))
        }
        persistCurrentState()
    }

    fun setThemeMode(mode: LauncherThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        persistCurrentState()
    }

    fun setBottomAlignedApps(enabled: Boolean) {
        _uiState.update { state ->
            when (state.drawerStyle) {
                AppDrawerStyle.FOLDERS -> state.copy(categoriesAlignBottom = enabled)
                AppDrawerStyle.TAB -> state.copy(tabsAlignBottom = enabled)
                AppDrawerStyle.HORIZONTAL_GRID, AppDrawerStyle.VERTICAL_GRID -> state
            }
        }
        persistCurrentState()
    }

    fun setCategoriesAlignBottom(enabled: Boolean) {
        _uiState.update { it.copy(categoriesAlignBottom = enabled) }
        persistCurrentState()
    }

    fun setTabsAlignBottom(enabled: Boolean) {
        _uiState.update { it.copy(tabsAlignBottom = enabled) }
        persistCurrentState()
    }

    fun setDrawerTransparencyPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        _uiState.update {
            it.copy(
                drawerTransparencyPercent = clamped,
                folderTransparencyPercent = clamped
            )
        }
        persistCurrentState()
    }

    fun setFolderTransparencyPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        _uiState.update {
            it.copy(
                drawerTransparencyPercent = clamped,
                folderTransparencyPercent = clamped
            )
        }
        persistCurrentState()
    }

    fun setFolderSortMode(mode: FolderSortMode) {
        _uiState.update { it.copy(folderSortMode = mode) }
        persistCurrentState()
    }

    fun setDrawerBackgroundMode(mode: DrawerBackgroundMode) {
        _uiState.update { it.copy(drawerBackgroundMode = mode) }
        persistCurrentState()
    }

    fun setIconPackMode(mode: IconPackMode) {
        val hadThirdParty = _uiState.value.thirdPartyIconPackPackage != null
        _uiState.update {
            it.copy(
                iconPackMode = mode,
                thirdPartyIconPackPackage = null
            )
        }
        persistCurrentState()
        if (hadThirdParty) {
            refreshApps()
        }
    }

    fun setIconPackTonePercent(percent: Int) {
        val hadThirdParty = _uiState.value.thirdPartyIconPackPackage != null
        _uiState.update {
            it.copy(
                iconPackMode = IconPackMode.MINIMAL_CUSTOM,
                iconPackTonePercent = percent.coerceIn(0, 100),
                thirdPartyIconPackPackage = null
            )
        }
        persistCurrentState()
        if (hadThirdParty) {
            refreshApps()
        }
    }

    fun setIconPackUseMaterialYou(enabled: Boolean) {
        val hadThirdParty = _uiState.value.thirdPartyIconPackPackage != null
        _uiState.update {
            it.copy(
                iconPackMode = IconPackMode.MINIMAL_CUSTOM,
                iconPackUseMaterialYou = enabled,
                thirdPartyIconPackPackage = null
            )
        }
        persistCurrentState()
        if (hadThirdParty) {
            refreshApps()
        }
    }

    fun setThirdPartyIconPack(packageName: String) {
        _uiState.update {
            it.copy(
                iconPackMode = IconPackMode.DEFAULT,
                thirdPartyIconPackPackage = packageName
            )
        }
        persistCurrentState()
        refreshApps()
    }

    fun setWallpaperId(wallpaperId: String) {
        _uiState.update { it.copy(wallpaperId = wallpaperId) }
        persistCurrentState()
    }

    fun bumpWallpaperRevision() {
        _uiState.update {
            it.copy(
                wallpaperId = "custom_image",
                wallpaperRevision = it.wallpaperRevision + 1
            )
        }
        persistCurrentState()
    }

    fun addHomePage() {
        _uiState.update { it.copy(homePageCount = (it.homePageCount + 1).coerceAtMost(8)) }
        persistCurrentState()
    }

    fun reorderHomePage(fromIndex: Int, toIndex: Int) {
        val pageCount = _uiState.value.homePageCount
        if (fromIndex !in 0 until pageCount || toIndex !in 0 until pageCount || fromIndex == toIndex) return
        _uiState.update { state ->
            val count = state.homePageCount
            val order = (0 until count).toMutableList()
            val moved = order.removeAt(fromIndex)
            order.add(toIndex, moved)
            val newIndexByOld = order.withIndex().associate { (newIdx, oldIdx) -> oldIdx to newIdx }
            val updatedAppPages = state.homeAppPages.mapValues { (_, oldPage) ->
                newIndexByOld[oldPage] ?: oldPage
            }
            val updatedWidgets = state.homeWidgets.map { w ->
                w.copy(pageIndex = newIndexByOld[w.pageIndex] ?: w.pageIndex)
            }
            val updatedFolders = state.homeFolders.map { f ->
                f.copy(pageIndex = newIndexByOld[f.pageIndex] ?: f.pageIndex)
            }
            val nextMain = newIndexByOld[state.effectiveMainHomePageIndex] ?: state.mainHomePageIndex
            state.copy(
                mainHomePageIndex = nextMain.coerceIn(0, (count - 1).coerceAtLeast(0)),
                homeAppPages = updatedAppPages,
                homeWidgets = updatedWidgets,
                homeFolders = updatedFolders
            )
        }
        persistCurrentState()
    }

    fun removeHomePage(pageIndex: Int): List<Int> {
        val currentCount = _uiState.value.homePageCount
        if (currentCount <= 1 || pageIndex <= 0) return emptyList()
        val removedWidgetIds = _uiState.value.homeWidgets
            .filter { it.pageIndex == pageIndex }
            .map { it.appWidgetId }
        _uiState.update { state ->
            val updatedWidgets = state.homeWidgets
                .filterNot { it.pageIndex == pageIndex }
                .map { item ->
                    if (item.pageIndex > pageIndex) item.copy(pageIndex = item.pageIndex - 1) else item
                }
            val updatedAppPages = state.homeAppPages.mapValues { (_, p) ->
                when {
                    p == pageIndex -> 0
                    p > pageIndex -> p - 1
                    else -> p
                }
            }
            val updatedFolders = state.homeFolders.map { folder ->
                when {
                    folder.pageIndex == pageIndex -> folder.copy(pageIndex = 0)
                    folder.pageIndex > pageIndex -> folder.copy(pageIndex = folder.pageIndex - 1)
                    else -> folder
                }
            }
            val nextMain = when {
                state.mainHomePageIndex == pageIndex -> 0
                state.mainHomePageIndex > pageIndex -> state.mainHomePageIndex - 1
                else -> state.mainHomePageIndex
            }
            val nextPageCount = (state.homePageCount - 1).coerceAtLeast(1)
            state.copy(
                homePageCount = nextPageCount,
                mainHomePageIndex = nextMain.coerceIn(0, nextPageCount - 1),
                homeWidgets = updatedWidgets,
                homeAppPages = updatedAppPages,
                homeFolders = updatedFolders
            )
        }
        persistCurrentState()
        return removedWidgetIds
    }

    fun shouldAttemptDefaultClock(): Boolean = !storage.isDefaultClockAttempted()

    fun markDefaultClockAttempted() {
        storage.setDefaultClockAttempted(true)
    }

    fun ensureFreshStartClockWidget() {
        var changed = false
        _uiState.update { state ->
            val next = ensureFreshStartClockWidget(state)
            if (next != state) changed = true
            next
        }
        if (changed) persistCurrentState()
    }

    private fun ensureFreshStartClockWidget(state: LauncherUiState): LauncherUiState {
        if (state.freshStartClockWidgetInitialized || state.homeWidgets.isNotEmpty()) {
            return if (!state.freshStartClockWidgetInitialized && state.homeWidgets.isNotEmpty()) {
                state.copy(freshStartClockWidgetInitialized = true)
            } else {
                state
            }
        }
        if (!state.setupCompleted) return state
        val placed = addHomeWidgetToGridState(
            state = state,
            appWidgetId = -1001,
            pageIndex = state.effectiveMainHomePageIndex,
            colSpan = state.homeGridCols.coerceIn(2, 8),
            rowSpan = 1,
            isBuiltInClockNowPlaying = true,
            preferTopRow = true
        )
        return placed.copy(freshStartClockWidgetInitialized = true)
    }

    fun addBuiltInClockNowPlayingWidget(pageIndex: Int) {
        _uiState.update { state ->
            val minExisting = state.homeWidgets.minOfOrNull { it.appWidgetId } ?: -1000
            val nextId = if (minExisting <= -1001) minExisting - 1 else -1001
            addHomeWidgetToGridState(
                state = state,
                appWidgetId = nextId,
                pageIndex = pageIndex,
                colSpan = state.homeGridCols.coerceIn(2, 8),
                rowSpan = 1,
                isBuiltInClockNowPlaying = true,
                preferTopRow = true
            ).copy(freshStartClockWidgetInitialized = true)
        }
        persistCurrentState()
    }

    fun addHomeWidget(
        appWidgetId: Int,
        pageIndex: Int,
        colSpan: Int = 4,
        rowSpan: Int = 2
    ) {
        _uiState.update { state ->
            addHomeWidgetToGridState(
                state = state,
                appWidgetId = appWidgetId,
                pageIndex = pageIndex,
                colSpan = colSpan,
                rowSpan = rowSpan
            )
        }
        persistCurrentState()
    }

    fun stackWidgets(draggedWidgetId: Int, targetWidgetId: Int) {
        if (draggedWidgetId == targetWidgetId) return
        _uiState.update { state ->
            val target = state.homeWidgets.firstOrNull { it.appWidgetId == targetWidgetId } ?: return@update state
            val dragged = state.homeWidgets.firstOrNull { it.appWidgetId == draggedWidgetId } ?: return@update state
            val groupId = target.stackGroupId ?: "wstack_${UUID.randomUUID().toString().take(8)}"
            val existingOrders = state.homeWidgets
                .filter { it.stackGroupId == groupId }
                .maxOfOrNull { it.stackOrder } ?: 0
            val sourceGroup = dragged.stackGroupId
            val membersToMerge = if (sourceGroup != null) {
                state.homeWidgets.filter { it.stackGroupId == sourceGroup }.sortedBy { it.stackOrder }
            } else {
                listOf(dragged)
            }
            var nextOrder = if (target.stackGroupId == null) 1 else existingOrders + 1
            val orderAssign = mutableMapOf<Int, Int>()
            membersToMerge.forEach { member ->
                orderAssign[member.appWidgetId] = nextOrder++
            }
            val updated = state.homeWidgets.map { item ->
                when {
                    item.appWidgetId == target.appWidgetId && item.stackGroupId == null -> item.copy(
                        stackGroupId = groupId,
                        stackOrder = 0
                    )
                    item.appWidgetId in orderAssign -> item.copy(
                        pageIndex = target.pageIndex,
                        col = target.col,
                        row = target.row,
                        colSpan = target.colSpan,
                        rowSpan = target.rowSpan,
                        stackGroupId = groupId,
                        stackOrder = orderAssign[item.appWidgetId] ?: item.stackOrder
                    )
                    else -> item
                }
            }
            state.copy(homeWidgets = updated)
        }
        persistCurrentState()
    }

    fun unstackWidget(widgetId: Int) {
        _uiState.update { state ->
            val target = state.homeWidgets.firstOrNull { it.appWidgetId == widgetId } ?: return@update state
            val oldGroup = target.stackGroupId ?: return@update state
            val remainingWithoutTarget = state.homeWidgets.filterNot { it.appWidgetId == widgetId }
            val cols = state.homeGridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
            val rows = state.homeGridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
            val occupied = remainingWithoutTarget
                .filter { it.pageIndex == target.pageIndex }
                .flatMap { widgetCellsFor(it, cols, rows) }
                .toSet()
            val freeSlot = findFirstOpenWidgetRect(occupied, target.colSpan, target.rowSpan, cols, rows)
                ?: (target.col to (target.row + target.rowSpan).coerceIn(0, (rows - target.rowSpan).coerceAtLeast(0)))
            val detached = target.copy(
                col = freeSlot.first.coerceIn(0, (cols - target.colSpan).coerceAtLeast(0)),
                row = freeSlot.second.coerceIn(0, (rows - target.rowSpan).coerceAtLeast(0)),
                stackGroupId = null,
                stackOrder = 0
            )
            val finalGroupCount = remainingWithoutTarget.count { it.stackGroupId == oldGroup }
            val cleaned = remainingWithoutTarget.map { w ->
                if (w.stackGroupId == oldGroup && finalGroupCount <= 1) {
                    w.copy(stackGroupId = null, stackOrder = 0)
                } else {
                    w
                }
            } + detached
            state.copy(homeWidgets = cleaned)
        }
        persistCurrentState()
    }

    fun removeHomeWidget(appWidgetId: Int) {
        _uiState.update { state ->
            val removedGroup = state.homeWidgets.firstOrNull { it.appWidgetId == appWidgetId }?.stackGroupId
            val remaining = state.homeWidgets.filterNot { it.appWidgetId == appWidgetId }
            val cleaned = if (removedGroup != null && remaining.count { it.stackGroupId == removedGroup } <= 1) {
                remaining.map { w -> if (w.stackGroupId == removedGroup) w.copy(stackGroupId = null, stackOrder = 0) else w }
            } else {
                remaining
            }
            state.copy(homeWidgets = cleaned)
        }
        persistCurrentState()
    }

    fun setShowHomeApps(show: Boolean) {
        _uiState.update { it.copy(showHomeApps = show) }
        persistCurrentState()
    }

    fun setUseHomeSubgrid(enabled: Boolean) {
        _uiState.update { it.copy(useHomeSubgrid = enabled) }
        persistCurrentState()
    }

    fun setAllowHomeOverlap(enabled: Boolean) {
        _uiState.update { it.copy(allowHomeOverlap = enabled) }
        persistCurrentState()
    }

    fun setAutoAddNewAppsToHome(enabled: Boolean) {
        _uiState.update { it.copy(autoAddNewAppsToHome = enabled) }
        persistCurrentState()
    }

    fun toggleDockApp(packageName: String) {
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val active = state.dockPackages.take(maxAllowed)
            val next = if (packageName in active) {
                active - packageName
            } else {
                (active + packageName).take(maxAllowed)
            }
            state.copy(dockPackages = next)
        }
        persistCurrentState()
    }

    fun addAppsToDock(packages: Collection<String>) {
        if (packages.isEmpty()) return
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val current = state.dockPackages.take(maxAllowed).toMutableList()
            for (pkg in packages) {
                if (pkg !in current && current.size < maxAllowed) {
                    current.add(pkg)
                }
            }
            state.copy(dockPackages = current)
        }
        persistCurrentState()
    }

    fun insertAppsToDock(packages: Collection<String>, targetIndex: Int) {
        if (packages.isEmpty()) return
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val current = state.dockPackages.take(maxAllowed).toMutableList()
            var insertAt = targetIndex.coerceIn(0, current.size)
            for (pkg in packages) {
                val existingIdx = current.indexOf(pkg)
                if (existingIdx >= 0) {
                    if (existingIdx < insertAt) insertAt = (insertAt - 1).coerceAtLeast(0)
                    current.removeAt(existingIdx)
                }
                if (current.size < maxAllowed) {
                    current.add(insertAt.coerceIn(0, current.size), pkg)
                    insertAt++
                }
            }
            state.copy(dockPackages = current)
        }
        persistCurrentState()
    }

    fun removeDockApp(packageName: String) {
        _uiState.update { state ->
            state.copy(dockPackages = state.dockPackages - packageName)
        }
        persistCurrentState()
    }

    fun moveDockApp(packageName: String, targetIndex: Int) {
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val list = state.dockPackages.take(maxAllowed).toMutableList()
            val fromIndex = list.indexOf(packageName)
            if (fromIndex < 0) return@update state
            val clampedTarget = targetIndex.coerceIn(0, list.lastIndex)
            if (fromIndex == clampedTarget) return@update state
            val item = list.removeAt(fromIndex)
            list.add(clampedTarget, item)
            state.copy(dockPackages = list)
        }
        persistCurrentState()
    }

    fun moveDockAppToHome(
        packageName: String,
        targetPage: Int,
        targetCol: Int,
        targetRow: Int
    ) {
        _uiState.update { state ->
            val withoutDock = state.copy(
                dockPackages = state.dockPackages.filterNot { it == packageName }
            )
            moveHomeAppsOnGridState(
                state = withoutDock,
                orderedPackages = listOf(packageName),
                targetPage = targetPage,
                targetCol = targetCol,
                targetRow = targetRow,
                sourcePage = -1,
                sourceCol = -1,
                sourceRow = -1
            )
        }
        persistCurrentState()
    }

    fun moveHomeAppToDock(
        packageName: String,
        targetDockIndex: Int
    ) {
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val currentDock = state.dockPackages.take(maxAllowed).toMutableList()
            val existingDockIdx = currentDock.indexOf(packageName)
            val oldPage = state.homeAppPages[packageName] ?: 0
            val oldPos = state.homeAppPositions[packageName]

            var displacedPkg: String? = null
            if (existingDockIdx >= 0) {
                currentDock.removeAt(existingDockIdx)
            } else if (currentDock.size >= maxAllowed && currentDock.isNotEmpty()) {
                val replaceAt = targetDockIndex.coerceIn(0, currentDock.lastIndex)
                displacedPkg = currentDock.removeAt(replaceAt)
            }

            val insertAt = targetDockIndex.coerceIn(0, currentDock.size)
            currentDock.add(insertAt, packageName)

            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                val rem = folder.packages.filterNot { it == packageName }
                if (rem.isEmpty()) null else folder.copy(packages = rem)
            }
            var nextPinned = state.pinnedPackages.filterNot { it == packageName }
            val nextPages = (state.homeAppPages - packageName).toMutableMap()
            val nextPositions = (state.homeAppPositions - packageName).toMutableMap()

            if (displacedPkg != null) {
                if (displacedPkg !in nextPinned) nextPinned = nextPinned + displacedPkg
                nextPages[displacedPkg] = oldPage
                if (oldPos != null) nextPositions[displacedPkg] = oldPos
            }

            state.copy(
                dockPackages = currentDock,
                pinnedPackages = nextPinned,
                homeAppPages = nextPages,
                homeAppPositions = nextPositions,
                homeFolders = updatedFolders
            )
        }
        persistCurrentState()
    }

    fun autoFillCommonDockApps() {
        _uiState.update { state ->
            val commonKeywords = listOf("phone", "dialer", "messages", "sms", "whatsapp", "chrome", "browser", "camera", "gmail", "mail", "maps", "spotify")
            val candidates = state.visibleApps.filter { app ->
                val haystack = "${app.packageName.lowercase()} ${app.label.lowercase()}"
                commonKeywords.any { haystack.contains(it) }
            }
            val filled = (candidates + state.visibleApps)
                .distinctBy { it.packageName }
                .take(state.maxDockApps)
                .map { it.packageName }
            state.copy(dockPackages = filled)
        }
        persistCurrentState()
    }

    fun movePinnedApp(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val list = state.pinnedPackages.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) {
                return@update state
            }
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            state.copy(pinnedPackages = list)
        }
        persistCurrentState()
    }

    fun setHomeFreeMode(enabled: Boolean) {
        _uiState.update { it.copy(homeFreeMode = enabled) }
        persistCurrentState()
    }

    fun setDrawerStyle(style: AppDrawerStyle) {
        val current = _uiState.value
        val shouldRestoreDefaultCategories = style.usesCategories && current.categories.isEmpty()
        val needsAutoSort = style == AppDrawerStyle.FOLDERS &&
            (shouldRestoreDefaultCategories || current.assignments.values.none { it != "other" })
        _uiState.update {
            it.copy(
                categories = if (shouldRestoreDefaultCategories) DefaultCategories.initial else it.categories,
                drawerStyle = style,
                useDrawerFolders = style == AppDrawerStyle.FOLDERS,
                expandedCategoryId = null
            )
        }
        if (needsAutoSort) {
            autoSortFolders()
        } else {
            persistCurrentState()
        }
    }

    fun setHomeAppPosition(packageName: String, xFraction: Float, yFraction: Float) {
        _uiState.update { state ->
            val updated = state.homeAppPositions.toMutableMap().apply {
                put(
                    packageName,
                    HomeAppPosition(
                        xFraction = xFraction.coerceIn(0f, 1f),
                        yFraction = yFraction.coerceIn(0f, 1f)
                    )
                )
            }
            state.copy(homeAppPositions = updated)
        }
        persistCurrentState()
    }

    fun unpinApps(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                val remaining = folder.packages.filterNot { it in packageNames }
                if (remaining.isEmpty()) null else folder.copy(packages = remaining)
            }
            state.copy(
                pinnedPackages = state.pinnedPackages.filterNot { it in packageNames },
                homeFolders = updatedFolders
            )
        }
        persistCurrentState()
    }

    fun createHomeFolderWithApps(
        name: String,
        pageIndex: Int,
        packageNames: Set<String>,
        xFraction: Float,
        yFraction: Float,
        style: HomeFolderStyle = HomeFolderStyle.TRADITIONAL
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || packageNames.isEmpty()) return
        val folder = HomeFolderItem(
            id = "hf_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            pageIndex = pageIndex.coerceAtLeast(0),
            packages = packageNames.toList(),
            xFraction = xFraction.coerceIn(0f, 1f),
            yFraction = yFraction.coerceIn(0f, 1f),
            style = style
        )
        _uiState.update { state ->
            val cleanedExisting = state.homeFolders.mapNotNull { existing ->
                val rem = existing.packages.filterNot { it in packageNames }
                if (rem.isEmpty()) null else existing.copy(packages = rem)
            }
            state.copy(
                homeFolders = cleanedExisting + folder,
                pinnedPackages = (state.pinnedPackages + packageNames.filter { it !in state.pinnedPackages })
            )
        }
        persistCurrentState()
    }

    fun moveAppsToHomeFolder(packageNames: Set<String>, folderId: String) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                when (folder.id) {
                    folderId -> {
                        val merged = (folder.packages + packageNames).distinct()
                        folder.copy(packages = merged)
                    }
                    else -> {
                        val rem = folder.packages.filterNot { it in packageNames }
                        if (rem.isEmpty()) null else folder.copy(packages = rem)
                    }
                }
            }
            state.copy(
                homeFolders = updatedFolders,
                pinnedPackages = (state.pinnedPackages + packageNames.filter { it !in state.pinnedPackages })
            )
        }
        persistCurrentState()
    }

    fun removeAppFromHomeFolder(folderId: String, packageName: String, pageIndex: Int, xFraction: Float, yFraction: Float) {
        _uiState.update { state ->
            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                if (folder.id == folderId) {
                    val rem = folder.packages.filterNot { it == packageName }
                    if (rem.isEmpty()) null else folder.copy(packages = rem)
                } else {
                    folder
                }
            }
            val updatedPages = state.homeAppPages.toMutableMap().apply { put(packageName, pageIndex) }
            val updatedPositions = state.homeAppPositions.toMutableMap().apply {
                put(packageName, HomeAppPosition(xFraction.coerceIn(0f, 1f), yFraction.coerceIn(0f, 1f)))
            }
            val nextPinned = if (packageName in state.pinnedPackages) state.pinnedPackages else state.pinnedPackages + packageName
            state.copy(
                homeFolders = updatedFolders,
                homeAppPages = updatedPages,
                homeAppPositions = updatedPositions,
                pinnedPackages = nextPinned
            )
        }
        persistCurrentState()
    }

    fun moveHomeFolderPosition(folderId: String, pageIndex: Int, xFraction: Float, yFraction: Float) {
        _uiState.update { state ->
            val clamped = pageIndex.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            val updated = state.homeFolders.map { folder ->
                if (folder.id == folderId) {
                    folder.copy(
                        pageIndex = clamped,
                        xFraction = xFraction.coerceIn(0f, 1f),
                        yFraction = yFraction.coerceIn(0f, 1f)
                    )
                } else {
                    folder
                }
            }
            state.copy(homeFolders = updated)
        }
        persistCurrentState()
    }

    fun reorderHomeFolderApps(folderId: String, packageName: String, targetIndex: Int) {
        _uiState.update { state ->
            val updated = state.homeFolders.map { folder ->
                if (folder.id == folderId) {
                    val list = folder.packages.toMutableList()
                    val fromIdx = list.indexOf(packageName)
                    if (fromIdx < 0) return@map folder
                    val clamped = targetIndex.coerceIn(0, list.lastIndex)
                    if (fromIdx == clamped) return@map folder
                    list.removeAt(fromIdx)
                    list.add(clamped, packageName)
                    folder.copy(packages = list)
                } else {
                    folder
                }
            }
            state.copy(homeFolders = updated)
        }
        persistCurrentState()
    }

    fun renameHomeFolder(folderId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                homeFolders = state.homeFolders.map { if (it.id == folderId) it.copy(name = clean) else it }
            )
        }
        persistCurrentState()
    }

    fun deleteHomeFolder(folderId: String) {
        _uiState.update { state ->
            val target = state.homeFolders.firstOrNull { it.id == folderId } ?: return@update state
            val updatedPages = state.homeAppPages.toMutableMap()
            target.packages.forEach { pkg -> updatedPages[pkg] = target.pageIndex }
            state.copy(
                homeFolders = state.homeFolders.filterNot { it.id == folderId },
                homeAppPages = updatedPages
            )
        }
        persistCurrentState()
    }

    fun moveHomeAppToPage(packageName: String, targetPage: Int) {
        moveHomeAppsToPage(setOf(packageName), targetPage)
    }

    fun moveHomeAppsToPage(packageNames: Set<String>, targetPage: Int) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val clamped = targetPage.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            val updatedPages = state.homeAppPages.toMutableMap().apply {
                packageNames.forEach { put(it, clamped) }
            }
            state.copy(homeAppPages = updatedPages)
        }
        persistCurrentState()
    }

    fun moveHomeAppsBatch(
        orderedPackages: List<String>,
        targetPage: Int,
        targetCol: Int,
        targetRow: Int,
        sourcePage: Int,
        sourceCol: Int,
        sourceRow: Int
    ) {
        if (orderedPackages.isEmpty()) return
        _uiState.update { state ->
            moveHomeAppsOnGridState(
                state = state,
                orderedPackages = orderedPackages,
                targetPage = targetPage,
                targetCol = targetCol,
                targetRow = targetRow,
                sourcePage = sourcePage,
                sourceCol = sourceCol,
                sourceRow = sourceRow
            )
        }
        persistCurrentState()
    }

    fun moveHomeWidgetToPage(appWidgetId: Int, targetPage: Int) {
        _uiState.update { state ->
            val widget = state.homeWidgets.firstOrNull { it.appWidgetId == appWidgetId } ?: return@update state
            val clamped = targetPage.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            moveHomeWidgetOnGridState(
                state = state,
                appWidgetId = appWidgetId,
                targetPage = clamped,
                targetCol = widget.col,
                targetRow = widget.row
            )
        }
        persistCurrentState()
    }

    fun moveHomeWidgetGrid(
        appWidgetId: Int,
        targetPage: Int,
        targetCol: Int,
        targetRow: Int,
        targetColSpan: Int? = null,
        targetRowSpan: Int? = null
    ) {
        _uiState.update { state ->
            moveHomeWidgetOnGridState(
                state = state,
                appWidgetId = appWidgetId,
                targetPage = targetPage,
                targetCol = targetCol,
                targetRow = targetRow,
                targetColSpan = targetColSpan,
                targetRowSpan = targetRowSpan
            )
        }
        persistCurrentState()
    }

    fun setFolderMatrixSize(size: Int) {
        _uiState.update { it.copy(folderMatrixSize = if (size == 3) 3 else 2) }
        persistCurrentState()
    }

    fun setHomeGridDimensions(cols: Int, rows: Int) {
        val safeCols = cols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
        val safeRows = rows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
        _uiState.update { state ->
            if (state.homeGridCols == safeCols && state.homeGridRows == safeRows) {
                state
            } else {
                state.copy(
                    homeGridCols = safeCols,
                    homeGridRows = safeRows
                )
            }
        }
        persistCurrentState()
    }

    fun setDrawerGridDimensions(cols: Int, rows: Int) {
        val safeCols = cols.coerceIn(2, 8)
        val safeRows = rows.coerceIn(2, 12)
        _uiState.update { state ->
            if (state.drawerGridCols == safeCols && state.drawerGridRows == safeRows) {
                state
            } else {
                state.copy(
                    drawerGridCols = safeCols,
                    drawerGridRows = safeRows
                )
            }
        }
        persistCurrentState()
    }

    fun setDockGridDimensions(cols: Int, rows: Int) {
        val safeCols = cols.coerceIn(1, 8)
        val safeRows = rows.coerceIn(1, 3)
        _uiState.update { state ->
            if (state.dockGridCols == safeCols && state.dockGridRows == safeRows) {
                state
            } else {
                state.copy(
                    dockGridCols = safeCols,
                    dockGridRows = safeRows
                )
            }
        }
        persistCurrentState()
    }

    fun setDockIconSizeDp(dp: Int) {
        _uiState.update { it.copy(dockIconSizeDp = LauncherInputValidator.clampIconSizeDp(dp)) }
        persistCurrentState()
    }

    fun setHomeIconSizeDp(dp: Int) {
        _uiState.update { it.copy(homeIconSizeDp = LauncherInputValidator.clampIconSizeDp(dp)) }
        persistCurrentState()
    }

    fun setDrawerIconSizeDp(dp: Int) {
        _uiState.update { it.copy(drawerIconSizeDp = LauncherInputValidator.clampIconSizeDp(dp)) }
        persistCurrentState()
    }

    fun setDockIconSizeSameAsHome(same: Boolean) {
        _uiState.update { it.copy(dockIconSizeSameAsHome = same) }
        persistCurrentState()
    }

    fun setDrawerIconSizeSameAsHome(same: Boolean) {
        _uiState.update { it.copy(drawerIconSizeSameAsHome = same) }
        persistCurrentState()
    }

    fun setShowHomeLabels(show: Boolean) {
        updateHomeLabelStyle { it.copy(showLabels = show) }
    }

    fun updateHomeLabelStyle(transform: (SectionLabelStyle) -> SectionLabelStyle) {
        _uiState.update { state ->
            state.copy(homeLabelStyle = LauncherInputValidator.clampLabelStyle(transform(state.homeLabelStyle)))
        }
        persistCurrentState()
    }

    fun setShowDockLabels(show: Boolean) {
        updateDockLabelStyle { it.copy(showLabels = show) }
    }

    fun updateDockLabelStyle(transform: (SectionLabelStyle) -> SectionLabelStyle) {
        _uiState.update { state ->
            state.copy(dockLabelStyle = LauncherInputValidator.clampLabelStyle(transform(state.dockLabelStyle)))
        }
        persistCurrentState()
    }

    fun setShowDrawerLabels(show: Boolean) {
        updateUnifiedDrawerLabelStyle { it.copy(showLabels = show) }
    }

    fun updateUnifiedDrawerLabelStyle(transform: (SectionLabelStyle) -> SectionLabelStyle) {
        _uiState.update { state ->
            val updated = LauncherInputValidator.clampLabelStyle(transform(state.drawerLabelStyle))
            state.copy(
                drawerLabelStyle = updated,
                horizontalLabelStyle = updated,
                verticalLabelStyle = updated,
                categoriesLabelStyle = updated,
                categoryAppsLabelStyle = updated,
                tabLabelStyle = updated
            )
        }
        persistCurrentState()
    }

    fun updateDrawerLabelStyle(
        style: AppDrawerStyle,
        transform: (SectionLabelStyle) -> SectionLabelStyle
    ) {
        _uiState.update { state ->
            val updatedStyle = LauncherInputValidator.clampLabelStyle(transform(state.labelStyleForDrawer(style)))
            when (style) {
                AppDrawerStyle.HORIZONTAL_GRID -> state.copy(
                    drawerLabelStyle = updatedStyle,
                    horizontalLabelStyle = updatedStyle
                )
                AppDrawerStyle.VERTICAL_GRID -> state.copy(
                    drawerLabelStyle = updatedStyle,
                    verticalLabelStyle = updatedStyle
                )
                AppDrawerStyle.FOLDERS -> state.copy(
                    drawerLabelStyle = updatedStyle,
                    categoriesLabelStyle = updatedStyle
                )
                AppDrawerStyle.TAB -> state.copy(
                    drawerLabelStyle = updatedStyle,
                    tabLabelStyle = updatedStyle
                )
            }
        }
        persistCurrentState()
    }

    fun setRecentAppsAlignBottom(alignBottom: Boolean) {
        _uiState.update { it.copy(recentAppsAlignBottom = alignBottom) }
        persistCurrentState()
    }

    fun setDrawerSearchAlignBottom(alignBottom: Boolean) {
        _uiState.update { it.copy(drawerSearchAlignBottom = alignBottom) }
        persistCurrentState()
    }

    fun setDrawerSearchShape(shape: DrawerSearchShape) {
        _uiState.update { it.copy(drawerSearchShape = shape) }
        persistCurrentState()
    }

    fun setDrawerSearchSizePercent(percent: Int) {
        _uiState.update {
            it.copy(drawerSearchSizePercent = LauncherInputValidator.clampDrawerSearchSizePercent(percent))
        }
        persistCurrentState()
    }

    fun setClosedFolderGridScale(scale: Int) {
        _uiState.update {
            it.copy(closedFolderGridScale = LauncherInputValidator.clampClosedFolderGridScale(scale))
        }
        persistCurrentState()
    }

    fun setOpenFolderOpacityPercent(percent: Int) {
        _uiState.update {
            it.copy(openFolderOpacityPercent = LauncherInputValidator.clampOpaquePercent(percent))
        }
        persistCurrentState()
    }

    fun setDrawerFoldersFirst(foldersFirst: Boolean) {
        _uiState.update { it.copy(drawerFoldersFirst = foldersFirst) }
        persistCurrentState()
    }

    fun toggleFolderMinimalMode(folderId: String) {
        if (folderId.isBlank()) return
        _uiState.update { state ->
            val next = if (folderId in state.folderMinimalModeIds) {
                state.folderMinimalModeIds - folderId
            } else {
                state.folderMinimalModeIds + folderId
            }
            state.copy(folderMinimalModeIds = next)
        }
        persistCurrentState()
    }

    fun setFolderMinimalTwoColumns(folderId: String, twoColumns: Boolean) {
        if (folderId.isBlank()) return
        _uiState.update { state ->
            val next = if (twoColumns) {
                state.folderMinimalTwoColumnIds + folderId
            } else {
                state.folderMinimalTwoColumnIds - folderId
            }
            state.copy(folderMinimalTwoColumnIds = next)
        }
        persistCurrentState()
    }

    fun setDockUseRecentAppsWhenEmpty(enabled: Boolean) {
        _uiState.update { it.copy(dockUseRecentAppsWhenEmpty = enabled) }
        persistCurrentState()
    }

    fun setMinimalUseRecentAppsWhenEmpty(enabled: Boolean) {
        _uiState.update { it.copy(minimalUseRecentAppsWhenEmpty = enabled) }
        persistCurrentState()
    }

    fun updateCategoryAppsLabelStyle(transform: (SectionLabelStyle) -> SectionLabelStyle) {
        _uiState.update { state ->
            state.copy(
                categoryAppsLabelStyle = LauncherInputValidator.clampLabelStyle(transform(state.categoryAppsLabelStyle))
            )
        }
        persistCurrentState()
    }

    fun setShowDock(show: Boolean) {
        _uiState.update { it.copy(showDock = show) }
        persistCurrentState()
    }

    fun setHorizontalPageIndicatorStyle(style: PageIndicatorStyle) {
        _uiState.update { it.copy(horizontalPageIndicatorStyle = style) }
        persistCurrentState()
    }

    fun setHorizontalLoopPages(loop: Boolean) {
        _uiState.update { it.copy(horizontalLoopPages = loop) }
        persistCurrentState()
    }

    fun setVerticalFastScrollbar(enabled: Boolean) {
        _uiState.update { it.copy(verticalFastScrollbar = enabled) }
        persistCurrentState()
    }

    fun setTabRailAlignment(alignment: TabRailAlignment) {
        _uiState.update { it.copy(tabRailAlignment = alignment) }
        persistCurrentState()
    }

    fun setTabRailCollapsible(collapsible: Boolean) {
        _uiState.update { it.copy(tabRailCollapsible = collapsible) }
        persistCurrentState()
    }

    fun setRememberLastOpenTab(remember: Boolean) {
        _uiState.update { state ->
            state.copy(
                rememberLastOpenTab = remember,
                lastOpenTabIndex = if (remember) state.lastOpenTabIndex else 0,
                lastOpenTabId = if (remember) state.lastOpenTabId else null
            )
        }
        persistCurrentState()
    }

    fun updateLastOpenTab(index: Int, categoryId: String?) {
        val safeIdx = index.coerceAtLeast(0)
        _uiState.update { state ->
            if (!state.rememberLastOpenTab) return@update state
            if (state.lastOpenTabIndex == safeIdx && state.lastOpenTabId == categoryId) {
                return@update state
            }
            state.copy(lastOpenTabIndex = safeIdx, lastOpenTabId = categoryId)
        }
        persistCurrentState()
    }

    fun toggleTabCategoryVisibility(categoryId: String) {
        _uiState.update { state ->
            val current = state.hiddenTabCategoryIds.toMutableSet()
            if (categoryId in current) {
                current.remove(categoryId)
            } else {
                current.add(categoryId)
            }
            state.copy(hiddenTabCategoryIds = current)
        }
        persistCurrentState()
    }

    fun setShowRecentApps(show: Boolean) {
        _uiState.update { it.copy(showRecentApps = show) }
        persistCurrentState()
    }

    fun setDrawerTransitionStyle(style: DrawerTransitionStyle) {
        _uiState.update { it.copy(drawerTransitionStyle = style) }
        persistCurrentState()
    }

    fun setGestureAction(slot: String, action: GestureAction) {
        _uiState.update { state ->
            when (slot) {
                "swipe_up" -> state.copy(swipeUpAction = action)
                "swipe_down" -> state.copy(swipeDownAction = action)
                "double_tap" -> state.copy(doubleTapAction = action)
                "long_press" -> state.copy(longPressAction = action)
                "pinch_in" -> state.copy(pinchInAction = action)
                "pinch_out" -> state.copy(pinchOutAction = action)
                "two_finger_swipe_up" -> state.copy(twoFingerSwipeUpAction = action)
                "two_finger_swipe_down" -> state.copy(twoFingerSwipeDownAction = action)
                else -> state
            }
        }
        persistCurrentState()
    }

    fun setGestureAppTarget(slot: String, packageName: String?) {
        _uiState.update { state ->
            val updated = state.gestureAppTargets.toMutableMap()
            if (packageName.isNullOrBlank()) {
                updated.remove(slot)
            } else {
                updated[slot] = packageName
            }
            state.copy(gestureAppTargets = updated)
        }
        persistCurrentState()
    }

    fun setHomeMode(mode: HomeMode) {
        _uiState.update { state ->
            state.copy(homeMode = mode)
        }
        if (mode == HomeMode.MINIMAL_TEXT) {
            refreshMinimalWeather(force = false)
        }
        persistCurrentState()
    }

    fun setMinimalTwoColumns(twoColumns: Boolean) {
        _uiState.update { it.copy(minimalTwoColumns = twoColumns) }
        persistCurrentState()
    }

    fun setMinimalColumns(columns: Int) {
        setMinimalTwoColumns(columns >= 2)
    }

    fun setMinimalHorizontalAlignFraction(fraction: Float) {
        val safe = LauncherInputValidator.clampAlignFraction(fraction, 0f)
        val bucket = when {
            safe < 0.33f -> MinimalHorizontalAlign.LEFT
            safe <= 0.67f -> MinimalHorizontalAlign.CENTER
            else -> MinimalHorizontalAlign.RIGHT
        }
        _uiState.update {
            it.copy(
                minimalHorizontalAlignFraction = safe,
                minimalHorizontalAlign = bucket
            )
        }
        persistCurrentState()
    }

    fun setMinimalVerticalAlignFraction(fraction: Float) {
        val safe = LauncherInputValidator.clampAlignFraction(fraction, 0f)
        _uiState.update {
            it.copy(
                minimalVerticalAlignFraction = safe,
                minimalAlignFromBottom = safe >= 0.7f
            )
        }
        persistCurrentState()
    }

    fun setMinimalClockHorizontalAlignFraction(fraction: Float) {
        val safe = LauncherInputValidator.clampAlignFraction(fraction, 0f)
        _uiState.update {
            it.copy(minimalClockHorizontalAlignFraction = safe)
        }
        persistCurrentState()
    }

    fun setMinimalClockVerticalAlignFraction(fraction: Float) {
        val safe = LauncherInputValidator.clampAlignFraction(fraction, 0f)
        _uiState.update {
            it.copy(minimalClockVerticalAlignFraction = safe)
        }
        persistCurrentState()
    }

    fun resetMinimalAppsAlignment() {
        _uiState.update {
            it.copy(
                minimalTwoColumns = false,
                minimalHorizontalAlign = MinimalHorizontalAlign.LEFT,
                minimalAlignFromBottom = false,
                minimalHorizontalAlignFraction = 0f,
                minimalVerticalAlignFraction = 0f
            )
        }
        persistCurrentState()
    }

    fun resetMinimalClockAlignment() {
        _uiState.update {
            it.copy(
                minimalClockHorizontalAlignFraction = 0f,
                minimalClockVerticalAlignFraction = 0f
            )
        }
        persistCurrentState()
    }

    fun resetMinimalLayoutAlignment() {
        _uiState.update {
            it.copy(
                minimalTwoColumns = false,
                minimalHorizontalAlign = MinimalHorizontalAlign.LEFT,
                minimalAlignFromBottom = false,
                minimalHorizontalAlignFraction = 0f,
                minimalVerticalAlignFraction = 0f,
                minimalClockHorizontalAlignFraction = 0f,
                minimalClockVerticalAlignFraction = 0f
            )
        }
        persistCurrentState()
    }

    fun setMinimalLabelSizeSp(sizeSp: Int) {
        _uiState.update { it.copy(minimalLabelSizeSp = LauncherInputValidator.clampMinimalLabelSizeSp(sizeSp)) }
        persistCurrentState()
    }

    fun setMinimalClockSizeSp(sizeSp: Int) {
        _uiState.update { it.copy(minimalClockSizeSp = LauncherInputValidator.clampMinimalClockSizeSp(sizeSp)) }
        persistCurrentState()
    }

    fun setMainHomePageIndex(pageIndex: Int) {
        _uiState.update { state ->
            val clamped = pageIndex.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            state.copy(mainHomePageIndex = clamped)
        }
        persistCurrentState()
    }

    fun toggleMinimalPinnedPackage(packageName: String) {
        if (!LauncherInputValidator.isSafePackageIdentifier(packageName)) return
        _uiState.update { state ->
            val current = state.minimalPinnedPackages.toMutableList()
            if (packageName in current) {
                current.removeAll { it == packageName }
            } else if (current.size < LauncherInputValidator.MAX_MINIMAL_PINNED_APPS) {
                current.add(packageName)
            }
            state.copy(minimalPinnedPackages = current)
        }
        persistCurrentState()
    }

    fun moveMinimalPinnedApp(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val list = state.minimalPinnedPackages.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) {
                return@update state
            }
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            state.copy(minimalPinnedPackages = list)
        }
        persistCurrentState()
    }

    fun setMinimalShowClock(show: Boolean) {
        _uiState.update { it.copy(minimalShowClock = show) }
        persistCurrentState()
    }

    fun setMinimalShowDate(show: Boolean) {
        _uiState.update { it.copy(minimalShowDate = show) }
        persistCurrentState()
    }

    fun setMinimalShowWeather(show: Boolean) {
        _uiState.update { it.copy(minimalShowWeather = show) }
        if (show) refreshMinimalWeather(force = false)
        persistCurrentState()
    }

    fun setMinimalHorizontalAlign(align: MinimalHorizontalAlign) {
        val f = when (align) {
            MinimalHorizontalAlign.LEFT -> 0f
            MinimalHorizontalAlign.CENTER -> 0.5f
            MinimalHorizontalAlign.RIGHT -> 1f
        }
        _uiState.update {
            it.copy(
                minimalHorizontalAlign = align,
                minimalHorizontalAlignFraction = f
            )
        }
        persistCurrentState()
    }

    fun setMinimalAlignFromBottom(fromBottom: Boolean) {
        _uiState.update {
            it.copy(
                minimalAlignFromBottom = fromBottom,
                minimalVerticalAlignFraction = if (fromBottom) 1f else 0f
            )
        }
        persistCurrentState()
    }

    fun setMinimalTextColorMode(mode: MinimalTextColorMode) {
        _uiState.update { it.copy(minimalTextColorMode = mode) }
        persistCurrentState()
    }

    fun setMinimalCustomTextColor(argb: Long) {
        val safeColor = LauncherInputValidator.sanitizeOpaqueColorArgb(argb, 0xFFFFFFFFL)
        _uiState.update {
            it.copy(
                minimalTextColorMode = MinimalTextColorMode.CUSTOM,
                minimalCustomTextColor = safeColor
            )
        }
        persistCurrentState()
    }

    fun refreshMinimalWeather(force: Boolean = true) {
        controllerScope.launch {
            val summary = MinimalWeatherProvider.refreshWeather(appContext, force = force)
            _uiState.update { it.copy(minimalWeatherText = summary.displayText) }
        }
    }

    fun setDrawerBackgroundFilter(filter: DrawerBackgroundFilter) {
        _uiState.update { it.copy(drawerBackgroundFilter = filter) }
        persistCurrentState()
    }

    fun setDrawerFilterIntensityPercent(percent: Int) {
        _uiState.update {
            it.copy(drawerFilterIntensityPercent = LauncherInputValidator.clampFilterIntensityPercent(percent))
        }
        persistCurrentState()
    }

    fun setDrawerFilterCustomColor(argb: Long) {
        _uiState.update {
            it.copy(drawerFilterCustomColor = LauncherInputValidator.sanitizeOpaqueColorArgb(argb, 0xFF141824L))
        }
        persistCurrentState()
    }

    fun setIconShape(shape: AppIconShape) {
        _uiState.update { it.copy(iconShape = shape) }
        persistCurrentState()
    }

    fun setWorkIconShape(shape: AppIconShape) {
        _uiState.update { it.copy(workIconShape = shape) }
        persistCurrentState()
    }

    fun setWorkIconShapeSameAsPersonal(sameAsPersonal: Boolean) {
        _uiState.update { it.copy(workIconShapeSameAsPersonal = sameAsPersonal) }
        persistCurrentState()
    }

    fun setCaffeineEnabled(enabled: Boolean) {
        CaffeineController.setEnabled(appContext, enabled)
        _uiState.update { it.copy(caffeineEnabled = enabled) }
    }

    fun setCaffeineTimeoutMinutes(minutes: Int) {
        CaffeineController.setTimeoutMinutes(appContext, minutes)
        _uiState.update { it.copy(caffeineTimeoutMinutes = CaffeineController.state.value.timeoutMinutes) }
    }

    fun setUseThemedIcons(enabled: Boolean) {
        _uiState.update { it.copy(useThemedIcons = enabled) }
        persistCurrentState()
    }

    fun setFontStyle(style: LauncherFontStyle) {
        _uiState.update { it.copy(fontStyle = style) }
        persistCurrentState()
    }

    fun setShowLayoutSwitchQuickSetting(show: Boolean) {
        _uiState.update { it.copy(showLayoutSwitchQuickSetting = show) }
        persistCurrentState()
    }

    fun setWorkProfileMode(mode: WorkProfileDisplayMode) {
        val asFolder = mode == WorkProfileDisplayMode.FOLDER
        _uiState.update { it.copy(workProfileMode = mode, workProfileInHvAsFolder = asFolder) }
        persistCurrentState()
    }

    fun setWorkProfileInHvAsFolder(asFolder: Boolean) {
        val mode = if (asFolder) WorkProfileDisplayMode.FOLDER else WorkProfileDisplayMode.TAB
        _uiState.update { it.copy(workProfileInHvAsFolder = asFolder, workProfileMode = mode) }
        persistCurrentState()
    }

    fun setWorkPlacementOrder(order: WorkPlacementOrder) {
        _uiState.update { it.copy(workPlacementOrder = order) }
        persistCurrentState()
    }

    fun confirmWorkAutoGroup() {
        _uiState.update { state ->
            state.copy(
                workAutoGroupStatus = "confirmed",
                workPreGroupAssignments = emptyMap()
            )
        }
        persistCurrentState()
    }

    fun revertWorkAutoGroup() {
        _uiState.update { state ->
            val updatedAssignments = state.assignments.toMutableMap()
            if (state.workPreGroupAssignments.isNotEmpty()) {
                state.workPreGroupAssignments.forEach { (pkg, prevCat) ->
                    if (prevCat == "__loose__") {
                        if (updatedAssignments[pkg] == "work") {
                            updatedAssignments.remove(pkg)
                        }
                    } else {
                        updatedAssignments[pkg] = prevCat
                    }
                }
            } else {
                val workPkgs = state.installedApps.filter { it.isWorkProfile }.map { it.packageName }.toSet()
                workPkgs.forEach { pkg ->
                    if (updatedAssignments[pkg] == "work") {
                        updatedAssignments.remove(pkg)
                    }
                }
            }
            val workAppsLeftInWork = updatedAssignments.values.any { it == "work" }
            val updatedCategories = if (workAppsLeftInWork) {
                state.categories
            } else {
                state.categories.filterNot { it.id == "work" }
            }
            pruneEmptyContainers(
                state.copy(
                    categories = updatedCategories,
                    assignments = updatedAssignments,
                    workAutoGroupStatus = "reverted",
                    workPreGroupAssignments = emptyMap()
                )
            )
        }
        persistCurrentState()
    }

    fun setHomeFolderStyle(folderId: String, style: HomeFolderStyle) {
        _uiState.update { state ->
            state.copy(
                homeFolders = state.homeFolders.map {
                    if (it.id == folderId) it.copy(style = style) else it
                }
            )
        }
        persistCurrentState()
    }

    fun createDrawerFolder(
        name: String,
        packages: Set<String> = emptySet(),
        insertAtTargetToken: String? = null
    ) {
        val clean = LauncherInputValidator.sanitizeName(name, "Folder")
        if (clean.isEmpty()) return
        val folder = DrawerFolderItem(
            id = "df_${UUID.randomUUID().toString().take(8)}",
            name = clean,
            packages = packages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.distinct()
        )
        _uiState.update { state ->
            val currentTokens = state.resolvedHvGridEntries(onlyWork = false)
                .map { it.token }
                .toMutableList()
            val cleanedExisting = state.drawerFolders.mapNotNull { existing ->
                val rem = existing.packages.filterNot { it in packages }
                if (rem.isEmpty()) null else existing.copy(packages = rem)
            }
            val folderToken = "folder:${folder.id}"
            val insertIdx = insertAtTargetToken?.let { currentTokens.indexOf(it) }?.takeIf { it >= 0 }
            val nextTokens = currentTokens.filterNot { tok ->
                tok == folderToken || packages.any { pkg -> tok == "app:$pkg" }
            }.toMutableList()
            if (insertIdx != null) {
                nextTokens.add(insertIdx.coerceIn(0, nextTokens.size), folderToken)
            } else {
                nextTokens.add(folderToken)
            }
            state.copy(
                drawerFolders = cleanedExisting + folder,
                hvDrawerOrder = nextTokens
            )
        }
        persistCurrentState()
    }

    fun renameDrawerFolder(folderId: String, newName: String) {
        val clean = LauncherInputValidator.sanitizeName(newName)
        if (clean.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                drawerFolders = state.drawerFolders.map {
                    if (it.id == folderId) it.copy(name = clean) else it
                }
            )
        }
        persistCurrentState()
    }

    fun deleteDrawerFolder(folderId: String) {
        _uiState.update { state ->
            state.copy(
                drawerFolders = state.drawerFolders.filterNot { it.id == folderId },
                hvDrawerOrder = state.hvDrawerOrder.filterNot { it == "folder:$folderId" }
            )
        }
        persistCurrentState()
    }

    fun setHvDrawerCustomOrder(orderedTokens: List<String>) {
        _uiState.update { it.copy(hvDrawerOrder = orderedTokens.distinct()) }
        persistCurrentState()
    }

    fun setCategoryCustomOrder(orderedIds: List<String>) {
        _uiState.update {
            it.copy(
                folderSortMode = FolderSortMode.CUSTOM,
                categoryOrder = orderedIds.distinct()
            )
        }
        persistCurrentState()
    }

    fun setTabCategoryCustomOrder(orderedIds: List<String>) {
        _uiState.update { it.copy(tabCategoryOrder = orderedIds.distinct()) }
        persistCurrentState()
    }

    fun reorderHvDrawerItem(token: String, targetIndex: Int) {
        _uiState.update { state ->
            val tokens = state.resolvedHvGridEntries(onlyWork = false)
                .map { it.token }
                .filterNot { it == "folder:__work_profile_folder__" }
                .toMutableList()
            val fromIdx = tokens.indexOf(token)
            if (fromIdx < 0) return@update state
            val clamped = targetIndex.coerceIn(0, tokens.lastIndex)
            if (fromIdx == clamped) return@update state
            tokens.removeAt(fromIdx)
            tokens.add(clamped, token)
            state.copy(hvDrawerOrder = tokens)
        }
        persistCurrentState()
    }

    fun reorderCategory(categoryId: String, targetIndex: Int) {
        _uiState.update { state ->
            val currentOrder = state.orderedCategoriesForFoldersMode().map { it.id }.toMutableList()
            val fromIdx = currentOrder.indexOf(categoryId)
            if (fromIdx < 0) return@update state
            val clamped = targetIndex.coerceIn(0, currentOrder.lastIndex)
            if (fromIdx == clamped) return@update state
            currentOrder.removeAt(fromIdx)
            currentOrder.add(clamped, categoryId)
            state.copy(
                folderSortMode = FolderSortMode.CUSTOM,
                categoryOrder = currentOrder
            )
        }
        persistCurrentState()
    }

    fun reorderTabCategory(categoryId: String, targetIndex: Int) {
        _uiState.update { state ->
            val currentOrder = state.tabCategoryGroups().map { it.category.id }.toMutableList()
            val fromIdx = currentOrder.indexOf(categoryId)
            if (fromIdx < 0) return@update state
            val clamped = targetIndex.coerceIn(0, currentOrder.lastIndex)
            if (fromIdx == clamped) return@update state
            currentOrder.removeAt(fromIdx)
            currentOrder.add(clamped, categoryId)
            state.copy(tabCategoryOrder = currentOrder)
        }
        persistCurrentState()
    }

    fun addAppsToDrawerFolder(folderId: String, packages: Set<String>) {
        if (packages.isEmpty()) return
        _uiState.update { state ->
            val nextFolders = state.drawerFolders.mapNotNull { folder ->
                if (folder.id == folderId) {
                    folder.copy(packages = (folder.packages + packages).distinct())
                } else {
                    val rem = folder.packages.filterNot { it in packages }
                    if (rem.isEmpty()) null else folder.copy(packages = rem)
                }
            }
            val nextOrder = state.hvDrawerOrder.filterNot { tok ->
                packages.any { pkg -> tok == "app:$pkg" }
            }
            state.copy(drawerFolders = nextFolders, hvDrawerOrder = nextOrder)
        }
        persistCurrentState()
    }

    fun removeAppFromDrawerFolder(folderId: String, packageName: String) {
        _uiState.update { state ->
            val updated = state.drawerFolders.mapNotNull { folder ->
                if (folder.id == folderId) {
                    val rem = folder.packages.filterNot { it == packageName }
                    if (rem.isEmpty()) null else folder.copy(packages = rem)
                } else {
                    folder
                }
            }
            state.copy(drawerFolders = updated)
        }
        persistCurrentState()
    }

    fun reorderDrawerFolderApps(folderId: String, packageName: String, targetIndex: Int) {
        _uiState.update { state ->
            val updated = state.drawerFolders.map { folder ->
                if (folder.id == folderId) {
                    val list = folder.packages.toMutableList()
                    val fromIdx = list.indexOf(packageName)
                    if (fromIdx < 0) return@map folder
                    val clamped = targetIndex.coerceIn(0, list.lastIndex)
                    if (fromIdx == clamped) return@map folder
                    list.removeAt(fromIdx)
                    list.add(clamped, packageName)
                    folder.copy(packages = list)
                } else {
                    folder
                }
            }
            state.copy(drawerFolders = updated)
        }
        persistCurrentState()
    }

    fun markChangelogSeen(versionCode: Int) {
        _uiState.update { it.copy(lastSeenChangelogVersionCode = versionCode) }
        persistCurrentState()
    }

    fun replaceWidgetPlaceholder(placeholderId: Int, realAppWidgetId: Int) {
        _uiState.update { state ->
            state.copy(
                homeWidgets = state.homeWidgets.map { widget ->
                    if (widget.appWidgetId == placeholderId) {
                        widget.copy(
                            appWidgetId = realAppWidgetId,
                            isPlaceholder = false,
                            placeholderLabel = ""
                        )
                    } else {
                        widget
                    }
                }
            )
        }
        persistCurrentState()
    }

    fun exportBackupToUri(uri: Uri, asZip: Boolean, versionCode: Int, onResult: (Result<Unit>) -> Unit) {
        val data = buildStateData(_uiState.value)
        controllerScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LauncherBackupManager.writeBackupToUri(appContext, uri, data, versionCode, asZip)
                }
            }
            onResult(result)
        }
    }

    fun importBackupFromUri(uri: Uri, onResult: (Result<Int>) -> Unit) {
        controllerScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LauncherBackupManager.readBackupFromUri(appContext, uri)
                }
            }
            result.onSuccess { imported ->
                val data = imported.stateData
                withContext(Dispatchers.IO) { storage.save(data) }
                _uiState.update { current ->
                    current.copy(
                        setupCompleted = data.setupCompleted,
                        categories = data.categories,
                        assignments = data.assignments,
                        pinnedPackages = data.pinnedPackages,
                        dockPackages = data.dockPackages,
                        hiddenPackages = data.hiddenPackages - appContext.packageName,
                        categoriesAlignBottom = data.categoriesAlignBottom,
                        tabsAlignBottom = data.tabsAlignBottom,
                        drawerTransparencyPercent = data.drawerTransparencyPercent,
                        folderTransparencyPercent = data.drawerTransparencyPercent,
                        folderSortMode = data.folderSortMode,
                        themeMode = data.themeMode,
                        drawerBackgroundMode = data.drawerBackgroundMode,
                        iconPackMode = data.iconPackMode,
                        iconPackTonePercent = data.iconPackTonePercent,
                        iconPackUseMaterialYou = data.iconPackUseMaterialYou,
                        thirdPartyIconPackPackage = data.thirdPartyIconPackPackage,
                        dockIconSizeDp = data.dockIconSizeDp,
                        homeIconSizeDp = data.homeIconSizeDp,
                        drawerIconSizeDp = data.drawerIconSizeDp,
                        dockIconSizeSameAsHome = data.dockIconSizeSameAsHome,
                        drawerIconSizeSameAsHome = data.drawerIconSizeSameAsHome,
                        dockLabelStyle = data.dockLabelStyle,
                        drawerLabelStyle = data.drawerLabelStyle,
                        homeLabelStyle = data.homeLabelStyle,
                        horizontalLabelStyle = data.horizontalLabelStyle,
                        verticalLabelStyle = data.verticalLabelStyle,
                        categoriesLabelStyle = data.categoriesLabelStyle,
                        categoryAppsLabelStyle = data.categoryAppsLabelStyle,
                        tabLabelStyle = data.tabLabelStyle,
                        showDock = data.showDock,
                        dockUseRecentAppsWhenEmpty = data.dockUseRecentAppsWhenEmpty,
                        showRecentApps = data.showRecentApps,
                        recentAppsAlignBottom = data.recentAppsAlignBottom,
                        recentAppPackages = data.recentAppPackages,
                        drawerSearchAlignBottom = data.drawerSearchAlignBottom,
                        drawerSearchShape = data.drawerSearchShape,
                        drawerSearchSizePercent = data.drawerSearchSizePercent,
                        drawerTransitionStyle = data.drawerTransitionStyle,
                        wallpaperId = data.wallpaperId,
                        swipeUpAction = data.swipeUpAction,
                        swipeDownAction = data.swipeDownAction,
                        doubleTapAction = data.doubleTapAction,
                        longPressAction = data.longPressAction,
                        pinchInAction = data.pinchInAction,
                        pinchOutAction = data.pinchOutAction,
                        twoFingerSwipeUpAction = data.twoFingerSwipeUpAction,
                        twoFingerSwipeDownAction = data.twoFingerSwipeDownAction,
                        gestureAppTargets = data.gestureAppTargets,
                        homePageCount = data.homePageCount,
                        homeAppPages = data.homeAppPages,
                        homeWidgets = data.homeWidgets,
                        freshStartClockWidgetInitialized = data.freshStartClockWidgetInitialized,
                        showHomeApps = data.showHomeApps,
                        useHomeSubgrid = data.useHomeSubgrid,
                        allowHomeOverlap = data.allowHomeOverlap,
                        autoAddNewAppsToHome = data.autoAddNewAppsToHome,
                        homeFreeMode = data.homeFreeMode,
                        homeAppPositions = data.homeAppPositions,
                        homeFolders = data.homeFolders,
                        homeGridCols = data.homeGridCols,
                        homeGridRows = data.homeGridRows,
                        drawerGridCols = data.drawerGridCols,
                        drawerGridRows = data.drawerGridRows,
                        dockGridCols = data.dockGridCols,
                        dockGridRows = data.dockGridRows,
                        drawerStyle = data.drawerStyle,
                        drawerFoldersFirst = data.drawerFoldersFirst,
                        closedFolderGridScale = data.closedFolderGridScale,
                        openFolderOpacityPercent = data.openFolderOpacityPercent,
                        folderMinimalModeIds = data.folderMinimalModeIds,
                        folderMinimalTwoColumnIds = data.folderMinimalTwoColumnIds,
                        useDrawerFolders = data.useDrawerFolders,
                        horizontalPageIndicatorStyle = data.horizontalPageIndicatorStyle,
                        horizontalLoopPages = data.horizontalLoopPages,
                        verticalFastScrollbar = data.verticalFastScrollbar,
                        tabRailAlignment = data.tabRailAlignment,
                        tabRailCollapsible = data.tabRailCollapsible,
                        rememberLastOpenTab = data.rememberLastOpenTab,
                        lastOpenTabIndex = data.lastOpenTabIndex,
                        lastOpenTabId = data.lastOpenTabId,
                        hiddenTabCategoryIds = data.hiddenTabCategoryIds,
                        homeMode = data.homeMode,
                        mainHomePageIndex = data.mainHomePageIndex,
                        minimalPinnedPackages = data.minimalPinnedPackages,
                        minimalUseRecentAppsWhenEmpty = data.minimalUseRecentAppsWhenEmpty,
                        minimalShowClock = data.minimalShowClock,
                        minimalShowDate = data.minimalShowDate,
                        minimalShowWeather = data.minimalShowWeather,
                        minimalClockSizeSp = data.minimalClockSizeSp,
                        minimalTwoColumns = data.minimalTwoColumns,
                        minimalHorizontalAlign = data.minimalHorizontalAlign,
                        minimalAlignFromBottom = data.minimalAlignFromBottom,
                        minimalHorizontalAlignFraction = data.minimalHorizontalAlignFraction,
                        minimalVerticalAlignFraction = data.minimalVerticalAlignFraction,
                        minimalClockHorizontalAlignFraction = data.minimalClockHorizontalAlignFraction,
                        minimalClockVerticalAlignFraction = data.minimalClockVerticalAlignFraction,
                        minimalLabelSizeSp = data.minimalLabelSizeSp,
                        minimalTextColorMode = data.minimalTextColorMode,
                        minimalCustomTextColor = data.minimalCustomTextColor,
                        drawerBackgroundFilter = data.drawerBackgroundFilter,
                        drawerFilterIntensityPercent = data.drawerFilterIntensityPercent,
                        drawerFilterCustomColor = data.drawerFilterCustomColor,
                        iconShape = data.iconShape,
                        workIconShape = data.workIconShape,
                        workIconShapeSameAsPersonal = data.workIconShapeSameAsPersonal,
                        useThemedIcons = data.useThemedIcons,
                        fontStyle = data.fontStyle,
                        showLayoutSwitchQuickSetting = data.showLayoutSwitchQuickSetting,
                        workProfileMode = data.workProfileMode,
                        workProfileInHvAsFolder = data.workProfileInHvAsFolder,
                        workPlacementOrder = data.workPlacementOrder,
                        workAutoGroupStatus = data.workAutoGroupStatus,
                        workPreGroupAssignments = data.workPreGroupAssignments,
                        drawerFolders = data.drawerFolders,
                        hvDrawerOrder = data.hvDrawerOrder,
                        categoryOrder = data.categoryOrder,
                        tabCategoryOrder = data.tabCategoryOrder,
                        categoryAppOrders = data.categoryAppOrders,
                        lastSeenChangelogVersionCode = data.lastSeenChangelogVersionCode
                    )
                }
                onResult(Result.success(imported.schemaVersion))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun previewHandoverFromUri(uri: Uri, onResult: (Result<LauncherHandoverImporter.ImportedLayoutPreview>) -> Unit) {
        val installed = _uiState.value.installedApps.map { it.packageName.substringBefore("#") }.toSet()
        controllerScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LauncherHandoverImporter.parseFromUri(appContext, uri, installed)
                }
            }
            onResult(result)
        }
    }

    fun applyHandoverPreview(preview: LauncherHandoverImporter.ImportedLayoutPreview) {
        _uiState.update { state ->
            val cols = preview.gridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
            val rows = preview.gridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
            val pinned = preview.homeApps.map { it.packageName }.distinct()
            val pages = preview.homeApps.associate { it.packageName to it.pageIndex }
            val positions = preview.homeApps.associate { item ->
                val x = (item.col.toFloat() / (cols - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                val y = (item.row.toFloat() / (rows - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                item.packageName to HomeAppPosition(xFraction = x, yFraction = y)
            }
            state.copy(
                setupCompleted = true,
                homePageCount = preview.pageCount.coerceAtLeast(1),
                homeGridCols = cols,
                homeGridRows = rows,
                pinnedPackages = pinned,
                homeAppPages = pages,
                homeAppPositions = positions,
                dockPackages = preview.dockPackages.take(state.maxDockApps),
                homeFolders = preview.folders,
                homeWidgets = preview.widgetPlaceholders
            )
        }
        persistCurrentState()
    }

    fun checkForUpdates(manual: Boolean = true) {
        val currentStatus = _uiState.value.updateStatus
        if (currentStatus is UpdateUiStatus.Checking || currentStatus is UpdateUiStatus.Downloading) {
            return
        }
        controllerScope.launch {
            if (manual) {
                _uiState.update { it.copy(updateStatus = UpdateUiStatus.Checking) }
            }
            val result = withContext(Dispatchers.IO) {
                updater.checkForUpdate(_uiState.value.currentVersionName)
            }
            _uiState.update { state ->
                val nextStatus = when (result) {
                    is UpdateCheckResult.UpToDate ->
                        if (manual) UpdateUiStatus.UpToDate else UpdateUiStatus.Idle
                    is UpdateCheckResult.UpdateAvailable ->
                        UpdateUiStatus.Available(result.version, result.downloadUrl, result.releaseNotes)
                    is UpdateCheckResult.Error ->
                        if (manual) UpdateUiStatus.Error(result.message) else UpdateUiStatus.Idle
                }
                state.copy(updateStatus = nextStatus)
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val available = _uiState.value.updateStatus as? UpdateUiStatus.Available ?: return
        val context = appContext

        if (!updater.canInstallPackages()) {
            _uiState.update { it.copy(updateStatus = UpdateUiStatus.NeedsInstallPermission) }
            context.startActivity(updater.createUnknownSourcesSettingsIntent())
            return
        }

        controllerScope.launch {
            _uiState.update { it.copy(updateStatus = UpdateUiStatus.Downloading(0)) }
            try {
                val apkFile = withContext(Dispatchers.IO) {
                    updater.downloadApk(available.downloadUrl) { progress ->
                        _uiState.update { it.copy(updateStatus = UpdateUiStatus.Downloading(progress)) }
                    }
                }
                _uiState.update { it.copy(updateStatus = available) }
                withContext(Dispatchers.Main) {
                    updater.installApkAutomatically(apkFile)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(updateStatus = UpdateUiStatus.Error(e.message ?: "Download failed"))
                }
            }
        }
    }

    fun completeSetup() {
        _uiState.update { state ->
            ensureFreshStartClockWidget(state.copy(setupCompleted = true))
        }
        persistCurrentState()
    }

    fun resetSetup() {
        _uiState.update { it.copy(setupCompleted = false) }
        persistCurrentState()
    }

    /**
     * Resets all launcher preferences, Home screen layouts, Dock, folders, gestures,
     * and hidden apps back to factory defaults.
     */
    fun resetToFactoryDefaults() {
        settingsScrollPositions.clear()
        _activeSettingsSubMenu.value = SettingsSubMenu.ROOT
        controllerScope.launch {
            withContext(Dispatchers.IO) {
                storage.clearAll()
            }
            _uiState.update {
                LauncherUiState(
                    isLoading = false,
                    setupCompleted = false,
                    categories = DefaultCategories.initial,
                    installedApps = it.installedApps,
                    installedIconPacks = it.installedIconPacks,
                    hiddenPackages = emptySet(),
                    currentVersionName = updater.currentVersionName(),
                    isDefaultLauncher = repository.isDefaultLauncher(),
                    defaultLauncherLabel = repository.getDefaultLauncherLabel()
                )
            }
            refreshApps()
        }
    }

    fun launchApp(app: InstalledApp) {
        val launched = repository.launchApp(app)
        if (launched && app.packageName != appContext.packageName) {
            _uiState.update { state ->
                val updatedRecents = (listOf(app.packageName) +
                    state.recentAppPackages.filterNot { it == app.packageName }).take(12)
                state.copy(recentAppPackages = updatedRecents)
            }
            persistCurrentState()
        }
    }

    fun openAppInfo(packageName: String) {
        repository.openAppInfo(packageName)
    }

    fun requestUninstall(packageName: String) {
        repository.requestUninstall(packageName)
    }

    fun createUninstallIntent(packageName: String): Intent = repository.createUninstallIntent(packageName)

    fun createSetDefaultLauncherIntent(): Intent = repository.createSetDefaultLauncherIntent()

    private fun buildStateData(s: LauncherUiState): LauncherStateData = LauncherStateData(
        setupCompleted = s.setupCompleted,
        categories = s.categories,
        assignments = s.assignments,
        pinnedPackages = s.pinnedPackages,
        dockPackages = s.dockPackages,
        hiddenPackages = s.hiddenPackages,
        categoriesAlignBottom = s.categoriesAlignBottom,
        tabsAlignBottom = s.tabsAlignBottom,
        folderMatrixSize = s.folderMatrixSize,
        drawerTransparencyPercent = s.drawerTransparencyPercent,
        folderTransparencyPercent = s.drawerTransparencyPercent,
        folderSortMode = s.folderSortMode,
        themeMode = s.themeMode,
        drawerBackgroundMode = s.drawerBackgroundMode,
        iconPackMode = s.iconPackMode,
        iconPackTonePercent = s.iconPackTonePercent,
        iconPackUseMaterialYou = s.iconPackUseMaterialYou,
        thirdPartyIconPackPackage = s.thirdPartyIconPackPackage,
        dockIconSizeDp = s.dockIconSizeDp,
        homeIconSizeDp = s.homeIconSizeDp,
        drawerIconSizeDp = s.drawerIconSizeDp,
        dockIconSizeSameAsHome = s.dockIconSizeSameAsHome,
        drawerIconSizeSameAsHome = s.drawerIconSizeSameAsHome,
        dockLabelStyle = s.dockLabelStyle,
        drawerLabelStyle = s.drawerLabelStyle,
        homeLabelStyle = s.homeLabelStyle,
        horizontalLabelStyle = s.horizontalLabelStyle,
        verticalLabelStyle = s.verticalLabelStyle,
        categoriesLabelStyle = s.categoriesLabelStyle,
        categoryAppsLabelStyle = s.categoryAppsLabelStyle,
        tabLabelStyle = s.tabLabelStyle,
        showDock = s.showDock,
        dockUseRecentAppsWhenEmpty = s.dockUseRecentAppsWhenEmpty,
        showRecentApps = s.showRecentApps,
        recentAppsAlignBottom = s.recentAppsAlignBottom,
        recentAppPackages = s.recentAppPackages,
        drawerSearchAlignBottom = s.drawerSearchAlignBottom,
        drawerSearchShape = s.drawerSearchShape,
        drawerSearchSizePercent = s.drawerSearchSizePercent,
        drawerTransitionStyle = s.drawerTransitionStyle,
        wallpaperId = s.wallpaperId,
        swipeUpAction = s.swipeUpAction,
        swipeDownAction = s.swipeDownAction,
        doubleTapAction = s.doubleTapAction,
        longPressAction = s.longPressAction,
        pinchInAction = s.pinchInAction,
        pinchOutAction = s.pinchOutAction,
        twoFingerSwipeUpAction = s.twoFingerSwipeUpAction,
        twoFingerSwipeDownAction = s.twoFingerSwipeDownAction,
        gestureAppTargets = s.gestureAppTargets,
        homePageCount = s.homePageCount,
        homeAppPages = s.homeAppPages,
        homeWidgets = s.homeWidgets,
        freshStartClockWidgetInitialized = s.freshStartClockWidgetInitialized,
        showHomeApps = s.showHomeApps,
        useHomeSubgrid = s.useHomeSubgrid,
        allowHomeOverlap = s.allowHomeOverlap,
        autoAddNewAppsToHome = s.autoAddNewAppsToHome,
        homeFreeMode = s.homeFreeMode,
        homeAppPositions = s.homeAppPositions,
        homeFolders = s.homeFolders,
        homeGridCols = s.homeGridCols,
        homeGridRows = s.homeGridRows,
        drawerGridCols = s.drawerGridCols,
        drawerGridRows = s.drawerGridRows,
        dockGridCols = s.dockGridCols,
        dockGridRows = s.dockGridRows,
        drawerStyle = s.drawerStyle,
        drawerFoldersFirst = s.drawerFoldersFirst,
        closedFolderGridScale = s.closedFolderGridScale,
        openFolderOpacityPercent = s.openFolderOpacityPercent,
        folderMinimalModeIds = s.folderMinimalModeIds,
        folderMinimalTwoColumnIds = s.folderMinimalTwoColumnIds,
        useDrawerFolders = s.drawerStyle == AppDrawerStyle.FOLDERS,
        horizontalPageIndicatorStyle = s.horizontalPageIndicatorStyle,
        horizontalLoopPages = s.horizontalLoopPages,
        verticalFastScrollbar = s.verticalFastScrollbar,
        tabRailAlignment = s.tabRailAlignment,
        tabRailCollapsible = s.tabRailCollapsible,
        rememberLastOpenTab = s.rememberLastOpenTab,
        lastOpenTabIndex = s.lastOpenTabIndex,
        lastOpenTabId = s.lastOpenTabId,
        hiddenTabCategoryIds = s.hiddenTabCategoryIds,
        homeMode = s.homeMode,
        mainHomePageIndex = s.mainHomePageIndex,
        minimalPinnedPackages = s.minimalPinnedPackages,
        minimalUseRecentAppsWhenEmpty = s.minimalUseRecentAppsWhenEmpty,
        minimalShowClock = s.minimalShowClock,
        minimalShowDate = s.minimalShowDate,
        minimalShowWeather = s.minimalShowWeather,
        minimalClockSizeSp = s.minimalClockSizeSp,
        minimalTwoColumns = s.minimalTwoColumns,
        minimalHorizontalAlign = s.minimalHorizontalAlign,
        minimalAlignFromBottom = s.minimalAlignFromBottom,
        minimalHorizontalAlignFraction = s.minimalHorizontalAlignFraction,
        minimalVerticalAlignFraction = s.minimalVerticalAlignFraction,
        minimalClockHorizontalAlignFraction = s.minimalClockHorizontalAlignFraction,
        minimalClockVerticalAlignFraction = s.minimalClockVerticalAlignFraction,
        minimalLabelSizeSp = s.minimalLabelSizeSp,
        minimalTextColorMode = s.minimalTextColorMode,
        minimalCustomTextColor = s.minimalCustomTextColor,
        drawerBackgroundFilter = s.drawerBackgroundFilter,
        drawerFilterIntensityPercent = s.drawerFilterIntensityPercent,
        drawerFilterCustomColor = s.drawerFilterCustomColor,
        iconShape = s.iconShape,
        workIconShape = s.workIconShape,
        workIconShapeSameAsPersonal = s.workIconShapeSameAsPersonal,
        useThemedIcons = s.useThemedIcons,
        fontStyle = s.fontStyle,
        showLayoutSwitchQuickSetting = s.showLayoutSwitchQuickSetting,
        workProfileMode = s.workProfileMode,
        workProfileInHvAsFolder = s.workProfileInHvAsFolder,
        workPlacementOrder = s.workPlacementOrder,
        workAutoGroupStatus = s.workAutoGroupStatus,
        workPreGroupAssignments = s.workPreGroupAssignments,
        drawerFolders = s.drawerFolders,
        hvDrawerOrder = s.hvDrawerOrder,
        categoryOrder = s.categoryOrder,
        tabCategoryOrder = s.tabCategoryOrder,
        categoryAppOrders = s.categoryAppOrders,
        lastSeenChangelogVersionCode = s.lastSeenChangelogVersionCode
    )

    private fun persistCurrentState() {
        val data = buildStateData(_uiState.value)
        controllerScope.launch(Dispatchers.IO) {
            storage.save(data)
        }
    }

    fun flushStateSyncAndClearCaches() {
        runBlocking(Dispatchers.IO) {
            storage.save(buildStateData(_uiState.value))
        }
        com.minimal.launcher.ui.components.clearAppIconCache()
    }

    companion object {
        @Volatile
        private var instance: LauncherController? = null

        fun getInstance(application: Application): LauncherController =
            instance ?: synchronized(this) {
                instance ?: LauncherController(application.applicationContext as Application)
                    .also { instance = it }
            }
    }
}
