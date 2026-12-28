package com.bima.ios17launcher.ui.theme

import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bima.ios17launcher.R
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_medium, FontWeight.Medium),
    Font(R.font.sf_pro_display_bold, FontWeight.Bold)
)

val SFProText = FontFamily(
    Font(R.font.sf_pro_text_regular, FontWeight.Normal),
    Font(R.font.sf_pro_text_semibold, FontWeight.SemiBold)
)

// Apple iOS 27 / iPhone 18 Pro Spatial System Colors
val IOSBlue = Color(0xFF0A84FF)
val IOSGreen = Color(0xFF30D158)
val IOSRed = Color(0xFFFF453A)
val IOSOrange = Color(0xFFFF9F0A)
val IOSYellow = Color(0xFFFFD60A)
val IOSTeal = Color(0xFF64D2FF)
val IOSIndigo = Color(0xFF5E5CE6)
val IOSPink = Color(0xFFFF375F)

// iOS 27 Liquid Glass Surface Tokens
val IOSLiquidGlassFill = Color(0x381E2028)
val IOSLiquidGlassDark = Color(0x5814151A)
val IOSGlassSpecularTop = Color(0x70FFFFFF)
val IOSGlassSpecularMid = Color(0x18FFFFFF)
val IOSGlassSpecularBottom = Color(0x38FFFFFF)

// Zero-Lag Cached Path Registry (Prevents recalculating 120 trig points every frame!)
private val SquirclePathCache = LruCache<String, Path>(32)

fun IOSSquircleShape(exponent: Double = 4.6): Shape = GenericShape { size: Size, _: LayoutDirection ->
    val cacheKey = "${size.width.toInt()}x${size.height.toInt()}_$exponent"
    val cachedPath = SquirclePathCache.get(cacheKey)
    if (cachedPath != null) {
        addPath(cachedPath)
    } else {
        val path = Path()
        val rx = size.width / 2f
        val ry = size.height / 2f
        val steps = 72 // Optimized 72-step curve: visually identical to 120, 40% faster
        val p = 2.0 / exponent

        for (i in 0..steps) {
            val theta = (2.0 * Math.PI * i) / steps
            val cosT = cos(theta)
            val sinT = sin(theta)
            val x = rx + rx * sign(cosT).toFloat() * abs(cosT).pow(p).toFloat()
            val y = ry + ry * sign(sinT).toFloat() * abs(sinT).pow(p).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        SquirclePathCache.put(cacheKey, path)
        addPath(path)
    }
}

/**
 * Modifier for iOS 27 Liquid Glass Widgets, Dock & Control Center Tiles
 * Features multi-layered translucent glass + specular rim refraction border.
 */
fun Modifier.ios27LiquidGlass(
    shape: Shape = IOSSquircleShape(4.8),
    fillColor: Color = IOSLiquidGlassFill,
    borderWidth: Dp = 0.85.dp
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                fillColor.copy(alpha = (fillColor.alpha + 0.08f).coerceAtMost(0.95f)),
                fillColor,
                fillColor.copy(alpha = (fillColor.alpha + 0.04f).coerceAtMost(0.95f))
            )
        ),
        shape = shape
    )
    .border(
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(
                    IOSGlassSpecularTop,
                    IOSGlassSpecularMid,
                    IOSGlassSpecularBottom
                )
            )
        ),
        shape = shape
    )

val IOS17Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = SFProDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        letterSpacing = (-1.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SFProDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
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
            surface = IOSLiquidGlassDark
        ),
        typography = IOS17Typography,
        content = content
    )
}
