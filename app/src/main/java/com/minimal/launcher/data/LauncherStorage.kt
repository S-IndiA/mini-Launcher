package com.minimal.launcher.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.util.AtomicFile
import com.minimal.launcher.ui.MAX_HOME_GRID_COLS
import com.minimal.launcher.ui.MAX_HOME_GRID_ROWS
import com.minimal.launcher.ui.MIN_HOME_GRID_COLS
import com.minimal.launcher.ui.MIN_HOME_GRID_ROWS
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.charset.StandardCharsets

/**
 * Schema-validated, atomic JSON persistence (with automatic backup recovery and
 * transparent migration from legacy SharedPreferences).
 */
class LauncherStorage(context: Context) {

    private val appContext = context.applicationContext
    private val selfPackageName: String = appContext.packageName
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val primaryFile = AtomicFile(File(appContext.filesDir, STATE_FILE_NAME))
    private val backupFile = AtomicFile(File(appContext.filesDir, STATE_BACKUP_FILE_NAME))
    private val ioLock = Any()

    fun load(): LauncherStateData = synchronized(ioLock) {
        val fromPrimary = readAtomicState(primaryFile)
        if (fromPrimary != null) {
            return@synchronized ensureDefaultHiddenSelfOnce(fromPrimary)
        }
        val fromBackup = readAtomicState(backupFile)
        if (fromBackup != null) {
            writeAtomicJson(primaryFile, encodeStateJson(fromBackup))
            return@synchronized ensureDefaultHiddenSelfOnce(fromBackup)
        }
        val migrated = ensureDefaultHiddenSelfOnce(migrateFromLegacyPrefs())
        writeAtomicJson(primaryFile, encodeStateJson(migrated))
        writeAtomicJson(backupFile, encodeStateJson(migrated))
        migrated
    }

    fun save(state: LauncherStateData) = synchronized(ioLock) {
        val sanitized = sanitizeState(state)
        val json = encodeStateJson(sanitized)
        val written = writeAtomicJson(primaryFile, json)
        if (written) {
            writeAtomicJson(backupFile, json)
        }
    }

    private fun ensureDefaultHiddenSelfOnce(state: LauncherStateData): LauncherStateData {
        if (prefs.getBoolean(KEY_HIDDEN_SELF_INITIALIZED, false)) {
            return state
        }
        prefs.edit().putBoolean(KEY_HIDDEN_SELF_INITIALIZED, true).apply()
        if (selfPackageName.isBlank() || selfPackageName in state.hiddenPackages) {
            return state
        }
        return state.copy(hiddenPackages = state.hiddenPackages + selfPackageName)
    }

    private fun readAtomicState(atomicFile: AtomicFile): LauncherStateData? {
        if (!atomicFile.baseFile.exists()) return null
        return try {
            val bytes = atomicFile.readFully()
            val text = String(bytes, StandardCharsets.UTF_8)
            if (text.isBlank()) return null
            val root = JSONObject(text)
            decodeStateJson(root)
        } catch (_: Exception) {
            null
        }
    }

    private fun writeAtomicJson(atomicFile: AtomicFile, json: JSONObject): Boolean {
        val stream = try {
            atomicFile.startWrite()
        } catch (_: Exception) {
            return false
        }
        return try {
            stream.write(json.toString().toByteArray(StandardCharsets.UTF_8))
            stream.flush()
            atomicFile.finishWrite(stream)
            true
        } catch (_: Exception) {
            atomicFile.failWrite(stream)
            false
        }
    }

