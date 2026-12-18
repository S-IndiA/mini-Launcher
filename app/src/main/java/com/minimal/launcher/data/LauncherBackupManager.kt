package com.minimal.launcher.data

import android.content.Context
import android.net.Uri
import com.minimal.launcher.ui.MAX_HOME_GRID_COLS
import com.minimal.launcher.ui.MAX_HOME_GRID_ROWS
import com.minimal.launcher.ui.MIN_HOME_GRID_COLS
import com.minimal.launcher.ui.MIN_HOME_GRID_ROWS
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Full local Backup & Restore (.json and .zip) with schema versioning covering
 * Home screen grid layout, Dock, folders, spacing/appearance preferences,
 * gesture mappings, and changelog state.
 */
object LauncherBackupManager {

    const val BACKUP_SCHEMA_VERSION = 4
    private const val ZIP_ENTRY_NAME = "launcher_backup.json"

    data class BackupImportResult(
        val stateData: LauncherStateData,
        val schemaVersion: Int,
        val exportedAtMillis: Long
    )

    fun exportToJson(state: LauncherStateData, appVersionCode: Int): String {
        val s = LauncherStorage.sanitizeState(state)
        val root = JSONObject().apply {
            put("schemaVersion", BACKUP_SCHEMA_VERSION)
            put("appVersionCode", appVersionCode)
            put("exportedAtMillis", System.currentTimeMillis())

            put("setupCompleted", s.setupCompleted)
            put("themeMode", s.themeMode.id)
            put("drawerBackgroundMode", s.drawerBackgroundMode.id)
            put("drawerTransparencyPercent", s.drawerTransparencyPercent)
            put("folderTransparencyPercent", s.drawerTransparencyPercent)
            put("showLayoutSwitchQuickSetting", s.showLayoutSwitchQuickSetting)
            put("homeMode", s.homeMode.id)
            put("mainHomePageIndex", s.mainHomePageIndex)
            put("minimalPinnedPackages", JSONArray(s.minimalPinnedPackages))
            put("minimalUseRecentAppsWhenEmpty", s.minimalUseRecentAppsWhenEmpty)
            put("minimalShowClock", s.minimalShowClock)
            put("minimalShowDate", s.minimalShowDate)
            put("minimalShowWeather", s.minimalShowWeather)
            put("minimalClockSizeSp", s.minimalClockSizeSp)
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
            put("iconPackMode", s.iconPackMode.id)
            put("iconPackTonePercent", s.iconPackTonePercent)
            put("iconPackUseMaterialYou", s.iconPackUseMaterialYou)
            put("thirdPartyIconPackPackage", s.thirdPartyIconPackPackage ?: "")
            put("dockIconSizeDp", s.dockIconSizeDp)
            put("homeIconSizeDp", s.homeIconSizeDp)
            put("drawerIconSizeDp", s.drawerIconSizeDp)
            put("dockIconSizeSameAsHome", s.dockIconSizeSameAsHome)
            put("drawerIconSizeSameAsHome", s.drawerIconSizeSameAsHome)
            put("dockLabelStyle", LauncherStorage.serializeLabelStyleObj(s.dockLabelStyle))
            put("drawerLabelStyle", LauncherStorage.serializeLabelStyleObj(s.drawerLabelStyle))
            put("homeLabelStyle", LauncherStorage.serializeLabelStyleObj(s.homeLabelStyle))
            put("horizontalLabelStyle", LauncherStorage.serializeLabelStyleObj(s.horizontalLabelStyle))
            put("verticalLabelStyle", LauncherStorage.serializeLabelStyleObj(s.verticalLabelStyle))
            put("categoriesLabelStyle", LauncherStorage.serializeLabelStyleObj(s.categoriesLabelStyle))
            put("categoryAppsLabelStyle", LauncherStorage.serializeLabelStyleObj(s.categoryAppsLabelStyle))
            put("tabLabelStyle", LauncherStorage.serializeLabelStyleObj(s.tabLabelStyle))
            put("showDock", s.showDock)
            put("dockUseRecentAppsWhenEmpty", s.dockUseRecentAppsWhenEmpty)
            put("showRecentApps", s.showRecentApps)
            put("recentAppsAlignBottom", s.recentAppsAlignBottom)
            put("recentAppPackages", JSONArray(s.recentAppPackages))
            put("drawerSearchAlignBottom", s.drawerSearchAlignBottom)
            put("drawerSearchShape", s.drawerSearchShape.id)
            put("drawerSearchSizePercent", s.drawerSearchSizePercent)
            put("drawerTransitionStyle", s.drawerTransitionStyle.id)
            put("wallpaperId", s.wallpaperId)

            put("drawerStyle", s.drawerStyle.id)
            put("drawerFoldersFirst", s.drawerFoldersFirst)
            put("closedFolderGridScale", s.closedFolderGridScale)
            put("openFolderOpacityPercent", s.openFolderOpacityPercent)
            put("folderMinimalModeIds", JSONArray(s.folderMinimalModeIds.toList()))
            put("folderMinimalTwoColumnIds", JSONArray(s.folderMinimalTwoColumnIds.toList()))
            put("horizontalPageIndicatorStyle", s.horizontalPageIndicatorStyle.id)
            put("horizontalLoopPages", s.horizontalLoopPages)
            put("verticalFastScrollbar", s.verticalFastScrollbar)
            put("tabRailAlignment", s.tabRailAlignment.id)
            put("tabRailCollapsible", s.tabRailCollapsible)
            put("rememberLastOpenTab", s.rememberLastOpenTab)
            put("lastOpenTabIndex", s.lastOpenTabIndex)
            put("lastOpenTabId", s.lastOpenTabId ?: "")
            put("hiddenTabCategoryIds", JSONArray(s.hiddenTabCategoryIds.toList()))
            put("folderSortMode", s.folderSortMode.id)
            put("workProfileMode", s.workProfileMode.id)
            put("workProfileInHvAsFolder", s.workProfileInHvAsFolder)
            put("workPlacementOrder", s.workPlacementOrder.id)
            put("workAutoGroupStatus", s.workAutoGroupStatus)
            put("categoriesAlignBottom", s.categoriesAlignBottom)
            put("tabsAlignBottom", s.tabsAlignBottom)

            put("homePageCount", s.homePageCount)
            put("freshStartClockWidgetInitialized", s.freshStartClockWidgetInitialized)
            put("homeGridCols", s.homeGridCols)
            put("homeGridRows", s.homeGridRows)
            put("drawerGridCols", s.drawerGridCols)
            put("drawerGridRows", s.drawerGridRows)
            put("dockGridCols", s.dockGridCols)
            put("dockGridRows", s.dockGridRows)
            put("showHomeApps", s.showHomeApps)
            put("useHomeSubgrid", s.useHomeSubgrid)
            put("allowHomeOverlap", s.allowHomeOverlap)
            put("autoAddNewAppsToHome", s.autoAddNewAppsToHome)
            put("homeFreeMode", s.homeFreeMode)
            put("lastSeenChangelogVersionCode", s.lastSeenChangelogVersionCode)

            put("gestures", JSONObject().apply {
                put("swipeUp", s.swipeUpAction.id)
                put("swipeDown", s.swipeDownAction.id)
                put("doubleTap", s.doubleTapAction.id)
                put("longPress", s.longPressAction.id)
                put("pinchIn", s.pinchInAction.id)
                put("pinchOut", s.pinchOutAction.id)
                put("twoFingerSwipeUp", s.twoFingerSwipeUpAction.id)
                put("twoFingerSwipeDown", s.twoFingerSwipeDownAction.id)
                put("appTargets", JSONObject().apply {
                    s.gestureAppTargets.forEach { (k, v) -> put(k, v) }
                })
            })

            put("categories", JSONArray().apply {
                s.categories.forEach { cat ->
                    put(JSONObject().apply {
                        put("id", cat.id)
                        put("name", cat.name)
                        put("description", cat.description)
                    })
                }
            })
            put("assignments", JSONObject().apply {
                s.assignments.forEach { (k, v) -> put(k, v) }
            })
            put("pinnedPackages", JSONArray(s.pinnedPackages))
            put("dockPackages", JSONArray(s.dockPackages))
            put("hiddenPackages", JSONArray(s.hiddenPackages.toList()))
            put("homeAppPages", JSONObject().apply {
                s.homeAppPages.forEach { (k, v) -> put(k, v) }
            })
            put("homeAppPositions", JSONObject().apply {
                s.homeAppPositions.forEach { (pkg, pos) ->
                    put(pkg, JSONObject().apply {
                        put("x", pos.xFraction.toDouble())
                        put("y", pos.yFraction.toDouble())
                    })
                }
            })
            put("homeFolders", JSONArray().apply {
                s.homeFolders.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("page", f.pageIndex)
                        put("x", f.xFraction.toDouble())
                        put("y", f.yFraction.toDouble())
                        put("style", f.style.id)
                        put("pkgs", JSONArray(f.packages))
                    })
                }
            })
            put("homeWidgets", JSONArray().apply {
                s.homeWidgets.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.appWidgetId)
                        put("page", w.pageIndex)
                        put("col", w.col)
                        put("row", w.row)
                        put("colSpan", w.colSpan)
                        put("rowSpan", w.rowSpan)
                        put("placeholder", w.isPlaceholder)
                        put("label", w.placeholderLabel)
                        if (w.isBuiltInClockNowPlaying) {
                            put("builtInClockNowPlaying", true)
                        }
                        if (!w.stackGroupId.isNullOrBlank()) {
                            put("stackGroupId", w.stackGroupId)
                            put("stackOrder", w.stackOrder)
                        }
                    })
                }
            })
            put("drawerFolders", JSONArray().apply {
                s.drawerFolders.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("pkgs", JSONArray(f.packages))
                    })
                }
            })
            put("hvDrawerOrder", JSONArray(s.hvDrawerOrder))
            put("categoryOrder", JSONArray(s.categoryOrder))
            put("tabCategoryOrder", JSONArray(s.tabCategoryOrder))
            put("categoryAppOrders", JSONObject().apply {
                s.categoryAppOrders.forEach { (k, v) -> put(k, JSONArray(v)) }
            })
        }
        return root.toString(2)
    }

    fun exportToZipBytes(state: LauncherStateData, appVersionCode: Int): ByteArray {
        val json = exportToJson(state, appVersionCode)
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            zos.putNextEntry(ZipEntry(ZIP_ENTRY_NAME))
            zos.write(json.toByteArray(StandardCharsets.UTF_8))
            zos.closeEntry()
        }
        return out.toByteArray()
    }

    fun writeBackupToUri(context: Context, uri: Uri, state: LauncherStateData, appVersionCode: Int, asZip: Boolean) {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            if (asZip) {
                stream.write(exportToZipBytes(state, appVersionCode))
            } else {
                stream.write(exportToJson(state, appVersionCode).toByteArray(StandardCharsets.UTF_8))
            }
        } ?: error("Unable to open backup destination")
    }

    fun readBackupFromUri(context: Context, uri: Uri): BackupImportResult {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to read backup file")
        val jsonText = if (bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
            extractJsonFromZip(bytes) ?: error("Backup archive does not contain $ZIP_ENTRY_NAME")
        } else {
            String(bytes, StandardCharsets.UTF_8)
        }
        return importFromJson(jsonText)
    }

    private fun extractJsonFromZip(bytes: ByteArray): String? {
        ZipInputStream(bytes.inputStream()).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (!entry.isDirectory && entry.name.endsWith(".json", ignoreCase = true)) {
                    return String(zis.readBytes(), StandardCharsets.UTF_8)
                }
            }
        }
        return null
    }

    fun importFromJson(rawJson: String): BackupImportResult {
        val root = JSONObject(rawJson)
        val schemaVersion = root.optInt("schemaVersion", 1)
        if (schemaVersion < 1 || schemaVersion > BACKUP_SCHEMA_VERSION) {
            error("Backup schema v$schemaVersion is unsupported (supported: 1..$BACKUP_SCHEMA_VERSION)")
        }
        val exportedAt = root.optLong("exportedAtMillis", 0L)

        val gestures = root.optJSONObject("gestures")
        val gestureTargetsObj = gestures?.optJSONObject("appTargets")
        val gestureTargets = buildMap {
            gestureTargetsObj?.keys()?.forEach { key ->
                put(key, gestureTargetsObj.optString(key, ""))
            }
        }

        val categories = mutableListOf<AppCategory>()
        val catArr = root.optJSONArray("categories") ?: JSONArray()
        for (i in 0 until catArr.length()) {
            val obj = catArr.optJSONObject(i) ?: continue
            val id = LauncherInputValidator.sanitizeName(obj.optString("id", ""), "", 48)
            val name = LauncherInputValidator.sanitizeName(obj.optString("name", ""))
            if (id.isNotEmpty() && name.isNotEmpty()) {
                categories.add(AppCategory(id = id, name = name, description = obj.optString("description", "")))
            }
        }

        val assignments = mutableMapOf<String, String>()
        val assignObj = root.optJSONObject("assignments")
        assignObj?.keys()?.forEach { key -> assignments[key] = assignObj.optString(key, "") }

        val pinned = readStringList(root.optJSONArray("pinnedPackages"))
        val dock = readStringList(root.optJSONArray("dockPackages")).take(24)
        val hidden = readStringList(root.optJSONArray("hiddenPackages")).toSet()

        val homeAppPages = mutableMapOf<String, Int>()
        val pagesObj = root.optJSONObject("homeAppPages")
        pagesObj?.keys()?.forEach { k -> homeAppPages[k] = pagesObj.optInt(k, 0).coerceAtLeast(0) }

        val homeAppPositions = mutableMapOf<String, HomeAppPosition>()
        val posObj = root.optJSONObject("homeAppPositions")
        posObj?.keys()?.forEach { pkg ->
            val p = posObj.optJSONObject(pkg) ?: return@forEach
            homeAppPositions[pkg] = HomeAppPosition(
                xFraction = LauncherInputValidator.clampFraction(p.optDouble("x", 0.0).toFloat()),
                yFraction = LauncherInputValidator.clampFraction(p.optDouble("y", 0.0).toFloat())
            )
        }

        val homeFolders = mutableListOf<HomeFolderItem>()
        val hfArr = root.optJSONArray("homeFolders") ?: JSONArray()
        for (i in 0 until hfArr.length()) {
            val obj = hfArr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "")
            val pkgs = readStringList(obj.optJSONArray("pkgs"))
            if (id.isNotBlank() && pkgs.isNotEmpty()) {
                homeFolders.add(
                    HomeFolderItem(
                        id = id,
                        name = LauncherInputValidator.sanitizeName(obj.optString("name", "Folder"), "Folder"),
                        pageIndex = obj.optInt("page", 0).coerceAtLeast(0),
                        packages = pkgs,
                        xFraction = LauncherInputValidator.clampFraction(obj.optDouble("x", 0.5).toFloat()),
                        yFraction = LauncherInputValidator.clampFraction(obj.optDouble("y", 0.5).toFloat()),
                        style = HomeFolderStyle.fromId(LauncherStorage.optNullableString(obj, "style"))
                    )
                )
            }
        }

        val homeWidgets = mutableListOf<HomeWidgetItem>()
        val hwArr = root.optJSONArray("homeWidgets") ?: JSONArray()
        for (i in 0 until hwArr.length()) {
            val obj = hwArr.optJSONObject(i) ?: continue
            val id = obj.optInt("id", -1)
            val isBuiltIn = obj.optBoolean("builtInClockNowPlaying", false)
            if (isBuiltIn || id >= 0) {
                homeWidgets.add(
                    HomeWidgetItem(
                        appWidgetId = id,
                        pageIndex = obj.optInt("page", 0).coerceAtLeast(0),
                        col = obj.optInt("col", 0).coerceIn(0, 7),
                        row = obj.optInt("row", 0).coerceIn(0, 9),
                        colSpan = obj.optInt("colSpan", 4).coerceIn(1, 8),
                        rowSpan = obj.optInt("rowSpan", if (isBuiltIn) 1 else 2).coerceIn(1, 10),
                        isPlaceholder = obj.optBoolean("placeholder", false),
                        placeholderLabel = obj.optString("label", ""),
                        isBuiltInClockNowPlaying = isBuiltIn,
                        stackGroupId = LauncherStorage.optNullableString(obj, "stackGroupId"),
                        stackOrder = obj.optInt("stackOrder", 0).coerceAtLeast(0)
                    )
                )
            }
        }

        val drawerFolders = mutableListOf<DrawerFolderItem>()
        val dfArr = root.optJSONArray("drawerFolders") ?: JSONArray()
        for (i in 0 until dfArr.length()) {
            val obj = dfArr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val name = LauncherInputValidator.sanitizeName(obj.optString("name", ""))
            val pkgs = readStringList(obj.optJSONArray("pkgs"))
            if (id.isNotEmpty() && name.isNotEmpty()) {
                drawerFolders.add(DrawerFolderItem(id = id, name = name, packages = pkgs))
            }
        }

        val categoryAppOrders = mutableMapOf<String, List<String>>()
        val catOrdersObj = root.optJSONObject("categoryAppOrders")
        catOrdersObj?.keys()?.forEach { key ->
            val list = readStringList(catOrdersObj.optJSONArray(key))
            if (list.isNotEmpty()) categoryAppOrders[key] = list
        }

        val transparency = root.optInt("drawerTransparencyPercent", 20).coerceIn(0, 100)
        val drawerStyle = AppDrawerStyle.fromId(LauncherStorage.optNullableString(root, "drawerStyle"))
        val workProfileMode = WorkProfileDisplayMode.fromId(LauncherStorage.optNullableString(root, "workProfileMode"))
        val resolvedMinimalH = if (root.has("minimalHorizontalAlignFraction")) {
            root.optDouble("minimalHorizontalAlignFraction", 0.0).toFloat()
        } else {
            when (MinimalHorizontalAlign.fromId(LauncherStorage.optNullableString(root, "minimalHorizontalAlign"))) {
                MinimalHorizontalAlign.LEFT -> 0f
                MinimalHorizontalAlign.CENTER -> 0.5f
                MinimalHorizontalAlign.RIGHT -> 1f
            }
        }
        val verticalLabelStyle = LauncherStorage.parseLabelStyleObj(root.optJSONObject("verticalLabelStyle"))
        val drawerLabelStyle = if (root.has("drawerLabelStyle")) {
            LauncherStorage.parseLabelStyleObj(root.optJSONObject("drawerLabelStyle"))
        } else {
            verticalLabelStyle
        }
        val dockLabelStyle = if (root.has("dockLabelStyle")) {
            LauncherStorage.parseLabelStyleObj(root.optJSONObject("dockLabelStyle"), defaultShowLabels = false)
        } else {
            SectionLabelStyle(showLabels = root.optBoolean("showDockLabels", false), labelSizeSp = 12)
        }
        val workPlacementOrder = if (root.has("workPlacementOrder")) {
            WorkPlacementOrder.fromId(LauncherStorage.optNullableString(root, "workPlacementOrder"))
        } else if (root.optBoolean("workFirstInHvMode", false)) {
            WorkPlacementOrder.FIRST
        } else {
            WorkPlacementOrder.ALPHABETICAL
        }

        val stateData = LauncherStorage.sanitizeState(
            LauncherStateData(
                setupCompleted = root.optBoolean("setupCompleted", true),
                categories = if (categories.isEmpty()) DefaultCategories.initial else categories,
                assignments = assignments,
                pinnedPackages = pinned,
                dockPackages = dock,
                hiddenPackages = hidden,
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
                folderTransparencyPercent = transparency,
                folderSortMode = FolderSortMode.fromId(LauncherStorage.optNullableString(root, "folderSortMode")),
                themeMode = LauncherThemeMode.fromId(LauncherStorage.optNullableString(root, "themeMode")),
                drawerBackgroundMode = DrawerBackgroundMode.fromId(LauncherStorage.optNullableString(root, "drawerBackgroundMode")),
                iconPackMode = IconPackMode.fromId(LauncherStorage.optNullableString(root, "iconPackMode")),
                iconPackTonePercent = root.optInt("iconPackTonePercent", 8).coerceIn(0, 100),
                iconPackUseMaterialYou = root.optBoolean("iconPackUseMaterialYou", false),
                thirdPartyIconPackPackage = LauncherStorage.optNullableString(root, "thirdPartyIconPackPackage"),
                dockIconSizeDp = LauncherInputValidator.clampIconSizeDp(root.optInt("dockIconSizeDp", 60)),
                homeIconSizeDp = LauncherInputValidator.clampIconSizeDp(root.optInt("homeIconSizeDp", 60)),
                drawerIconSizeDp = LauncherInputValidator.clampIconSizeDp(root.optInt("drawerIconSizeDp", 60)),
                dockIconSizeSameAsHome = root.optBoolean("dockIconSizeSameAsHome", false),
                drawerIconSizeSameAsHome = root.optBoolean("drawerIconSizeSameAsHome", false),
                dockLabelStyle = dockLabelStyle,
                drawerLabelStyle = drawerLabelStyle,
                homeLabelStyle = LauncherStorage.parseLabelStyleObj(root.optJSONObject("homeLabelStyle")),
                horizontalLabelStyle = LauncherStorage.parseLabelStyleObj(root.optJSONObject("horizontalLabelStyle")),
                verticalLabelStyle = verticalLabelStyle,
                categoriesLabelStyle = LauncherStorage.parseLabelStyleObj(root.optJSONObject("categoriesLabelStyle")),
                categoryAppsLabelStyle = LauncherStorage.parseLabelStyleObj(root.optJSONObject("categoryAppsLabelStyle")),
                tabLabelStyle = LauncherStorage.parseLabelStyleObj(root.optJSONObject("tabLabelStyle")),
                showDock = root.optBoolean("showDock", true),
                dockUseRecentAppsWhenEmpty = root.optBoolean("dockUseRecentAppsWhenEmpty", false),
                showRecentApps = root.optBoolean("showRecentApps", true),
                recentAppsAlignBottom = root.optBoolean("recentAppsAlignBottom", false),
                recentAppPackages = readStringList(root.optJSONArray("recentAppPackages")),
                drawerSearchAlignBottom = root.optBoolean("drawerSearchAlignBottom", false),
                drawerSearchShape = DrawerSearchShape.fromId(LauncherStorage.optNullableString(root, "drawerSearchShape")),
                drawerSearchSizePercent = root.optInt("drawerSearchSizePercent", 100),
                drawerTransitionStyle = DrawerTransitionStyle.fromId(LauncherStorage.optNullableString(root, "drawerTransitionStyle")),
                wallpaperId = LauncherStorage.optNullableString(root, "wallpaperId") ?: "system",
                swipeUpAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "swipeUp"), GestureAction.OPEN_DRAWER),
                swipeDownAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "swipeDown"), GestureAction.OPEN_NOTIFICATIONS),
                doubleTapAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "doubleTap"), GestureAction.OPEN_SEARCH),
                longPressAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "longPress"), GestureAction.NONE),
                pinchInAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "pinchIn"), GestureAction.EDIT_HOME),
                pinchOutAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "pinchOut"), GestureAction.EDIT_HOME),
                twoFingerSwipeUpAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "twoFingerSwipeUp"), GestureAction.OPEN_SETTINGS),
                twoFingerSwipeDownAction = GestureAction.fromId(LauncherStorage.optNullableString(gestures, "twoFingerSwipeDown"), GestureAction.TOGGLE_MINIMAL_MODE),
                gestureAppTargets = gestureTargets,
                homePageCount = root.optInt("homePageCount", 1).coerceAtLeast(1),
                homeAppPages = homeAppPages,
                homeWidgets = homeWidgets,
                freshStartClockWidgetInitialized = root.optBoolean("freshStartClockWidgetInitialized", false),
                showHomeApps = root.optBoolean("showHomeApps", true),
                useHomeSubgrid = root.optBoolean("useHomeSubgrid", false),
                allowHomeOverlap = root.optBoolean("allowHomeOverlap", false),
                autoAddNewAppsToHome = root.optBoolean("autoAddNewAppsToHome", true),
                homeFreeMode = root.optBoolean("homeFreeMode", true),
                homeAppPositions = homeAppPositions,
                homeFolders = homeFolders,
                homeGridCols = root.optInt("homeGridCols", 4).coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS),
                homeGridRows = root.optInt("homeGridRows", 7).coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS),
                drawerGridCols = root.optInt("drawerGridCols", 4).coerceIn(2, 8),
                drawerGridRows = root.optInt("drawerGridRows", 7).coerceIn(2, 12),
                dockGridCols = root.optInt("dockGridCols", 4).coerceIn(1, 8),
                dockGridRows = root.optInt("dockGridRows", 1).coerceIn(1, 3),
                drawerStyle = drawerStyle,
                drawerFoldersFirst = root.optBoolean("drawerFoldersFirst", false),
                closedFolderGridScale = root.optInt("closedFolderGridScale", 1),
                openFolderOpacityPercent = root.optInt("openFolderOpacityPercent", 78),
                folderMinimalModeIds = readStringList(root.optJSONArray("folderMinimalModeIds")).toSet(),
                folderMinimalTwoColumnIds = readStringList(root.optJSONArray("folderMinimalTwoColumnIds")).toSet(),
                useDrawerFolders = drawerStyle == AppDrawerStyle.FOLDERS,
                horizontalPageIndicatorStyle = PageIndicatorStyle.fromId(LauncherStorage.optNullableString(root, "horizontalPageIndicatorStyle")),
                horizontalLoopPages = root.optBoolean("horizontalLoopPages", false),
                verticalFastScrollbar = root.optBoolean("verticalFastScrollbar", true),
                tabRailAlignment = TabRailAlignment.fromId(LauncherStorage.optNullableString(root, "tabRailAlignment")),
                tabRailCollapsible = root.optBoolean("tabRailCollapsible", false),
                rememberLastOpenTab = root.optBoolean("rememberLastOpenTab", true),
                lastOpenTabIndex = root.optInt("lastOpenTabIndex", 0),
                lastOpenTabId = LauncherStorage.optNullableString(root, "lastOpenTabId"),
                hiddenTabCategoryIds = readStringList(root.optJSONArray("hiddenTabCategoryIds")).toSet(),
                homeMode = if (root.has("homeMode")) {
                    HomeMode.fromId(LauncherStorage.optNullableString(root, "homeMode"))
                } else if (root.optBoolean("minimalMode", false)) {
                    HomeMode.MINIMAL_TEXT
                } else {
                    HomeMode.STANDARD_GRID
                },
                mainHomePageIndex = root.optInt("mainHomePageIndex", 0),
                minimalPinnedPackages = readStringList(root.optJSONArray("minimalPinnedPackages")),
                minimalUseRecentAppsWhenEmpty = root.optBoolean("minimalUseRecentAppsWhenEmpty", false),
                minimalShowClock = root.optBoolean("minimalShowClock", true),
                minimalShowDate = root.optBoolean("minimalShowDate", true),
                minimalShowWeather = root.optBoolean("minimalShowWeather", true),
                minimalClockSizeSp = root.optInt("minimalClockSizeSp", 54),
                minimalTwoColumns = root.optBoolean("minimalTwoColumns", false),
                minimalHorizontalAlign = MinimalHorizontalAlign.fromId(LauncherStorage.optNullableString(root, "minimalHorizontalAlign")),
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
                minimalTextColorMode = MinimalTextColorMode.fromId(LauncherStorage.optNullableString(root, "minimalTextColorMode")),
                minimalCustomTextColor = root.optLong("minimalCustomTextColor", 0xFFFFFFFFL),
                drawerBackgroundFilter = DrawerBackgroundFilter.fromId(LauncherStorage.optNullableString(root, "drawerBackgroundFilter")),
                drawerFilterIntensityPercent = root.optInt("drawerFilterIntensityPercent", 60),
                drawerFilterCustomColor = root.optLong("drawerFilterCustomColor", 0xFF141824L),
                iconShape = AppIconShape.fromId(LauncherStorage.optNullableString(root, "iconShape")),
                workIconShape = AppIconShape.fromId(LauncherStorage.optNullableString(root, "workIconShape")),
                workIconShapeSameAsPersonal = root.optBoolean("workIconShapeSameAsPersonal", false),
                useThemedIcons = root.optBoolean("useThemedIcons", false),
                fontStyle = LauncherFontStyle.fromId(LauncherStorage.optNullableString(root, "fontStyle")),
                showLayoutSwitchQuickSetting = root.optBoolean("showLayoutSwitchQuickSetting", true),
                workProfileMode = workProfileMode,
                workProfileInHvAsFolder = if (root.has("workProfileInHvAsFolder")) {
                    root.optBoolean("workProfileInHvAsFolder", false)
                } else {
                    workProfileMode == WorkProfileDisplayMode.FOLDER
                },
                workPlacementOrder = workPlacementOrder,
                workAutoGroupStatus = LauncherStorage.optNullableString(root, "workAutoGroupStatus") ?: "none",
                drawerFolders = drawerFolders,
                hvDrawerOrder = readStringList(root.optJSONArray("hvDrawerOrder")),
                categoryOrder = readStringList(root.optJSONArray("categoryOrder")),
                tabCategoryOrder = readStringList(root.optJSONArray("tabCategoryOrder")),
                categoryAppOrders = categoryAppOrders,
                lastSeenChangelogVersionCode = root.optInt("lastSeenChangelogVersionCode", 0)
            )
        )

        return BackupImportResult(
            stateData = stateData,
            schemaVersion = schemaVersion,
            exportedAtMillis = exportedAt
        )
    }

    private fun readStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                arr.optString(i, "").trim().takeIf { it.isNotEmpty() }?.let { add(it) }
            }
        }
    }
}
