package com.minimal.launcher.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat

/**
 * Minimal NotificationListenerService declaration required by Android's MediaSessionManager
 * to observe active playback sessions. Deliberately ignores all notification text and content.
 */
class NowPlayingListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Deliberately unused: only media session transport metadata is accessed.
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Deliberately unused.
    }

    companion object {
        fun componentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, NowPlayingListenerService::class.java)

        fun isPermissionGranted(context: Context): Boolean = try {
            NotificationManagerCompat.getEnabledListenerPackages(context.applicationContext)
                .contains(context.applicationContext.packageName)
        } catch (_: Exception) {
            false
        }

        fun createPermissionSettingsIntent(): Intent =
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}
