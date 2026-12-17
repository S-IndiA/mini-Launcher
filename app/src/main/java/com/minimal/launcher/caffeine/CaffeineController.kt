package com.minimal.launcher.caffeine

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService
import android.view.WindowManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CaffeineState(
    val enabled: Boolean = false,
    val timeoutMinutes: Int = 0 // 0 = Until turned off / screen off
) {
    fun timeoutLabel(): String = when (timeoutMinutes) {
        5 -> "5 min"
        15 -> "15 min"
        30 -> "30 min"
        60 -> "60 min"
        else -> "Until screen off"
    }
}

/**
 * Coordinates Caffeine Mode (screen keep-awake) across Quick Settings tile,
 * foreground WakeLock service, and active launcher windows.
 */
object CaffeineController {

    private const val PREFS_NAME = "mini_launcher_caffeine_prefs"
    private const val KEY_ENABLED = "caffeine_enabled"
    private const val KEY_TIMEOUT_MINUTES = "caffeine_timeout_minutes"

    val VALID_TIMEOUT_OPTIONS = listOf(0, 5, 15, 30, 60)

    private val _state = MutableStateFlow(CaffeineState())
    val state: StateFlow<CaffeineState> = _state.asStateFlow()

    @Volatile
    private var initialized = false

    fun ensureInitialized(context: Context): CaffeineState {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    val appCtx = context.applicationContext
                    val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val enabled = prefs.getBoolean(KEY_ENABLED, false)
                    val timeout = sanitizeTimeout(prefs.getInt(KEY_TIMEOUT_MINUTES, 0))
                    _state.value = CaffeineState(enabled = enabled, timeoutMinutes = timeout)
                    initialized = true
                }
            }
        }
        return _state.value
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val appCtx = context.applicationContext
        val current = ensureInitialized(appCtx)
        if (current.enabled == enabled) {
            syncTile(appCtx)
            return
        }
        val next = current.copy(enabled = enabled)
        _state.value = next
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()

        if (enabled) {
            startKeepAwakeServiceSafe(appCtx, next.timeoutMinutes)
        } else {
            stopKeepAwakeServiceSafe(appCtx)
        }
        syncTile(appCtx)
    }

    fun toggle(context: Context): Boolean {
        val appCtx = context.applicationContext
        val nextEnabled = !ensureInitialized(appCtx).enabled
        setEnabled(appCtx, nextEnabled)
        return nextEnabled
    }

    fun setTimeoutMinutes(context: Context, minutes: Int) {
        val appCtx = context.applicationContext
        val safeMinutes = sanitizeTimeout(minutes)
        val current = ensureInitialized(appCtx)
        val next = current.copy(timeoutMinutes = safeMinutes)
        _state.value = next
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_TIMEOUT_MINUTES, safeMinutes)
            .apply()

        if (next.enabled) {
            startKeepAwakeServiceSafe(appCtx, safeMinutes)
        }
        syncTile(appCtx)
    }

    fun applyWindowKeepScreenOn(activity: Activity, enabled: Boolean) {
        if (enabled) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    fun syncTile(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching {
                TileService.requestListeningState(
                    context.applicationContext,
                    ComponentName(context.applicationContext, CaffeineTileService::class.java)
                )
            }
        }
    }

    private fun startKeepAwakeServiceSafe(context: Context, timeoutMinutes: Int) {
        val intent = Intent(context, CaffeineKeepAwakeService::class.java).apply {
            action = CaffeineKeepAwakeService.ACTION_START
            putExtra(CaffeineKeepAwakeService.EXTRA_TIMEOUT_MINUTES, timeoutMinutes)
        }
        runCatching {
            ContextCompat.startForegroundService(context, intent)
        }
    }

    private fun stopKeepAwakeServiceSafe(context: Context) {
        val intent = Intent(context, CaffeineKeepAwakeService::class.java).apply {
            action = CaffeineKeepAwakeService.ACTION_STOP
        }
        runCatching {
            context.stopService(intent)
        }
    }

    private fun sanitizeTimeout(minutes: Int): Int =
        if (minutes in VALID_TIMEOUT_OPTIONS) minutes else 0
}
