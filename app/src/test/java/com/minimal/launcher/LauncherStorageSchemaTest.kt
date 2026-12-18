package com.minimal.launcher

import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.AppIconShape
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.DrawerBackgroundFilter
import com.minimal.launcher.data.DrawerFolderItem
import com.minimal.launcher.data.DrawerSearchShape
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.LauncherFontStyle
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.LauncherStateData
import com.minimal.launcher.data.LauncherStorage
import com.minimal.launcher.data.MinimalTextColorMode
import com.minimal.launcher.data.PageIndicatorStyle
import com.minimal.launcher.data.SectionLabelStyle
import com.minimal.launcher.data.TabRailAlignment
import com.minimal.launcher.data.WorkPlacementOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherStorageSchemaTest {

    @Test
    fun `sanitizeState prunes empty folders clamps values and keeps H V order separate`() {
        val raw = LauncherStateData(
            setupCompleted = true,
            categories = listOf(
                AppCategory(id = "  \u0007 ", name = "Invalid"),
                AppCategory(id = "work", name = "Work \u202EProfile")
            ),
            assignments = mapOf(
                "com.valid.app" to "work",
                "com.bad pkg" to "work"
            ),
            pinnedPackages = listOf("com.valid.app", "com.valid.app", "bad pkg"),
            dockPackages = (1..30).map { "com.dock.app$it" },
            hiddenPackages = setOf("com.minimal.launcher", "bad\u0007pkg"),
            drawerTransparencyPercent = 150,
            folderTransparencyPercent = -20,
            dockIconSizeDp = 200,
            homeIconSizeDp = 5,
            drawerIconSizeDp = 60,
            homeFolders = listOf(
                HomeFolderItem("empty_home", "Empty", 0, emptyList()),
                HomeFolderItem("ok_home", "  Quick \t", -2, listOf("com.a", "com.a", "bad pkg"), xFraction = Float.NaN, yFraction = 3f)
            ),
            drawerFolders = listOf(
                DrawerFolderItem("empty_df", "Empty", emptyList()),
                DrawerFolderItem("ok_df", "Tools\u0007 ", listOf("com.tool.one", "bad pkg"))
            ),
            homeAppPositions = mapOf(
                "com.valid.app" to HomeAppPosition(-2f, Float.POSITIVE_INFINITY)
            ),
            hvDrawerOrder = listOf("folder:ok_df", "folder:ok_df", "app:com.valid.app"),
            categoryOrder = listOf("work", "other"),
            tabCategoryOrder = listOf("other", "work"),
            folderSortMode = FolderSortMode.CUSTOM,
            drawerStyle = AppDrawerStyle.HORIZONTAL_GRID
        )

        val clean = LauncherStorage.sanitizeState(raw)

        assertEquals(listOf(AppCategory(id = "work", name = "Work Profile")), clean.categories)
        assertEquals(mapOf("com.valid.app" to "work"), clean.assignments)
        assertEquals(listOf("com.valid.app"), clean.pinnedPackages)
        assertEquals(24, clean.dockPackages.size)
        assertEquals(setOf("com.minimal.launcher"), clean.hiddenPackages)
        assertEquals(100, clean.drawerTransparencyPercent)
        assertEquals(0, clean.folderTransparencyPercent)
        assertEquals(80, clean.dockIconSizeDp)
        assertEquals(20, clean.homeIconSizeDp)
        assertEquals(60, clean.drawerIconSizeDp)

        assertEquals(1, clean.homeFolders.size)
        assertEquals("Quick", clean.homeFolders[0].name)
        assertEquals(0, clean.homeFolders[0].pageIndex)
        assertEquals(listOf("com.a"), clean.homeFolders[0].packages)
        assertEquals(0.5f, clean.homeFolders[0].xFraction, 0.0001f)
        assertEquals(1f, clean.homeFolders[0].yFraction, 0.0001f)

        assertEquals(1, clean.drawerFolders.size)
        assertEquals("Tools", clean.drawerFolders[0].name)
        assertEquals(listOf("com.tool.one"), clean.drawerFolders[0].packages)

        assertEquals(listOf("folder:ok_df", "app:com.valid.app"), clean.hvDrawerOrder)
        assertEquals(listOf("work", "other"), clean.categoryOrder)
        assertEquals(listOf("other", "work"), clean.tabCategoryOrder)
        assertEquals(FolderSortMode.CUSTOM, clean.folderSortMode)
        assertEquals(AppDrawerStyle.HORIZONTAL_GRID, clean.drawerStyle)
    }

    @Test
    fun `sanitizeState restores default categories if all categories are invalid`() {
        val clean = LauncherStorage.sanitizeState(
            LauncherStateData(
                setupCompleted = false,
                categories = emptyList(),
                assignments = emptyMap(),
                pinnedPackages = emptyList(),
                hiddenPackages = emptySet()
            )
        )
        assertTrue(clean.categories.isNotEmpty())
        assertEquals(DefaultCategories.initial.size, clean.categories.size)
    }

    @Test
    fun `sanitizeState clamps v3 minimal home drawer filter and icon fields safely`() {
        val raw = LauncherStateData(
            setupCompleted = true,
            categories = DefaultCategories.initial,
            assignments = emptyMap(),
            pinnedPackages = emptyList(),
            hiddenPackages = emptySet(),
            homePageCount = 3,
            mainHomePageIndex = 99,
            homeMode = HomeMode.MINIMAL_TEXT,
            minimalPinnedPackages = (1..35).map { "com.min.app$it" } + "com.min.app1" + "bad pkg",
            minimalCustomTextColor = 0x104488CCL,
            drawerBackgroundFilter = DrawerBackgroundFilter.VIGNETTE,
            drawerFilterIntensityPercent = 180,
            drawerFilterCustomColor = 0x10223344L,
            iconShape = AppIconShape.SQUIRCLE,
            useThemedIcons = true,
            fontStyle = LauncherFontStyle.MONOSPACE
        )
        val clean = LauncherStorage.sanitizeState(raw)

        assertEquals(HomeMode.MINIMAL_TEXT, clean.homeMode)
        assertEquals(2, clean.mainHomePageIndex)
        assertEquals(LauncherInputValidator.MAX_MINIMAL_PINNED_APPS, clean.minimalPinnedPackages.size)
        assertEquals("com.min.app1", clean.minimalPinnedPackages.first())
        assertEquals(0xFF4488CCL, clean.minimalCustomTextColor)
        assertEquals(DrawerBackgroundFilter.VIGNETTE, clean.drawerBackgroundFilter)
        assertEquals(100, clean.drawerFilterIntensityPercent)
        assertEquals(0xFF223344L, clean.drawerFilterCustomColor)
        assertEquals(AppIconShape.SQUIRCLE, clean.iconShape)
        assertTrue(clean.useThemedIcons)
        assertEquals(LauncherFontStyle.MONOSPACE, clean.fontStyle)
    }

    @Test
    fun `sanitizeState clamps v50 label styles folder scale opacity search size clock and widget stacks safely`() {
        val raw = LauncherStateData(
            setupCompleted = true,
            categories = DefaultCategories.initial,
            assignments = emptyMap(),
            pinnedPackages = emptyList(),
            hiddenPackages = emptySet(),
            homeLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 0, colorMode = MinimalTextColorMode.CUSTOM, customColorArgb = 0x00445566L),
            horizontalLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 99),
            categoriesLabelStyle = SectionLabelStyle(showLabels = false, labelSizeSp = 12),
            categoryAppsLabelStyle = SectionLabelStyle(showLabels = true, labelSizeSp = 14),
            workIconShape = AppIconShape.TEARDROP,
            workIconShapeSameAsPersonal = true,
            minimalHorizontalAlignFraction = 2.0f,
            minimalVerticalAlignFraction = -1.0f,
            minimalClockHorizontalAlignFraction = 0.5f,
            minimalClockVerticalAlignFraction = 1.8f,
            minimalClockSizeSp = 220,
            minimalUseRecentAppsWhenEmpty = true,
            dockUseRecentAppsWhenEmpty = true,
            drawerSearchShape = DrawerSearchShape.SEARCH_ICON,
            drawerSearchAlignBottom = true,
            drawerSearchSizePercent = 250,
            drawerFoldersFirst = true,
            closedFolderGridScale = 8,
            openFolderOpacityPercent = 140,
            folderMinimalModeIds = setOf("utilities", " "),
            folderMinimalTwoColumnIds = setOf("utilities", ""),
            workPlacementOrder = WorkPlacementOrder.LAST,
            minimalLabelSizeSp = 200,
            minimalTwoColumns = true,
            horizontalPageIndicatorStyle = PageIndicatorStyle.LINE,
            tabRailAlignment = TabRailAlignment.LEFT,
            homeWidgets = listOf(
                HomeWidgetItem(
                    appWidgetId = -1001,
                    pageIndex = 0,
                    col = 0,
                    row = 0,
                    colSpan = 4,
                    rowSpan = 2,
                    isBuiltInClockNowPlaying = true,
                    stackGroupId = "stack_1",
                    stackOrder = 0
                ),
                HomeWidgetItem(
                    appWidgetId = -5,
                    pageIndex = 0,
                    col = 0,
                    row = 0,
                    colSpan = 4,
                    rowSpan = 2,
                    isBuiltInClockNowPlaying = false
                )
            )
        )

        val clean = LauncherStorage.sanitizeState(raw)

        assertEquals(10, clean.homeLabelStyle.labelSizeSp)
        assertEquals(0xFF445566L, clean.homeLabelStyle.customColorArgb)
        assertEquals(18, clean.horizontalLabelStyle.labelSizeSp)
        assertFalse(clean.categoriesLabelStyle.showLabels)
        assertTrue(clean.categoryAppsLabelStyle.showLabels)
        assertEquals(14, clean.categoryAppsLabelStyle.labelSizeSp)
        assertEquals(AppIconShape.TEARDROP, clean.workIconShape)
        assertTrue(clean.workIconShapeSameAsPersonal)
        assertEquals(1f, clean.minimalHorizontalAlignFraction, 0.0001f)
        assertEquals(0f, clean.minimalVerticalAlignFraction, 0.0001f)
        assertEquals(0.5f, clean.minimalClockHorizontalAlignFraction, 0.0001f)
        assertEquals(1f, clean.minimalClockVerticalAlignFraction, 0.0001f)
        assertEquals(LauncherInputValidator.MAX_MINIMAL_CLOCK_SP, clean.minimalClockSizeSp)
        assertTrue(clean.minimalUseRecentAppsWhenEmpty)
        assertTrue(clean.dockUseRecentAppsWhenEmpty)
        assertEquals(DrawerSearchShape.SEARCH_ICON, clean.drawerSearchShape)
        assertTrue(clean.drawerSearchAlignBottom)
        assertEquals(LauncherInputValidator.MAX_SEARCH_SIZE_PERCENT, clean.drawerSearchSizePercent)
        assertTrue(clean.drawerFoldersFirst)
        assertEquals(LauncherInputValidator.MAX_CLOSED_FOLDER_SCALE, clean.closedFolderGridScale)
        assertEquals(100, clean.openFolderOpacityPercent)
        assertEquals(setOf("utilities"), clean.folderMinimalModeIds)
        assertEquals(setOf("utilities"), clean.folderMinimalTwoColumnIds)
        assertEquals(WorkPlacementOrder.LAST, clean.workPlacementOrder)
        assertEquals(28, clean.minimalLabelSizeSp)
        assertTrue(clean.minimalTwoColumns)
        assertEquals(PageIndicatorStyle.LINE, clean.horizontalPageIndicatorStyle)
        assertEquals(TabRailAlignment.LEFT, clean.tabRailAlignment)
        assertEquals(1, clean.homeWidgets.size)
        assertTrue(clean.homeWidgets.single().isBuiltInClockNowPlaying)
        assertEquals("stack_1", clean.homeWidgets.single().stackGroupId)
        assertTrue(clean.categoriesAlignBottom)
        assertTrue(clean.tabsAlignBottom)
    }

    @Test
    fun `legacy enum migrations map removed drawer style and frosted glass filter safely`() {
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId("minimal"))
        assertEquals(AppDrawerStyle.HORIZONTAL_GRID, AppDrawerStyle.fromId("pages"))
        assertEquals(AppDrawerStyle.VERTICAL_GRID, AppDrawerStyle.fromId("scroll"))
        assertEquals(AppDrawerStyle.FOLDERS, AppDrawerStyle.fromId("categories"))
        assertEquals(AppDrawerStyle.TAB, AppDrawerStyle.fromId("tabs"))
        assertEquals(DrawerBackgroundFilter.NONE, DrawerBackgroundFilter.fromId("frosted_glass"))
        assertEquals(WorkPlacementOrder.FIRST, WorkPlacementOrder.fromId("first"))
        assertEquals(WorkPlacementOrder.LAST, WorkPlacementOrder.fromId("last"))
        assertEquals(WorkPlacementOrder.ALPHABETICAL, WorkPlacementOrder.fromId("unknown"))
    }
}
