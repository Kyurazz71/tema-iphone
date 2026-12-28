package com.bima.ios17launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.model.HomeSlotItem
import com.bima.ios17launcher.service.IOSAccessibilityService
import com.bima.ios17launcher.ui.components.*
import com.bima.ios17launcher.ui.theme.IOSSquircleShape
import com.bima.ios17launcher.viewmodel.LauncherViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IOS17HomeRootScreen(viewModel: LauncherViewModel) {
    val allApps by viewModel.allApps.collectAsState()
    val dockApps by viewModel.dockApps.collectAsState()
    val homePages by viewModel.homePages.collectAsState()
    val activeWidgets by viewModel.activeWidgets.collectAsState()
    val isJiggleMode by viewModel.isJiggleMode.collectAsState()
    val isControlCenterOpen by viewModel.isControlCenterOpen.collectAsState()
    val isNotificationCenterOpen by viewModel.isNotificationCenterOpen.collectAsState()
    val isSpotlightOpen by viewModel.isSpotlightOpen.collectAsState()
    val isWidgetGalleryOpen by viewModel.isWidgetGalleryOpen.collectAsState()
    val isSettingsSheetOpen by viewModel.isSettingsSheetOpen.collectAsState()
    val openedFolder by viewModel.openedFolder.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val calibration by viewModel.calibration.collectAsState()
    val liveActivity by viewModel.liveActivity.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val hazeState = remember { HazeState() }
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val (batteryLevel, isCharging) = remember(liveActivity) { viewModel.hardware.getBatteryInfo() }

    // Total pages = Home Pages + 1 rightmost App Library page
    val totalPages = (homePages.size.coerceAtLeast(1)) + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val isOnAppLibrary = pagerState.currentPage == totalPages - 1

    // Intercept hardware/gesture Back press on Default Home Launcher so it returns cleanly to Page 1
    BackHandler(enabled = true) {
        when {
            isControlCenterOpen || isNotificationCenterOpen || isSpotlightOpen ||
            isWidgetGalleryOpen || isSettingsSheetOpen || openedFolder != null || isJiggleMode -> {
                viewModel.closeAllOverlays()
            }
            pagerState.currentPage != 0 -> {
                scope.launch { pagerState.animateScrollToPage(0) }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(calibration.enableDoubleTapLock) {
                detectTapGestures(
                    onDoubleTap = {
                        if (calibration.enableDoubleTapLock) {
                            IOSAccessibilityService.instance?.lockScreenNow()
                        }
                    },
                    onLongPress = {
                        if (calibration.enableHaptics) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        viewModel.setJiggleMode(true)
                    }
                )
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    val startX = change.position.x / density
                    val startY = change.position.y / density
                    if (dragAmount > 28f) {
                        when {
                            startY < 110f && startX > screenWidthDp * 0.62f -> {
                                viewModel.openControlCenter(true)
                            }
                            startY < 110f && startX < screenWidthDp * 0.38f -> {
                                viewModel.openNotificationCenter(true)
                            }
                            else -> {
                                viewModel.openSpotlight(true)
                            }
                        }
                    }
                }
            }
    ) {
        // 1. QHD+ Official iOS 17 Wallpaper Layer (Captured by Haze for Real-time Frosted Glass Blur)
        Image(
            painter = painterResource(id = calibration.wallpaperResId),
            contentDescription = "iOS 17 Wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
        )

        // 2. Main Home Screen Column (Status Bar + Dynamic Island, Pager, Search Pill, Frosted Glass Dock)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // Top Bar + Dynamic Island
            IOS17TopBarWithDynamicIsland(
                calibration = calibration,
                liveActivity = liveActivity,
                batteryLevel = batteryLevel,
                isCharging = isCharging,
                onOpenControlCenter = { viewModel.openControlCenter(true) },
                onOpenNotificationCenter = { viewModel.openNotificationCenter(true) },
                onLaunchPackage = { viewModel.launchPackage(it) }
            )

            // Jiggle Mode Top Action Bar ("+ Add Widget" on left, "Done" on right — exact iOS 17 behavior)
            AnimatedVisibility(visible = isJiggleMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(0.28f))
                            .clickable { viewModel.openWidgetGallery(true) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Widget", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(0.28f))
                            .clickable { viewModel.setJiggleMode(false) }
                            .padding(horizontal = 16.dp, vertical = 5.dp)
                    ) {
                        Text("Done", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Horizontal Home Pages + App Library Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                if (pageIndex == totalPages - 1) {
                    IOS17AppLibraryPage(
                        allApps = allApps,
                        onLaunchApp = { viewModel.launchApp(it) },
                        onOpenFolder = { viewModel.setOpenedFolder(it) }
                    )
                } else {
                    val slots = homePages.getOrNull(pageIndex).orEmpty()
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (pageIndex == 0) {
                            IOS17WidgetsGrid(
                                widgets = activeWidgets,
                                liveActivity = liveActivity,
                                batteryLevel = batteryLevel,
                                isCharging = isCharging,
                                isJiggleMode = isJiggleMode,
                                onRemoveWidget = { viewModel.removeWidget(it) },
                                onLaunchPackage = { viewModel.launchPackage(it) }
                            )
                        }

                        // 4-Column iOS 17 App Grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(slots) { slot ->
                                when (slot) {
                                    is HomeSlotItem.App -> {
                                        IOSAppIconView(
                                            app = slot.app,
                                            iconSize = 60.dp,
                                            showLabel = true,
                                            isJiggleMode = isJiggleMode,
                                            onLaunch = { viewModel.launchApp(it) },
                                            onEnterJiggleMode = { viewModel.setJiggleMode(true) },
                                            onUninstall = { viewModel.uninstallApp(it) },
                                            onAppInfo = { viewModel.openAppInfo(it) }
                                        )
                                    }
                                    is HomeSlotItem.Folder -> {
                                        IOSFolderIconView(
                                            folder = slot.folder,
                                            iconSize = 60.dp,
                                            onOpenFolder = { viewModel.setOpenedFolder(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // iOS 17 Search Pill & Page Dots (Hidden when inside App Library)
            if (!isOnAppLibrary) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                            .clickable { viewModel.openSpotlight(true) }
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Search",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Authentic iOS 17 Floating Frosted Glass Dock (4 Icons, No Labels)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .height(92.dp)
                        .clip(IOSSquircleShape(4.4))
                        .hazeChild(state = hazeState)
                        .background(Color.White.copy(alpha = 0.24f))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            IOSAppIconView(
                                app = app,
                                iconSize = 60.dp,
                                showLabel = false,
                                isJiggleMode = isJiggleMode,
                                onLaunch = { viewModel.launchApp(it) },
                                onEnterJiggleMode = { viewModel.setJiggleMode(true) },
                                onUninstall = { viewModel.uninstallApp(it) },
                                onAppInfo = { viewModel.openAppInfo(it) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Overlays: Control Center, Notification Center, Spotlight, Folder, Widget Gallery, S23 Setup
        AnimatedVisibility(visible = isControlCenterOpen, enter = fadeIn() + slideInVertically { -it / 4 }, exit = fadeOut()) {
            IOS17ControlCenterOverlay(
                hardware = viewModel.hardware,
                liveActivity = liveActivity,
                onDismiss = { viewModel.openControlCenter(false) },
                onOpenLauncherSettings = { viewModel.openSettingsSheet(true) },
                onOpenWidgetGallery = { viewModel.openWidgetGallery(true) }
            )
        }

        AnimatedVisibility(visible = isNotificationCenterOpen, enter = fadeIn() + slideInVertically { -it / 4 }, exit = fadeOut()) {
            IOS17NotificationCenterOverlay(
                notifications = notifications,
                onLaunchPackage = { viewModel.launchPackage(it) },
                onDismiss = { viewModel.openNotificationCenter(false) }
            )
        }

        AnimatedVisibility(visible = isSpotlightOpen, enter = fadeIn(), exit = fadeOut()) {
            IOSSpotlightOverlay(
                allApps = allApps,
                query = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onLaunchApp = { viewModel.launchApp(it) },
                onDismiss = { viewModel.openSpotlight(false) }
            )
        }

        openedFolder?.let { folder ->
            IOSFolderOverlayModal(
                folder = folder,
                onLaunchApp = { viewModel.launchApp(it) },
                onDismiss = { viewModel.setOpenedFolder(null) }
            )
        }

        if (isWidgetGalleryOpen) {
            IOSWidgetGalleryModal(
                onAddWidget = { viewModel.addWidget(it) },
                onDismiss = { viewModel.openWidgetGallery(false) }
            )
        }

        if (isSettingsSheetOpen) {
            S23CalibrationAndThemeModal(
                config = calibration,
                onUpdate = { viewModel.updateCalibration(it) },
                onDismiss = { viewModel.openSettingsSheet(false) }
            )
        }
    }
}
