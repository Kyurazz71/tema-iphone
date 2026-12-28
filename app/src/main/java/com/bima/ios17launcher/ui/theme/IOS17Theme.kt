package com.bima.ios17launcher.ui.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.R
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_medium, FontWeight.Medium),
    Font(R.font.sf_pro_display_bold, FontWeight.Bold)
)

val SFProText = FontFamily(
    Font(R.font.sf_pro_text_regular, FontWeight.Normal),
    Font(R.font.sf_pro_text_semibold, FontWeight.SemiBold)
)

// Apple iOS 17 Official System Colors
val IOSBlue = Color(0xFF007AFF)
val IOSGreen = Color(0xFF34C759)
val IOSRed = Color(0xFFFF3B30)
val IOSOrange = Color(0xFFFF9500)
val IOSYellow = Color(0xFFFFCC00)
val IOSTeal = Color(0xFF5AC8FA)
val IOSIndigo = Color(0xFF5856D6)
val IOSPink = Color(0xFFFF2D55)
val IOSGlassLight = Color(0x38FFFFFF)
val IOSGlassDark = Color(0x521C1C1E)
val IOSControlCenterTile = Color(0x4D1E1E22)

/**
 * True mathematical Apple iOS Superellipse (Continuous Squircle, n ≈ 4.6)
 * Gives icons and widgets the exact organic curvature of iOS 17 rather than standard Android rounded rects.
 */
fun IOSSquircleShape(exponent: Double = 4.6): Shape = GenericShape { size: Size, _: LayoutDirection ->
    val path = Path()
    val rx = size.width / 2f
    val ry = size.height / 2f
    val steps = 120
    val p = 2.0 / exponent

    for (i in 0..steps) {
        val theta = (2.0 * Math.PI * i) / steps
        val cosT = kotlin.math.cos(theta)
        val sinT = kotlin.math.sin(theta)
        val x = rx + rx * sign(cosT).toFloat() * abs(cosT).pow(p).toFloat()
        val y = ry + ry * sign(sinT).toFloat() * abs(sinT).pow(p).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    addPath(path)
}

val IOS17Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = SFProDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        letterSpacing = (-1.0).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SFProDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = SFProText,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = SFProText,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    labelSmall = TextStyle(
        fontFamily = SFProText,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        letterSpacing = (-0.1).sp
    )
)

@Composable
fun IOS17LauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = IOSBlue,
            secondary = IOSGreen,
            background = Color.Black,
            surface = IOSGlassDark
        ),
        typography = IOS17Typography,
        content = content
    )
}
