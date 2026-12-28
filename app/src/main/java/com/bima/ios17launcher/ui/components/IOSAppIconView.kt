package com.bima.ios17launcher.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bima.ios17launcher.model.AppItem
import com.bima.ios17launcher.model.HomeFolder
import com.bima.ios17launcher.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IOSAppIconView(
    app: AppItem,
    iconSize: Dp = 60.dp,
    showLabel: Boolean = true,
    isJiggleMode: Boolean = false,
    onLaunch: (AppItem) -> Unit,
    onEnterJiggleMode: () -> Unit,
    onUninstall: (String) -> Unit,
    onAppInfo: (String) -> Unit
) {
    var showContextMenu by remember { mutableStateOf(false) }

    // Authentic iOS 17 Jiggle Mode Wiggle Physics (±1.6 degrees)
    val infiniteTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by infiniteTransition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 135, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggle_rot"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(iconSize + 14.dp)
            .rotate(if (isJiggleMode) jiggleAngle else 0f)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .shadow(elevation = 4.dp, shape = IOSSquircleShape(4.6), clip = false)
                    .clip(IOSSquircleShape(4.6))
                    .background(Color.White)
                    .combinedClickable(
                        onClick = { onLaunch(app) },
                        onLongClick = { showContextMenu = true }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (app.iosCustomIconRes != null) {
                    Image(
                        painter = painterResource(id = app.iosCustomIconRes),
                        contentDescription = app.iosMappedLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = app.icon,
                        contentDescription = app.iosMappedLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // iOS Red Notification Badge (top-right)
            if (app.notificationCount > 0 && !isJiggleMode) {
                Box(
                    modifier = Modifier
                        .offset(x = 5.dp, y = (-5).dp)
                        .defaultMinSize(minWidth = 21.dp, minHeight = 21.dp)
                        .clip(CircleShape)
                        .background(IOSRed)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (app.notificationCount > 99) "99+" else "${app.notificationCount}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Jiggle Mode Minus (-) Remove Badge (top-left)
            if (isJiggleMode && !app.isSystemApp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-5).dp, y = (-5).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E5EA))
                        .clickable { onUninstall(app.packageName) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Remove, null, tint = Color.Black, modifier = Modifier.size(15.dp))
                }
            }

            // iOS 17 Glass Context Menu on Long Press
            DropdownMenu(
                expanded = showContextMenu,
                onDismissRequest = { showContextMenu = false },
                modifier = Modifier
                    .background(Color(0xE6252528), RoundedCornerShape(16.dp))
            ) {
                DropdownMenuItem(
                    text = { Text("Edit Home Screen", color = Color.White, fontSize = 14.sp) },
                    trailingIcon = { Icon(Icons.Rounded.Edit, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                    onClick = {
                        showContextMenu = false
                        onEnterJiggleMode()
                    }
                )
                DropdownMenuItem(
                    text = { Text("App Info", color = Color.White, fontSize = 14.sp) },
                    trailingIcon = { Icon(Icons.Rounded.Info, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                    onClick = {
                        showContextMenu = false
                        onAppInfo(app.packageName)
                    }
                )
                if (!app.isSystemApp) {
                    DropdownMenuItem(
                        text = { Text("Remove App", color = IOSRed, fontSize = 14.sp) },
                        trailingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = IOSRed, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            showContextMenu = false
                            onUninstall(app.packageName)
                        }
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.iosMappedLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = SFProText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    color = Color.White,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 3f
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun IOSFolderIconView(
    folder: HomeFolder,
    iconSize: Dp = 60.dp,
    onOpenFolder: (HomeFolder) -> Unit
) {
    val totalNotifs = folder.apps.sumOf { it.notificationCount }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(iconSize + 14.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(IOSSquircleShape(4.6))
                    .background(Color.White.copy(alpha = 0.28f))
                    .clickable { onOpenFolder(folder) }
                    .padding(6.dp)
            ) {
                // 3x3 Mini App Grid inside Folder Preview (authentic iOS 17)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    folder.apps.take(9).chunked(3).forEach { rowApps ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            rowApps.forEach { miniApp ->
                                Box(
                                    modifier = Modifier
                                        .size(13.5.dp)
                                        .clip(IOSSquircleShape(4.5))
                                ) {
                                    if (miniApp.iosCustomIconRes != null) {
                                        Image(
                                            painter = painterResource(id = miniApp.iosCustomIconRes),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        AsyncImage(
                                            model = miniApp.icon,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (totalNotifs > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 5.dp, y = (-5).dp)
                        .defaultMinSize(minWidth = 21.dp, minHeight = 21.dp)
                        .clip(CircleShape)
                        .background(IOSRed)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (totalNotifs > 99) "99+" else "$totalNotifs",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = folder.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = SFProText,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = Color.White,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.55f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 3f
                )
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
