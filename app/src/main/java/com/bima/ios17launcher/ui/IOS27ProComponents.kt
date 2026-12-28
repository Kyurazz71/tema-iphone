package com.bima.ios17launcher.ui.components

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.model.LiveActivityPayload
import com.bima.ios17launcher.service.IOSNotificationListenerService
import com.bima.ios17launcher.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * 1. iPhone 18 Pro Micro-Pill Dynamic Island
 * Sleek under-display Face ID pill with spring physics & real Spotify/Maps/Notification sync.
 */
@Composable
fun IPhone18ProDynamicIsland(
    activity: LiveActivityPayload,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(0xF5050507))
            .clickable { expanded = !expanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.74f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .padding(
                horizontal = if (expanded) 18.dp else 12.dp,
                vertical = if (expanded) 14.dp else 6.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        when (activity) {
            is LiveActivityPayload.MusicPlaying -> {
                if (!expanded) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (activity.albumArt != null) {
                            Image(
                                bitmap = activity.albumArt.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(IOSGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, null, tint = Color.Black, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(
                            text = "Now Playing • ${activity.artist}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = IOSGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (activity.albumArt != null) {
                                Image(
                                    bitmap = activity.albumArt.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(IOSSquircleShape(4.6))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(IOSSquircleShape(4.6))
                                        .background(IOSGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Album, null, tint = Color.White, modifier = Modifier.size(26.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(activity.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                                Text(activity.artist, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, maxLines = 1)
                            }
                            Icon(Icons.Rounded.GraphicEq, null, tint = IOSGreen, modifier = Modifier.size(22.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.SkipPrevious,
                                null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { IOSNotificationListenerService.sendMediaAction("PREV") }
                            )
                            Icon(
                                if (activity.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { IOSNotificationListenerService.sendMediaAction("PLAY_PAUSE") }
                            )
                            Icon(
                                Icons.Rounded.SkipNext,
                                null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { IOSNotificationListenerService.sendMediaAction("NEXT") }
                            )
                        }
                    }
                }
            }

            is LiveActivityPayload.NavigationActive -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Navigation, null, tint = IOSBlue, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${activity.distance} • ${activity.instruction}",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 175.dp)
                    )
                }
            }

            is LiveActivityPayload.IncomingNotification -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, null, tint = IOSYellow, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${activity.title}: ${activity.text}",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 185.dp)
                    )
                }
            }

            else -> {
                // Idle iPhone 18 Pro Sleek Micro-Pill
                Row(
                    modifier = Modifier
                        .width(96.dp)
                        .height(14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF131826))
                    )
                }
            }
        }
    }
}

/**
 * 2. iOS 27 Top Spatial Glass Widgets (Weather + Battery Rings & Calendar)
 */
