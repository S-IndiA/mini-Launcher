package com.minimal.launcher.caffeine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.minimal.launcher.R
import com.minimal.launcher.SettingsActivity

/**
 * Foreground keep-awake service backing Caffeine Mode when toggled on from either
 * the Quick Settings tile or Miscellaneous settings. Automatically shuts off when
 * disabled, when its timer expires, or when the user locks the screen.
 */
class CaffeineKeepAwakeService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var timeoutRunnable: Runnable? = null
    private var screenOffRegistered = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                CaffeineController.setEnabled(applicationContext, false)
                stopSelf()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
        if (!screenOffRegistered) {
            ContextCompat.registerReceiver(
                this,
                screenOffReceiver,
                IntentFilter(Intent.ACTION_SCREEN_OFF),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            screenOffRegistered = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            CaffeineController.setEnabled(applicationContext, false)
            releaseWakeLock()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val timeoutMinutes = intent?.getIntExtra(EXTRA_TIMEOUT_MINUTES, 0)
            ?: CaffeineController.ensureInitialized(applicationContext).timeoutMinutes

        startForeground(NOTIFICATION_ID, buildNotification(timeoutMinutes))
        acquireScreenWakeLock(timeoutMinutes)
        return START_STICKY
    }

    override fun onDestroy() {
        clearTimeoutCallback()
        releaseWakeLock()
        if (screenOffRegistered) {
            runCatching { unregisterReceiver(screenOffReceiver) }
            screenOffRegistered = false
        }
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun acquireScreenWakeLock(timeoutMinutes: Int) {
        releaseWakeLock()
        clearTimeoutCallback()

        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        val lock = pm.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ON_AFTER_RELEASE,
            "miniLauncher:CaffeineWakeLock"
        ).apply {
            setReferenceCounted(false)
        }

        val durationMs = if (timeoutMinutes > 0) {
            timeoutMinutes.toLong() * 60_000L
        } else {
            // Bounded maximum 4-hour lease for safety when set to "Until screen off".
            MAX_INDEFINITE_WAKE_LOCK_MS
        }

        runCatching {
            lock.acquire(durationMs)
            wakeLock = lock
        }

        if (timeoutMinutes > 0) {
            val stopTask = Runnable {
                CaffeineController.setEnabled(applicationContext, false)
                stopSelf()
            }
            timeoutRunnable = stopTask
            mainHandler.postDelayed(stopTask, durationMs)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { lock ->
            runCatching {
                if (lock.isHeld) {
                    lock.release()
                }
            }
        }
        wakeLock = null
    }

    private fun clearTimeoutCallback() {
        timeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        timeoutRunnable = null
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Caffeine Mode",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Shown while Caffeine keeps your display awake"
                        setShowBadge(false)
                    }
                )
            }
        }
    }

    private fun buildNotification(timeoutMinutes: Int): Notification {
        val stopIntent = Intent(this, CaffeineKeepAwakeService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val settingsPendingIntent = PendingIntent.getActivity(
            this,
            102,
            SettingsActivity.createMiscellaneousIntent(this),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val contentText = if (timeoutMinutes > 0) {
            "Keeping screen awake for $timeoutMinutes min · Tap Turn off to stop"
        } else {
            "Keeping screen awake until turned off or locked"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_caffeine_tile)
            .setContentTitle("Caffeine Mode Active")
            .setContentText(contentText)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(settingsPendingIntent)
            .addAction(0, "Turn off", stopPendingIntent)
            .build()
    }

    companion object {
        const val ACTION_START = "com.minimal.launcher.caffeine.ACTION_START"
        const val ACTION_STOP = "com.minimal.launcher.caffeine.ACTION_STOP"
        const val EXTRA_TIMEOUT_MINUTES = "extra_timeout_minutes"
        private const val CHANNEL_ID = "caffeine_keep_awake"
        private const val NOTIFICATION_ID = 4701
        private const val MAX_INDEFINITE_WAKE_LOCK_MS = 4L * 60L * 60L * 1000L
    }
}
