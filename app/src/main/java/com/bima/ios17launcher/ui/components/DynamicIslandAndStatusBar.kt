package com.bima.ios17launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.model.LiveActivityPayload
import com.bima.ios17launcher.model.S23CalibrationConfig
import com.bima.ios17launcher.service.IOSNotificationListenerService
import com.bima.ios17launcher.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IOS17TopBarWithDynamicIsland(
    calibration: S23CalibrationConfig,
    liveActivity: LiveActivityPayload,
    batteryLevel: Int,
    isCharging: Boolean,
    onOpenControlCenter: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onLaunchPackage: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (true) {
            currentTime = fmt.format(Date())
            delay(1000L)
        }
    }

    val effectivePayload = remember(liveActivity, isCharging, batteryLevel) {
        if (liveActivity is LiveActivityPayload.Idle && isCharging) {
            LiveActivityPayload.Charging(batteryLevel, isSuperFast = true)
        } else {
            liveActivity
        }
    }

    val targetWidth by animateDpAsState(
        targetValue = when {
            expanded -> 352.dp
            effectivePayload is LiveActivityPayload.MusicPlaying -> 208.dp
            effectivePayload is LiveActivityPayload.NavigationActive -> 228.dp
            effectivePayload is LiveActivityPayload.RideOrDelivery -> 236.dp
            effectivePayload is LiveActivityPayload.Charging -> 196.dp
            effectivePayload is LiveActivityPayload.IncomingNotification -> 244.dp
            else -> calibration.dynamicIslandBaseWidth.dp
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "di_width"
    )

    val targetHeight by animateDpAsState(
        targetValue = when {
            expanded && effectivePayload is LiveActivityPayload.MusicPlaying -> 158.dp
            expanded && effectivePayload is LiveActivityPayload.RideOrDelivery -> 134.dp
            expanded -> 112.dp
            else -> calibration.dynamicIslandBaseHeight.dp
        },
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "di_height"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .height(if (expanded) 174.dp else 46.dp)
    ) {
        // Left & Right Status Bar Split (Touch left for Notifications, right for Control Center)
        if (calibration.showIosStatusBar && !expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Zone -> Swipe/Tap for Notification Center
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOpenNotificationCenter() },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = currentTime,
                        color = Color.White,
                        fontFamily = SFProText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.width(126.dp))

                // Right Zone -> Swipe/Tap for Control Center
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOpenControlCenter() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Signal",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = "Wi-Fi",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    IOSBatteryPill(level = batteryLevel, isCharging = isCharging)
                }
            }
        }

        // Dynamic Island Capsule (Positioned right over Samsung S23 Basic Center Camera Punch-Hole)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(
                    x = calibration.dynamicIslandOffsetX.dp,
                    y = calibration.dynamicIslandOffsetY.dp
                )
                .width(targetWidth)
                .height(targetHeight)
                .clip(RoundedCornerShape(if (expanded) 38.dp else 50.dp))
                .background(Color.Black)
                .combinedClickable(
                    onClick = {
                        if (effectivePayload !is LiveActivityPayload.Idle) {
                            expanded = !expanded
                        }
                    },
                    onLongClick = {
                        expanded = !expanded
                    }
                )
                .padding(horizontal = if (expanded) 18.dp else 12.dp, vertical = if (expanded) 14.dp else 4.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = Pair(effectivePayload, expanded),
                label = "di_content"
            ) { (payload, isExp) ->
                when (payload) {
                    is LiveActivityPayload.Idle -> {
                        if (isExp) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text("Dynamic Island • S23 Calibrated", color = Color.White.copy(0.8f), fontSize = 13.sp)
                            }
                        } else {
                            Spacer(modifier = Modifier.fillMaxSize())
                        }
                    }

                    is LiveActivityPayload.MusicPlaying -> {
                        if (isExp) {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(IOSPink),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (payload.albumArt != null) {
                                            Image(
                                                bitmap = payload.albumArt.asImageBitmap(),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(Icons.Rounded.MusicNote, null, tint = Color.White)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = payload.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${payload.artist} • ${payload.appName}",
                                            color = Color.White.copy(0.68f),
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    EqualizerBars(isPlaying = payload.isPlaying, color = IOSPink)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("PREV") }) {
                                        Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(30.dp))
                                    }
                                    IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("PLAY_PAUSE") }) {
                                        Icon(
                                            if (payload.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            null,
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                    IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("NEXT") }) {
                                        Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(30.dp))
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(IOSPink),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (payload.albumArt != null) {
                                        Image(
                                            bitmap = payload.albumArt.asImageBitmap(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                                EqualizerBars(isPlaying = payload.isPlaying, color = IOSPink)
                            }
                        }
                    }

                    is LiveActivityPayload.NavigationActive -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Navigation, null, tint = IOSBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = payload.distance,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = payload.appName,
                                color = IOSTeal,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    is LiveActivityPayload.RideOrDelivery -> {
                        val brandColor = Color(payload.accentColorHex)
                        if (isExp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { onLaunchPackage(payload.packageName) },
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(brandColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                if (payload.serviceName == "Shopee" || payload.serviceName == "Tokopedia")
                                                    Icons.Rounded.LocalShipping else Icons.Rounded.TwoWheeler,
                                                null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(payload.serviceName, color = brandColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text(payload.statusTitle, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                                        }
                                    }
                                    Text(payload.etaOrProgress, color = IOSGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                LinearProgressIndicator(
                                    progress = { payload.progressFraction },
                                    color = brandColor,
                                    trackColor = Color.White.copy(0.2f),
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                                )
                                Text(payload.subtitle, color = Color.White.copy(0.75f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (payload.serviceName == "Shopee" || payload.serviceName == "Tokopedia")
                                            Icons.Rounded.LocalShipping else Icons.Rounded.TwoWheeler,
                                        null,
                                        tint = brandColor,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(payload.serviceName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text(payload.etaOrProgress, color = brandColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    is LiveActivityPayload.Charging -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Charging", color = Color.White.copy(0.85f), fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${payload.level}%", color = IOSGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Icon(Icons.Rounded.Bolt, null, tint = IOSGreen, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    is LiveActivityPayload.IncomingNotification -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, null, tint = IOSOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${payload.appName}: ${payload.title}",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EqualizerBars(isPlaying: Boolean, color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "eq")
    val bar1 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = if (isPlaying) 1f else 0.25f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = if (isPlaying) 0.3f else 0.25f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = if (isPlaying) 0.95f else 0.25f,
        animationSpec = infiniteRepeatable(tween(510), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(16.dp)
    ) {
        listOf(bar1, bar2, bar3, bar2).forEach { ratio ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((16 * ratio).dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun IOSBatteryPill(level: Int, isCharging: Boolean) {
    val fillColor = when {
        isCharging -> IOSGreen
        level <= 20 -> IOSRed
        else -> Color.White
    }
    Box(
        modifier = Modifier
            .width(26.dp)
            .height(13.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.32f))
            .padding(1.5.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(level / 100f)
                .clip(RoundedCornerShape(2.5.dp))
                .background(fillColor)
        )
        Text(
            text = "$level",
            color = if (level > 55 && !isCharging) Color.Black else Color.White,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
