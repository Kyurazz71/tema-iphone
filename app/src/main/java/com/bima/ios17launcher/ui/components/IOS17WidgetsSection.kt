package com.bima.ios17launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.model.ActiveWidget
import com.bima.ios17launcher.model.IOSWidgetType
import com.bima.ios17launcher.model.LiveActivityPayload
import com.bima.ios17launcher.service.IOSNotificationListenerService
import com.bima.ios17launcher.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IOS17WidgetsGrid(
    widgets: List<ActiveWidget>,
    liveActivity: LiveActivityPayload,
    batteryLevel: Int,
    isCharging: Boolean,
    isJiggleMode: Boolean,
    onRemoveWidget: (String) -> Unit,
    onLaunchPackage: (String) -> Unit
) {
    if (widgets.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val mediumWidgets = widgets.filter { it.type.spanCols == 4 }
        val smallWidgets = widgets.filter { it.type.spanCols == 2 }

        mediumWidgets.forEach { widget ->
            WidgetWrapper(
                widget = widget,
                isJiggleMode = isJiggleMode,
                onRemove = { onRemoveWidget(widget.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                when (widget.type) {
                    IOSWidgetType.SMART_STACK -> SmartStackWidget(liveActivity, batteryLevel, onLaunchPackage)
                    IOSWidgetType.LIVE_DELIVERY -> LiveDeliveryRideWidget(liveActivity, onLaunchPackage)
                    IOSWidgetType.MUSIC_PLAYER -> InteractiveMusicWidget(liveActivity)
                    else -> SmartStackWidget(liveActivity, batteryLevel, onLaunchPackage)
                }
            }
        }

        smallWidgets.chunked(2).forEach { rowPair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowPair.forEach { widget ->
                    WidgetWrapper(
                        widget = widget,
                        isJiggleMode = isJiggleMode,
                        onRemove = { onRemoveWidget(widget.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp)
                    ) {
                        when (widget.type) {
                            IOSWidgetType.WEATHER_SMALL -> WeatherSmallWidget()
                            IOSWidgetType.BATTERIES_SMALL -> BatteriesSmallWidget(batteryLevel, isCharging)
                            IOSWidgetType.CALENDAR_SMALL -> CalendarSmallWidget()
                            IOSWidgetType.CLOCK_ANALOG -> AnalogClockSmallWidget()
                            IOSWidgetType.FITNESS_RINGS -> ActivityRingsSmallWidget()
                            else -> WeatherSmallWidget()
                        }
                    }
                }
                if (rowPair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WidgetWrapper(
    widget: ActiveWidget,
    isJiggleMode: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(IOSSquircleShape(4.4))
        ) {
            content()
        }
        if (isJiggleMode) {
            Box(
                modifier = Modifier
                    .offset(x = (-6).dp, y = (-6).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E5EA))
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Remove Widget", tint = Color.Black, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmartStackWidget(
    liveActivity: LiveActivityPayload,
    batteryLevel: Int,
    onLaunchPackage: (String) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> LiveDeliveryRideWidget(liveActivity, onLaunchPackage)
                1 -> InteractiveMusicWidget(liveActivity)
                2 -> WeatherWideCard()
            }
        }
        // Apple Smart Stack vertical dots indicator on right edge
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(3) { idx ->
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == idx) 6.dp else 4.5.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == idx) Color.White else Color.White.copy(0.4f))
                )
            }
        }
    }
}

