package com.minimal.launcher

import android.Manifest
import android.annotation.SuppressLint
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.minimal.launcher.caffeine.CaffeineController
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.ChangelogCatalog
import com.minimal.launcher.data.DrawerTransitionStyle
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherInputValidator
import com.minimal.launcher.data.LiveGridEditorTarget
import com.minimal.launcher.media.NowPlayingController
import com.minimal.launcher.media.NowPlayingListenerService
import com.minimal.launcher.ui.AppDrawerScreen
import com.minimal.launcher.ui.DrawerToHomeDrag
import com.minimal.launcher.ui.HomeScreen
import com.minimal.launcher.ui.LauncherController
import com.minimal.launcher.ui.SetupScreen
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.IconPackStyle
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.LiveGridOverlayEditor
import com.minimal.launcher.ui.components.LocalIconPackStyle
import com.minimal.launcher.ui.components.StationaryDrawerBackdropOverlay
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.components.WallpaperStorage
import com.minimal.launcher.ui.components.WidgetPickerDialog
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.MinimalLauncherTheme
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import com.minimal.launcher.ui.theme.resolveIsDarkTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class LauncherRoute {
    HOME,
    DRAWER
}

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherController by lazy {
        LauncherController.getInstance(application)
    }
    private lateinit var nowPlayingController: NowPlayingController
    private val pendingUninstallQueue = ArrayDeque<String>()
    private val homePressCounter = mutableIntStateOf(0)
    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var pendingWidgetPage: Int = 0
    private var pendingWidgetInfo: AppWidgetProviderInfo? = null
    private var pendingPlaceholderWidgetId: Int? = null

    private val batchUninstallLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        dispatchNextUninstall()
    }

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val resolvedInfo = pendingWidgetInfo ?: runCatching { appWidgetManager.getAppWidgetInfo(id) }.getOrNull()
        if (result.resultCode == RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID && resolvedInfo != null) {
            configureOrAttachWidget(id, resolvedInfo, pendingWidgetPage)
        } else {
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                runCatching { appWidgetHost.deleteAppWidgetId(id) }
            }
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingWidgetInfo = null
        }
    }

    private val configureWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val resolvedInfo = pendingWidgetInfo ?: runCatching { appWidgetManager.getAppWidgetInfo(id) }.getOrNull()
        if (result.resultCode == RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID && resolvedInfo != null) {
            val placeholderId = pendingPlaceholderWidgetId
            if (placeholderId != null) {
                viewModel.replaceWidgetPlaceholder(placeholderId, id)
                pendingPlaceholderWidgetId = null
            } else {
                val (colSpan, rowSpan) = inferWidgetGridSpan(resolvedInfo)
                viewModel.addHomeWidget(id, pendingWidgetPage, colSpan, rowSpan)
            }
        } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            runCatching { appWidgetHost.deleteAppWidgetId(id) }
        }
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetInfo = null
    }

    private val defaultLauncherPicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshApps()
    }

    private val customWallpaperPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && WallpaperStorage.saveFromUri(this, uri)) {
            viewModel.bumpWallpaperRevision()
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)
        nowPlayingController = NowPlayingController(this)

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(packageReceiver, filter)
        }

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val nowPlayingState by nowPlayingController.state.collectAsState()
            val pendingWidgetPicker by viewModel.pendingWidgetPickerSignal.collectAsState()
            val pendingFactoryReset by viewModel.pendingFactoryResetSignal.collectAsState()
            val pendingLiveGridEditor by viewModel.pendingLiveGridEditorSignal.collectAsState()
            var currentRoute by remember { mutableStateOf(LauncherRoute.HOME) }
            val drawerAnimatable = remember { Animatable(0f) }
            val drawerScope = rememberCoroutineScope()
            val keyboardController = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            var activeLiveGridEditor by remember { mutableStateOf<LiveGridEditorTarget?>(null) }
            var activeHomePageIndex by remember { mutableIntStateOf(0) }
            var widgetPickerTargetPage by remember { mutableStateOf<Int?>(null) }
            var handoffDrag by remember { mutableStateOf<DrawerToHomeDrag?>(null) }
            var handoffDropTrigger by remember { mutableIntStateOf(0) }
            var handoffCancelTrigger by remember { mutableIntStateOf(0) }
            var homeEditTrigger by remember { mutableIntStateOf(0) }
            var dockRowBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
            var recentAppsBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
            var morphRootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
            var morphRootHeightPx by remember { mutableStateOf(0f) }
            val homePressCount by homePressCounter
            val drawerProgress = LauncherInputValidator.clampFraction(drawerAnimatable.value)
            val isDarkTheme = resolveIsDarkTheme(uiState.themeMode)
            val usesDarkSystemBars = isDarkTheme || (uiState.setupCompleted && drawerProgress < 0.5f)

            val openDrawerAnimated: () -> Unit = {
                currentRoute = LauncherRoute.DRAWER
                drawerScope.launch {
                    drawerAnimatable.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }

            val dismissKeyboard = {
                keyboardController?.hide()
                focusManager.clearFocus(force = true)
                hideSoftKeyboard()
            }

            val closeDrawerAnimated: () -> Unit = {
                dismissKeyboard()
                viewModel.updateSearchQuery("")
                currentRoute = LauncherRoute.HOME
                drawerScope.launch {
                    drawerAnimatable.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }

            LaunchedEffect(uiState.caffeineEnabled) {
                CaffeineController.applyWindowKeepScreenOn(this@MainActivity, uiState.caffeineEnabled)
            }

            LaunchedEffect(uiState.setupCompleted) {
                nowPlayingController.setEnabled(
                    NowPlayingListenerService.isPermissionGranted(this@MainActivity)
                )
            }

            LaunchedEffect(usesDarkSystemBars) {
                enableEdgeToEdge(
                    statusBarStyle = if (usesDarkSystemBars) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (usesDarkSystemBars) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            MinimalLauncherTheme(
                themeMode = uiState.themeMode,
                fontStyle = uiState.fontStyle
            ) {

                LaunchedEffect(pendingWidgetPicker) {
                    if (pendingWidgetPicker && viewModel.consumeAddWidgetRequest()) {
                        val page = activeHomePageIndex.coerceIn(0, (uiState.homePageCount - 1).coerceAtLeast(0))
                        currentRoute = LauncherRoute.HOME
                        drawerAnimatable.snapTo(0f)
                        widgetPickerTargetPage = page
                    }
                }

                LaunchedEffect(uiState.isLoading, uiState.setupCompleted) {
                    if (!uiState.isLoading && uiState.setupCompleted) {
                        viewModel.ensureFreshStartClockWidget()
                    }
                }

                LaunchedEffect(pendingFactoryReset) {
                    if (pendingFactoryReset && viewModel.consumeFactoryResetRequest()) {
                        uiState.homeWidgets.forEach { appWidgetHost.deleteAppWidgetId(it.appWidgetId) }
                        viewModel.resetToFactoryDefaults()
                        currentRoute = LauncherRoute.HOME
                        drawerAnimatable.snapTo(0f)
                    }
                }

                LaunchedEffect(pendingLiveGridEditor) {
                    if (pendingLiveGridEditor != null) {
                        val target = viewModel.consumeOpenLiveGridEditor()
                        if (target != null) {
                            viewModel.updateSearchQuery("")
                            when (target) {
                                LiveGridEditorTarget.HOME, LiveGridEditorTarget.DOCK -> {
                                    currentRoute = LauncherRoute.HOME
                                    drawerAnimatable.snapTo(0f)
                                }
                                LiveGridEditorTarget.MINIMAL_HOME, LiveGridEditorTarget.MINIMAL_CLOCK -> {
                                    if (uiState.homeMode != HomeMode.MINIMAL_TEXT) {
                                        viewModel.setHomeMode(HomeMode.MINIMAL_TEXT)
                                    }
                                    currentRoute = LauncherRoute.HOME
                                    drawerAnimatable.snapTo(0f)
                                }
                                LiveGridEditorTarget.APP_DRAWER -> {
                                    currentRoute = LauncherRoute.DRAWER
                                    drawerAnimatable.snapTo(1f)
                                }
                            }
                            activeLiveGridEditor = target
                        }
                    }
                }

                CompositionLocalProvider(
                    LocalIconPackStyle provides IconPackStyle(
                        iconShape = uiState.iconShape,
                        workIconShape = uiState.workIconShape,
                        workIconShapeSameAsPersonal = uiState.workIconShapeSameAsPersonal
                    )
                ) {

                LaunchedEffect(homePressCount) {
                    if (homePressCount > 0) {
                        closeDrawerAnimated()
                    }
                }

                val openSettings: () -> Unit = {
                    startActivity(SettingsActivity.createIntent(this))
                }

                val openHomeSettings: () -> Unit = {
                    startActivity(SettingsActivity.createHomeSettingsIntent(this))
                }

                val handleAppLaunch: (InstalledApp) -> Unit = { app ->
                    if (app.packageName == packageName) {
                        openSettings()
                    } else {
                        viewModel.launchApp(app)
                    }
                }

                when {
                    uiState.isLoading -> {
                        Surface(modifier = Modifier.fillMaxSize(), color = PureBlack) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = AccentWhite)
                            }
                        }
                    }

                    !uiState.setupCompleted -> {
                        SetupScreen(
                            uiState = uiState,
                            onSelectWallpaper = viewModel::setWallpaperId,
                            onPickCustomWallpaperImage = { customWallpaperPicker.launch("image/*") },
                            onOpenSystemWallpaperPicker = {
                                runCatching {
                                    startActivity(WallpaperStorage.createSystemWallpaperPickerIntent())
                                }
                            },
                            onAddCategory = viewModel::addCategory,
                            onDeleteCategory = viewModel::deleteCategory,
                            onAutoCategorizeAll = viewModel::autoCategorizeRemaining,
                            onSetDefaultLauncher = {
                                runCatching {
                                    defaultLauncherPicker.launch(viewModel.createSetDefaultLauncherIntent())
                                }
                            },
                            onFinishSetup = {
                                viewModel.completeSetup()
                                currentRoute = LauncherRoute.HOME
                                drawerScope.launch { drawerAnimatable.snapTo(0f) }
                            }
                        )
                    }

                    else -> {
                        BackHandler(enabled = activeLiveGridEditor != null || currentRoute != LauncherRoute.HOME || drawerProgress > 0.05f) {
                            if (activeLiveGridEditor != null) {
                                activeLiveGridEditor = null
                                dismissKeyboard()
                            } else {
                                closeDrawerAnimated()
                            }
                        }

                        val morphActive = uiState.drawerTransitionStyle == DrawerTransitionStyle.MORPH_SLIDE &&
                            uiState.showDock &&
                            uiState.showRecentApps &&
                            drawerProgress > 0.02f &&
                            drawerProgress < 0.98f &&
                            dockRowBoundsInRoot != Rect.Zero &&
                            recentAppsBoundsInRoot != Rect.Zero &&
                            (uiState.dockApps.isNotEmpty() || uiState.recentApps.isNotEmpty())

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .onGloballyPositioned { coords ->
                                    morphRootOriginInRoot = coords.positionInRoot()
                                    morphRootHeightPx = coords.size.height.toFloat()
                                }
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(
                                            requireUnconsumed = false,
                                            pass = PointerEventPass.Final
                                        )
                                        var dispatched = false
                                        try {
                                            while (true) {
                                                val event = awaitPointerEvent(PointerEventPass.Final)
                                                val currentHandoff = handoffDrag
                                                val lead = event.changes.firstOrNull { it.id == down.id }
                                                    ?: event.changes.firstOrNull()
                                                val anyPressed = event.changes.any { it.pressed }
                                                if (currentHandoff != null) {
                                                    if (anyPressed && lead != null && lead.pressed) {
                                                        handoffDrag = currentHandoff.copy(pointerInRoot = lead.position)
                                                    } else if (!anyPressed) {
                                                        dispatched = true
                                                        if (event.changes.any { it.previousPressed && !it.pressed }) {
                                                            handoffDropTrigger += 1
                                                        } else {
                                                            handoffCancelTrigger += 1
                                                        }
                                                        break
                                                    }
                                                } else if (!anyPressed) {
                                                    break
                                                }
                                            }
                                        } finally {
                                            if (handoffDrag != null && !dispatched) {
                                                handoffCancelTrigger += 1
                                            }
                                        }
                                    }
                                }
                        ) {
                            val containerHeightPx = morphRootHeightPx.coerceAtLeast(1f)
                            val showHomeLayer = drawerProgress < 0.995f
                            // Keep drawer pre-warmed in the composition tree when setupCompleted so drag frames stay 60/120fps.
                            val drawerPrewarmed = uiState.setupCompleted
                            val fixedWallpaper = remember(uiState.wallpaperId) {
                                LauncherWallpaper.fromId(uiState.wallpaperId)
                            }

                            WallpaperBackground(
                                wallpaper = fixedWallpaper,
                                revision = uiState.wallpaperRevision,
                                rawWallpaper = true
                            )
                            StationaryDrawerBackdropOverlay(
                                fallbackWallpaper = fixedWallpaper,
                                fallbackWallpaperRevision = uiState.wallpaperRevision,
                                filter = uiState.drawerBackgroundFilter,
                                filterIntensityPercent = uiState.drawerFilterIntensityPercent,
                                filterCustomColorArgb = uiState.drawerFilterCustomColor,
                                progress = drawerProgress
                            )

                            if (showHomeLayer) {
                                val homeModifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        when (uiState.drawerTransitionStyle) {
                                            DrawerTransitionStyle.SLIDE_UP -> {
                                                translationY = -containerHeightPx * 0.14f * drawerProgress
                                                alpha = (1f - drawerProgress * 0.45f).coerceIn(0f, 1f)
                                            }
                                            DrawerTransitionStyle.MORPH_SLIDE -> {
                                                val scale = 1f - 0.04f * drawerProgress
                                                scaleX = scale
                                                scaleY = scale
                                                alpha = (1f - drawerProgress * 0.55f).coerceIn(0f, 1f)
                                            }
                                            DrawerTransitionStyle.SCALE_ZOOM -> {
                                                val scale = 1f - 0.08f * drawerProgress
                                                scaleX = scale
                                                scaleY = scale
                                                alpha = (1f - drawerProgress * 0.85f).coerceIn(0f, 1f)
                                            }
                                            DrawerTransitionStyle.FADE_RISE -> {
                                                alpha = (1f - drawerProgress).coerceIn(0f, 1f)
                                            }
                                            DrawerTransitionStyle.DEPTH_STACK -> {
                                                val scale = 1f - 0.10f * drawerProgress
                                                scaleX = scale
                                                scaleY = scale
                                                alpha = (1f - drawerProgress * 0.65f).coerceIn(0f, 1f)
                                            }
                                        }
                                    }
                                Box(modifier = homeModifier) {
                                    HomeScreen(
                                        uiState = uiState,
                                        selfPackageName = packageName,
                                        appWidgetHost = appWidgetHost,
                                        externalDrag = handoffDrag,
                                        externalDropTrigger = handoffDropTrigger,
                                        externalCancelTrigger = handoffCancelTrigger,
                                        editHomeTrigger = homeEditTrigger,
                                        onExternalDragConsumed = { handoffDrag = null },
                                        onOpenDrawer = openDrawerAnimated,
                                        onOpenSettings = openSettings,
                                        onOpenHomeSettings = openHomeSettings,
                                        onSelectWallpaper = viewModel::setWallpaperId,
                                        onPickCustomWallpaperImage = { customWallpaperPicker.launch("image/*") },
                                        onOpenSystemWallpaperPicker = {
                                            runCatching {
                                                startActivity(WallpaperStorage.createSystemWallpaperPickerIntent())
                                            }
                                        },
                                        onPageChanged = { activeHomePageIndex = it },
                                        onLaunchApp = handleAppLaunch,
                                        onUnpinApp = viewModel::togglePin,
                                        onUnpinApps = viewModel::unpinApps,
                                        onOpenAppInfo = viewModel::openAppInfo,
                                        onUninstallApp = viewModel::requestUninstall,
                                        onMoveHomeApp = viewModel::movePinnedApp,
                                        onMoveHomeAppToPage = viewModel::moveHomeAppToPage,
                                        onMoveHomeAppsToPage = viewModel::moveHomeAppsToPage,
                                        onMoveHomeAppsBatch = viewModel::moveHomeAppsBatch,
                                        onSetHomeAppPosition = viewModel::setHomeAppPosition,
                                        onCreateHomeFolder = viewModel::createHomeFolderWithApps,
                                        onMoveAppsToHomeFolder = viewModel::moveAppsToHomeFolder,
                                        onRemoveAppFromHomeFolder = viewModel::removeAppFromHomeFolder,
                                        onMoveHomeFolderPosition = viewModel::moveHomeFolderPosition,
                                        onRenameHomeFolder = viewModel::renameHomeFolder,
                                        onSetHomeFolderStyle = viewModel::setHomeFolderStyle,
                                        onReorderHomeFolderApps = viewModel::reorderHomeFolderApps,
                                        onDeleteHomeFolder = viewModel::deleteHomeFolder,
                                        onToggleDockApp = viewModel::toggleDockApp,
                                        onAddAppsToDock = viewModel::addAppsToDock,
                                        onInsertAppsToDock = viewModel::insertAppsToDock,
                                        onRemoveDockApp = viewModel::removeDockApp,
                                        onMoveDockApp = viewModel::moveDockApp,
                                        onMoveDockAppToHome = viewModel::moveDockAppToHome,
                                        onMoveHomeAppToDock = viewModel::moveHomeAppToDock,
                                        onReorderPage = viewModel::reorderHomePage,
                                        onToggleFolderMinimalMode = viewModel::toggleFolderMinimalMode,
                                        onSetFolderMinimalTwoColumns = viewModel::setFolderMinimalTwoColumns,
                                        onSetOpenFolderOpacityPercent = viewModel::setOpenFolderOpacityPercent,
                                        onToggleShowDock = viewModel::setShowDock,
                                        onCycleDrawerStyle = {
                                            val entries = AppDrawerStyle.entries
                                            val next = entries[(entries.indexOf(uiState.drawerStyle) + 1) % entries.size]
                                            viewModel.setDrawerStyle(next)
                                        },
                                        onMoveWidgetToPage = viewModel::moveHomeWidgetToPage,
                                        onMoveHomeWidgetGrid = viewModel::moveHomeWidgetGrid,
                                        onStackWidgets = viewModel::stackWidgets,
                                        onUnstackWidget = viewModel::unstackWidget,
                                        onAddWidgetForPage = { page -> widgetPickerTargetPage = page },
                                        onBindWidgetPlaceholder = { placeholder ->
                                            pendingPlaceholderWidgetId = placeholder.appWidgetId
                                            widgetPickerTargetPage = placeholder.pageIndex
                                        },
                                        onRemoveWidget = { id ->
                                            runCatching { appWidgetHost.deleteAppWidgetId(id) }
                                            viewModel.removeHomeWidget(id)
                                        },
                                        onAddPage = viewModel::addHomePage,
                                        onRemovePage = { page ->
                                            val removedIds = viewModel.removeHomePage(page)
                                            removedIds.forEach { runCatching { appWidgetHost.deleteAppWidgetId(it) } }
                                        },
                                        onDownloadUpdate = viewModel::downloadAndInstallUpdate,
                                        onGesture = { action ->
                                            when (action) {
                                                GestureAction.OPEN_DRAWER -> openDrawerAnimated()
                                                GestureAction.OPEN_SEARCH -> {
                                                    viewModel.updateSearchQuery("")
                                                    openDrawerAnimated()
                                                }
                                                GestureAction.OPEN_NOTIFICATIONS -> expandNotificationsPanel()
                                                GestureAction.OPEN_QUICK_SETTINGS -> expandQuickSettingsPanel()
                                                GestureAction.OPEN_SETTINGS -> openSettings()
                                                GestureAction.EDIT_HOME -> homeEditTrigger += 1
                                                GestureAction.TOGGLE_MINIMAL_MODE -> {
                                                    val nextHomeMode = if (uiState.homeMode == HomeMode.MINIMAL_TEXT) {
                                                        HomeMode.STANDARD_GRID
                                                    } else {
                                                        HomeMode.MINIMAL_TEXT
                                                    }
                                                    viewModel.setHomeMode(nextHomeMode)
                                                }
                                                GestureAction.LAUNCH_APP -> {
                                                    val targetPkg = uiState.gestureAppTargets.values.firstOrNull()
                                                    val targetApp = uiState.visibleApps.firstOrNull { it.packageName == targetPkg }
                                                    if (targetApp != null) handleAppLaunch(targetApp)
                                                }
                                                GestureAction.NONE -> Unit
                                            }
                                        },
                                        nowPlayingState = nowPlayingState,
                                        onNowPlayingClick = nowPlayingController::openSessionApp,
                                        onNowPlayingPlayPause = nowPlayingController::togglePlayPause,
                                        onNowPlayingNext = nowPlayingController::skipToNext,
                                        onDockRowBoundsChanged = { bounds ->
                                            if (drawerProgress < 0.05f && bounds != Rect.Zero) {
                                                dockRowBoundsInRoot = bounds
                                            }
                                        },
                                        suppressDockIconsForMorph = morphActive,
                                        onDrawerPullProgress = { pullFraction ->
                                            val clamped = LauncherInputValidator.clampFraction(pullFraction)
                                            currentRoute = LauncherRoute.DRAWER
                                            drawerScope.launch { drawerAnimatable.snapTo(clamped) }
                                        },
                                        onDrawerPullEnd = { shouldOpen ->
                                            if (shouldOpen) openDrawerAnimated() else closeDrawerAnimated()
                                        },
                                        homeReturnTrigger = homePressCount,
                                        onSetMainHomePage = viewModel::setMainHomePageIndex,
                                        onSwitchToStandardGrid = { viewModel.setHomeMode(HomeMode.STANDARD_GRID) },
                                        onRefreshWeather = { viewModel.refreshMinimalWeather(force = true) }
                                    )
                                }
                            }

                            if (drawerPrewarmed) {
                                val offScreenParkY = containerHeightPx + 64f
                                val drawerModifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        when (uiState.drawerTransitionStyle) {
                                            DrawerTransitionStyle.SLIDE_UP -> {
                                                translationY = if (drawerProgress <= 0.002f) {
                                                    offScreenParkY
                                                } else {
                                                    containerHeightPx * (1f - drawerProgress)
                                                }
                                            }
                                            DrawerTransitionStyle.MORPH_SLIDE -> {
                                                translationY = if (drawerProgress <= 0.002f) {
                                                    offScreenParkY
                                                } else {
                                                    containerHeightPx * 0.52f * (1f - drawerProgress)
                                                }
                                                alpha = (drawerProgress * 1.25f).coerceIn(0f, 1f)
                                            }
                                            DrawerTransitionStyle.SCALE_ZOOM -> {
                                                translationY = if (drawerProgress <= 0.002f) offScreenParkY else 0f
                                                val scale = 0.88f + 0.12f * drawerProgress
                                                scaleX = scale
                                                scaleY = scale
                                                alpha = drawerProgress
                                            }
                                            DrawerTransitionStyle.FADE_RISE -> {
                                                translationY = if (drawerProgress <= 0.002f) {
                                                    offScreenParkY
                                                } else {
                                                    containerHeightPx * 0.12f * (1f - drawerProgress)
                                                }
                                                alpha = drawerProgress
                                            }
                                            DrawerTransitionStyle.DEPTH_STACK -> {
                                                translationY = if (drawerProgress <= 0.002f) {
                                                    offScreenParkY
                                                } else {
                                                    containerHeightPx * 0.36f * (1f - drawerProgress)
                                                }
                                                val scale = 0.94f + 0.06f * drawerProgress
                                                scaleX = scale
                                                scaleY = scale
                                                alpha = drawerProgress
                                            }
                                        }
                                    }
                                Box(modifier = drawerModifier) {
                                    AppDrawerScreen(
                                        uiState = uiState,
                                        selfPackageName = packageName,
                                        onBackHome = closeDrawerAnimated,
                                        onOpenSettings = openSettings,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onToggleCategory = viewModel::toggleCategoryExpanded,
                                        onRenameCategory = viewModel::renameCategory,
                                        onDeleteCategory = viewModel::deleteCategory,
                                        onReorderCategoryApps = viewModel::reorderCategoryApps,
                                        onReorderDrawerFolderApps = viewModel::reorderDrawerFolderApps,
                                        onMoveAppsToFolder = viewModel::moveAppsToFolder,
                                        onRemoveAppsFromFolder = viewModel::removeAppsFromFolder,
                                        onCreateFolderWithApps = viewModel::createFolderWithApps,
                                        onLaunchApp = handleAppLaunch,
                                        onAssignCategory = viewModel::assignAppToCategory,
                                        onTogglePin = viewModel::togglePin,
                                        onPinAppsToHome = { pkgs -> viewModel.pinAppsToHome(pkgs, activeHomePageIndex) },
                                        onAddAppsToDock = viewModel::addAppsToDock,
                                        onRemoveDockApp = viewModel::removeDockApp,
                                        onDragPinToHome = { pkg ->
                                            viewModel.pinAppsToHome(setOf(pkg), activeHomePageIndex)
                                            closeDrawerAnimated()
                                        },
                                        onDropPinToHome = { pkgs ->
                                            viewModel.pinAppsToHome(pkgs, activeHomePageIndex)
                                            closeDrawerAnimated()
                                        },
                                        onHandoffDragToHome = { leadApp, pkgs, ptr ->
                                            viewModel.updateSearchQuery("")
                                            handoffDrag = DrawerToHomeDrag(leadApp, pkgs, ptr)
                                            closeDrawerAnimated()
                                        },
                                        onHideApp = viewModel::hideApp,
                                        onHideApps = viewModel::hideApps,
                                        onUnhideApp = viewModel::unhideApp,
                                        onOpenAppInfo = viewModel::openAppInfo,
                                        onUninstallApp = viewModel::requestUninstall,
                                        onBatchUninstall = { pkgs -> startBatchUninstall(pkgs) },
                                        onCycleDrawerStyle = {
                                            val entries = AppDrawerStyle.entries
                                            val next = entries[(entries.indexOf(uiState.drawerStyle) + 1) % entries.size]
                                            viewModel.setDrawerStyle(next)
                                        },
                                        onTabPageChanged = viewModel::updateLastOpenTab,
                                        onCreateDrawerFolder = viewModel::createDrawerFolder,
                                        onRenameDrawerFolder = viewModel::renameDrawerFolder,
                                        onDeleteDrawerFolder = viewModel::deleteDrawerFolder,
                                        onAddAppsToDrawerFolder = viewModel::addAppsToDrawerFolder,
                                        onRemoveAppFromDrawerFolder = viewModel::removeAppFromDrawerFolder,
                                        onReorderHvItem = viewModel::reorderHvDrawerItem,
                                        onReorderCategory = viewModel::reorderCategory,
                                        onReorderTabCategory = viewModel::reorderTabCategory,
                                        onSetCategoryCustomOrder = viewModel::setCategoryCustomOrder,
                                        onSetTabCategoryCustomOrder = viewModel::setTabCategoryCustomOrder,
                                        onSetHvDrawerCustomOrder = viewModel::setHvDrawerCustomOrder,
                                        onToggleFolderMinimalMode = viewModel::toggleFolderMinimalMode,
                                        onSetFolderMinimalTwoColumns = viewModel::setFolderMinimalTwoColumns,
                                        onSetOpenFolderOpacityPercent = viewModel::setOpenFolderOpacityPercent,
                                        onConfirmWorkAutoGroup = viewModel::confirmWorkAutoGroup,
                                        onRevertWorkAutoGroup = viewModel::revertWorkAutoGroup,
                                        onRecentAppsBoundsChanged = { bounds ->
                                            if (bounds != Rect.Zero) {
                                                recentAppsBoundsInRoot = bounds
                                            }
                                        },
                                        suppressRecentAppsForMorph = morphActive,
                                        onDrawerClosePullProgress = { closeFraction ->
                                            val clamped = LauncherInputValidator.clampFraction(1f - closeFraction)
                                            drawerScope.launch { drawerAnimatable.snapTo(clamped) }
                                        },
                                        onDrawerClosePullEnd = { shouldClose ->
                                            if (shouldClose) closeDrawerAnimated() else openDrawerAnimated()
                                        }
                                    )
                                }
                            }

                            if (morphActive) {
                                val morphRect = lerp(dockRowBoundsInRoot, recentAppsBoundsInRoot, drawerProgress)
                                val density = LocalDensity.current
                                val morphWidthDp = with(density) { morphRect.width.coerceAtLeast(1f).toDp() }
                                val morphHeightDp = with(density) { morphRect.height.coerceAtLeast(1f).toDp() }
                                val relX = (morphRect.left - morphRootOriginInRoot.x).roundToInt()
                                val relY = (morphRect.top - morphRootOriginInRoot.y).roundToInt()
                                val dockIcons = uiState.dockApps
                                val recentIcons = uiState.recentApps
                                val morphIcons = if (drawerProgress < 0.5f) {
                                    dockIcons.ifEmpty { recentIcons }
                                } else {
                                    recentIcons.ifEmpty { dockIcons }
                                }.take(6)
                                val dockIconSizeDp = uiState.effectiveDockIconSizeDp.toFloat()
                                val recentIconSizeDp = uiState.effectiveDrawerIconSizeDp.coerceAtMost(54).toFloat()
                                val lerpedIconDp = (dockIconSizeDp + (recentIconSizeDp - dockIconSizeDp) * drawerProgress).dp
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = resolveComponentContainerColor(),
                                    border = null,
                                    modifier = Modifier
                                        .offset { IntOffset(relX, relY) }
                                        .width(morphWidthDp)
                                        .height(morphHeightDp)
                                        .alpha((1f - kotlin.math.abs(drawerProgress - 0.5f) * 0.25f).coerceIn(0.7f, 1f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        morphIcons.forEach { app ->
                                            AppIconImage(
                                                drawable = app.icon,
                                                contentDescription = app.label,
                                                size = lerpedIconDp.coerceAtMost(morphHeightDp - 12.dp).coerceAtLeast(24.dp),
                                                cacheKey = app.packageName,
                                                isWorkApp = app.isWorkProfile
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        activeLiveGridEditor?.let { editorTarget ->
                            LiveGridOverlayEditor(
                                target = editorTarget,
                                drawerStyle = uiState.drawerStyle,
                                homeGridCols = uiState.homeGridCols,
                                homeGridRows = uiState.homeGridRows,
                                drawerGridCols = uiState.drawerGridCols,
                                drawerGridRows = uiState.drawerGridRows,
                                dockGridCols = uiState.dockGridCols,
                                dockGridRows = uiState.dockGridRows,
                                minimalColumns = uiState.effectiveMinimalColumnCount,
                                minimalClockSizeSp = uiState.minimalClockSizeSp,
                                minimalHorizontalAlignFraction = uiState.minimalHorizontalAlignFraction,
                                minimalVerticalAlignFraction = uiState.minimalVerticalAlignFraction,
                                minimalClockHorizontalAlignFraction = uiState.minimalClockHorizontalAlignFraction,
                                minimalClockVerticalAlignFraction = uiState.minimalClockVerticalAlignFraction,
                                onSetHomeGridDimensions = viewModel::setHomeGridDimensions,
                                onSetDrawerGridDimensions = viewModel::setDrawerGridDimensions,
                                onSetDockGridDimensions = viewModel::setDockGridDimensions,
                                onSetMinimalColumns = viewModel::setMinimalColumns,
                                onSetMinimalClockSizeSp = viewModel::setMinimalClockSizeSp,
                                onSetMinimalHorizontalAlignFraction = viewModel::setMinimalHorizontalAlignFraction,
                                onSetMinimalVerticalAlignFraction = viewModel::setMinimalVerticalAlignFraction,
                                onSetMinimalClockHorizontalAlignFraction = viewModel::setMinimalClockHorizontalAlignFraction,
                                onSetMinimalClockVerticalAlignFraction = viewModel::setMinimalClockVerticalAlignFraction,
                                onResetMinimalAppsAlignment = viewModel::resetMinimalAppsAlignment,
                                onResetMinimalClockAlignment = viewModel::resetMinimalClockAlignment,
                                onClose = {
                                    activeLiveGridEditor = null
                                    dismissKeyboard()
                                }
                            )
                        }

                        widgetPickerTargetPage?.let { targetPage ->
                            WidgetPickerDialog(
                                onDismiss = {
                                    widgetPickerTargetPage = null
                                    pendingPlaceholderWidgetId = null
                                },
                                onSelectBuiltInClockNowPlaying = {
                                    widgetPickerTargetPage = null
                                    pendingPlaceholderWidgetId = null
                                    viewModel.addBuiltInClockNowPlayingWidget(targetPage)
                                },
                                onSelectProvider = { info ->
                                    widgetPickerTargetPage = null
                                    startAddWidgetFlow(info, targetPage)
                                }
                            )
                        }

                        if (uiState.setupCompleted && uiState.lastSeenChangelogVersionCode < uiState.currentVersionCode) {
                            val latest = ChangelogCatalog.latest()
                            AlertDialog(
                                onDismissRequest = { viewModel.markChangelogSeen(uiState.currentVersionCode) },
                                title = { Text("What's New in v${uiState.currentVersionName}") },
                                text = {
                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 300.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(latest.highlights) { bullet ->
                                            Text(
                                                text = "• $bullet",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { viewModel.markChangelogSeen(uiState.currentVersionCode) }) {
                                        Text("Got it")
                                    }
                                }
                            )
                        }
                    }
                }
                }
            }
        }
    }

    private fun openWebSearch() {
        val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(searchIntent)
        } catch (_: Exception) {
            runCatching {
                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://duckduckgo.com")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }
    }

    private fun startBatchUninstall(packages: Set<String>) {
        val sanitized = packages
            .map { it.substringBefore("#work_") }
            .filter { pkg ->
                pkg.isNotBlank() &&
                    pkg != packageName &&
                    LauncherInputValidator.isSafePackageIdentifier(pkg)
            }
            .distinct()
        if (sanitized.isEmpty()) return
        val wasIdle = pendingUninstallQueue.isEmpty()
        sanitized.forEach { pkg ->
            if (pkg !in pendingUninstallQueue) {
                pendingUninstallQueue.addLast(pkg)
            }
        }
        if (wasIdle) {
            dispatchNextUninstall()
        }
    }

    private fun dispatchNextUninstall() {
        while (pendingUninstallQueue.isNotEmpty()) {
            val nextPkg = pendingUninstallQueue.removeFirst()
            try {
                batchUninstallLauncher.launch(viewModel.createUninstallIntent(nextPkg))
                return
            } catch (_: Exception) {
            }
        }
        viewModel.refreshApps()
    }

    private fun startAddWidgetFlow(info: AppWidgetProviderInfo, pageIndex: Int) {
        val provider = info.provider ?: return
        val widgetId = try {
            appWidgetHost.allocateAppWidgetId()
        } catch (_: Exception) {
            return
        }
        pendingWidgetId = widgetId
        pendingWidgetPage = pageIndex.coerceAtLeast(0)
        pendingWidgetInfo = info

        val bound = try {
            appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, provider)
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: Exception) {
            false
        }
        if (bound) {
            configureOrAttachWidget(widgetId, info, pendingWidgetPage)
        } else {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
            }
            try {
                bindWidgetLauncher.launch(bindIntent)
            } catch (_: Exception) {
                runCatching { appWidgetHost.deleteAppWidgetId(widgetId) }
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                pendingWidgetInfo = null
            }
        }
    }

    private fun configureOrAttachWidget(
        widgetId: Int,
        info: AppWidgetProviderInfo?,
        pageIndex: Int
    ) {
        if (info?.configure != null) {
            val configIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = info.configure
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            try {
                configureWidgetLauncher.launch(configIntent)
                return
            } catch (_: Exception) {
            }
        }
        val verifiedInfo = info ?: runCatching { appWidgetManager.getAppWidgetInfo(widgetId) }.getOrNull()
        if (verifiedInfo == null) {
            runCatching { appWidgetHost.deleteAppWidgetId(widgetId) }
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingWidgetInfo = null
            return
        }
        val placeholderId = pendingPlaceholderWidgetId
        if (placeholderId != null) {
            viewModel.replaceWidgetPlaceholder(placeholderId, widgetId)
            pendingPlaceholderWidgetId = null
        } else {
            val (colSpan, rowSpan) = inferWidgetGridSpan(verifiedInfo)
            viewModel.addHomeWidget(widgetId, pageIndex, colSpan, rowSpan)
        }
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetInfo = null
    }

    private fun inferWidgetGridSpan(info: AppWidgetProviderInfo?): Pair<Int, Int> {
        if (info == null) return 4 to 2
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            info.targetCellWidth > 0 &&
            info.targetCellHeight > 0
        ) {
            return info.targetCellWidth.coerceIn(1, 4) to info.targetCellHeight.coerceIn(1, 5)
        }
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        val widthDp = (info.minWidth / density).toInt().coerceAtLeast(1)
        val heightDp = (info.minHeight / density).toInt().coerceAtLeast(1)
        val cols = ((widthDp + 30) / 70).coerceIn(1, 4)
        val rows = ((heightDp + 30) / 70).coerceIn(1, 5)
        return cols to rows
    }

    override fun onStart() {
        super.onStart()
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homePressCounter.intValue += 1
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshApps()
        viewModel.refreshMinimalWeather(force = false)
        nowPlayingController.setEnabled(NowPlayingListenerService.isPermissionGranted(this))
        nowPlayingController.refreshSessions()
    }

    @SuppressLint("WrongConstant", "PrivateApi")
    private fun expandNotificationsPanel() {
        try {
            val statusBarService = getSystemService("statusbar") ?: return
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusBarManager.getMethod("expandNotificationsPanel")
            expand.invoke(statusBarService)
        } catch (_: Exception) {
        }
    }

    @SuppressLint("WrongConstant", "PrivateApi")
    private fun expandQuickSettingsPanel() {
        try {
            val statusBarService = getSystemService("statusbar") ?: return
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusBarManager.getMethod("expandSettingsPanel")
            expand.invoke(statusBarService)
        } catch (_: Exception) {
            expandNotificationsPanel()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        nowPlayingController.release()
        try {
            unregisterReceiver(packageReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }

    private fun hideSoftKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val token = currentFocus?.windowToken ?: window.decorView.windowToken
        if (token != null) {
            imm.hideSoftInputFromWindow(token, 0)
        }
    }

    companion object {
        private const val APPWIDGET_HOST_ID = 1024
    }
}
