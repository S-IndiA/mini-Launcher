package com.minimal.launcher.ui

import android.content.pm.ApplicationInfo
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerFolderItem
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherFontStyle
import com.minimal.launcher.data.LauncherThemeMode
import com.minimal.launcher.data.MinimalHorizontalAlign
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.data.WorkPlacementOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherUiStateTest {

    private val bankApp = InstalledApp("com.chase.sig.android", "Main", "Chase", ApplicationInfo.CATEGORY_UNDEFINED, false)
    private val shopApp = InstalledApp("in.amazon.mShop.android.shopping", "Main", "Amazon", ApplicationInfo.CATEGORY_UNDEFINED, false)
    private val hiddenBloat = InstalledApp("com.vendor.bloat", "Main", "Bloat", ApplicationInfo.CATEGORY_UNDEFINED, true)
    private val newApp = InstalledApp("com.example.newapp", "Main", "NewApp", ApplicationInfo.CATEGORY_PRODUCTIVITY, false)

    private val baseState = LauncherUiState(
        isLoading = false,
        setupCompleted = true,
        categories = DefaultCategories.initial,
        installedApps = listOf(bankApp, shopApp, hiddenBloat, newApp),
        assignments = mapOf(
            bankApp.packageName to "banking",
            shopApp.packageName to "shopping",
            hiddenBloat.packageName to "utilities"
        ),
        pinnedPackages = listOf(shopApp.packageName, bankApp.packageName, hiddenBloat.packageName, "com.uninstalled.app"),
        hiddenPackages = setOf(hiddenBloat.packageName)
    )

    @Test
    fun `visibleApps excludes hidden packages`() {
        assertEquals(
            listOf(shopApp, bankApp, newApp),
            baseState.visibleApps
        )
    }

    @Test
    fun `uncategorizedApps includes unassigned and orphaned apps`() {
        val stateWithDeletedCategory = baseState.copy(
            categories = listOf(AppCategory("banking", "Banking")),
            assignments = mapOf(
                bankApp.packageName to "banking",
                shopApp.packageName to "shopping"
            )
        )
        assertEquals(
            listOf(shopApp, newApp),
            stateWithDeletedCategory.uncategorizedApps
        )
    }

    @Test
    fun `pinnedApps preserves pin order and filters hidden or uninstalled apps`() {
        assertEquals(
            listOf(shopApp, bankApp),
            baseState.pinnedApps
        )
    }

    @Test
    fun `appsForCategory returns only visible apps in that category`() {
        assertEquals(listOf(bankApp), baseState.appsForCategory("banking"))
        assertEquals(emptyList<InstalledApp>(), baseState.appsForCategory("utilities"))
    }

    @Test
    fun `suggestCategoryFor returns matching category or null if removed`() {
        assertEquals("productivity", baseState.suggestCategoryFor(newApp)?.id)

        val withoutProductivity = baseState.copy(
            categories = baseState.categories.filterNot { it.id == "productivity" }
        )
        assertNull(withoutProductivity.suggestCategoryFor(newApp))
    }

    @Test
    fun `moveHomeAppsOnGridState moves multiple apps together cleanly across pages`() {
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            pinnedPackages = listOf("pkg.a", "pkg.b", "pkg.c", "pkg.d"),
            homePageCount = 2,
            homeAppPositions = mapOf(
                "pkg.a" to HomeAppPosition(gridColToFraction(0), gridRowToFraction(0)),
                "pkg.b" to HomeAppPosition(gridColToFraction(1), gridRowToFraction(0)),
                "pkg.c" to HomeAppPosition(gridColToFraction(2), gridRowToFraction(0)),
                "pkg.d" to HomeAppPosition(gridColToFraction(2), gridRowToFraction(1))
            ),
            homeAppPages = mapOf("pkg.d" to 1)
        )

        val updated = moveHomeAppsOnGridState(
            state = state,
            orderedPackages = listOf("pkg.a", "pkg.b", "pkg.c"),
            targetPage = 1,
            targetCol = 2,
            targetRow = 1,
            sourcePage = 0,
            sourceCol = 0,
            sourceRow = 0
        )

        assertEquals(1, updated.homeAppPages["pkg.a"])
        assertEquals(1, updated.homeAppPages["pkg.b"])
        assertEquals(1, updated.homeAppPages["pkg.c"])
        assertEquals(1, updated.homeAppPages["pkg.d"])

        // Lead app lands at drop cell (2, 1), siblings fill consecutive free slots, pkg.d nudges without collision.
        val posA = updated.homeAppPositions["pkg.a"]!!
        val posB = updated.homeAppPositions["pkg.b"]!!
        val posC = updated.homeAppPositions["pkg.c"]!!
        val posD = updated.homeAppPositions["pkg.d"]!!
        val cells = setOf(
            fractionToGridCol(posA.xFraction) to fractionToGridRow(posA.yFraction),
            fractionToGridCol(posB.xFraction) to fractionToGridRow(posB.yFraction),
            fractionToGridCol(posC.xFraction) to fractionToGridRow(posC.yFraction),
            fractionToGridCol(posD.xFraction) to fractionToGridRow(posD.yFraction)
        )
        assertEquals(2 to 1, fractionToGridCol(posA.xFraction) to fractionToGridRow(posA.yFraction))
        assertEquals(4, cells.size)
    }

    @Test
    fun `moveHomeAppsOnGridState detaches moved folder apps and overflows full pages`() {
        val fullPageApps = (0 until 27).map { "pkg.full.$it" }
        val positions = fullPageApps.mapIndexed { idx, pkg ->
            pkg to HomeAppPosition(
                gridColToFraction(idx % HOME_GRID_COLS),
                gridRowToFraction(idx / HOME_GRID_COLS)
            )
        }.toMap()
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            pinnedPackages = fullPageApps + listOf("pkg.x", "pkg.y"),
            homeFolders = listOf(
                HomeFolderItem(id = "f1", name = "Folder", pageIndex = 0, packages = listOf("pkg.x", "pkg.y"))
            ),
            homeAppPositions = positions,
            homePageCount = 1
        )

        val updated = moveHomeAppsOnGridState(
            state = state,
            orderedPackages = listOf("pkg.x", "pkg.y"),
            targetPage = 0,
            targetCol = 3,
            targetRow = 6,
            sourcePage = 0,
            sourceCol = 0,
            sourceRow = 0
        )

        assertTrue(updated.homeFolders.isEmpty())
        assertEquals(2, updated.homePageCount)
        assertEquals(1, updated.homeAppPages["pkg.y"])
    }

    @Test
    fun `widget grid placement avoids apps and resizes cleanly`() {
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            pinnedPackages = listOf("pkg.a", "pkg.b"),
            homeAppPositions = mapOf(
                "pkg.a" to HomeAppPosition(gridColToFraction(0), gridRowToFraction(0)),
                "pkg.b" to HomeAppPosition(gridColToFraction(1), gridRowToFraction(2))
            ),
            allowHomeOverlap = false
        )

        val withWidget = addHomeWidgetToGridState(
            state = state,
            appWidgetId = 42,
            pageIndex = 0,
            colSpan = 2,
            rowSpan = 2
        )
        val widget = withWidget.homeWidgets.single()
        val wCells = widgetCellsFor(widget)
        assertFalse((0 to 0) in wCells)

        val resized = moveHomeWidgetOnGridState(
            state = withWidget,
            appWidgetId = 42,
            targetPage = 0,
            targetCol = 0,
            targetRow = 0,
            targetColSpan = 3,
            targetRowSpan = 2
        )
        val resizedWidget = resized.homeWidgets.single()
        assertEquals(0, resizedWidget.col)
        assertEquals(0, resizedWidget.row)
        assertEquals(3, resizedWidget.colSpan)
        assertEquals(2, resizedWidget.rowSpan)

        // pkg.a was pushed out of (0,0) so it does not sit under the resized widget.
        val posA = resized.homeAppPositions["pkg.a"]!!
        val cellA = fractionToGridCol(posA.xFraction) to fractionToGridRow(posA.yFraction)
        assertFalse(cellA in widgetCellsFor(resizedWidget))
    }

    @Test
    fun `findBottomRightFirstFreeCell scans from bottom-right to top-left`() {
        assertEquals(3 to 6, findBottomRightFirstFreeCell(emptySet()))
        assertEquals(2 to 6, findBottomRightFirstFreeCell(setOf(3 to 6)))
        assertEquals(
            3 to 5,
            findBottomRightFirstFreeCell(setOf(0 to 6, 1 to 6, 2 to 6, 3 to 6))
        )
        val allOccupied = (0 until HOME_GRID_ROWS).flatMap { r ->
            (0 until HOME_GRID_COLS).map { c -> c to r }
        }.toSet()
        assertNull(findBottomRightFirstFreeCell(allOccupied))
    }

    @Test
    fun `addAppsBottomRightToTopLeftState respects widgets and preserves existing user positions`() {
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            pinnedPackages = listOf("pkg.custom"),
            homeAppPositions = mapOf(
                "pkg.custom" to HomeAppPosition(gridColToFraction(1), gridRowToFraction(1))
            ),
            homeWidgets = listOf(
                HomeWidgetItem(appWidgetId = 7, pageIndex = 0, col = 2, row = 6, colSpan = 2, rowSpan = 1)
            ),
            allowHomeOverlap = false
        )

        val updated = addAppsBottomRightToTopLeftState(
            state = state,
            packageNames = listOf("pkg.one", "pkg.two", "pkg.three")
        )

        val customPos = updated.homeAppPositions["pkg.custom"]!!
        assertEquals(1 to 1, fractionToGridCol(customPos.xFraction) to fractionToGridRow(customPos.yFraction))

        val onePos = updated.homeAppPositions["pkg.one"]!!
        val twoPos = updated.homeAppPositions["pkg.two"]!!
        val threePos = updated.homeAppPositions["pkg.three"]!!
        assertEquals(1 to 6, fractionToGridCol(onePos.xFraction) to fractionToGridRow(onePos.yFraction))
        assertEquals(0 to 6, fractionToGridCol(twoPos.xFraction) to fractionToGridRow(twoPos.yFraction))
        assertEquals(3 to 5, fractionToGridCol(threePos.xFraction) to fractionToGridRow(threePos.yFraction))
    }

    @Test
    fun `addAppsBottomRightToTopLeftState overflows onto next page cleanly`() {
        val fullApps = (0 until 28).map { "pkg.full.$it" }
        val positions = fullApps.mapIndexed { idx, pkg ->
            pkg to HomeAppPosition(
                gridColToFraction(idx % HOME_GRID_COLS),
                gridRowToFraction(idx / HOME_GRID_COLS)
            )
        }.toMap()
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            pinnedPackages = fullApps,
            homeAppPositions = positions,
            homePageCount = 1
        )

        val updated = addAppsBottomRightToTopLeftState(
            state = state,
            packageNames = listOf("pkg.overflow")
        )

        assertEquals(2, updated.homePageCount)
        assertEquals(1, updated.homeAppPages["pkg.overflow"])
        val overflowPos = updated.homeAppPositions["pkg.overflow"]!!
        assertEquals(3 to 6, fractionToGridCol(overflowPos.xFraction) to fractionToGridRow(overflowPos.yFraction))
    }

    @Test
    fun `AppDrawerStyle fromId maps all four styles and falls back to VERTICAL_GRID`() {
        assertEquals(AppDrawerStyle.HORIZONTAL_GRID, AppDrawerStyle.fromId("horizontal_grid"))
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId("vertical_grid"))
        assertEquals(AppDrawerStyle.FOLDERS, AppDrawerStyle.fromId("folders"))
        assertEquals(AppDrawerStyle.TAB, AppDrawerStyle.fromId("tab"))
        assertEquals(AppDrawerStyle.HORIZONTAL_GRID, AppDrawerStyle.fromId("pages"))
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId("scroll"))
        assertEquals(AppDrawerStyle.TAB, AppDrawerStyle.fromId("tabs"))
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId("minimal"))
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId(null))
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId("unknown"))
    }

    @Test
    fun `tabCategoryGroups classifies apps automatically with Other fallback and honors overrides`() {
        val mysteryApp = InstalledApp("com.mystery.widget", "Main", "Mystery", ApplicationInfo.CATEGORY_UNDEFINED, false)
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            categories = DefaultCategories.initial,
            installedApps = listOf(bankApp, shopApp, newApp, mysteryApp, hiddenBloat),
            assignments = mapOf(shopApp.packageName to "banking"),
            hiddenPackages = setOf(hiddenBloat.packageName),
            folderSortMode = FolderSortMode.MOST_APPS
        )

        val groups = state.tabCategoryGroups()
        assertEquals(listOf("banking", "productivity", "other"), groups.map { it.category.id })
        assertEquals(listOf(shopApp, bankApp), groups[0].apps)
        assertEquals(listOf(newApp), groups[1].apps)
        assertEquals(listOf(mysteryApp), groups[2].apps)
    }

    @Test
    fun `custom home grid dimensions place apps bottom-right and clamp widgets cleanly`() {
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            homeGridCols = 6,
            homeGridRows = 7
        )

        val added = addAppsBottomRightToTopLeftState(
            state = state,
            packageNames = listOf("pkg.first", "pkg.second")
        )
        val firstPos = added.homeAppPositions["pkg.first"]!!
        val secondPos = added.homeAppPositions["pkg.second"]!!
        assertEquals(5 to 6, fractionToGridCol(firstPos.xFraction, 6) to fractionToGridRow(firstPos.yFraction, 7))
        assertEquals(4 to 6, fractionToGridCol(secondPos.xFraction, 6) to fractionToGridRow(secondPos.yFraction, 7))

        val oversizedWidget = HomeWidgetItem(appWidgetId = 9, pageIndex = 0, col = 5, row = 6, colSpan = 4, rowSpan = 3)
        val clamped = oversizedWidget.clampedForGrid(cols = 3, rows = 4)
        assertEquals(2, clamped.col)
        assertEquals(3, clamped.row)
        assertEquals(1, clamped.colSpan)
        assertEquals(1, clamped.rowSpan)
    }

    @Test
    fun `dock grid dimensions control maxDockApps and preserve dockPackages safely`() {
        val extraApp1 = InstalledApp("com.app.one", "Main", "One", ApplicationInfo.CATEGORY_UNDEFINED, false)
        val extraApp2 = InstalledApp("com.app.two", "Main", "Two", ApplicationInfo.CATEGORY_UNDEFINED, false)
        val pkgs = listOf(
            bankApp.packageName,
            shopApp.packageName,
            newApp.packageName,
            extraApp1.packageName,
            extraApp2.packageName
        )
        val state = LauncherUiState(
            isLoading = false,
            setupCompleted = true,
            installedApps = listOf(bankApp, shopApp, newApp, extraApp1, extraApp2),
            dockPackages = pkgs,
            dockGridRows = 2,
            dockGridCols = 4
        )
        assertEquals(8, state.maxDockApps)
        assertEquals(5, state.dockApps.size)

        val compactDock = state.copy(dockGridRows = 1, dockGridCols = 3)
        assertEquals(3, compactDock.maxDockApps)
        assertEquals(listOf(bankApp, shopApp, newApp), compactDock.dockApps)
        assertEquals(5, compactDock.dockPackages.size)

        val widenedHome = addAppsBottomRightToTopLeftState(
            state = state.copy(homeGridCols = 8, homeGridRows = 10, homeAppPositions = emptyMap()),
            packageNames = listOf(bankApp.packageName)
        )
        val pos = widenedHome.homeAppPositions[bankApp.packageName]!!
        assertEquals(7 to 9, fractionToGridCol(pos.xFraction, 8) to fractionToGridRow(pos.yFraction, 10))
    }

    @Test
    fun `SettingsSubMenu fromId restores tracked submenu and defaults safely to ROOT`() {
        SettingsSubMenu.entries.forEach { menu ->
            assertEquals(menu, SettingsSubMenu.fromId(menu.id))
        }
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.fromId(null))
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.fromId("unknown_section"))
        assertEquals(SettingsSubMenu.LAYOUTS, SettingsSubMenu.fromId("app_drawer"))
        assertEquals(SettingsSubMenu.PERSONALIZE, SettingsSubMenu.fromId("appearance"))
        assertEquals(SettingsSubMenu.LOOK_AND_FEEL, SettingsSubMenu.fromId("icon_pack"))
        assertEquals(SettingsSubMenu.SYSTEM_UPDATES, SettingsSubMenu.fromId("gestures_system"))

        assertEquals(SettingsSubMenu.PERSONALIZE, SettingsSubMenu.WALLPAPER.parentMenu())
        assertEquals(SettingsSubMenu.PERSONALIZE, SettingsSubMenu.LOOK_AND_FEEL.parentMenu())
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.MISCELLANEOUS.parentMenu())
        assertEquals(SettingsSubMenu.HOME_SCREEN, SettingsSubMenu.DOCK.parentMenu())
        assertEquals(SettingsSubMenu.HOME_SCREEN, SettingsSubMenu.MINIMAL_APPS.parentMenu())
        assertEquals(SettingsSubMenu.LAYOUTS, SettingsSubMenu.CATEGORY_ORDER.parentMenu())
        assertEquals(SettingsSubMenu.LAYOUTS, SettingsSubMenu.CATEGORIES.parentMenu())
        assertEquals(SettingsSubMenu.LAYOUTS, SettingsSubMenu.HIDDEN_APPS.parentMenu())
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.GESTURES.parentMenu())
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.PERSONALIZE.parentMenu())
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.LAYOUTS.parentMenu())
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.HOME_SCREEN.parentMenu())
        assertEquals(SettingsSubMenu.ROOT, SettingsSubMenu.SYSTEM_UPDATES.parentMenu())
        assertEquals(SettingsSubMenu.DOCK, SettingsSubMenu.DOCK_APPS.parentMenu())
        assertEquals(SettingsSubMenu.CATEGORIES, SettingsSubMenu.CATEGORY_APPS.parentMenu())
        assertEquals(SettingsSubMenu.GESTURES, SettingsSubMenu.GESTURE_ACTION.parentMenu())
        assertNull(SettingsSubMenu.ROOT.parentMenu())
    }

    @Test
    fun `LauncherThemeMode fromId maps system dark light scheduled and falls back to DARK`() {
        assertEquals(LauncherThemeMode.SYSTEM, LauncherThemeMode.fromId("system"))
        assertEquals(LauncherThemeMode.DARK, LauncherThemeMode.fromId("dark"))
        assertEquals(LauncherThemeMode.LIGHT, LauncherThemeMode.fromId("light"))
        assertEquals(LauncherThemeMode.SCHEDULED, LauncherThemeMode.fromId("scheduled"))
        assertEquals(LauncherThemeMode.DARK, LauncherThemeMode.fromId(null))
        assertEquals(LauncherThemeMode.DARK, LauncherThemeMode.fromId("unknown"))
        assertEquals("Folders", AppDrawerStyle.FOLDERS.title)
        assertEquals("Personalization", SettingsSubMenu.PERSONALIZE.title)
    }

    @Test
    fun `global defaults 4x7 4x1 Dock enabled and Same as Home sync behave consistently`() {
        val defaultState = LauncherUiState()
        assertTrue(defaultState.showDock)
        assertEquals(4, defaultState.homeGridCols)
        assertEquals(7, defaultState.homeGridRows)
        assertEquals(4, defaultState.drawerGridCols)
        assertEquals(7, defaultState.drawerGridRows)
        assertEquals(4, defaultState.dockGridCols)
        assertEquals(1, defaultState.dockGridRows)
        assertEquals(78, defaultState.openFolderOpacityPercent)
        assertEquals(1, defaultState.closedFolderGridScale)
        assertEquals(54, defaultState.minimalClockSizeSp)
        assertEquals(60, defaultState.homeIconSizeDp)
        assertEquals(60, defaultState.dockIconSizeDp)
        assertEquals(60, defaultState.drawerIconSizeDp)
        assertEquals(60, defaultState.effectiveDockIconSizeDp)
        assertEquals(60, defaultState.effectiveDrawerIconSizeDp)

        val syncedState = defaultState.copy(
            homeIconSizeDp = 72,
            dockIconSizeDp = 44,
            drawerIconSizeDp = 48,
            dockIconSizeSameAsHome = true,
            drawerIconSizeSameAsHome = true
        )
        assertEquals(72, syncedState.effectiveDockIconSizeDp)
        assertEquals(72, syncedState.effectiveDrawerIconSizeDp)
    }

    @Test
    fun `searchableApps keeps hidden apps searchable while isolating quiet work profile`() {
        val workApp = InstalledApp("com.corp.mail#work_10", "Main", "Corp Mail", ApplicationInfo.CATEGORY_UNDEFINED, false, isWorkProfile = true)
        val quietState = baseState.copy(
            installedApps = baseState.installedApps + workApp,
            workProfileQuiet = true
        )
        assertFalse(quietState.visibleApps.any { it.packageName == hiddenBloat.packageName })
        assertTrue(quietState.searchableApps.any { it.packageName == hiddenBloat.packageName })
        assertFalse(quietState.searchableApps.any { it.packageName == workApp.packageName })

        val activeWorkState = quietState.copy(workProfileQuiet = false)
        assertTrue(activeWorkState.searchableApps.any { it.packageName == workApp.packageName })
    }

    @Test
    fun `recentApps honors toggle order and excludes hidden or quiet work apps`() {
        val workApp = InstalledApp("com.corp.mail#work_10", "Main", "Corp Mail", ApplicationInfo.CATEGORY_UNDEFINED, false, isWorkProfile = true)
        val state = baseState.copy(
            installedApps = baseState.installedApps + workApp,
            recentAppPackages = listOf(hiddenBloat.packageName, newApp.packageName, workApp.packageName, bankApp.packageName),
            showRecentApps = true,
            workProfileQuiet = false
        )
        assertEquals(listOf(newApp, workApp, bankApp), state.recentApps)
        assertEquals(emptyList<InstalledApp>(), state.copy(showRecentApps = false).recentApps)
        assertEquals(listOf(newApp, bankApp), state.copy(workProfileQuiet = true).recentApps)
    }

    @Test
    fun `resolvedHvGridEntries interleaves compact folders handles WorkPlacementOrder and drawerFoldersFirst`() {
        val workApp = InstalledApp("com.corp.mail#work_10", "Main", "Corp Mail", ApplicationInfo.CATEGORY_UNDEFINED, false, isWorkProfile = true)
        val folder = DrawerFolderItem(id = "df_tools", name = "Tools", packages = listOf(bankApp.packageName))
        val state = baseState.copy(
            installedApps = listOf(bankApp, shopApp, newApp, workApp),
            drawerFolders = listOf(folder),
            hvDrawerOrder = listOf("app:${newApp.packageName}", "folder:df_tools", "app:${shopApp.packageName}"),
            workProfileInHvAsFolder = true,
            workPlacementOrder = WorkPlacementOrder.FIRST
        )
        val entries = state.resolvedHvGridEntries(onlyWork = false)
        assertTrue(entries.first() is HvSlotItem.Folder)
        assertEquals("__work_profile_folder__", (entries.first() as HvSlotItem.Folder).folder.id)
        assertEquals(
            listOf(
                "folder:__work_profile_folder__",
                "app:${newApp.packageName}",
                "folder:df_tools",
                "app:${shopApp.packageName}"
            ),
            entries.map { it.token }
        )

        val workLastEntries = state.copy(workPlacementOrder = WorkPlacementOrder.LAST).resolvedHvGridEntries(onlyWork = false)
        assertEquals("folder:__work_profile_folder__", workLastEntries.last().token)

        val foldersFirstEntries = state.copy(
            hvDrawerOrder = emptyList(),
            drawerFoldersFirst = true,
            workProfileInHvAsFolder = false
        ).resolvedHvGridEntries(onlyWork = false)
        assertTrue(foldersFirstEntries.first() is HvSlotItem.Folder)

        val workTabOnly = state.resolvedHvGridEntries(onlyWork = true)
        assertEquals(listOf("app:${workApp.packageName}"), workTabOnly.map { it.token })
    }

    @Test
    fun `custom category and tab ordering preserve user sequences and unknown apps`() {
        val state = baseState.copy(
            assignments = mapOf(
                bankApp.packageName to "banking",
                shopApp.packageName to "shopping",
                newApp.packageName to "unknown"
            ),
            categories = DefaultCategories.initial + AppCategory("unknown", "Unknown"),
            folderSortMode = FolderSortMode.CUSTOM,
            categoryOrder = listOf("unknown", "shopping", "banking"),
            tabCategoryOrder = listOf("shopping", "banking", "unknown")
        )
        assertEquals(
            listOf("unknown", "shopping", "banking"),
            state.orderedCategoriesForFoldersMode().map { it.id }
        )
        assertEquals(
            listOf("shopping", "banking", "unknown"),
            state.tabCategoryGroups().map { it.category.id }
        )
    }

    @Test
    fun `resolveHvDrawerFolder opens synthetic work folder in H and V modes`() {
        val workApp = InstalledApp("com.corp.mail#work_10", "Main", "Corp Mail", ApplicationInfo.CATEGORY_UNDEFINED, false, isWorkProfile = true)
        val stateWithWork = baseState.copy(installedApps = baseState.installedApps + workApp)
        val resolvedWork = stateWithWork.resolveHvDrawerFolder("__work_profile_folder__")
        assertEquals("__work_profile_folder__", resolvedWork?.id)
        assertEquals("Work", resolvedWork?.name)
        assertEquals(listOf(workApp.packageName), resolvedWork?.packages)

        assertNull(baseState.resolveHvDrawerFolder("__work_profile_folder__"))
    }

    @Test
    fun `effectiveBottomAlignedApps defaults ON for Categories and Tab and stays disabled for H and V`() {
        val defaultFolders = baseState.copy(drawerStyle = AppDrawerStyle.FOLDERS)
        val defaultTabs = baseState.copy(drawerStyle = AppDrawerStyle.TAB)
        val foldersOff = baseState.copy(drawerStyle = AppDrawerStyle.FOLDERS, categoriesAlignBottom = false)
        val tabsOff = baseState.copy(drawerStyle = AppDrawerStyle.TAB, tabsAlignBottom = false)
        val horizontal = baseState.copy(drawerStyle = AppDrawerStyle.HORIZONTAL_GRID)
        val vertical = baseState.copy(drawerStyle = AppDrawerStyle.VERTICAL_GRID)

        assertTrue(defaultFolders.effectiveBottomAlignedApps)
        assertTrue(defaultTabs.effectiveBottomAlignedApps)
        assertFalse(foldersOff.effectiveBottomAlignedApps)
        assertFalse(tabsOff.effectiveBottomAlignedApps)
        assertFalse(horizontal.effectiveBottomAlignedApps)
        assertFalse(vertical.effectiveBottomAlignedApps)
    }

    @Test
    fun `per-mode label styles default visible at 12sp and resolve independently`() {
        val customState = baseState.copy(
            homeLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 13),
            horizontalLabelStyle = SectionLabelStyle(showLabels = false, labelSizeSp = 11),
            verticalLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 14),
            categoriesLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 15),
            tabLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 16)
        )
        assertTrue(LauncherUiState().homeLabelStyle.showLabels)
        assertEquals(12, LauncherUiState().homeLabelStyle.labelSizeSp)
        assertFalse(customState.copy(drawerStyle = AppDrawerStyle.HORIZONTAL_GRID).labelStyleForDrawer().showLabels)
        assertEquals(14, customState.copy(drawerStyle = AppDrawerStyle.VERTICAL_GRID).labelStyleForDrawer().labelSizeSp)
        assertEquals(15, customState.copy(drawerStyle = AppDrawerStyle.FOLDERS).labelStyleForDrawer().labelSizeSp)
        assertEquals(16, customState.copy(drawerStyle = AppDrawerStyle.TAB).labelStyleForDrawer().labelSizeSp)
    }

    @Test
    fun `built-in Clock plus Now Playing widget places at top and stacked widgets move together`() {
        val withBuiltIn = addHomeWidgetToGridState(
            state = baseState,
            appWidgetId = -1001,
            pageIndex = 0,
            colSpan = 4,
            rowSpan = 2,
            isBuiltInClockNowPlaying = true,
            preferTopRow = true
        )
        val builtIn = withBuiltIn.homeWidgets.single()
        assertEquals(0, builtIn.row)
        assertTrue(builtIn.isBuiltInClockNowPlaying)

        val stackedState = withBuiltIn.copy(
            homeWidgets = listOf(
                builtIn.copy(stackGroupId = "s1", stackOrder = 0),
                HomeWidgetItem(appWidgetId = 99, pageIndex = 0, col = 0, row = 0, colSpan = 4, rowSpan = 2, stackGroupId = "s1", stackOrder = 1)
            )
        )
        val moved = moveHomeWidgetOnGridState(
            state = stackedState,
            appWidgetId = -1001,
            targetPage = 0,
            targetCol = 0,
            targetRow = 2,
            targetColSpan = 4,
            targetRowSpan = 2
        )
        assertTrue(moved.homeWidgets.all { it.row == 2 })
    }

    @Test
    fun `drawer filter supportsCustomColor excludes frosted glass and minimal Home mode preserves Standard Grid items`() {
        assertFalse(DrawerBackgroundFilter.NONE.supportsCustomColor)
        assertFalse(DrawerBackgroundFilter.MONOCHROME.supportsCustomColor)
        assertTrue(DrawerBackgroundFilter.GRADIENT.supportsCustomColor)
        assertTrue(DrawerBackgroundFilter.VIGNETTE.supportsCustomColor)
        assertEquals(DrawerBackgroundFilter.NONE, DrawerBackgroundFilter.fromId("frosted_glass"))

        val minimalHomeState = baseState.copy(
            homeMode = HomeMode.MINIMAL_TEXT,
            homePageCount = 3,
            mainHomePageIndex = 2,
            minimalPinnedPackages = listOf(bankApp.packageName, shopApp.packageName, hiddenBloat.packageName),
            minimalHorizontalAlign = MinimalHorizontalAlign.CENTER,
            minimalTextColorMode = MinimalTextColorMode.CUSTOM,
            iconShape = AppIconShape.SQUIRCLE,
            fontStyle = LauncherFontStyle.SERIF
        )
        assertEquals(listOf(bankApp, shopApp), minimalHomeState.minimalPinnedApps)
        assertEquals(2, minimalHomeState.effectiveMainHomePageIndex)
        assertEquals(listOf(shopApp, bankApp), minimalHomeState.pinnedApps)
    }

    @Test
    fun `category labels, in-category app labels, work icon shape, and minimal columns resolve independently`() {
        val state = baseState.copy(
            categoriesLabelStyle = SectionLabelStyle(showLabels = false, labelSizeSp = 12),
            categoryAppsLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 15),
            iconShape = AppIconShape.CIRCLE,
            workIconShape = AppIconShape.TEARDROP,
            workIconShapeSameAsPersonal = false,
            minimalTwoColumns = true
        )
        assertFalse(state.categoriesLabelStyle.showLabels)
        assertTrue(state.categoryAppsLabelStyle.showLabels)
        assertEquals(15, state.categoryAppsLabelStyle.labelSizeSp)
        assertEquals(AppIconShape.TEARDROP, state.effectiveWorkIconShape)

        val matched = state.copy(workIconShapeSameAsPersonal = true)
        assertEquals(AppIconShape.CIRCLE, matched.effectiveWorkIconShape)
        assertEquals(2, state.effectiveMinimalColumnCount)
        assertEquals(1, state.copy(minimalTwoColumns = false).effectiveMinimalColumnCount)
    }

    @Test
    fun `empty pinned apps and dock stay empty unless optional recent fallback is enabled`() {
        val cleanState = baseState.copy(
            minimalPinnedPackages = emptyList(),
            dockPackages = emptyList(),
            recentAppPackages = listOf(newApp.packageName, shopApp.packageName),
            minimalUseRecentAppsWhenEmpty = false,
            dockUseRecentAppsWhenEmpty = false
        )
        assertEquals(emptyList<InstalledApp>(), cleanState.minimalPinnedApps)
        assertEquals(emptyList<InstalledApp>(), cleanState.dockApps)

        val recentFallback = cleanState.copy(
            minimalUseRecentAppsWhenEmpty = true,
            dockUseRecentAppsWhenEmpty = true
        )
        assertEquals(listOf(newApp, shopApp), recentFallback.minimalPinnedApps)
        assertEquals(listOf(newApp, shopApp), recentFallback.dockApps)
    }

    @Test
    fun `workPlacementOrder prioritizes work container across folders and tabs`() {
        val workApp = InstalledApp("com.corp.mail#work_10", "Main", "Corp Mail", ApplicationInfo.CATEGORY_UNDEFINED, false, isWorkProfile = true)
        val categories = DefaultCategories.initial + AppCategory("work", "Work", "Work apps")
        val state = baseState.copy(
            categories = categories,
            installedApps = listOf(bankApp, shopApp, newApp, workApp),
            assignments = mapOf(
                workApp.packageName to "work",
                bankApp.packageName to "banking",
                shopApp.packageName to "shopping"
            ),
            workPlacementOrder = WorkPlacementOrder.FIRST
        )
        assertEquals("work", state.orderedCategoriesForFoldersMode().first().id)
        assertEquals("work", state.tabCategoryGroups().first().category.id)
        val lastState = state.copy(workPlacementOrder = WorkPlacementOrder.LAST)
        assertEquals("work", lastState.orderedCategoriesForFoldersMode().last().id)
        assertEquals("work", lastState.tabCategoryGroups().last().category.id)
    }
}