@Composable
fun LiveDeliveryRideWidget(
    liveActivity: LiveActivityPayload,
    onLaunchPackage: (String) -> Unit
) {
    val ride = liveActivity as? LiveActivityPayload.RideOrDelivery
    val nav = liveActivity as? LiveActivityPayload.NavigationActive

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1C1C1E).copy(0.92f), Color(0xFF2C2C2E).copy(0.88f))
                )
            )
            .clickable {
                when {
                    ride != null -> onLaunchPackage(ride.packageName)
                    nav != null -> onLaunchPackage(nav.packageName)
                }
            }
            .padding(16.dp)
    ) {
        when {
            ride != null -> {
                val brandCol = Color(ride.accentColorHex)
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(brandCol),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.LocalShipping, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(ride.serviceName, color = brandCol, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Text(ride.etaOrProgress, color = IOSGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Column {
                        Text(ride.statusTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                        Text(ride.subtitle, color = Color.White.copy(0.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    LinearProgressIndicator(
                        progress = { ride.progressFraction },
                        color = brandCol,
                        trackColor = Color.White.copy(0.18f),
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                    )
                }
            }
            nav != null -> {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Navigation, null, tint = IOSBlue, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(nav.appName, color = IOSTeal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Text(nav.instruction, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 2)
                    Text("Distance: ${nav.distance}", color = Color.White.copy(0.75f), fontSize = 13.sp)
                }
            }
            else -> {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Live Activities", color = IOSTeal, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickPillChip("Grab", Color(0xFF00B14F)) { onLaunchPackage("com.grabtaxi.passenger") }
                            QuickPillChip("Shopee", Color(0xFFEE4D2D)) { onLaunchPackage("com.shopee.id") }
                            QuickPillChip("Maps", IOSBlue) { onLaunchPackage("com.google.android.apps.maps") }
                        }
                    }
                    Text(
                        "Grab, Gojek, Shopee & Google Maps otomatis muncul live di sini & Dynamic Island saat aktif.",
                        color = Color.White.copy(0.85f),
                        fontSize = 13.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPillChip(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(0.25f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(label, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun InteractiveMusicWidget(liveActivity: LiveActivityPayload) {
    val music = liveActivity as? LiveActivityPayload.MusicPlaying
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFA243C), Color(0xFF9E1932))
                )
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = music?.title ?: "Not Playing",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = music?.artist ?: "Spotify • YouTube Music • Apple Music",
                        color = Color.White.copy(0.8f),
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("PREV") }) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("PLAY_PAUSE") }) {
                    Icon(
                        if (music?.isPlaying == true) Icons.Rounded.PauseCircleFilled else Icons.Rounded.PlayCircleFilled,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
                IconButton(onClick = { IOSNotificationListenerService.sendMediaAction("NEXT") }) {
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
fun WeatherWideCard() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E62B5), Color(0xFF539BE6))))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("My Location", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("29°", color = Color.White, fontWeight = FontWeight.Light, fontSize = 36.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Icon(Icons.Rounded.WbSunny, null, tint = IOSYellow, modifier = Modifier.size(26.dp))
                    Text("Partly Cloudy", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("H:32° L:24°", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("09" to "29°", "12" to "32°", "15" to "31°", "18" to "28°", "21" to "26°").forEach { (hr, tmp) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(hr, color = Color.White.copy(0.8f), fontSize = 11.sp)
                        Icon(Icons.Rounded.WbSunny, null, tint = IOSYellow, modifier = Modifier.size(14.dp))
                        Text(tmp, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherSmallWidget() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2167BA), Color(0xFF5DA4EB))))
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Galaxy S23", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("29°", color = Color.White, fontWeight = FontWeight.Normal, fontSize = 38.sp)
            }
            Column {
                Icon(Icons.Rounded.WbSunny, null, tint = IOSYellow, modifier = Modifier.size(20.dp))
                Text("Mostly Sunny", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("H:32°  L:24°", color = Color.White.copy(0.85f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun BatteriesSmallWidget(batteryLevel: Int, isCharging: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E).copy(0.90f))
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(Color.White.copy(0.18f), -90f, 360f, false, style = Stroke(7.dp.toPx()))
                        drawArc(
                            if (isCharging) IOSGreen else if (batteryLevel <= 20) IOSRed else IOSGreen,
                            -90f,
                            360f * (batteryLevel / 100f),
                            false,
                            style = Stroke(7.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Icon(Icons.Rounded.Smartphone, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("$batteryLevel%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Text(if (isCharging) "Charging" else "Galaxy S23", color = Color.White.copy(0.65f), fontSize = 11.sp)
                }
            }
            Text("iOS 17 Battery Ring", color = Color.White.copy(0.55f), fontSize = 11.sp)
        }
    }
}

@Composable
fun CalendarSmallWidget() {
    val dayName = remember { SimpleDateFormat("EEEE", Locale.ENGLISH).format(Date()).uppercase() }
    val dayNum = remember { SimpleDateFormat("d", Locale.ENGLISH).format(Date()) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(dayName, color = IOSRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(dayNum, color = Color.Black, fontWeight = FontWeight.Light, fontSize = 36.sp)
            }
            Text("No more events today", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun AnalogClockSmallWidget() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            drawCircle(Color.White, radius = radius)
            val cal = Calendar.getInstance()
            val sec = cal.get(Calendar.SECOND)
            val min = cal.get(Calendar.MINUTE)
            val hr = cal.get(Calendar.HOUR)

            val hrAngle = Math.toRadians(((hr + min / 60f) * 30f - 90f).toDouble())
            val minAngle = Math.toRadians((min * 6f - 90f).toDouble())
            val secAngle = Math.toRadians((sec * 6f - 90f).toDouble())

            drawLine(
                Color.Black,
                center,
                Offset(center.x + (radius * 0.5f * cos(hrAngle)).toFloat(), center.y + (radius * 0.5f * sin(hrAngle)).toFloat()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                Color.Black,
                center,
                Offset(center.x + (radius * 0.75f * cos(minAngle)).toFloat(), center.y + (radius * 0.75f * sin(minAngle)).toFloat()),
                strokeWidth = 2.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                IOSOrange,
                center,
                Offset(center.x + (radius * 0.82f * cos(secAngle)).toFloat(), center.y + (radius * 0.82f * sin(secAngle)).toFloat()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ActivityRingsSmallWidget() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111113))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(104.dp)) {
            val stroke = 10.dp.toPx()
            drawArc(IOSPink.copy(0.22f), -90f, 360f, false, style = Stroke(stroke))
            drawArc(IOSPink, -90f, 275f, false, style = Stroke(stroke, cap = StrokeCap.Round))

            val inset1 = stroke + 4.dp.toPx()
            drawArc(IOSGreen.copy(0.22f), -90f, 360f, false, topLeft = Offset(inset1, inset1), size = size.copy(size.width - inset1*2, size.height - inset1*2), style = Stroke(stroke))
            drawArc(IOSGreen, -90f, 220f, false, topLeft = Offset(inset1, inset1), size = size.copy(size.width - inset1*2, size.height - inset1*2), style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}
