package com.minimal.launcher.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.minimal.launcher.data.LauncherInputValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NowPlayingState(
    val isVisible: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val artwork: ImageBitmap? = null,
    val sessionKey: String = ""
)

/**
 * Observes active media playback sessions safely when Notification Access is granted
 * and exposes playback transport controls plus pause-timeout and swipe-dismiss handling.
 */
class NowPlayingController(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionManager = appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val componentName = NowPlayingListenerService.componentName(appContext)

    private val _state = MutableStateFlow(NowPlayingState())
    val state: StateFlow<NowPlayingState> = _state.asStateFlow()

    private var activeController: MediaController? = null
    private var pausedTimeoutJob: Job? = null
    private var dismissedToken: MediaSession.Token? = null
    private var isListening = false
    private var enabled = false

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            syncFromCurrentController()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            syncFromCurrentController()
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    private val sessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindBestController(controllers.orEmpty())
    }

    fun setEnabled(shouldEnable: Boolean) {
        enabled = shouldEnable
        if (!shouldEnable) {
            stopListening()
            _state.value = NowPlayingState()
            return
        }
        if (!NowPlayingListenerService.isPermissionGranted(appContext)) {
            stopListening()
            _state.value = NowPlayingState()
            return
        }
        startListening()
        refreshSessions()
    }

    fun refreshSessions() {
        if (!enabled || !NowPlayingListenerService.isPermissionGranted(appContext)) {
            stopListening()
            _state.value = NowPlayingState()
            return
        }
        startListening()
        val controllers = try {
            sessionManager?.getActiveSessions(componentName).orEmpty()
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        bindBestController(controllers)
    }

    private fun startListening() {
        if (isListening || sessionManager == null) return
        try {
            sessionManager.addOnActiveSessionsChangedListener(sessionsChangedListener, componentName)
            isListening = true
        } catch (_: SecurityException) {
            isListening = false
        } catch (_: Exception) {
            isListening = false
        }
    }

    private fun stopListening() {
        pausedTimeoutJob?.cancel()
        pausedTimeoutJob = null
        detachController()
        if (isListening && sessionManager != null) {
            try {
                sessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            } catch (_: Exception) {
            }
        }
        isListening = false
    }

    private fun detachController() {
        val current = activeController ?: return
        try {
            current.unregisterCallback(controllerCallback)
        } catch (_: Exception) {
        }
        activeController = null
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull { isPlayingState(it.playbackState?.state) }
            ?: controllers.firstOrNull { isPausedOrBufferingState(it.playbackState?.state) }

        if (chosen == null) {
            detachController()
            _state.value = NowPlayingState()
            return
        }

        if (activeController?.sessionToken != chosen.sessionToken) {
            detachController()
            activeController = chosen
            try {
                chosen.registerCallback(controllerCallback)
            } catch (_: Exception) {
            }
        }
        syncFromCurrentController()
    }

    private fun syncFromCurrentController() {
        val controller = activeController
        if (controller == null) {
            pausedTimeoutJob?.cancel()
            _state.value = NowPlayingState()
            return
        }

        val playbackState = controller.playbackState?.state
        val playing = isPlayingState(playbackState)
        val paused = isPausedOrBufferingState(playbackState)

        if (!playing && !paused) {
            pausedTimeoutJob?.cancel()
            dismissedToken = null
            _state.value = NowPlayingState()
            return
        }

        if (playing && dismissedToken == controller.sessionToken) {
            // Un-dismiss only if the same session actively resumed or changed token.
            dismissedToken = null
        }

        if (dismissedToken == controller.sessionToken) {
            _state.value = NowPlayingState()
            return
        }

        val meta = controller.metadata
        val title = LauncherInputValidator.sanitizeName(
            meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE),
            fallback = "Now Playing",
            maxLength = 48
        )
        val artist = LauncherInputValidator.sanitizeName(
            meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST),
            fallback = "",
            maxLength = 40
        )
        val rawBitmap = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val art = downsampleArtwork(rawBitmap)

        if (playing) {
            pausedTimeoutJob?.cancel()
            pausedTimeoutJob = null
        } else if (paused && pausedTimeoutJob == null) {
            val pausedToken = controller.sessionToken
            pausedTimeoutJob = scope.launch {
                delay(PAUSE_TIMEOUT_MS)
                if (activeController?.sessionToken == pausedToken &&
                    !isPlayingState(activeController?.playbackState?.state)
                ) {
                    dismissedToken = pausedToken
                    _state.value = NowPlayingState()
                }
            }
        }

        _state.value = NowPlayingState(
            isVisible = true,
            isPlaying = playing,
            title = title,
            artist = artist,
            artwork = art,
            sessionKey = "${controller.packageName}:${title}"
        )
    }

    fun togglePlayPause() {
        val controller = activeController ?: return
        try {
            val controls = controller.transportControls
            if (isPlayingState(controller.playbackState?.state)) {
                controls.pause()
            } else {
                controls.play()
            }
        } catch (_: Exception) {
        }
    }

    fun skipToPrevious() {
        try {
            activeController?.transportControls?.skipToPrevious()
        } catch (_: Exception) {
        }
    }

    fun skipToNext() {
        try {
            activeController?.transportControls?.skipToNext()
        } catch (_: Exception) {
        }
    }

    fun openSessionApp() {
        val controller = activeController ?: return
        try {
            val pi = controller.sessionActivity
            if (pi != null) {
                pi.send()
                return
            }
            val launch = appContext.packageManager.getLaunchIntentForPackage(controller.packageName)
            if (launch != null) {
                launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                appContext.startActivity(launch)
            }
        } catch (_: Exception) {
        }
    }

    fun dismissCurrentMedia() {
        pausedTimeoutJob?.cancel()
        pausedTimeoutJob = null
        dismissedToken = activeController?.sessionToken
        _state.value = NowPlayingState()
    }

    fun release() {
        stopListening()
        scope.cancel()
    }

    private fun downsampleArtwork(bitmap: Bitmap?): ImageBitmap? {
        if (bitmap == null || bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return null
        return try {
            val maxDim = 96
            if (bitmap.width <= maxDim && bitmap.height <= maxDim) {
                bitmap.asImageBitmap()
            } else {
                val scale = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
                val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bitmap, w, h, true).asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun isPlayingState(state: Int?): Boolean =
        state == PlaybackState.STATE_PLAYING

    private fun isPausedOrBufferingState(state: Int?): Boolean =
        state == PlaybackState.STATE_PAUSED ||
            state == PlaybackState.STATE_BUFFERING ||
            state == PlaybackState.STATE_CONNECTING

    companion object {
        private const val PAUSE_TIMEOUT_MS = 5 * 60 * 1000L
    }
}
