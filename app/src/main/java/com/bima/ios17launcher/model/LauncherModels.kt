package com.bima.ios17launcher.model

import android.graphics.Bitmap
import android.graphics.drawable.Drawable

data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iosMappedLabel: String,
    val icon: Drawable?,
    val iosCustomIconRes: Int? = null,
    val category: AppCategory = AppCategory.UTILITIES,
    val notificationCount: Int = 0,
    val isSystemApp: Boolean = false,
    val installTime: Long = 0L
)

enum class AppCategory(val title: String) {
    SUGGESTIONS("Suggestions"),
    RECENTLY_ADDED("Recently Added"),
    SOCIAL("Social"),
    ENTERTAINMENT("Entertainment"),
    PRODUCTIVITY("Productivity & Finance"),
    SHOPPING_TRAVEL("Shopping & Ride"),
    UTILITIES("Utilities"),
    CREATIVITY("Creativity")
}

data class HomeFolder(
    val id: String,
    val title: String,
    val apps: List<AppItem>
)

sealed class HomeSlotItem {
    data class App(val app: AppItem) : HomeSlotItem()
    data class Folder(val folder: HomeFolder) : HomeSlotItem()
}

enum class IOSWidgetType(val title: String, val spanCols: Int, val spanRows: Int) {
    SMART_STACK("Smart Stack (Weather, Calendar, Live)", 4, 2),
    LIVE_DELIVERY("Live Activity (Grab / Gojek / Shopee)", 4, 2),
    MUSIC_PLAYER("Apple Music / Spotify Live", 4, 2),
    WEATHER_SMALL("Weather iOS 17", 2, 2),
    BATTERIES_SMALL("Batteries (S23 & Buds)", 2, 2),
    CALENDAR_SMALL("Calendar & Events", 2, 2),
    CLOCK_ANALOG("World Clock Analog", 2, 2),
    FITNESS_RINGS("Activity & Steps Rings", 2, 2)
}

data class ActiveWidget(
    val id: String,
    val type: IOSWidgetType,
    val pageIndex: Int = 0
)

sealed class LiveActivityPayload {
    object Idle : LiveActivityPayload()

    data class MusicPlaying(
        val appName: String,
        val packageName: String,
        val title: String,
        val artist: String,
        val isPlaying: Boolean,
        val albumArt: Bitmap? = null,
        val progress: Float = 0.45f
    ) : LiveActivityPayload()

    data class NavigationActive(
        val appName: String,
        val packageName: String,
        val instruction: String,
        val distance: String,
        val eta: String
    ) : LiveActivityPayload()

    data class RideOrDelivery(
        val serviceName: String, // Grab, Gojek, Shopee, Tokopedia
        val packageName: String,
        val statusTitle: String,
        val subtitle: String,
        val etaOrProgress: String,
        val progressFraction: Float,
        val accentColorHex: Long
    ) : LiveActivityPayload()

    data class Charging(
        val level: Int,
        val isSuperFast: Boolean
    ) : LiveActivityPayload()

    data class IncomingNotification(
        val appName: String,
        val packageName: String,
        val title: String,
        val text: String,
        val timestamp: Long = System.currentTimeMillis()
    ) : LiveActivityPayload()
}

data class StatusNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

data class S23CalibrationConfig(
    val wallpaperResId: Int,
    val dynamicIslandOffsetX: Float = 0f,
    val dynamicIslandOffsetY: Float = 6f,
    val dynamicIslandBaseWidth: Float = 118f,
    val dynamicIslandBaseHeight: Float = 34f,
    val showIosStatusBar: Boolean = true,
    val enableHaptics: Boolean = true,
    val enableDoubleTapLock: Boolean = true,
    val darkGlassMaterial: Boolean = false
)
