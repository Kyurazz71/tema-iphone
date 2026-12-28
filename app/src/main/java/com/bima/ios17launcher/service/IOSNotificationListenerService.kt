package com.bima.ios17launcher.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.bima.ios17launcher.model.LiveActivityPayload
import com.bima.ios17launcher.model.StatusNotificationItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IOSNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var syncJob: Job? = null
    private var lastMediaTitle: String = ""
    private var cachedAlbumArt: Bitmap? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        scheduleSync()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn?.packageName == packageName) return
        scheduleSync()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn?.packageName == packageName) return
        scheduleSync()
    }

    /**
     * Debounces rapid system notification updates (250ms window) on a background thread
     * so the 120Hz Launcher UI thread never stutters.
     */
    private fun scheduleSync() {
        syncJob?.cancel()
        syncJob = serviceScope.launch {
            delay(250L)
            syncActiveState()
        }
    }

    fun syncActiveState() {
        try {
            val active = activeNotifications ?: emptyArray()
            val badgeMap = mutableMapOf<String, Int>()
            val notifList = mutableListOf<StatusNotificationItem>()

            var detectedRideOrDelivery: LiveActivityPayload.RideOrDelivery? = null
            var detectedNav: LiveActivityPayload.NavigationActive? = null
            var latestAlert: LiveActivityPayload.IncomingNotification? = null

            for (sbn in active) {
                val pkg = sbn.packageName ?: continue
                if (pkg == packageName) continue

                val extras = sbn.notification?.extras ?: continue
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                val appName = getAppName(pkg)

                if (!sbn.isOngoing && title.isNotEmpty()) {
                    badgeMap[pkg] = (badgeMap[pkg] ?: 0) + 1
                    notifList.add(
                        StatusNotificationItem(
                            key = sbn.key,
                            packageName = pkg,
                            appName = appName,
                            title = title,
                            text = text,
                            postTime = sbn.postTime
                        )
                    )
                    if (System.currentTimeMillis() - sbn.postTime < 6500L && latestAlert == null) {
                        latestAlert = LiveActivityPayload.IncomingNotification(
                            appName = appName,
                            packageName = pkg,
                            title = title,
                            text = text,
                            timestamp = sbn.postTime
                        )
                    }
                }

                // 1. Detect Navigation (Google Maps / Waze)
                if (pkg.contains("apps.maps") || pkg.contains("waze")) {
                    if (sbn.isOngoing && (title.isNotEmpty() || text.isNotEmpty())) {
                        detectedNav = LiveActivityPayload.NavigationActive(
                            appName = if (pkg.contains("waze")) "Waze" else "Maps",
                            packageName = pkg,
                            instruction = title.ifEmpty { "Navigating" },
                            distance = text.take(18).ifEmpty { "On Route" },
                            eta = "Live"
                        )
                    }
                }

                // 2. Detect Grab, Gojek, Shopee, Tokopedia Live Order / Driver Status
                if (pkg.contains("grabtaxi") || pkg.contains("gojek") || pkg.contains("shopee") || pkg.contains("tokopedia")) {
                    if (title.isNotEmpty() || text.isNotEmpty()) {
                        val (serviceLabel, colorHex, fraction) = when {
                            pkg.contains("grabtaxi") -> Triple("Grab", 0xFF00B14F, 0.68f)
                            pkg.contains("gojek") -> Triple("Gojek", 0xFF00AA13, 0.72f)
                            pkg.contains("shopee") -> Triple("Shopee", 0xFFEE4D2D, 0.80f)
                            else -> Triple("Tokopedia", 0xFF42B549, 0.75f)
                        }
                        detectedRideOrDelivery = LiveActivityPayload.RideOrDelivery(
                            serviceName = serviceLabel,
                            packageName = pkg,
                            statusTitle = title.ifEmpty { "$serviceLabel Active" },
                            subtitle = text.ifEmpty { "Tracking live status..." },
                            etaOrProgress = extractEta(title, text),
                            progressFraction = fraction,
                            accentColorHex = colorHex
                        )
                    }
                }
            }

            _badgeCounts.value = badgeMap
            _notifications.value = notifList.sortedByDescending { it.postTime }

            // 3. Check Active MediaSession (Spotify, YouTube Music, Apple Music)
            val mediaPayload = queryActiveMediaSession()

            _liveActivity.value = when {
                latestAlert != null -> latestAlert
                detectedNav != null -> detectedNav
                detectedRideOrDelivery != null -> detectedRideOrDelivery
                mediaPayload != null -> mediaPayload
                else -> LiveActivityPayload.Idle
            }
        } catch (_: Exception) {
        }
    }

    private fun queryActiveMediaSession(): LiveActivityPayload.MusicPlaying? {
        return try {
            val msm = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val controllers = msm.getActiveSessions(ComponentName(this, IOSNotificationListenerService::class.java))
            val activeController = controllers.firstOrNull {
                val state = it.playbackState?.state
                state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_PAUSED
            } ?: return null

            val meta = activeController.metadata
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Playing Media"
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: getAppName(activeController.packageName)

            // Cache album art bitmap to prevent OOM and frame drops
            if (title != lastMediaTitle || cachedAlbumArt == null) {
                lastMediaTitle = title
                val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                    ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                cachedAlbumArt = rawArt?.let { Bitmap.createScaledBitmap(it, 128, 128, true) }
            }

            val isPlaying = activeController.playbackState?.state == PlaybackState.STATE_PLAYING
            currentMediaController = activeController

            LiveActivityPayload.MusicPlaying(
                appName = getAppName(activeController.packageName),
                packageName = activeController.packageName,
                title = title,
                artist = artist,
                isPlaying = isPlaying,
                albumArt = cachedAlbumArt
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun extractEta(title: String, text: String): String {
        val combined = "$title $text"
        val regex = Regex("(\\d+\\s*(mnt|min|menit|km|m))", RegexOption.IGNORE_CASE)
        return regex.find(combined)?.value ?: "Live"
    }

    private fun getAppName(pkg: String): String {
        return try {
            val ai = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(ai).toString()
        } catch (_: Exception) {
            pkg.substringAfterLast(".")
        }
    }

    companion object {
        var instance: IOSNotificationListenerService? = null
        var currentMediaController: MediaController? = null

        private val _liveActivity = MutableStateFlow<LiveActivityPayload>(LiveActivityPayload.Idle)
        val liveActivity: StateFlow<LiveActivityPayload> = _liveActivity.asStateFlow()

        private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

        private val _notifications = MutableStateFlow<List<StatusNotificationItem>>(emptyList())
        val notifications: StateFlow<List<StatusNotificationItem>> = _notifications.asStateFlow()

        fun sendMediaAction(action: String) {
            val controls = currentMediaController?.transportControls ?: return
            when (action) {
                "PLAY_PAUSE" -> {
                    val isPlaying = currentMediaController?.playbackState?.state == PlaybackState.STATE_PLAYING
                    if (isPlaying) controls.pause() else controls.play()
                }
                "NEXT" -> controls.skipToNext()
                "PREV" -> controls.skipToPrevious()
            }
        }

        fun clearAllNotifications() {
            try {
                instance?.cancelAllNotifications()
                _notifications.value = emptyList()
                _badgeCounts.value = emptyMap()
            } catch (_: Exception) {
            }
        }
    }
}
