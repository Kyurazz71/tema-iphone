package com.bima.ios17launcher.ui.components

import android.content.Intent
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.model.LiveActivityPayload
import com.bima.ios17launcher.model.StatusNotificationItem
import com.bima.ios17launcher.service.IOSNotificationListenerService
import com.bima.ios17launcher.ui.theme.*
import com.bima.ios17launcher.util.SystemHardwareController
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun IOS17ControlCenterOverlay(
    hardware: SystemHardwareController,
    liveActivity: LiveActivityPayload,
    onDismiss: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onOpenWidgetGallery: () -> Unit
) {
    val context = LocalContext.current
    var wifiOn by remember { mutableStateOf(hardware.isWifiEnabled()) }
    var btOn by remember { mutableStateOf(hardware.isBluetoothEnabled()) }
    var airplaneOn by remember { mutableStateOf(false) }
    var cellularOn by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var dndOn by remember { mutableStateOf(false) }
    var rotationLocked by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(hardware.getScreenBrightness()) }
    var volume by remember { mutableFloatStateOf(hardware.getMediaVolume()) }

    val music = liveActivity as? LiveActivityPayload.MusicPlaying

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -35f) onDismiss()
                }
            }
            .clickable { onDismiss() }
            .padding(horizontal = 24.dp, vertical = 44.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Status Strip inside Control Center
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Control Center • S23", color = Color.White.copy(0.75f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(0.18f))
                            .clickable {
                                onDismiss()
                                onOpenWidgetGallery()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("+ Widgets", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(IOSBlue)
                            .clickable {
                                onDismiss()
                                onOpenLauncherSettings()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("iOS Settings", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Row 1: 2x2 Connectivity Block (Left) + 2x2 Media Player Block (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Connectivity 2x2 Squircle Tile
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(IOSSquircleShape(4.4))
                        .background(IOSControlCenterTile)
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RoundToggle(
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = airplaneOn,
                                activeColor = IOSOrange
                            ) {
                                airplaneOn = !airplaneOn
                                context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                            RoundToggle(
                                icon = Icons.Rounded.CellTower,
                                active = cellularOn,
                                activeColor = IOSGreen
                            ) {
                                cellularOn = !cellularOn
                                hardware.openCellularSettings()
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RoundToggle(
                                icon = Icons.Rounded.Wifi,
                                active = wifiOn,
                                activeColor = IOSBlue
                            ) {
                                wifiOn = !wifiOn
                                hardware.toggleWifi()
                            }
                            RoundToggle(
                                icon = Icons.Rounded.Bluetooth,
                                active = btOn,
                                activeColor = IOSBlue
                            ) {
                                btOn = !btOn
                                hardware.openBluetoothSettings()
                            }
                        }
                    }
                }

                // Media Player 2x2 Squircle Tile
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(IOSSquircleShape(4.4))
                        .background(IOSControlCenterTile)
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = music?.title ?: "Not Playing",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = music?.artist ?: "Music",
                            color = Color.White.copy(0.65f),
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("PREV") }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White)
                            }
                            IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("PLAY_PAUSE") }, modifier = Modifier.size(36.dp)) {
                                Icon(if (music?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White)
                            }
                            IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("NEXT") }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.SkipNext, null, tint = Color.White)
                            }
                        }
                    }
                }
            }

            // Row 2: Rotation/Focus/Mirroring (Left) + Brightness & Volume Sliders (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SquareTileButton(
                            icon = Icons.Rounded.ScreenLockRotation,
                            active = rotationLocked,
                            activeBg = Color.White,
                            activeTint = IOSRed,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) { rotationLocked = !rotationLocked }

                        SquareTileButton(
                            icon = Icons.Rounded.Bedtime,
                            active = dndOn,
                            activeBg = Color.White,
                            activeTint = IOSIndigo,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) { dndOn = !dndOn }
                    }

                    // Screen Mirroring Wide Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(IOSSquircleShape(4.4))
                            .background(IOSControlCenterTile)
                            .clickable {
                                context.startActivity(Intent(Settings.ACTION_CAST_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CastConnected, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Screen Mirroring", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Brightness & Volume Vertical Sliders
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IOSVerticalControlSlider(
                        value = brightness,
                        icon = Icons.Rounded.WbSunny,
                        onValueChange = {
                            brightness = it
                            hardware.setScreenBrightness(it)
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    IOSVerticalControlSlider(
                        value = volume,
                        icon = Icons.Rounded.VolumeUp,
                        onValueChange = {
                            volume = it
                            hardware.setMediaVolume(it)
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }

            // Row 3: Quick Utilities (Flashlight, Timer, Calculator, Camera)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SquareTileButton(
                    icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    active = torchOn,
                    activeBg = Color.White,
                    activeTint = IOSBlue,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    torchOn = hardware.toggleFlashlight()
                }
                SquareTileButton(
                    icon = Icons.Rounded.Timer,
                    active = false,
                    activeBg = Color.White,
                    activeTint = IOSOrange,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    context.startActivity(Intent("android.intent.action.SHOW_TIMERS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                SquareTileButton(
                    icon = Icons.Rounded.Calculate,
                    active = false,
                    activeBg = Color.White,
                    activeTint = IOSOrange,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    val calcIntent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try { context.startActivity(calcIntent) } catch (_: Exception) {}
                }
                SquareTileButton(
                    icon = Icons.Rounded.CameraAlt,
                    active = false,
                    activeBg = Color.White,
                    activeTint = Color.Black,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    try {
                        context.startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {}
                }
            }
        }
    }
}

@Composable
private fun RoundToggle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun SquareTileButton(
    icon: ImageVector,
    active: Boolean,
    activeBg: Color,
    activeTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(IOSSquircleShape(4.4))
            .background(if (active) activeBg else IOSControlCenterTile)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (active) activeTint else Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun IOSVerticalControlSlider(
    value: Float,
    icon: ImageVector,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(IOSSquircleShape(4.2))
            .background(IOSControlCenterTile)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    val newVal = (1f - (change.position.y / size.height)).coerceIn(0.05f, 1f)
                    onValueChange(newVal)
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value)
                .background(Color.White.copy(alpha = 0.92f))
        )
        Icon(
            icon,
            contentDescription = null,
            tint = if (value > 0.25f) Color.DarkGray else Color.White,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(24.dp)
        )
    }
}

@Composable
fun IOS17NotificationCenterOverlay(
    notifications: List<StatusNotificationItem>,
    onLaunchPackage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(Date()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(0.75f), Color.Black.copy(0.85f))))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -35f) onDismiss()
                }
            }
            .padding(horizontal = 20.dp, vertical = 48.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Lock-Screen Style iOS 17 Big Clock Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(dateText, color = Color.White.copy(0.85f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    timeText,
                    color = Color.White,
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 76.sp,
                    letterSpacing = (-2).sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notification Center", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (notifications.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.22f))
                            .clickable { IOSNotificationListenerService.clearAllNotifications() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear All", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (notifications.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No Older Notifications", color = Color.White.copy(0.55f), fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.key }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(IOSSquircleShape(4.5))
                                .background(Color.White.copy(alpha = 0.20f))
                                .clickable {
                                    onDismiss()
                                    onLaunchPackage(item.packageName)
                                }
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.appName.uppercase(), color = Color.White.copy(0.75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("now", color = Color.White.copy(0.6f), fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                            if (item.text.isNotEmpty()) {
                                Text(item.text, color = Color.White.copy(0.85f), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}