    private fun migrateFromLegacyPrefs(): LauncherStateData {
        if (!prefs.contains(KEY_SETUP_COMPLETED) && !prefs.contains(KEY_CATEGORIES)) {
            return LauncherStateData(
                setupCompleted = false,
                categories = DefaultCategories.initial,
                assignments = emptyMap(),
                pinnedPackages = emptyList(),
                hiddenPackages = setOf(selfPackageName)
            )
        }
        val transparency = prefs.getInt(KEY_DRAWER_TRANSPARENCY, 20).coerceIn(0, 100)
        val workProfileMode = WorkProfileDisplayMode.fromId(prefs.getString(KEY_WORK_PROFILE_MODE, null))
        val useDrawerFolders = prefs.getBoolean(KEY_USE_DRAWER_FOLDERS, false)
        val drawerStyle = prefs.getString(KEY_APP_DRAWER_STYLE, null)?.let { AppDrawerStyle.fromId(it) }
            ?: if (useDrawerFolders) AppDrawerStyle.FOLDERS else AppDrawerStyle.VERTICAL_GRID
        val categories = if (prefs.contains(KEY_CATEGORIES)) {
            parseCategories(prefs.getString(KEY_CATEGORIES, null))
        } else {
            DefaultCategories.initial
        }

        return sanitizeState(
            LauncherStateData(
                setupCompleted = prefs.getBoolean(KEY_SETUP_COMPLETED, false),
                categories = categories.ifEmpty { DefaultCategories.initial },
                assignments = parseStringMap(prefs.getString(KEY_ASSIGNMENTS, null)),
                pinnedPackages = parseStringList(prefs.getString(KEY_PINNED, null)),
                dockPackages = parseStringList(prefs.getString(KEY_DOCK, null)).take(24),
                hiddenPackages = parseStringList(prefs.getString(KEY_HIDDEN, null)).toSet(),
                categoriesAlignBottom = true,
                tabsAlignBottom = true,
                folderMatrixSize = 2,
                drawerTransparencyPercent = transparency,
                folderTransparencyPercent = prefs.getInt(KEY_FOLDER_TRANSPARENCY, transparency).coerceIn(0, 100),
                folderSortMode = FolderSortMode.fromId(prefs.getString(KEY_FOLDER_SORT_MODE, null)),
                themeMode = LauncherThemeMode.fromId(prefs.getString(KEY_THEME_MODE, null)),
                drawerBackgroundMode = DrawerBackgroundMode.fromId(prefs.getString(KEY_DRAWER_BG_MODE, null)),
                iconPackMode = IconPackMode.fromId(prefs.getString(KEY_ICON_PACK_MODE, null)),
                iconPackTonePercent = prefs.getInt(KEY_ICON_PACK_TONE, 8).coerceIn(0, 100),
                iconPackUseMaterialYou = prefs.getBoolean(KEY_ICON_PACK_MATERIAL_YOU, false),
                thirdPartyIconPackPackage = prefs.getString(KEY_THIRD_PARTY_ICON_PACK, null)?.takeIf { it.isNotBlank() },
                dockIconSizeDp = LauncherInputValidator.clampIconSizeDp(prefs.getInt(KEY_DOCK_ICON_SIZE, 60)),
                homeIconSizeDp = LauncherInputValidator.clampIconSizeDp(prefs.getInt(KEY_HOME_ICON_SIZE, 60)),
                drawerIconSizeDp = LauncherInputValidator.clampIconSizeDp(prefs.getInt(KEY_DRAWER_ICON_SIZE, 60)),
                showDock = prefs.getBoolean(KEY_SHOW_DOCK, true),
                wallpaperId = prefs.getString(KEY_WALLPAPER_ID, "system") ?: "system",
                swipeUpAction = GestureAction.fromId(prefs.getString(KEY_SWIPE_UP, null), GestureAction.OPEN_DRAWER),
                swipeDownAction = GestureAction.fromId(prefs.getString(KEY_SWIPE_DOWN, null), GestureAction.OPEN_NOTIFICATIONS),
                doubleTapAction = GestureAction.fromId(prefs.getString(KEY_DOUBLE_TAP, null), GestureAction.OPEN_SEARCH),
                pinchInAction = GestureAction.fromId(prefs.getString(KEY_PINCH_IN, null), GestureAction.EDIT_HOME),
                pinchOutAction = GestureAction.fromId(prefs.getString(KEY_PINCH_OUT, null), GestureAction.EDIT_HOME),
                twoFingerSwipeUpAction = GestureAction.fromId(prefs.getString(KEY_TWO_FINGER_SWIPE_UP, null), GestureAction.OPEN_SETTINGS),
                twoFingerSwipeDownAction = GestureAction.fromId(prefs.getString(KEY_TWO_FINGER_SWIPE_DOWN, null), GestureAction.TOGGLE_MINIMAL_MODE),
                gestureAppTargets = parseStringMap(prefs.getString(KEY_GESTURE_APP_TARGETS, null)),
                homePageCount = prefs.getInt(KEY_HOME_PAGE_COUNT, 1).coerceAtLeast(1),
                homeAppPages = parseStringIntMap(prefs.getString(KEY_HOME_APP_PAGES, null)),
                homeWidgets = parseHomeWidgets(prefs.getString(KEY_HOME_WIDGETS, null)),
                showHomeApps = prefs.getBoolean(KEY_SHOW_HOME_APPS, true),
                useHomeSubgrid = prefs.getBoolean(KEY_USE_HOME_SUBGRID, false),
                allowHomeOverlap = prefs.getBoolean(KEY_ALLOW_HOME_OVERLAP, false),
                autoAddNewAppsToHome = prefs.getBoolean(KEY_AUTO_ADD_NEW_APPS_HOME, true),
                homeFreeMode = prefs.getBoolean(KEY_HOME_FREE_MODE, true),
                homeAppPositions = parseHomeAppPositions(prefs.getString(KEY_HOME_APP_POSITIONS, null)),
                homeFolders = parseHomeFolders(prefs.getString(KEY_HOME_FOLDERS, null)),
                homeGridCols = prefs.getInt(KEY_HOME_GRID_COLS, 4).coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS),
                homeGridRows = prefs.getInt(KEY_HOME_GRID_ROWS, 5).coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS),
                drawerGridCols = prefs.getInt(KEY_DRAWER_GRID_COLS, 4).coerceIn(2, 8),
                drawerGridRows = prefs.getInt(KEY_DRAWER_GRID_ROWS, 6).coerceIn(2, 12),
                dockGridCols = prefs.getInt(KEY_DOCK_GRID_COLS, 5).coerceIn(1, 8),
                dockGridRows = prefs.getInt(KEY_DOCK_GRID_ROWS, 1).coerceIn(1, 3),
                drawerStyle = drawerStyle,
                useDrawerFolders = drawerStyle == AppDrawerStyle.FOLDERS,
                homeMode = if (prefs.getBoolean(KEY_MINIMAL_MODE, false)) HomeMode.MINIMAL_TEXT else HomeMode.STANDARD_GRID,
                enableBlurBehindOverlays = prefs.getBoolean(KEY_ENABLE_BLUR_OVERLAYS, true),
                surfaceConfig = parseSurfaceConfig(prefs.getString(KEY_SURFACE_CONFIG, null)),
                showLayoutSwitchQuickSetting = prefs.getBoolean(KEY_SHOW_LAYOUT_QUICK_SWITCH, true),
                workProfileMode = workProfileMode,
                workProfileInHvAsFolder = if (prefs.contains(KEY_WORK_PROFILE_HV_FOLDER)) {
                    prefs.getBoolean(KEY_WORK_PROFILE_HV_FOLDER, false)
                } else {
                    workProfileMode == WorkProfileDisplayMode.FOLDER
                },
                workFirstInHvMode = prefs.getBoolean(KEY_WORK_FIRST_HV, false),
                workAutoGroupStatus = prefs.getString(KEY_WORK_AUTO_GROUP_STATUS, "none") ?: "none",
                workPreGroupAssignments = parseStringMap(prefs.getString(KEY_WORK_PRE_GROUP_ASSIGNMENTS, null)),
                spacingConfig = parseSpacingConfig(prefs.getString(KEY_SPACING_CONFIG, null)),
                drawerFolders = parseDrawerFolders(prefs.getString(KEY_DRAWER_FOLDERS, null)),
                categoryAppOrders = parseStringListMap(prefs.getString(KEY_CATEGORY_APP_ORDERS, null)),
                lastSeenChangelogVersionCode = prefs.getInt(KEY_LAST_SEEN_CHANGELOG_CODE, 0)
            )
        )
    }

    fun getLastNotifiedVersion(): String? = prefs.getString(KEY_LAST_NOTIFIED_VERSION, null)

    fun setLastNotifiedVersion(version: String) {
        prefs.edit().putString(KEY_LAST_NOTIFIED_VERSION, version).apply()
    }

    fun getKnownInstalledPackages(): Set<String> =
        parseStringList(prefs.getString(KEY_KNOWN_PACKAGES, null)).toSet()

    fun setKnownInstalledPackages(packages: Set<String>) {
        prefs.edit().putString(KEY_KNOWN_PACKAGES, JSONArray(packages.toList()).toString()).apply()
    }

    fun getLastSettingsSubMenu(): String? = prefs.getString(KEY_LAST_SETTINGS_SUBMENU, null)

    fun setLastSettingsSubMenu(subMenuId: String) {
        prefs.edit().putString(KEY_LAST_SETTINGS_SUBMENU, subMenuId).apply()
    }

    fun isDefaultClockAttempted(): Boolean = prefs.getBoolean(KEY_DEFAULT_CLOCK_ATTEMPTED, false)

    fun setDefaultClockAttempted(attempted: Boolean = true) {
        prefs.edit().putBoolean(KEY_DEFAULT_CLOCK_ATTEMPTED, attempted).apply()
    }

    fun clearAll() = synchronized(ioLock) {
        primaryFile.delete()
        backupFile.delete()
        prefs.edit()
            .clear()
            .putBoolean(KEY_HIDDEN_SELF_INITIALIZED, false)
            .apply()
    }

    companion object {
        const val STATE_SCHEMA_VERSION = 4
        private const val STATE_FILE_NAME = "launcher_state.json"
        private const val STATE_BACKUP_FILE_NAME = "launcher_state.json.bak"
        private const val PREFS_NAME = "minimal_category_launcher"

        private const val KEY_SETUP_COMPLETED = "setup_completed"
        private const val KEY_DRAWER_TRANSPARENCY = "drawer_transparency_percent"
        private const val KEY_FOLDER_TRANSPARENCY = "folder_transparency_percent"
        private const val KEY_FOLDER_SORT_MODE = "folder_sort_mode"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DRAWER_BG_MODE = "drawer_background_mode"
        private const val KEY_ICON_PACK_MODE = "icon_pack_mode"
        private const val KEY_ICON_PACK_TONE = "icon_pack_tone_percent"
        private const val KEY_ICON_PACK_MATERIAL_YOU = "icon_pack_material_you"
        private const val KEY_THIRD_PARTY_ICON_PACK = "third_party_icon_pack"
        private const val KEY_WALLPAPER_ID = "wallpaper_id"
        private const val KEY_SWIPE_UP = "gesture_swipe_up"
        private const val KEY_SWIPE_DOWN = "gesture_swipe_down"
        private const val KEY_DOUBLE_TAP = "gesture_double_tap"
        private const val KEY_PINCH_IN = "gesture_pinch_in"
        private const val KEY_PINCH_OUT = "gesture_pinch_out"
        private const val KEY_TWO_FINGER_SWIPE_UP = "gesture_two_finger_swipe_up"
        private const val KEY_TWO_FINGER_SWIPE_DOWN = "gesture_two_finger_swipe_down"
        private const val KEY_GESTURE_APP_TARGETS = "gesture_app_targets"
        private const val KEY_MINIMAL_MODE = "minimal_mode"
        private const val KEY_ENABLE_BLUR_OVERLAYS = "enable_blur_overlays"
        private const val KEY_SURFACE_CONFIG = "component_surface_config"
        private const val KEY_SHOW_LAYOUT_QUICK_SWITCH = "show_layout_quick_switch"
        private const val KEY_WORK_PROFILE_MODE = "work_profile_mode"
        private const val KEY_WORK_PROFILE_HV_FOLDER = "work_profile_in_hv_as_folder"
        private const val KEY_WORK_FIRST_HV = "work_first_in_hv_mode"
        private const val KEY_WORK_AUTO_GROUP_STATUS = "work_auto_group_status"
        private const val KEY_WORK_PRE_GROUP_ASSIGNMENTS = "work_pre_group_assignments"
        private const val KEY_SPACING_CONFIG = "spacing_config"
        private const val KEY_DRAWER_FOLDERS = "drawer_folders"
        private const val KEY_CATEGORY_APP_ORDERS = "category_app_orders"
        private const val KEY_LAST_SEEN_CHANGELOG_CODE = "last_seen_changelog_code"
        private const val KEY_HOME_PAGE_COUNT = "home_page_count"
        private const val KEY_HOME_APP_PAGES = "home_app_pages"
        private const val KEY_HOME_WIDGETS = "home_widgets"
        private const val KEY_DOCK = "dock_packages"
        private const val KEY_DOCK_ICON_SIZE = "dock_icon_size_dp"
        private const val KEY_HOME_ICON_SIZE = "home_icon_size_dp"
        private const val KEY_DRAWER_ICON_SIZE = "drawer_icon_size_dp"
        private const val KEY_SHOW_DOCK = "show_dock"
        private const val KEY_SHOW_HOME_APPS = "show_home_apps"
        private const val KEY_USE_HOME_SUBGRID = "use_home_subgrid"
        private const val KEY_ALLOW_HOME_OVERLAP = "allow_home_overlap"
        private const val KEY_AUTO_ADD_NEW_APPS_HOME = "auto_add_new_apps_home"
        private const val KEY_HOME_FREE_MODE = "home_free_mode"
        private const val KEY_HOME_APP_POSITIONS = "home_app_positions"
        private const val KEY_HOME_FOLDERS = "home_folders"
        private const val KEY_HOME_GRID_COLS = "home_grid_cols"
        private const val KEY_HOME_GRID_ROWS = "home_grid_rows"
        private const val KEY_DRAWER_GRID_COLS = "drawer_grid_cols"
        private const val KEY_DRAWER_GRID_ROWS = "drawer_grid_rows"
        private const val KEY_DOCK_GRID_COLS = "dock_grid_cols"
        private const val KEY_DOCK_GRID_ROWS = "dock_grid_rows"
        private const val KEY_APP_DRAWER_STYLE = "app_drawer_style"
        private const val KEY_USE_DRAWER_FOLDERS = "use_drawer_folders"
        private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_version"
        private const val KEY_KNOWN_PACKAGES = "known_installed_packages"
        private const val KEY_LAST_SETTINGS_SUBMENU = "last_settings_submenu"
        private const val KEY_DEFAULT_CLOCK_ATTEMPTED = "default_clock_attempted"
        private const val KEY_HIDDEN_SELF_INITIALIZED = "hidden_self_initialized"
        private const val KEY_CATEGORIES = "categories"
        private const val KEY_ASSIGNMENTS = "assignments"
        private const val KEY_PINNED = "pinned_packages"
        private const val KEY_HIDDEN = "hidden_packages"

        fun optNullableString(obj: JSONObject?, key: String): String? {
            if (obj == null || !obj.has(key) || obj.isNull(key)) return null
            return obj.optString(key, "").takeIf { it.isNotBlank() }
        }

        fun sanitizeState(state: LauncherStateData): LauncherStateData {
            val transparency = state.drawerTransparencyPercent.coerceIn(0, 100)
            val clampedCols = state.homeGridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
            val clampedRows = state.homeGridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
            val sanitizedCategories = state.categories.mapNotNull { cat ->
                val cleanId = LauncherInputValidator.sanitizeName(cat.id, "", 48)
                val cleanName = LauncherInputValidator.sanitizeName(cat.name)
                if (cleanId.isEmpty() || cleanName.isEmpty()) null
                else cat.copy(id = cleanId, name = cleanName)
            }.ifEmpty { DefaultCategories.initial }

            val sanitizedHomeFolders = state.homeFolders.mapNotNull { f ->
                val pkgs = f.packages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.distinct()
                val name = LauncherInputValidator.sanitizeName(f.name, "Folder")
                if (f.id.isBlank() || pkgs.isEmpty()) null else f.copy(
                    name = name,
                    pageIndex = f.pageIndex.coerceAtLeast(0),
                    packages = pkgs,
                    xFraction = LauncherInputValidator.clampFraction(f.xFraction),
                    yFraction = LauncherInputValidator.clampFraction(f.yFraction)
                )
            }

            val sanitizedDrawerFolders = state.drawerFolders.mapNotNull { f ->
                val pkgs = f.packages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.distinct()
                val name = LauncherInputValidator.sanitizeName(f.name, "Folder")
                if (f.id.isBlank() || pkgs.isEmpty()) null else f.copy(name = name, packages = pkgs)
            }

            val sanitizedPositions = state.homeAppPositions.mapValues { (_, pos) ->
                HomeAppPosition(
                    xFraction = LauncherInputValidator.clampFraction(pos.xFraction),
                    yFraction = LauncherInputValidator.clampFraction(pos.yFraction)
                )
            }

            val clampedPages = state.homePageCount.coerceIn(1, 12)
            return state.copy(
                categories = sanitizedCategories,
                assignments = state.assignments.filterKeys { LauncherInputValidator.isSafePackageIdentifier(it) },
                pinnedPackages = state.pinnedPackages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.distinct(),
                dockPackages = state.dockPackages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.distinct().take(24),
                hiddenPackages = state.hiddenPackages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.toSet(),
                drawerTransparencyPercent = transparency,
                folderTransparencyPercent = state.folderTransparencyPercent.coerceIn(0, 100),
                drawerBackgroundColor = LauncherInputValidator.sanitizeOpaqueColorArgb(state.drawerBackgroundColor, 0xFF0E0E10L),
                iconPackTonePercent = state.iconPackTonePercent.coerceIn(0, 100),
                dockIconSizeDp = LauncherInputValidator.clampIconSizeDp(state.dockIconSizeDp),
                homeIconSizeDp = LauncherInputValidator.clampIconSizeDp(state.homeIconSizeDp),
                drawerIconSizeDp = LauncherInputValidator.clampIconSizeDp(state.drawerIconSizeDp),
                homeLabelStyle = LauncherInputValidator.clampLabelStyle(state.homeLabelStyle),
                horizontalLabelStyle = LauncherInputValidator.clampLabelStyle(state.horizontalLabelStyle),
                verticalLabelStyle = LauncherInputValidator.clampLabelStyle(state.verticalLabelStyle),
                categoriesLabelStyle = LauncherInputValidator.clampLabelStyle(state.categoriesLabelStyle),
                categoryAppsLabelStyle = LauncherInputValidator.clampLabelStyle(state.categoryAppsLabelStyle),
                tabLabelStyle = LauncherInputValidator.clampLabelStyle(state.tabLabelStyle),
                minimalDrawerLabelStyle = LauncherInputValidator.clampMinimalDrawerLabelStyle(state.minimalDrawerLabelStyle),
                recentAppPackages = state.recentAppPackages.filter { LauncherInputValidator.isSafePackageIdentifier(it) }.distinct().take(16),
                homePageCount = clampedPages,
                mainHomePageIndex = state.mainHomePageIndex.coerceIn(0, clampedPages - 1),
                minimalPinnedPackages = state.minimalPinnedPackages
                    .filter { LauncherInputValidator.isSafePackageIdentifier(it) }
                    .distinct()
                    .take(LauncherInputValidator.MAX_MINIMAL_PINNED_APPS),
                minimalHorizontalAlignFraction = LauncherInputValidator.clampAlignFraction(state.minimalHorizontalAlignFraction, 0f),
                minimalVerticalAlignFraction = LauncherInputValidator.clampAlignFraction(state.minimalVerticalAlignFraction, 0f),
                minimalClockHorizontalAlignFraction = LauncherInputValidator.clampAlignFraction(state.minimalClockHorizontalAlignFraction, 0f),
                minimalClockVerticalAlignFraction = LauncherInputValidator.clampAlignFraction(state.minimalClockVerticalAlignFraction, 0f),
                minimalLabelSizeSp = LauncherInputValidator.clampMinimalLabelSizeSp(state.minimalLabelSizeSp),
                minimalCustomTextColor = LauncherInputValidator.sanitizeOpaqueColorArgb(
                    state.minimalCustomTextColor,
                    0xFFFFFFFFL
                ),
                drawerFilterIntensityPercent = LauncherInputValidator.clampFilterIntensityPercent(
                    state.drawerFilterIntensityPercent
                ),
                drawerFilterCustomColor = LauncherInputValidator.sanitizeOpaqueColorArgb(
                    state.drawerFilterCustomColor,
                    0xFF141824L
                ),
                lastOpenTabIndex = state.lastOpenTabIndex.coerceAtLeast(0),
                homeWidgets = state.homeWidgets.filter { it.isBuiltInClockNowPlaying || it.appWidgetId >= 0 }
                    .map { w ->
                        w.copy(
                            pageIndex = w.pageIndex.coerceIn(0, clampedPages - 1),
                            colSpan = w.colSpan.coerceIn(1, clampedCols),
                            rowSpan = w.rowSpan.coerceIn(1, clampedRows)
                        )
                    },
                homeAppPositions = sanitizedPositions,
                homeFolders = sanitizedHomeFolders,
                homeGridCols = clampedCols,
                homeGridRows = clampedRows,
                drawerGridCols = state.drawerGridCols.coerceIn(2, 8),
                drawerGridRows = state.drawerGridRows.coerceIn(2, 12),
                dockGridCols = state.dockGridCols.coerceIn(1, 8),
                dockGridRows = state.dockGridRows.coerceIn(1, 3),
                surfaceConfig = LauncherInputValidator.clampSurfaceConfig(state.surfaceConfig),
                spacingConfig = LauncherInputValidator.clampSpacingConfig(state.spacingConfig),
                drawerFolders = sanitizedDrawerFolders,
                hvDrawerOrder = state.hvDrawerOrder.distinct(),
                categoryOrder = state.categoryOrder.distinct(),
                tabCategoryOrder = state.tabCategoryOrder.distinct()
            )
        }

        fun encodeStateJson(state: LauncherStateData): JSONObject {
            val s = sanitizeState(state)
            return JSONObject().apply {
                put("schemaVersion", STATE_SCHEMA_VERSION)
                put("setupCompleted", s.setupCompleted)
                put("categoriesAlignBottom", s.categoriesAlignBottom)
                put("tabsAlignBottom", s.tabsAlignBottom)
                put("drawerTransparencyPercent", s.drawerTransparencyPercent)
                put("folderTransparencyPercent", s.folderTransparencyPercent)
                put("folderSortMode", s.folderSortMode.id)
                put("themeMode", s.themeMode.id)
                put("drawerBackgroundMode", s.drawerBackgroundMode.id)
                put("drawerBackgroundSource", s.drawerBackgroundSource.id)
                put("drawerBackgroundColor", s.drawerBackgroundColor)
                put("drawerBackgroundImageUri", s.drawerBackgroundImageUri ?: "")
                put("iconPackMode", s.iconPackMode.id)
                put("iconPackTonePercent", s.iconPackTonePercent)
                put("iconPackUseMaterialYou", s.iconPackUseMaterialYou)
                put("thirdPartyIconPackPackage", s.thirdPartyIconPackPackage ?: "")
                put("dockIconSizeDp", s.dockIconSizeDp)
                put("homeIconSizeDp", s.homeIconSizeDp)
                put("drawerIconSizeDp", s.drawerIconSizeDp)
                put("dockIconSizeSameAsHome", s.dockIconSizeSameAsHome)
                put("drawerIconSizeSameAsHome", s.drawerIconSizeSameAsHome)
                put("showDockLabels", s.showDockLabels)
                put("homeLabelStyle", serializeLabelStyleObj(s.homeLabelStyle))
                put("horizontalLabelStyle", serializeLabelStyleObj(s.horizontalLabelStyle))
                put("verticalLabelStyle", serializeLabelStyleObj(s.verticalLabelStyle))
                put("categoriesLabelStyle", serializeLabelStyleObj(s.categoriesLabelStyle))
                put("categoryAppsLabelStyle", serializeLabelStyleObj(s.categoryAppsLabelStyle))
                put("tabLabelStyle", serializeLabelStyleObj(s.tabLabelStyle))
                put("minimalDrawerLabelStyle", serializeMinimalDrawerLabelStyleObj(s.minimalDrawerLabelStyle))
                put("minimalDrawerTwoColumns", s.minimalDrawerTwoColumns)
                put("showDock", s.showDock)
                put("dockUseRecentAppsWhenEmpty", s.dockUseRecentAppsWhenEmpty)
                put("showRecentApps", s.showRecentApps)
                put("recentAppPackages", JSONArray(s.recentAppPackages))
                put("drawerTransitionStyle", s.drawerTransitionStyle.id)
                put("wallpaperId", s.wallpaperId)
                put("swipeUpAction", s.swipeUpAction.id)
                put("swipeDownAction", s.swipeDownAction.id)
                put("doubleTapAction", s.doubleTapAction.id)
                put("longPressAction", s.longPressAction.id)
                put("pinchInAction", s.pinchInAction.id)
                put("pinchOutAction", s.pinchOutAction.id)
                put("twoFingerSwipeUpAction", s.twoFingerSwipeUpAction.id)
                put("twoFingerSwipeDownAction", s.twoFingerSwipeDownAction.id)
                put("gestureAppTargets", serializeStringMapObj(s.gestureAppTargets))
                put("homePageCount", s.homePageCount)
                put("homeAppPages", serializeStringIntMapObj(s.homeAppPages))
                put("homeWidgets", JSONArray(serializeHomeWidgets(s.homeWidgets)))
                put("freshStartClockWidgetInitialized", s.freshStartClockWidgetInitialized)
                put("showHomeApps", s.showHomeApps)
                put("useHomeSubgrid", s.useHomeSubgrid)
                put("allowHomeOverlap", s.allowHomeOverlap)
                put("autoAddNewAppsToHome", s.autoAddNewAppsToHome)
                put("homeFreeMode", s.homeFreeMode)
                put("homeAppPositions", JSONObject(serializeHomeAppPositions(s.homeAppPositions)))
                put("homeFolders", JSONArray(serializeHomeFolders(s.homeFolders)))
                put("homeGridCols", s.homeGridCols)
                put("homeGridRows", s.homeGridRows)
                put("drawerGridCols", s.drawerGridCols)
                put("drawerGridRows", s.drawerGridRows)
                put("dockGridCols", s.dockGridCols)
                put("dockGridRows", s.dockGridRows)
                put("drawerStyle", s.drawerStyle.id)
                put("horizontalPageIndicatorStyle", s.horizontalPageIndicatorStyle.id)
                put("horizontalLoopPages", s.horizontalLoopPages)
                put("verticalFastScrollbar", s.verticalFastScrollbar)
                put("tabRailAlignment", s.tabRailAlignment.id)
                put("tabRailCollapsible", s.tabRailCollapsible)
                put("rememberLastOpenTab", s.rememberLastOpenTab)
                put("lastOpenTabIndex", s.lastOpenTabIndex)
                put("lastOpenTabId", s.lastOpenTabId ?: "")
                put("hiddenTabCategoryIds", JSONArray(s.hiddenTabCategoryIds.toList()))
                put("homeMode", s.homeMode.id)
                put("mainHomePageIndex", s.mainHomePageIndex)
                put("minimalPinnedPackages", JSONArray(s.minimalPinnedPackages))
                put("minimalUseRecentAppsWhenEmpty", s.minimalUseRecentAppsWhenEmpty)
                put("minimalShowClock", s.minimalShowClock)
                put("minimalShowDate", s.minimalShowDate)
                put("minimalShowWeather", s.minimalShowWeather)
                put("minimalTwoColumns", s.minimalTwoColumns)
                put("minimalHorizontalAlign", s.minimalHorizontalAlign.id)
                put("minimalAlignFromBottom", s.minimalAlignFromBottom)
                put("minimalHorizontalAlignFraction", s.minimalHorizontalAlignFraction.toDouble())
                put("minimalVerticalAlignFraction", s.minimalVerticalAlignFraction.toDouble())
                put("minimalClockHorizontalAlignFraction", s.minimalClockHorizontalAlignFraction.toDouble())
                put("minimalClockVerticalAlignFraction", s.minimalClockVerticalAlignFraction.toDouble())
                put("minimalLabelSizeSp", s.minimalLabelSizeSp)
                put("minimalTextColorMode", s.minimalTextColorMode.id)
                put("minimalCustomTextColor", s.minimalCustomTextColor)
                put("drawerBackgroundFilter", s.drawerBackgroundFilter.id)
                put("drawerFilterIntensityPercent", s.drawerFilterIntensityPercent)
                put("drawerFilterCustomColor", s.drawerFilterCustomColor)
                put("iconShape", s.iconShape.id)
                put("workIconShape", s.workIconShape.id)
                put("workIconShapeSameAsPersonal", s.workIconShapeSameAsPersonal)
                put("useThemedIcons", s.useThemedIcons)
                put("fontStyle", s.fontStyle.id)
                put("enableBlurBehindOverlays", s.enableBlurBehindOverlays)
                put("surfaceConfig", serializeSurfaceConfigObj(s.surfaceConfig))
                put("showLayoutSwitchQuickSetting", s.showLayoutSwitchQuickSetting)
                put("workProfileMode", s.workProfileMode.id)
                put("workProfileInHvAsFolder", s.workProfileInHvAsFolder)
                put("workFirstInHvMode", s.workFirstInHvMode)
                put("workAutoGroupStatus", s.workAutoGroupStatus)
                put("workPreGroupAssignments", serializeStringMapObj(s.workPreGroupAssignments))
                put("spacingConfig", serializeSpacingConfigObj(s.spacingConfig))
                put("drawerFolders", JSONArray(serializeDrawerFolders(s.drawerFolders)))
                put("hvDrawerOrder", JSONArray(s.hvDrawerOrder))
                put("categoryOrder", JSONArray(s.categoryOrder))
                put("tabCategoryOrder", JSONArray(s.tabCategoryOrder))
                put("categoryAppOrders", JSONObject(serializeStringListMap(s.categoryAppOrders)))
                put("lastSeenChangelogVersionCode", s.lastSeenChangelogVersionCode)
                put("categories", JSONArray(serializeCategories(s.categories)))
                put("assignments", serializeStringMapObj(s.assignments))
                put("pinnedPackages", JSONArray(s.pinnedPackages))
                put("dockPackages", JSONArray(s.dockPackages))
                put("hiddenPackages", JSONArray(s.hiddenPackages.toList()))
            }
        }

        fun decodeStateJson(root: JSONObject): LauncherStateData? {
            val schemaVersion = root.optInt("schemaVersion", -1)
            if (schemaVersion < 1 || schemaVersion > STATE_SCHEMA_VERSION) return null
            if (!root.has("categories") && !root.has("setupCompleted")) return null

            val transparency = root.optInt("drawerTransparencyPercent", 20).coerceIn(0, 100)
            val categories = parseCategoriesArray(root.optJSONArray("categories")).ifEmpty { DefaultCategories.initial }
            val workProfileMode = WorkProfileDisplayMode.fromId(optNullableString(root, "workProfileMode"))
            val drawerStyle = AppDrawerStyle.fromId(optNullableString(root, "drawerStyle"))
            val resolvedMinimalH = if (root.has("minimalHorizontalAlignFraction")) {
                root.optDouble("minimalHorizontalAlignFraction", 0.0).toFloat()
            } else {
                when (MinimalHorizontalAlign.fromId(optNullableString(root, "minimalHorizontalAlign"))) {
                    MinimalHorizontalAlign.LEFT -> 0f
                    MinimalHorizontalAlign.CENTER -> 0.5f
                    MinimalHorizontalAlign.RIGHT -> 1f
                }
            }

            return sanitizeState(
                LauncherStateData(
                    setupCompleted = root.optBoolean("setupCompleted", false),
                    categories = categories,
                    assignments = parseStringMapObj(root.optJSONObject("assignments")),
                    pinnedPackages = parseStringListArray(root.optJSONArray("pinnedPackages")),
                    dockPackages = parseStringListArray(root.optJSONArray("dockPackages")),
                    hiddenPackages = parseStringListArray(root.optJSONArray("hiddenPackages")).toSet(),
                    categoriesAlignBottom = if (root.has("categoriesAlignBottom")) {
                        root.optBoolean("categoriesAlignBottom", true)
                    } else {
                        true
                    },
                    tabsAlignBottom = if (root.has("tabsAlignBottom")) {
                        root.optBoolean("tabsAlignBottom", true)
                    } else {
                        true
                    },
                    drawerTransparencyPercent = transparency,
                    folderTransparencyPercent = root.optInt("folderTransparencyPercent", transparency).coerceIn(0, 100),
                    folderSortMode = FolderSortMode.fromId(optNullableString(root, "folderSortMode")),
                    themeMode = LauncherThemeMode.fromId(optNullableString(root, "themeMode")),
                    drawerBackgroundMode = DrawerBackgroundMode.fromId(optNullableString(root, "drawerBackgroundMode")),
                    drawerBackgroundSource = DrawerBackgroundSource.fromId(optNullableString(root, "drawerBackgroundSource")),
                    drawerBackgroundColor = root.optLong("drawerBackgroundColor", 0xFF0E0E10L),
                    drawerBackgroundImageUri = optNullableString(root, "drawerBackgroundImageUri"),
                    iconPackMode = IconPackMode.fromId(optNullableString(root, "iconPackMode")),
                    iconPackTonePercent = root.optInt("iconPackTonePercent", 8).coerceIn(0, 100),
                    iconPackUseMaterialYou = root.optBoolean("iconPackUseMaterialYou", false),
                    thirdPartyIconPackPackage = optNullableString(root, "thirdPartyIconPackPackage"),
                    dockIconSizeDp = LauncherInputValidator.clampIconSizeDp(root.optInt("dockIconSizeDp", 60)),
                    homeIconSizeDp = LauncherInputValidator.clampIconSizeDp(root.optInt("homeIconSizeDp", 60)),
                    drawerIconSizeDp = LauncherInputValidator.clampIconSizeDp(root.optInt("drawerIconSizeDp", 60)),
                    dockIconSizeSameAsHome = root.optBoolean("dockIconSizeSameAsHome", false),
                    drawerIconSizeSameAsHome = root.optBoolean("drawerIconSizeSameAsHome", false),
                    showDockLabels = root.optBoolean("showDockLabels", false),
                    homeLabelStyle = parseLabelStyleObj(root.optJSONObject("homeLabelStyle")),
                    horizontalLabelStyle = parseLabelStyleObj(root.optJSONObject("horizontalLabelStyle")),
                    verticalLabelStyle = parseLabelStyleObj(root.optJSONObject("verticalLabelStyle")),
                    categoriesLabelStyle = parseLabelStyleObj(root.optJSONObject("categoriesLabelStyle")),
                    categoryAppsLabelStyle = parseLabelStyleObj(root.optJSONObject("categoryAppsLabelStyle")),
                    tabLabelStyle = parseLabelStyleObj(root.optJSONObject("tabLabelStyle")),
                    minimalDrawerLabelStyle = parseMinimalDrawerLabelStyleObj(root.optJSONObject("minimalDrawerLabelStyle")),
                    minimalDrawerTwoColumns = root.optBoolean("minimalDrawerTwoColumns", false),
                    showDock = root.optBoolean("showDock", true),
                    dockUseRecentAppsWhenEmpty = root.optBoolean("dockUseRecentAppsWhenEmpty", false),
                    showRecentApps = root.optBoolean("showRecentApps", true),
                    recentAppPackages = parseStringListArray(root.optJSONArray("recentAppPackages")),
                    drawerTransitionStyle = DrawerTransitionStyle.fromId(optNullableString(root, "drawerTransitionStyle")),
                    wallpaperId = optNullableString(root, "wallpaperId") ?: "system",
                    swipeUpAction = GestureAction.fromId(optNullableString(root, "swipeUpAction"), GestureAction.OPEN_DRAWER),
                    swipeDownAction = GestureAction.fromId(optNullableString(root, "swipeDownAction"), GestureAction.OPEN_NOTIFICATIONS),
                    doubleTapAction = GestureAction.fromId(optNullableString(root, "doubleTapAction"), GestureAction.OPEN_SEARCH),
                    longPressAction = GestureAction.fromId(optNullableString(root, "longPressAction"), GestureAction.NONE),
                    pinchInAction = GestureAction.fromId(optNullableString(root, "pinchInAction"), GestureAction.EDIT_HOME),
                    pinchOutAction = GestureAction.fromId(optNullableString(root, "pinchOutAction"), GestureAction.EDIT_HOME),
                    twoFingerSwipeUpAction = GestureAction.fromId(optNullableString(root, "twoFingerSwipeUpAction"), GestureAction.OPEN_SETTINGS),
                    twoFingerSwipeDownAction = GestureAction.fromId(optNullableString(root, "twoFingerSwipeDownAction"), GestureAction.TOGGLE_MINIMAL_MODE),
                    gestureAppTargets = parseStringMapObj(root.optJSONObject("gestureAppTargets")),
                    homePageCount = root.optInt("homePageCount", 1).coerceAtLeast(1),
                    homeAppPages = parseStringIntMapObj(root.optJSONObject("homeAppPages")),
                    homeWidgets = parseHomeWidgetsArray(root.optJSONArray("homeWidgets")),
                    freshStartClockWidgetInitialized = root.optBoolean("freshStartClockWidgetInitialized", false),
                    showHomeApps = root.optBoolean("showHomeApps", true),
                    useHomeSubgrid = root.optBoolean("useHomeSubgrid", false),
                    allowHomeOverlap = root.optBoolean("allowHomeOverlap", false),
                    autoAddNewAppsToHome = root.optBoolean("autoAddNewAppsToHome", true),
                    homeFreeMode = root.optBoolean("homeFreeMode", true),
                    homeAppPositions = parseHomeAppPositionsObj(root.optJSONObject("homeAppPositions")),
                    homeFolders = parseHomeFoldersArray(root.optJSONArray("homeFolders")),
                    homeGridCols = root.optInt("homeGridCols", 4),
                    homeGridRows = root.optInt("homeGridRows", 5),
                    drawerGridCols = root.optInt("drawerGridCols", 4),
                    drawerGridRows = root.optInt("drawerGridRows", 6),
                    dockGridCols = root.optInt("dockGridCols", 5),
                    dockGridRows = root.optInt("dockGridRows", 1),
                    drawerStyle = drawerStyle,
                    useDrawerFolders = drawerStyle == AppDrawerStyle.FOLDERS,
                    horizontalPageIndicatorStyle = PageIndicatorStyle.fromId(optNullableString(root, "horizontalPageIndicatorStyle")),
                    horizontalLoopPages = root.optBoolean("horizontalLoopPages", false),
                    verticalFastScrollbar = root.optBoolean("verticalFastScrollbar", true),
                    tabRailAlignment = TabRailAlignment.fromId(optNullableString(root, "tabRailAlignment")),
                    tabRailCollapsible = root.optBoolean("tabRailCollapsible", false),
                    rememberLastOpenTab = root.optBoolean("rememberLastOpenTab", true),
                    lastOpenTabIndex = root.optInt("lastOpenTabIndex", 0),
                    lastOpenTabId = optNullableString(root, "lastOpenTabId"),
                    hiddenTabCategoryIds = parseStringListArray(root.optJSONArray("hiddenTabCategoryIds")).toSet(),
                    homeMode = if (root.has("homeMode")) {
                        HomeMode.fromId(optNullableString(root, "homeMode"))
                    } else if (root.optBoolean("minimalMode", false)) {
                        HomeMode.MINIMAL_TEXT
                    } else {
                        HomeMode.STANDARD_GRID
                    },
                    mainHomePageIndex = root.optInt("mainHomePageIndex", 0),
                    minimalPinnedPackages = parseStringListArray(root.optJSONArray("minimalPinnedPackages")),
                    minimalUseRecentAppsWhenEmpty = root.optBoolean("minimalUseRecentAppsWhenEmpty", false),
                    minimalShowClock = root.optBoolean("minimalShowClock", true),
                    minimalShowDate = root.optBoolean("minimalShowDate", true),
                    minimalShowWeather = root.optBoolean("minimalShowWeather", true),
                    minimalTwoColumns = root.optBoolean("minimalTwoColumns", false),
                    minimalHorizontalAlign = MinimalHorizontalAlign.fromId(optNullableString(root, "minimalHorizontalAlign")),
                    minimalAlignFromBottom = root.optBoolean("minimalAlignFromBottom", false),
                    minimalHorizontalAlignFraction = resolvedMinimalH,
                    minimalVerticalAlignFraction = if (root.has("minimalVerticalAlignFraction")) {
                        root.optDouble("minimalVerticalAlignFraction", 0.0).toFloat()
                    } else {
                        if (root.optBoolean("minimalAlignFromBottom", false)) 1f else 0f
                    },
                    minimalClockHorizontalAlignFraction = if (root.has("minimalClockHorizontalAlignFraction")) {
                        root.optDouble("minimalClockHorizontalAlignFraction", 0.0).toFloat()
                    } else {
                        resolvedMinimalH
                    },
                    minimalClockVerticalAlignFraction = if (root.has("minimalClockVerticalAlignFraction")) {
                        root.optDouble("minimalClockVerticalAlignFraction", 0.0).toFloat()
                    } else {
                        0f
                    },
                    minimalLabelSizeSp = root.optInt("minimalLabelSizeSp", 18),
                    minimalTextColorMode = MinimalTextColorMode.fromId(optNullableString(root, "minimalTextColorMode")),
                    minimalCustomTextColor = root.optLong("minimalCustomTextColor", 0xFFFFFFFFL),
                    drawerBackgroundFilter = DrawerBackgroundFilter.fromId(optNullableString(root, "drawerBackgroundFilter")),
                    drawerFilterIntensityPercent = root.optInt("drawerFilterIntensityPercent", 60),
                    drawerFilterCustomColor = root.optLong("drawerFilterCustomColor", 0xFF141824L),
                    iconShape = AppIconShape.fromId(optNullableString(root, "iconShape")),
                    workIconShape = AppIconShape.fromId(optNullableString(root, "workIconShape")),
                    workIconShapeSameAsPersonal = root.optBoolean("workIconShapeSameAsPersonal", false),
                    useThemedIcons = root.optBoolean("useThemedIcons", false),
                    fontStyle = LauncherFontStyle.fromId(optNullableString(root, "fontStyle")),
                    enableBlurBehindOverlays = root.optBoolean("enableBlurBehindOverlays", true),
                    surfaceConfig = parseSurfaceConfigObj(root.optJSONObject("surfaceConfig")),
                    showLayoutSwitchQuickSetting = root.optBoolean("showLayoutSwitchQuickSetting", true),
                    workProfileMode = workProfileMode,
                    workProfileInHvAsFolder = if (root.has("workProfileInHvAsFolder")) {
                        root.optBoolean("workProfileInHvAsFolder", false)
                    } else {
                        workProfileMode == WorkProfileDisplayMode.FOLDER
                    },
                    workFirstInHvMode = root.optBoolean("workFirstInHvMode", false),
                    workAutoGroupStatus = optNullableString(root, "workAutoGroupStatus") ?: "none",
                    workPreGroupAssignments = parseStringMapObj(root.optJSONObject("workPreGroupAssignments")),
                    spacingConfig = parseSpacingConfigObj(root.optJSONObject("spacingConfig")),
                    drawerFolders = parseDrawerFoldersArray(root.optJSONArray("drawerFolders")),
                    hvDrawerOrder = parseStringListArray(root.optJSONArray("hvDrawerOrder")),
                    categoryOrder = parseStringListArray(root.optJSONArray("categoryOrder")),
                    tabCategoryOrder = parseStringListArray(root.optJSONArray("tabCategoryOrder")),
                    categoryAppOrders = parseStringListMapObj(root.optJSONObject("categoryAppOrders")),
                    lastSeenChangelogVersionCode = root.optInt("lastSeenChangelogVersionCode", 0)
                )
            )
        }

        private fun parseCategories(raw: String?): List<AppCategory> =
            if (raw.isNullOrBlank()) emptyList() else try {
                parseCategoriesArray(JSONArray(raw))
            } catch (_: Exception) {
                emptyList()
            }

        private fun parseCategoriesArray(array: JSONArray?): List<AppCategory> {
            if (array == null) return emptyList()
            return buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = LauncherInputValidator.sanitizeName(obj.optString("id"), "", 48)
                    val name = LauncherInputValidator.sanitizeName(obj.optString("name"))
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(AppCategory(id = id, name = name, description = obj.optString("description", "")))
                    }
                }
            }
        }

        private fun serializeCategories(categories: List<AppCategory>): String {
            val array = JSONArray()
            categories.forEach { category ->
                array.put(
                    JSONObject().apply {
                        put("id", category.id)
                        put("name", category.name)
                        put("description", category.description)
                    }
                )
            }
            return array.toString()
        }

        private fun parseStringMap(raw: String?): Map<String, String> =
            if (raw.isNullOrBlank()) emptyMap() else try {
                parseStringMapObj(JSONObject(raw))
            } catch (_: Exception) {
                emptyMap()
            }

        private fun parseStringMapObj(obj: JSONObject?): Map<String, String> {
            if (obj == null) return emptyMap()
            return buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optString(key, ""))
                }
            }
        }

        private fun serializeStringMapObj(map: Map<String, String>): JSONObject =
            JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }

        private fun parseStringList(raw: String?): List<String> =
            if (raw.isNullOrBlank()) emptyList() else try {
                parseStringListArray(JSONArray(raw))
            } catch (_: Exception) {
                emptyList()
            }

        private fun parseStringListArray(array: JSONArray?): List<String> {
            if (array == null) return emptyList()
            return buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val value = array.optString(i, "").trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }

        private fun parseStringIntMap(raw: String?): Map<String, Int> =
            if (raw.isNullOrBlank()) emptyMap() else try {
                parseStringIntMapObj(JSONObject(raw))
            } catch (_: Exception) {
                emptyMap()
            }

        private fun parseStringIntMapObj(obj: JSONObject?): Map<String, Int> {
            if (obj == null) return emptyMap()
            return buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optInt(key, 0).coerceAtLeast(0))
                }
            }
        }

        private fun serializeStringIntMapObj(map: Map<String, Int>): JSONObject =
            JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }

        private fun parseHomeWidgets(raw: String?): List<HomeWidgetItem> =
            if (raw.isNullOrBlank()) emptyList() else try {
                parseHomeWidgetsArray(JSONArray(raw))
            } catch (_: Exception) {
                emptyList()
            }

        private fun parseHomeWidgetsArray(array: JSONArray?): List<HomeWidgetItem> {
            if (array == null) return emptyList()
            val fallbackRowByPage = mutableMapOf<Int, Int>()
            return buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", -1)
                    val isBuiltIn = obj.optBoolean("builtInClockNowPlaying", false)
                    val page = obj.optInt("page", 0).coerceAtLeast(0)
                    if (isBuiltIn || id >= 0) {
                        val col = obj.optInt("col", 0).coerceIn(0, 7)
                        val row = if (obj.has("row")) {
                            obj.optInt("row", 0).coerceIn(0, 9)
                        } else {
                            val next = fallbackRowByPage[page] ?: 0
                            fallbackRowByPage[page] = (next + 2).coerceAtMost(4)
                            next
                        }
                        val colSpan = obj.optInt("colSpan", 4).coerceIn(1, 8)
                        val rowSpan = obj.optInt("rowSpan", if (isBuiltIn) 1 else 2).coerceIn(1, 10)
                        add(
                            HomeWidgetItem(
                                appWidgetId = id,
                                pageIndex = page,
                                col = col,
                                row = row,
                                colSpan = colSpan,
                                rowSpan = rowSpan,
                                isPlaceholder = obj.optBoolean("placeholder", false),
                                placeholderLabel = obj.optString("label", ""),
                                isBuiltInClockNowPlaying = isBuiltIn,
                                stackGroupId = optNullableString(obj, "stackGroupId"),
                                stackOrder = obj.optInt("stackOrder", 0).coerceAtLeast(0)
                            )
                        )
                    }
                }
            }
        }

        private fun serializeHomeWidgets(items: List<HomeWidgetItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("id", item.appWidgetId)
                        put("page", item.pageIndex)
                        put("col", item.col)
                        put("row", item.row)
                        put("colSpan", item.colSpan)
                        put("rowSpan", item.rowSpan)
                        if (item.isPlaceholder) {
                            put("placeholder", true)
                            put("label", item.placeholderLabel)
                        }
                        if (item.isBuiltInClockNowPlaying) {
                            put("builtInClockNowPlaying", true)
                        }
                        if (!item.stackGroupId.isNullOrBlank()) {
                            put("stackGroupId", item.stackGroupId)
                            put("stackOrder", item.stackOrder)
                        }
                    }
                )
            }
            return array.toString()
        }

        fun serializeLabelStyleObj(style: SectionLabelStyle): JSONObject {
            val clean = LauncherInputValidator.clampLabelStyle(style)
            return JSONObject().apply {
                put("showLabels", clean.showLabels)
                put("sizeSp", clean.labelSizeSp)
                put("colorMode", clean.colorMode.id)
                put("customColor", clean.customColorArgb)
            }
        }

        fun parseLabelStyleObj(obj: JSONObject?): SectionLabelStyle {
            if (obj == null) return SectionLabelStyle()
            return LauncherInputValidator.clampLabelStyle(
                SectionLabelStyle(
                    showLabels = obj.optBoolean("showLabels", true),
                    labelSizeSp = obj.optInt("sizeSp", 12),
                    colorMode = MinimalTextColorMode.fromId(optNullableString(obj, "colorMode")),
                    customColorArgb = obj.optLong("customColor", 0xFFFFFFFFL)
                )
            )
        }

        fun serializeMinimalDrawerLabelStyleObj(style: SectionLabelStyle): JSONObject {
            val clean = LauncherInputValidator.clampMinimalDrawerLabelStyle(style)
            return JSONObject().apply {
                put("showLabels", true)
                put("sizeSp", clean.labelSizeSp)
                put("colorMode", clean.colorMode.id)
                put("customColor", clean.customColorArgb)
            }
        }

        fun parseMinimalDrawerLabelStyleObj(obj: JSONObject?): SectionLabelStyle {
            if (obj == null) return SectionLabelStyle(showLabels = true, labelSizeSp = 18)
            return LauncherInputValidator.clampMinimalDrawerLabelStyle(
                SectionLabelStyle(
                    showLabels = true,
                    labelSizeSp = obj.optInt("sizeSp", 18),
                    colorMode = MinimalTextColorMode.fromId(optNullableString(obj, "colorMode")),
                    customColorArgb = obj.optLong("customColor", 0xFFFFFFFFL)
                )
            )
        }

        private fun parseHomeAppPositions(raw: String?): Map<String, HomeAppPosition> =
            if (raw.isNullOrBlank()) emptyMap() else try {
                parseHomeAppPositionsObj(JSONObject(raw))
            } catch (_: Exception) {
                emptyMap()
            }

        private fun parseHomeAppPositionsObj(obj: JSONObject?): Map<String, HomeAppPosition> {
            if (obj == null) return emptyMap()
            return buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val pkg = keys.next()
                    val pos = obj.optJSONObject(pkg) ?: continue
                    val x = LauncherInputValidator.clampFraction(pos.optDouble("x", 0.0).toFloat())
                    val y = LauncherInputValidator.clampFraction(pos.optDouble("y", 0.0).toFloat())
                    put(pkg, HomeAppPosition(xFraction = x, yFraction = y))
                }
            }
        }

        private fun serializeHomeAppPositions(positions: Map<String, HomeAppPosition>): String {
            val obj = JSONObject()
            positions.forEach { (pkg, pos) ->
                obj.put(
                    pkg,
                    JSONObject().apply {
                        put("x", LauncherInputValidator.clampFraction(pos.xFraction).toDouble())
                        put("y", LauncherInputValidator.clampFraction(pos.yFraction).toDouble())
                    }
                )
            }
            return obj.toString()
        }

        private fun parseHomeFolders(raw: String?): List<HomeFolderItem> =
            if (raw.isNullOrBlank()) emptyList() else try {
                parseHomeFoldersArray(JSONArray(raw))
            } catch (_: Exception) {
                emptyList()
            }

        private fun parseHomeFoldersArray(array: JSONArray?): List<HomeFolderItem> {
            if (array == null) return emptyList()
            return buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "")
                    val name = LauncherInputValidator.sanitizeName(obj.optString("name", "Category"), "Category")
                    val page = obj.optInt("page", 0).coerceAtLeast(0)
                    val x = LauncherInputValidator.clampFraction(obj.optDouble("x", 0.5).toFloat())
                    val y = LauncherInputValidator.clampFraction(obj.optDouble("y", 0.5).toFloat())
                    val pkgs = parseStringListArray(obj.optJSONArray("pkgs"))
                    val style = HomeFolderStyle.fromId(optNullableString(obj, "style"))
                    if (id.isNotBlank() && pkgs.isNotEmpty()) {
                        add(HomeFolderItem(id = id, name = name, pageIndex = page, packages = pkgs, xFraction = x, yFraction = y, style = style))
                    }
                }
            }
        }

        private fun serializeHomeFolders(folders: List<HomeFolderItem>): String {
            val array = JSONArray()
            folders.forEach { f ->
                array.put(
                    JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("page", f.pageIndex)
                        put("x", LauncherInputValidator.clampFraction(f.xFraction).toDouble())
                        put("y", LauncherInputValidator.clampFraction(f.yFraction).toDouble())
                        put("pkgs", JSONArray(f.packages))
                        put("style", f.style.id)
                    }
                )
            }
            return array.toString()
        }

        private fun parseSpacingConfig(raw: String?): LauncherSpacingConfig =
            if (raw.isNullOrBlank()) LauncherSpacingConfig() else try {
                parseSpacingConfigObj(JSONObject(raw))
            } catch (_: Exception) {
                LauncherSpacingConfig()
            }

        fun parseSpacingConfigObj(obj: JSONObject?): LauncherSpacingConfig {
            if (obj == null) return LauncherSpacingConfig()
            val homeObj = obj.optJSONObject("home")
            val folderObj = obj.optJSONObject("folder")
            val drawerObj = obj.optJSONObject("drawer")
            return LauncherInputValidator.clampSpacingConfig(
                LauncherSpacingConfig(
                    home = HomeSpacingConfig(
                        horizontalMarginDp = homeObj?.optInt("hMargin", 16) ?: 16,
                        verticalMarginDp = homeObj?.optInt("vMargin", 12) ?: 12,
                        dockBottomMarginDp = homeObj?.optInt("dockBottom", 6) ?: 6,
                        dockHorizontalPaddingDp = homeObj?.optInt("dockHPadding", 18) ?: 18,
                        dockVerticalPaddingDp = homeObj?.optInt("dockVPadding", 10) ?: 10,
                        dockIconSpacingDp = homeObj?.optInt("dockIconGap", 6) ?: 6
                    ),
                    folder = FolderSpacingConfig(
                        internalGridSpacingDp = folderObj?.optInt("gridGap", 8) ?: 8,
                        containerPaddingDp = folderObj?.optInt("padding", 16) ?: 16,
                        iconLabelGapDp = folderObj?.optInt("iconLabelGap", 6) ?: 6
                    ),
                    drawer = DrawerSpacingConfig(
                        horizontalMarginDp = drawerObj?.optInt("hMargin", 16) ?: 16,
                        verticalMarginDp = drawerObj?.optInt("vMargin", 12) ?: 12,
                        topBarClearanceDp = drawerObj?.optInt("topClearance", 8) ?: 8
                    )
                )
            )
        }

        fun serializeSpacingConfigObj(config: LauncherSpacingConfig): JSONObject {
            val c = LauncherInputValidator.clampSpacingConfig(config)
            return JSONObject().apply {
                put("home", JSONObject().apply {
                    put("hMargin", c.home.horizontalMarginDp)
                    put("vMargin", c.home.verticalMarginDp)
                    put("dockBottom", c.home.dockBottomMarginDp)
                    put("dockHPadding", c.home.dockHorizontalPaddingDp)
                    put("dockVPadding", c.home.dockVerticalPaddingDp)
                    put("dockIconGap", c.home.dockIconSpacingDp)
                })
                put("folder", JSONObject().apply {
                    put("gridGap", c.folder.internalGridSpacingDp)
                    put("padding", c.folder.containerPaddingDp)
                    put("iconLabelGap", c.folder.iconLabelGapDp)
                })
                put("drawer", JSONObject().apply {
                    put("hMargin", c.drawer.horizontalMarginDp)
                    put("vMargin", c.drawer.verticalMarginDp)
                    put("topClearance", c.drawer.topBarClearanceDp)
                })
            }
        }

        private fun parseDrawerFolders(raw: String?): List<DrawerFolderItem> =
            if (raw.isNullOrBlank()) emptyList() else try {
                parseDrawerFoldersArray(JSONArray(raw))
            } catch (_: Exception) {
                emptyList()
            }

        private fun parseDrawerFoldersArray(array: JSONArray?): List<DrawerFolderItem> {
            if (array == null) return emptyList()
            return buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val name = LauncherInputValidator.sanitizeName(obj.optString("name", ""))
                    val pkgs = parseStringListArray(obj.optJSONArray("pkgs"))
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(DrawerFolderItem(id = id, name = name, packages = pkgs))
                    }
                }
            }
        }

        private fun serializeDrawerFolders(folders: List<DrawerFolderItem>): String {
            val array = JSONArray()
            folders.forEach { f ->
                array.put(JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("pkgs", JSONArray(f.packages))
                })
            }
            return array.toString()
        }

        private fun parseStringListMap(raw: String?): Map<String, List<String>> =
            if (raw.isNullOrBlank()) emptyMap() else try {
                parseStringListMapObj(JSONObject(raw))
            } catch (_: Exception) {
                emptyMap()
            }

        private fun parseStringListMapObj(obj: JSONObject?): Map<String, List<String>> {
            if (obj == null) return emptyMap()
            return buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val list = parseStringListArray(obj.optJSONArray(key))
                    if (list.isNotEmpty()) put(key, list)
                }
            }
        }

        private fun serializeStringListMap(map: Map<String, List<String>>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, JSONArray(v)) }
            return obj.toString()
        }

        private fun parseSurfaceConfig(raw: String?): ComponentSurfaceConfig =
            if (raw.isNullOrBlank()) ComponentSurfaceConfig() else try {
                parseSurfaceConfigObj(JSONObject(raw))
            } catch (_: Exception) {
                ComponentSurfaceConfig()
            }

        fun parseSurfaceConfigObj(obj: JSONObject?): ComponentSurfaceConfig {
            if (obj == null) return ComponentSurfaceConfig()
            val hasOpaque = obj.has("opaque")
            val opaque = if (hasOpaque) {
                obj.optInt("opaque", 82)
            } else {
                100 - obj.optInt("transparency", 18).coerceIn(0, 100)
            }
            return LauncherInputValidator.clampSurfaceConfig(
                ComponentSurfaceConfig(
                    colorPreset = ComponentSurfaceColor.fromId(optNullableString(obj, "color")),
                    transparencyPercent = 100 - opaque.coerceIn(0, 100),
                    opaqueFilterPercent = opaque.coerceIn(0, 100),
                    blurEnabled = obj.optBoolean("blur", true),
                    borderStyle = ComponentBorderStyle.fromId(optNullableString(obj, "border"))
                )
            )
        }

        fun serializeSurfaceConfigObj(config: ComponentSurfaceConfig): JSONObject {
            val c = LauncherInputValidator.clampSurfaceConfig(config)
            return JSONObject().apply {
                put("color", c.colorPreset.id)
                put("transparency", c.transparencyPercent)
                put("opaque", c.opaqueFilterPercent)
                put("blur", c.blurEnabled)
                put("border", c.borderStyle.id)
            }
        }
    }
}