@Composable
fun IOS27TopSpatialWidgets(
    batteryPercent: Int = 94,
    cityName: String = "Jakarta",
    temperature: String = "29°",
    condition: String = "Partly Cloudy",
    nextEventTitle: String = "Meeting",
    nextEventTime: String = "2:00 PM"
) {
    val widgetShape = IOSSquircleShape(4.8)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Widget: iOS 27 Liquid Glass Weather
        Column(
            modifier = Modifier
                .weight(1f)
                .height(158.dp)
                .ios27LiquidGlass(shape = widgetShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(cityName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(temperature, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light, lineHeight = 38.sp)
                }
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = IOSYellow,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(condition, color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Mo", "Tu", "W", "Th", "Fr").forEach { day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(day, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                        Icon(Icons.Rounded.WbSunny, null, tint = IOSYellow, modifier = Modifier.size(12.dp))
                        Text("29°", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Right Widget: Dual Battery Rings (Top) + Calendar Event (Bottom)
        Column(
            modifier = Modifier
                .weight(1f)
                .height(158.dp)
                .ios27LiquidGlass(shape = widgetShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top: Apple Battery Rings (iPhone + Watch)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BatteryRingIndicator(progress = batteryPercent / 100f, icon = Icons.Rounded.PhoneIphone)
                BatteryRingIndicator(progress = 0.82f, icon = Icons.Rounded.Watch)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(Color.White.copy(alpha = 0.22f))
            )

            // Bottom: Calendar Agenda
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(IOSTeal)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    val dateStr = remember {
                        SimpleDateFormat("EEE d MMM", Locale.ENGLISH).format(Date())
                    }
                    Text(dateStr, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(nextEventTime, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                    Text(nextEventTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun BatteryRingIndicator(
    progress: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4.5.dp.toPx()
            drawArc(
                color = Color.White.copy(alpha = 0.18f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = IOSGreen,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

/**
 * 3. iOS 27 Floating Frosted Glass Dock
 */
@Composable
fun IOS27FloatingGlassDock(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .ios27LiquidGlass(
                shape = RoundedCornerShape(34.dp),
                fillColor = Color(0x46242630),
                borderWidth = 1.dp
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * 4. iOS 27 Modular Control Center Overlay (Swipe Down from Top Right)
 */
@Composable
fun IOS27ControlCenterOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val context = LocalContext.current
    var wifiEnabled by remember { mutableStateOf(true) }
    var btEnabled by remember { mutableStateOf(true) }
    var cellularEnabled by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.75f) }
    var volume by remember { mutableFloatStateOf(0.65f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable { onDismiss() }
            .padding(horizontal = 20.dp, vertical = 48.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Connectivity Capsule Grid (2x2)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(155.dp)
                        .ios27LiquidGlass(shape = IOSSquircleShape(4.6))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ControlCircleToggle(Icons.Rounded.Flight, false, IOSOrange) {
                            context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                        ControlCircleToggle(Icons.Rounded.CellTower, cellularEnabled, IOSGreen) {
                            cellularEnabled = !cellularEnabled
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ControlCircleToggle(Icons.Rounded.Wifi, wifiEnabled, IOSBlue) {
                            wifiEnabled = !wifiEnabled
                            context.startActivity(Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                        ControlCircleToggle(Icons.Rounded.Bluetooth, btEnabled, IOSBlue) {
                            btEnabled = !btEnabled
                            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }
                }

                // Media Now Playing Tile
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(155.dp)
                        .ios27LiquidGlass(shape = IOSSquircleShape(4.6))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("iPhone 18 Pro", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                    Text("Apple Music", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(26.dp).clickable { IOSNotificationListenerService.sendMediaAction("PREV") })
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(28.dp).clickable { IOSNotificationListenerService.sendMediaAction("PLAY_PAUSE") })
                        Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(26.dp).clickable { IOSNotificationListenerService.sendMediaAction("NEXT") })
                    }
                }
            }

            // Vertical Sliders (Brightness & Volume) + Quick Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerticalGlassSlider(
                    value = brightness,
                    icon = Icons.Rounded.BrightnessHigh,
                    modifier = Modifier.weight(1f),
                    onValueChange = { brightness = it }
                )
                VerticalGlassSlider(
                    value = volume,
                    icon = Icons.Rounded.VolumeUp,
                    modifier = Modifier.weight(1f),
                    onValueChange = {
                        volume = it
                        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, (it * max).toInt(), 0)
                    }
                )
                Column(
                    modifier = Modifier.weight(1f).height(155.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .ios27LiquidGlass(
                                shape = IOSSquircleShape(4.6),
                                fillColor = if (torchOn) Color.White else IOSLiquidGlassFill
                            )
                            .clickable {
                                torchOn = !torchOn
                                toggleFlashlight(context, torchOn)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.FlashlightOn,
                            null,
                            tint = if (torchOn) IOSBlue else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .ios27LiquidGlass(shape = IOSSquircleShape(4.6))
                            .clickable {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Settings, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCircleToggle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (active) 1.04f else 1f, label = "toggleScale")
    Box(
        modifier = Modifier
            .size(52.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    Box(
        modifier = modifier
            .height(155.dp)
            .ios27LiquidGlass(shape = IOSSquircleShape(4.6))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    val delta = -dragAmount / size.height.toFloat()
                    onValueChange((value + delta).coerceIn(0.05f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value)
                .background(Color.White.copy(alpha = 0.90f))
        )
        Icon(
            icon,
            contentDescription = null,
            tint = if (value > 0.25f) Color.Black else Color.White,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(24.dp)
        )
    }
}

private fun toggleFlashlight(context: Context, state: Boolean) {
    try {
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = camManager.cameraIdList.firstOrNull() ?: return
        camManager.setTorchMode(cameraId, state)
    } catch (_: Exception) {
    }
}
