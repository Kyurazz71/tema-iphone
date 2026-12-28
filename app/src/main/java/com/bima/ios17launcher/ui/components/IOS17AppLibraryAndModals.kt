package com.bima.ios17launcher.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bima.ios17launcher.R
import com.bima.ios17launcher.model.*
import com.bima.ios17launcher.ui.theme.*

@Composable
fun IOS17AppLibraryPage(
    allApps: List<AppItem>,
    onLaunchApp: (AppItem) -> Unit,
    onOpenFolder: (HomeFolder) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val grouped = remember(allApps) {
        val suggestions = HomeFolder("lib_suggestions", "Suggestions", allApps.take(8))
        val recent = HomeFolder("lib_recent", "Recently Added", allApps.sortedByDescending { it.installTime }.take(8))
        val byCat = allApps.groupBy { it.category }.map { (cat, list) ->
            HomeFolder("lib_${cat.name}", cat.title, list)
        }
        listOf(suggestions, recent) + byCat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        // Top App Library Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = Color.White.copy(0.75f), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("App Library", color = Color.White.copy(0.75f), fontSize = 15.sp)
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(0.22f),
                unfocusedContainerColor = Color.White.copy(0.22f),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (query.isNotBlank()) {
            val filtered = allApps.filter {
                it.iosMappedLabel.contains(query, ignoreCase = true) || it.label.contains(query, ignoreCase = true)
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(IOSSquircleShape(4.4))
                    .background(Color(0xCC1C1C1E))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLaunchApp(app) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(42.dp).clip(IOSSquircleShape(4.6))) {
                            if (app.iosCustomIconRes != null) {
                                Image(painterResource(app.iosCustomIconRes), null, Modifier.fillMaxSize())
                            } else {
                                AsyncImage(model = app.icon, contentDescription = null, modifier = Modifier.fillMaxSize())
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(app.iosMappedLabel, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        } else {
            // 2-Column iOS 17 App Library Category Folders (3 Direct Clickable Big Icons + 1 Cluster of 4 Mini Icons)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(grouped) { folder ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(IOSSquircleShape(4.4))
                                .background(Color.White.copy(alpha = 0.22f))
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    folder.apps.getOrNull(0)?.let { BigLibraryIcon(it, onLaunchApp) }
                                    folder.apps.getOrNull(1)?.let { BigLibraryIcon(it, onLaunchApp) }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    folder.apps.getOrNull(2)?.let { BigLibraryIcon(it, onLaunchApp) }
                                    // Bottom-right 4-mini-icon cluster that opens the full category folder
                                    val rest = folder.apps.drop(3).take(4)
                                    if (rest.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clickable { onOpenFolder(folder) }
                                                .padding(4.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                rest.chunked(2).forEach { r ->
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        r.forEach { mini ->
                                                            Box(modifier = Modifier.size(22.dp).clip(IOSSquircleShape(4.5))) {
                                                                if (mini.iosCustomIconRes != null) {
                                                                    Image(painterResource(mini.iosCustomIconRes), null, Modifier.fillMaxSize())
                                                                } else {
                                                                    AsyncImage(model = mini.icon, contentDescription = null, modifier = Modifier.fillMaxSize())
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = folder.title,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BigLibraryIcon(app: AppItem, onLaunchApp: (AppItem) -> Unit) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(IOSSquircleShape(4.6))
            .clickable { onLaunchApp(app) }
    ) {
        if (app.iosCustomIconRes != null) {
            Image(painterResource(app.iosCustomIconRes), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            AsyncImage(model = app.icon, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun IOSFolderOverlayModal(
    folder: HomeFolder,
    onLaunchApp: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.68f))
            .clickable { onDismiss() }
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable(enabled = false) {}
        ) {
            Text(
                text = folder.title,
                color = Color.White,
                fontFamily = SFProDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(IOSSquircleShape(4.2))
                    .background(Color.White.copy(0.24f))
                    .padding(20.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(folder.apps) { app ->
                        IOSAppIconView(
                            app = app,
                            iconSize = 58.dp,
                            showLabel = true,
                            isJiggleMode = false,
                            onLaunch = {
                                onDismiss()
                                onLaunchApp(it)
                            },
                            onEnterJiggleMode = {},
                            onUninstall = {},
                            onAppInfo = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IOSSpotlightOverlay(
    allApps: List<AppItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    val results = remember(allApps, query) {
        if (query.isBlank()) allApps.take(8)
        else allApps.filter {
            it.iosMappedLabel.contains(query, ignoreCase = true) || it.label.contains(query, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.75f))
            .clickable { onDismiss() }
            .padding(horizontal = 20.dp, vertical = 56.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Spotlight Search", color = Color.White.copy(0.7f)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color.White) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Cancel, null, tint = Color.White.copy(0.7f))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xCC2C2C2E),
                    unfocusedContainerColor = Color(0xCC2C2C2E),
                    focusedBorderColor = IOSBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(IOSSquircleShape(4.4))
                    .background(Color(0xD91C1C1E))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = if (query.isBlank()) "Siri Suggestions" else "Top Hits",
                        color = Color.White.copy(0.65f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.heightIn(max = 260.dp)
                    ) {
                        items(results.take(12)) { app ->
                            IOSAppIconView(
                                app = app,
                                iconSize = 54.dp,
                                showLabel = true,
                                onLaunch = {
                                    onDismiss()
                                    onLaunchApp(it)
                                },
                                onEnterJiggleMode = {},
                                onUninstall = {},
                                onAppInfo = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IOSWidgetGalleryModal(
    onAddWidget: (IOSWidgetType) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.78f))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1C1C1E))
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Add iOS 17 Widget", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, null, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(IOSWidgetType.values()) { wType ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF2C2C2E))
                            .clickable { onAddWidget(wType) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(wType.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Grid Size: ${wType.spanCols}×${wType.spanRows}", color = Color.White.copy(0.65f), fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(IOSBlue)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("+ Add", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun S23CalibrationAndThemeModal(
    config: S23CalibrationConfig,
    onUpdate: ((S23CalibrationConfig) -> S23CalibrationConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val wallpapers = listOf(
        "iOS 17 Light" to R.drawable.ios17_official_light,
        "iOS 17 Dark" to R.drawable.ios17_official_dark,
        "Kaleidoscope" to R.drawable.ios17_kaleidoscope_bloom,
        "Astronomy Earth" to R.drawable.ios17_astronomy_earth,
        "Titanium Natural" to R.drawable.ios17_titanium_natural,
        "Titanium Blue" to R.drawable.ios17_titanium_blue,
        "Sonoma Sunset" to R.drawable.ios17_sonoma_mesh,
        "Midnight OLED" to R.drawable.ios17_midnight_oled
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.80f))
            .clickable { onDismiss() }
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1C1C1E))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("iOS 17 • Galaxy S23 Setup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, null, tint = Color.White)
                    }
                }
            }

            // Quick Action Buttons: Set Default Launcher, Notification Access, Accessibility Lock
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IOSBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("1. Set as Default Home Launcher", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("2. Enable Dynamic Island (Music, Grab, Shopee, Maps)", color = Color.White, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("3. Enable Double-Tap Screen Lock (Accessibility)", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            // Official iOS 17 QHD+ Wallpaper Switcher
            item {
                Text("Official iOS 17 QHD+ Wallpapers", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(170.dp)
                ) {
                    items(wallpapers) { (label, resId) ->
                        Box(
                            modifier = Modifier
                                .height(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onUpdate { it.copy(wallpaperResId = resId) } }
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (config.wallpaperResId == resId) {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(IOSBlue.copy(0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Island Punch-Hole Alignment Sliders for Samsung S23 Basic
            item {
                Text("Dynamic Island Punch-Hole Calibration (S23)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("Vertical Y Offset: ${config.dynamicIslandOffsetY.toInt()} dp", color = Color.White.copy(0.75f), fontSize = 12.sp)
                Slider(
                    value = config.dynamicIslandOffsetY,
                    onValueChange = { v -> onUpdate { it.copy(dynamicIslandOffsetY = v) } },
                    valueRange = 0f..24f
                )
                Text("Capsule Base Width: ${config.dynamicIslandBaseWidth.toInt()} dp", color = Color.White.copy(0.75f), fontSize = 12.sp)
                Slider(
                    value = config.dynamicIslandBaseWidth,
                    onValueChange = { v -> onUpdate { it.copy(dynamicIslandBaseWidth = v) } },
                    valueRange = 90f..160f
                )
            }
        }
    }
}
