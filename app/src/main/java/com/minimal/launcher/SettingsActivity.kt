package com.minimal.launcher

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.service.quicksettings.TileService
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.view.WindowCompat
import kotlin.system.exitProcess
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.minimal.launcher.caffeine.CaffeineController
import com.minimal.launcher.data.LauncherHandoverImporter
import com.minimal.launcher.data.LiveGridEditorTarget
import com.minimal.launcher.ui.LauncherController
import com.minimal.launcher.ui.SettingsScreen
import com.minimal.launcher.ui.SettingsSubMenu
import com.minimal.launcher.ui.components.IconPackStyle
import com.minimal.launcher.ui.components.LocalIconPackStyle
import com.minimal.launcher.ui.components.WallpaperStorage
import com.minimal.launcher.ui.theme.MinimalLauncherTheme
import com.minimal.launcher.ui.theme.resolveIsDarkTheme

/**
 * Separate Recents task for Launcher Settings so it stays alive in RAM and Recent Apps,
 * letting users rapidly switch between Home/Drawer and the exact Settings screen they were on.
 */
class SettingsActivity : ComponentActivity() {

    private val controller: LauncherController by lazy {
        LauncherController.getInstance(application)
    }

    private val defaultLauncherPicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        controller.refreshApps()
    }

    private var pendingHandoverPreview by mutableStateOf<LauncherHandoverImporter.ImportedLayoutPreview?>(null)

    private val customWallpaperPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && WallpaperStorage.saveFromUri(this, uri)) {
            controller.bumpWallpaperRevision()
        }
    }

    private val exportBackupJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            controller.exportBackupToUri(uri, asZip = false, versionCode = controller.uiState.value.currentVersionCode) { res ->
                val msg = if (res.isSuccess) "Backup exported (.json)" else "Export failed: ${res.exceptionOrNull()?.message}"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val exportBackupZipLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            controller.exportBackupToUri(uri, asZip = true, versionCode = controller.uiState.value.currentVersionCode) { res ->
                val msg = if (res.isSuccess) "Backup archive exported (.zip)" else "Export failed: ${res.exceptionOrNull()?.message}"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            controller.importBackupFromUri(uri) { res ->
                val msg = res.fold(
                    onSuccess = { schema -> "Backup restored (schema v$schema)" },
                    onFailure = { err -> "Restore failed: ${err.message}" }
                )
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private val importHandoverLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            controller.previewHandoverFromUri(uri) { res ->
                res.onSuccess { preview ->
                    pendingHandoverPreview = preview
                }.onFailure { err ->
                    Toast.makeText(this, "Handover import failed: ${err.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.BLACK))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setTaskDescription(
                ActivityManager.TaskDescription.Builder()
                    .setLabel("Launcher Settings")
                    .build()
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            @Suppress("DEPRECATION")
            setTaskDescription(ActivityManager.TaskDescription("Launcher Settings"))
        }

        if (savedInstanceState == null && !hasDeepLinkSection(intent)) {
            controller.setActiveSettingsSubMenu(SettingsSubMenu.ROOT)
        }
        handleIncomingIntent(intent)

        setContent {
            val uiState by controller.uiState.collectAsState()
            val activeSubMenu by controller.activeSettingsSubMenu.collectAsState()
            val editingCategoryId by controller.editingCategoryId.collectAsState()
            val editingGestureSlot by controller.editingGestureSlot.collectAsState()
            val isDarkTheme = resolveIsDarkTheme(uiState.themeMode)

            LaunchedEffect(isDarkTheme) {
                if (isDarkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
                        navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
                    )
                    window.setBackgroundDrawable(ColorDrawable(AndroidColor.BLACK))
                } else {
                    val lightBg = AndroidColor.parseColor("#F5F5F7")
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(lightBg, lightBg),
                        navigationBarStyle = SystemBarStyle.light(lightBg, lightBg)
                    )
                    window.setBackgroundDrawable(ColorDrawable(lightBg))
                }
            }

            LaunchedEffect(uiState.caffeineEnabled) {
                CaffeineController.applyWindowKeepScreenOn(this@SettingsActivity, uiState.caffeineEnabled)
            }

            MinimalLauncherTheme(
                themeMode = uiState.themeMode,
                fontStyle = uiState.fontStyle
            ) {
                CompositionLocalProvider(
                    LocalIconPackStyle provides IconPackStyle(
                        iconShape = uiState.iconShape,
                        workIconShape = uiState.workIconShape,
                        workIconShapeSameAsPersonal = uiState.workIconShapeSameAsPersonal
                    )
                ) {
                    SettingsScreen(
                        uiState = uiState,
                        activeSubMenu = activeSubMenu,
                        editingCategoryId = editingCategoryId,
                        editingGestureSlot = editingGestureSlot,
                        getScrollPosition = controller::getSettingsScrollPosition,
                        onSubMenuChange = controller::setActiveSettingsSubMenu,
                        onOpenCategoryAppsEditor = controller::openCategoryAppsEditor,
                        onOpenGestureActionEditor = controller::openGestureActionEditor,
                        onScrollPositionChange = controller::updateSettingsScrollPosition,
                        onBack = { returnToLauncher() },
                        onAddWidgetToHome = {
                            controller.requestAddWidgetFromSettings()
                            returnToLauncher()
                        },
                        onSelectThemeMode = controller::setThemeMode,
                        onSelectDrawerStyle = controller::setDrawerStyle,
                        onToggleCategoriesAlignBottom = controller::setCategoriesAlignBottom,
                        onToggleTabsAlignBottom = controller::setTabsAlignBottom,
                        onSelectFolderSortMode = controller::setFolderSortMode,
                        onSelectDrawerBackgroundFilter = controller::setDrawerBackgroundFilter,
                        onDrawerFilterIntensityChange = controller::setDrawerFilterIntensityPercent,
                        onSetDrawerFilterCustomColor = controller::setDrawerFilterCustomColor,
                        onSelectHorizontalPageIndicatorStyle = controller::setHorizontalPageIndicatorStyle,
                        onToggleHorizontalLoopPages = controller::setHorizontalLoopPages,
                        onToggleVerticalFastScrollbar = controller::setVerticalFastScrollbar,
                        onSelectTabRailAlignment = controller::setTabRailAlignment,
                        onToggleTabRailCollapsible = controller::setTabRailCollapsible,
                        onToggleRememberLastOpenTab = controller::setRememberLastOpenTab,
                        onToggleTabCategoryVisibility = controller::toggleTabCategoryVisibility,
                        onUpdateHomeLabelStyle = controller::updateHomeLabelStyle,
                        onUpdateDockLabelStyle = controller::updateDockLabelStyle,
                        onUpdateUnifiedDrawerLabelStyle = controller::updateUnifiedDrawerLabelStyle,
                        onUpdateDrawerLabelStyle = controller::updateDrawerLabelStyle,
                        onUpdateCategoryAppsLabelStyle = controller::updateCategoryAppsLabelStyle,
                        onSelectIconPack = controller::setIconPackMode,
                        onSelectThirdPartyIconPack = controller::setThirdPartyIconPack,
                        onSelectIconShape = controller::setIconShape,
                        onSelectWorkIconShape = controller::setWorkIconShape,
                        onToggleWorkIconShapeSameAsPersonal = controller::setWorkIconShapeSameAsPersonal,
                        onToggleUseThemedIcons = controller::setUseThemedIcons,
                        onSelectFontStyle = controller::setFontStyle,
                        onSelectHomeMode = controller::setHomeMode,
                        onToggleMinimalPinnedPackage = controller::toggleMinimalPinnedPackage,
                        onMoveMinimalPinnedApp = controller::moveMinimalPinnedApp,
                        onSetMinimalColumns = controller::setMinimalColumns,
                        onSetMinimalClockSizeSp = controller::setMinimalClockSizeSp,
                        onSetMinimalHorizontalAlignFraction = controller::setMinimalHorizontalAlignFraction,
                        onSetMinimalVerticalAlignFraction = controller::setMinimalVerticalAlignFraction,
                        onToggleMinimalTwoColumns = controller::setMinimalTwoColumns,
                        onToggleMinimalUseRecentAppsWhenEmpty = controller::setMinimalUseRecentAppsWhenEmpty,
                        onToggleDockUseRecentAppsWhenEmpty = controller::setDockUseRecentAppsWhenEmpty,
                        onSetMinimalLabelSizeSp = controller::setMinimalLabelSizeSp,
                        onToggleMinimalShowClock = controller::setMinimalShowClock,
                        onToggleMinimalShowDate = controller::setMinimalShowDate,
                        onToggleMinimalShowWeather = controller::setMinimalShowWeather,
                        onSelectMinimalHorizontalAlign = controller::setMinimalHorizontalAlign,
                        onToggleMinimalAlignFromBottom = controller::setMinimalAlignFromBottom,
                        onSelectMinimalTextColorMode = controller::setMinimalTextColorMode,
                        onSetMinimalCustomTextColor = controller::setMinimalCustomTextColor,
                        onSetCaffeineEnabled = controller::setCaffeineEnabled,
                        onSetCaffeineTimeoutMinutes = controller::setCaffeineTimeoutMinutes,
                        onDockIconSizeChange = controller::setDockIconSizeDp,
                        onHomeIconSizeChange = controller::setHomeIconSizeDp,
                        onDrawerIconSizeChange = controller::setDrawerIconSizeDp,
                        onDockIconSizeSameAsHomeChange = controller::setDockIconSizeSameAsHome,
                        onDrawerIconSizeSameAsHomeChange = controller::setDrawerIconSizeSameAsHome,
                        onToggleShowDockLabels = controller::setShowDockLabels,
                        onToggleShowDock = controller::setShowDock,
                        onToggleShowRecentApps = controller::setShowRecentApps,
                        onToggleRecentAppsAlignBottom = controller::setRecentAppsAlignBottom,
                        onToggleDrawerSearchAlignBottom = controller::setDrawerSearchAlignBottom,
                        onSelectDrawerSearchShape = controller::setDrawerSearchShape,
                        onDrawerSearchSizeChange = controller::setDrawerSearchSizePercent,
                        onClosedFolderGridScaleChange = controller::setClosedFolderGridScale,
                        onOpenFolderOpacityChange = controller::setOpenFolderOpacityPercent,
                        onToggleDrawerFoldersFirst = controller::setDrawerFoldersFirst,
                        onSelectDrawerTransitionStyle = controller::setDrawerTransitionStyle,
                        onToggleDockApp = controller::toggleDockApp,
                        onSelectWallpaper = controller::setWallpaperId,
                        onPickCustomWallpaperImage = { customWallpaperPicker.launch("image/*") },
                        onOpenSystemWallpaperPicker = {
                            startActivity(WallpaperStorage.createSystemWallpaperPickerIntent())
                        },
                        onToggleShowHomeApps = controller::setShowHomeApps,
                        onToggleUseHomeSubgrid = controller::setUseHomeSubgrid,
                        onToggleAllowHomeOverlap = controller::setAllowHomeOverlap,
                        onToggleAutoAddNewApps = controller::setAutoAddNewAppsToHome,
                        onSetHomeGridDimensions = controller::setHomeGridDimensions,
                        onSetDrawerGridDimensions = controller::setDrawerGridDimensions,
                        onSetDockGridDimensions = controller::setDockGridDimensions,
                        onSetGestureAction = controller::setGestureAction,
                        onSetGestureAppTarget = controller::setGestureAppTarget,
                        onSelectWorkProfileMode = controller::setWorkProfileMode,
                        onToggleWorkProfileInHvAsFolder = controller::setWorkProfileInHvAsFolder,
                        onSelectWorkPlacementOrder = controller::setWorkPlacementOrder,
                        onReorderCategory = controller::reorderCategory,
                        onReorderTabCategory = controller::reorderTabCategory,
                        onReorderHvDrawerItem = controller::reorderHvDrawerItem,
                        onSetCategoryCustomOrder = controller::setCategoryCustomOrder,
                        onSetTabCategoryCustomOrder = controller::setTabCategoryCustomOrder,
                        onSetHvDrawerCustomOrder = controller::setHvDrawerCustomOrder,
                        onOpenLiveGridEditor = { target ->
                            controller.requestOpenLiveGridEditor(target)
                            returnToLauncher()
                        },
                        onExportBackupJson = { exportBackupJsonLauncher.launch("mini-launcher-backup.json") },
                        onExportBackupZip = { exportBackupZipLauncher.launch("mini-launcher-backup.zip") },
                        onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "application/zip", "*/*")) },
                        onImportHandoverLayout = { importHandoverLauncher.launch(arrayOf("*/*")) },
                        onCheckForUpdates = { controller.checkForUpdates(manual = true) },
                        onDownloadAndInstallUpdate = controller::downloadAndInstallUpdate,
                        onAddCategory = controller::addCategory,
                        onRenameCategory = controller::renameCategory,
                        onDeleteCategory = controller::deleteCategory,
                        onAssignAppsToCategory = controller::assignAppsToCategory,
                        onUnhideApp = controller::unhideApp,
                        onHideApp = controller::hideApp,
                        onRestartLauncher = {
                            controller.flushStateSyncAndClearCaches()
                            val restartIntent = Intent(this@SettingsActivity, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            }
                            startActivity(restartIntent)
                            finishAffinity()
                            Process.killProcess(Process.myPid())
                            exitProcess(0)
                        },
                        onRerunSetup = {
                            controller.resetSetup()
                            returnToLauncher()
                        },
                        onFactoryReset = {
                            controller.requestFactoryResetFromSettings()
                            returnToLauncher()
                        },
                        onSetDefaultLauncher = {
                            launchDefaultLauncherPickerSafe()
                        }
                    )

                    pendingHandoverPreview?.let { preview ->
                        AlertDialog(
                            onDismissRequest = { pendingHandoverPreview = null },
                            title = { Text("Preview Imported Layout") },
                            text = {
                                Text(
                                    text = "Format: ${preview.sourceFormat}\n" +
                                        "Pages: ${preview.pageCount} (${preview.gridCols}x${preview.gridRows})\n" +
                                        "Home apps: ${preview.homeApps.size}\n" +
                                        "Dock apps: ${preview.dockPackages.size}\n" +
                                        "Folders: ${preview.folders.size}\n" +
                                        "Widget frames: ${preview.widgetPlaceholders.size}\n" +
                                        "Uninstalled skipped: ${preview.unmatchedPackagesCount}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    controller.applyHandoverPreview(preview)
                                    pendingHandoverPreview = null
                                    if (!controller.uiState.value.isDefaultLauncher) {
                                        defaultLauncherPicker.launch(controller.createSetDefaultLauncherIntent())
                                    }
                                    returnToLauncher()
                                }) {
                                    Text("Apply Layout")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { pendingHandoverPreview = null }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (!isChangingConfigurations) {
            controller.setActiveSettingsSubMenu(SettingsSubMenu.ROOT)
        }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        controller.refreshApps()
    }

    private fun hasDeepLinkSection(intent: Intent?): Boolean {
        if (intent == null) return false
        return intent.action == TileService.ACTION_QS_TILE_PREFERENCES ||
            !intent.getStringExtra(EXTRA_SETTINGS_SECTION).isNullOrBlank()
    }

    private fun launchDefaultLauncherPickerSafe() {
        try {
            defaultLauncherPicker.launch(controller.createSetDefaultLauncherIntent())
        } catch (_: Exception) {
            try {
                startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
            } catch (_: Exception) {
                Toast.makeText(this, "Unable to open Default Home settings", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == TileService.ACTION_QS_TILE_PREFERENCES) {
            val tileComponent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_COMPONENT_NAME, ComponentName::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_COMPONENT_NAME)
            }
            if (tileComponent == null || tileComponent.className == com.minimal.launcher.caffeine.CaffeineTileService::class.java.name) {
                controller.setActiveSettingsSubMenu(SettingsSubMenu.MISCELLANEOUS)
            }
            return
        }
        val requestedSection = intent?.getStringExtra(EXTRA_SETTINGS_SECTION)
        if (requestedSection == SECTION_HOME_SCREEN) {
            controller.setActiveSettingsSubMenu(SettingsSubMenu.HOME_SCREEN)
            intent.removeExtra(EXTRA_SETTINGS_SECTION)
        } else if (requestedSection == SECTION_MISCELLANEOUS) {
            controller.setActiveSettingsSubMenu(SettingsSubMenu.MISCELLANEOUS)
            intent.removeExtra(EXTRA_SETTINGS_SECTION)
        }
    }

    private fun returnToLauncher() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val token = currentFocus?.windowToken ?: window.decorView.windowToken
        if (token != null) imm?.hideSoftInputFromWindow(token, 0)
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    companion object {
        private const val EXTRA_SETTINGS_SECTION = "extra_settings_section"
        private const val SECTION_HOME_SCREEN = "home_screen"
        private const val SECTION_MISCELLANEOUS = "miscellaneous"

        fun createIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        fun createHomeSettingsIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_SETTINGS_SECTION, SECTION_HOME_SCREEN)
            }

        fun createMiscellaneousIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_SETTINGS_SECTION, SECTION_MISCELLANEOUS)
            }
    }
}
