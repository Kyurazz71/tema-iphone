package com.bima.ios17launcher.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bima.ios17launcher.R
import com.bima.ios17launcher.data.AppRepository
import com.bima.ios17launcher.model.*
import com.bima.ios17launcher.service.IOSNotificationListenerService
import com.bima.ios17launcher.util.SystemHardwareController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppRepository(application)
    val hardware = SystemHardwareController(application)
    private val prefs = application.getSharedPreferences("ios17_s23_prefs", Context.MODE_PRIVATE)

    private val _allApps = MutableStateFlow<List<AppItem>>(emptyList())
    val allApps: StateFlow<List<AppItem>> = _allApps.asStateFlow()

    private val _dockApps = MutableStateFlow<List<AppItem>>(emptyList())
    val dockApps: StateFlow<List<AppItem>> = _dockApps.asStateFlow()

    private val _homePages = MutableStateFlow<List<List<HomeSlotItem>>>(emptyList())
    val homePages: StateFlow<List<List<HomeSlotItem>>> = _homePages.asStateFlow()

    private val _activeWidgets = MutableStateFlow(
        listOf(
            ActiveWidget("w_smart_stack", IOSWidgetType.SMART_STACK, pageIndex = 0),
            ActiveWidget("w_weather", IOSWidgetType.WEATHER_SMALL, pageIndex = 0),
            ActiveWidget("w_batteries", IOSWidgetType.BATTERIES_SMALL, pageIndex = 0)
        )
    )
    val activeWidgets: StateFlow<List<ActiveWidget>> = _activeWidgets.asStateFlow()

    private val _isJiggleMode = MutableStateFlow(false)
    val isJiggleMode: StateFlow<Boolean> = _isJiggleMode.asStateFlow()

    private val _isControlCenterOpen = MutableStateFlow(false)
    val isControlCenterOpen: StateFlow<Boolean> = _isControlCenterOpen.asStateFlow()

    private val _isNotificationCenterOpen = MutableStateFlow(false)
    val isNotificationCenterOpen: StateFlow<Boolean> = _isNotificationCenterOpen.asStateFlow()

    private val _isSpotlightOpen = MutableStateFlow(false)
    val isSpotlightOpen: StateFlow<Boolean> = _isSpotlightOpen.asStateFlow()

    private val _isWidgetGalleryOpen = MutableStateFlow(false)
    val isWidgetGalleryOpen: StateFlow<Boolean> = _isWidgetGalleryOpen.asStateFlow()

    private val _isSettingsSheetOpen = MutableStateFlow(false)
    val isSettingsSheetOpen: StateFlow<Boolean> = _isSettingsSheetOpen.asStateFlow()

    private val _openedFolder = MutableStateFlow<HomeFolder?>(null)
    val openedFolder: StateFlow<HomeFolder?> = _openedFolder.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _calibration = MutableStateFlow(
        S23CalibrationConfig(
            wallpaperResId = prefs.getInt("wallpaper_res", R.drawable.ios17_official_light),
            dynamicIslandOffsetX = prefs.getFloat("di_x", 0f),
            dynamicIslandOffsetY = prefs.getFloat("di_y", 6f),
            dynamicIslandBaseWidth = prefs.getFloat("di_w", 118f),
            dynamicIslandBaseHeight = prefs.getFloat("di_h", 34f),
            showIosStatusBar = prefs.getBoolean("ios_statusbar", true),
            enableHaptics = prefs.getBoolean("haptics", true),
            enableDoubleTapLock = prefs.getBoolean("double_tap_lock", true),
            darkGlassMaterial = prefs.getBoolean("dark_glass", false)
        )
    )
    val calibration: StateFlow<S23CalibrationConfig> = _calibration.asStateFlow()

    val liveActivity: StateFlow<LiveActivityPayload> = IOSNotificationListenerService.liveActivity
    val badgeCounts: StateFlow<Map<String, Int>> = IOSNotificationListenerService.badgeCounts
    val notifications: StateFlow<List<StatusNotificationItem>> = IOSNotificationListenerService.notifications

    init {
        refreshApps()
        viewModelScope.launch {
            badgeCounts.collect { badges ->
                if (_allApps.value.isNotEmpty()) {
                    _allApps.value = _allApps.value.map { it.copy(notificationCount = badges[it.packageName] ?: 0) }
                    rebuildHomeLayout(_allApps.value)
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                IOSNotificationListenerService.instance?.syncActiveState()
                delay(2500L)
            }
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = repo.loadInstalledApps(badgeCounts.value)
            _allApps.value = apps
            rebuildHomeLayout(apps)
        }
    }

    private fun rebuildHomeLayout(apps: List<AppItem>) {
        if (apps.isEmpty()) return

        // Select 4 authentic iOS 17 Dock apps (Phone, Safari, Messages, Music/Camera)
        val dockCandidates = listOf("Phone", "Safari", "Messages", "Music", "Camera")
        val selectedDock = mutableListOf<AppItem>()
        for (name in dockCandidates) {
            val found = apps.firstOrNull { it.iosMappedLabel.equals(name, ignoreCase = true) && it !in selectedDock }
            if (found != null && selectedDock.size < 4) selectedDock.add(found)
        }
        for (app in apps) {
            if (selectedDock.size >= 4) break
            if (app !in selectedDock) selectedDock.add(app)
        }
        _dockApps.value = selectedDock

        val remaining = apps.filter { it !in selectedDock }

        // Auto-group Shopping & Ride (Grab, Gojek, Shopee, Tokopedia) into an iOS Folder on Page 1 if >= 2 exist
        val rideShopApps = remaining.filter { it.category == AppCategory.SHOPPING_TRAVEL }
        val nonGrouped = remaining.filter { it !in rideShopApps }

        val page1Slots = mutableListOf<HomeSlotItem>()
        // Page 1 has Smart Stack (4x2) + 2 Small Widgets (2x2 each) = takes top 4 rows (16 slots), leaving 8 slots (2 rows x 4 cols)
        nonGrouped.take(7).forEach { page1Slots.add(HomeSlotItem.App(it)) }
        if (rideShopApps.isNotEmpty()) {
            page1Slots.add(
                HomeSlotItem.Folder(
                    HomeFolder(
                        id = "folder_lifestyle",
                        title = "Ride & Shop",
                        apps = rideShopApps
                    )
                )
            )
        }

        val restApps = nonGrouped.drop(7)
        val extraPages = restApps.chunked(24).map { chunk ->
            chunk.map { HomeSlotItem.App(it) }
        }

        _homePages.value = listOf(page1Slots) + extraPages
    }

    fun launchApp(app: AppItem) {
        if (_isJiggleMode.value) {
            _isJiggleMode.value = false
            return
        }
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            getApplication<Application>().startActivity(intent)
            closeAllOverlays()
        } catch (_: Exception) {
            val fallback = getApplication<Application>().packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                getApplication<Application>().startActivity(fallback)
                closeAllOverlays()
            }
        }
    }

    fun launchPackage(packageName: String) {
        val target = _allApps.value.firstOrNull { it.packageName == packageName }
        if (target != null) {
            launchApp(target)
        } else {
            val fallback = getApplication<Application>().packageManager.getLaunchIntentForPackage(packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                getApplication<Application>().startActivity(fallback)
            }
        }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        getApplication<Application>().startActivity(intent)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        getApplication<Application>().startActivity(intent)
    }

    fun setJiggleMode(enabled: Boolean) {
        _isJiggleMode.value = enabled
    }

    fun openControlCenter(open: Boolean) {
        _isControlCenterOpen.value = open
        if (open) {
            _isNotificationCenterOpen.value = false
            _isSpotlightOpen.value = false
        }
    }

    fun openNotificationCenter(open: Boolean) {
        _isNotificationCenterOpen.value = open
        if (open) {
            _isControlCenterOpen.value = false
            _isSpotlightOpen.value = false
        }
    }

    fun openSpotlight(open: Boolean) {
        _isSpotlightOpen.value = open
        if (!open) _searchQuery.value = ""
    }

    fun openWidgetGallery(open: Boolean) {
        _isWidgetGalleryOpen.value = open
    }

    fun openSettingsSheet(open: Boolean) {
        _isSettingsSheetOpen.value = open
    }

    fun setOpenedFolder(folder: HomeFolder?) {
        _openedFolder.value = folder
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun addWidget(type: IOSWidgetType) {
        val newWidget = ActiveWidget(
            id = "w_${System.currentTimeMillis()}",
            type = type,
            pageIndex = 0
        )
        _activeWidgets.value = _activeWidgets.value + newWidget
        _isWidgetGalleryOpen.value = false
    }

    fun removeWidget(id: String) {
        _activeWidgets.value = _activeWidgets.value.filterNot { it.id == id }
    }

    fun updateCalibration(transform: (S23CalibrationConfig) -> S23CalibrationConfig) {
        val updated = transform(_calibration.value)
        _calibration.value = updated
        prefs.edit()
            .putInt("wallpaper_res", updated.wallpaperResId)
            .putFloat("di_x", updated.dynamicIslandOffsetX)
            .putFloat("di_y", updated.dynamicIslandOffsetY)
            .putFloat("di_w", updated.dynamicIslandBaseWidth)
            .putFloat("di_h", updated.dynamicIslandBaseHeight)
            .putBoolean("ios_statusbar", updated.showIosStatusBar)
            .putBoolean("haptics", updated.enableHaptics)
            .putBoolean("double_tap_lock", updated.enableDoubleTapLock)
            .putBoolean("dark_glass", updated.darkGlassMaterial)
            .apply()
    }

    fun closeAllOverlays() {
        _isJiggleMode.value = false
        _isControlCenterOpen.value = false
        _isNotificationCenterOpen.value = false
        _isSpotlightOpen.value = false
        _isWidgetGalleryOpen.value = false
        _isSettingsSheetOpen.value = false
        _openedFolder.value = null
    }
}
