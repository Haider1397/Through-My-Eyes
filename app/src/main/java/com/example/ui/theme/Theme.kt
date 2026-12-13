package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val CaveatFamily = FontFamily(
    Font(R.font.caveat, FontWeight.Normal),
    Font(R.font.caveat, FontWeight.Bold)
)

private val ThroughMyEyesColorScheme = lightColorScheme(
    primary = DustyRoseDeep,
    onPrimary = Color.White,
    primaryContainer = DustyRoseAccent.copy(alpha = 0.25f),
    onPrimaryContainer = DarkPlumInk,
    secondary = SchoolSage,
    onSecondary = DarkPlumInk,
    secondaryContainer = SchoolWarmSun.copy(alpha = 0.45f),
    onSecondaryContainer = DarkPlumInk,
    tertiary = ReunionLavender,
    onTertiary = DarkPlumInk,
    background = CreamPaper,
    onBackground = DarkPlumInk,
    surface = CreamPaperLight,
    onSurface = DarkPlumInk,
    surfaceVariant = CreamPaper,
    onSurfaceVariant = MutedPlumInk,
    outline = StitchedThread,
    outlineVariant = WarmGoldStitch
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

fun scaledTypography(textScale: Float = 1f): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlayfairDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (36 * textScale).sp,
        lineHeight = (44 * textScale).sp,
        color = DarkPlumInk
    ),
    headlineMedium = TextStyle(
        fontFamily = PlayfairDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (24 * textScale).sp,
        lineHeight = (30 * textScale).sp,
        color = DarkPlumInk
    ),
    titleLarge = TextStyle(
        fontFamily = PlayfairDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (20 * textScale).sp,
        lineHeight = (26 * textScale).sp,
        color = DarkPlumInk
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (16 * textScale).sp,
        lineHeight = (22 * textScale).sp,
        color = DarkPlumInk
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (15 * textScale).sp,
        lineHeight = (22 * textScale).sp,
        color = DarkPlumInk
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (13.5 * textScale).sp,
        lineHeight = (20 * textScale).sp,
        color = MutedPlumInk
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (14 * textScale).sp,
        lineHeight = (18 * textScale).sp,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = CaveatFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (18 * textScale).sp,
        lineHeight = (22 * textScale).sp,
        color = MutedPlumInk
    )
)

@Composable
fun ThroughMyEyesTheme(
    textScale: Float = 1f,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ThroughMyEyesColorScheme,
        typography = scaledTypography(textScale),
        shapes = AppShapes,
        content = content
    )
}

fun Modifier.stitchedBorder(
    color: Color = StitchedThread,
    cornerRadius: Dp = 18.dp,
    inset: Dp = 6.dp
): Modifier = this.drawBehind {
    val insetPx = inset.toPx()
    val radiusPx = (cornerRadius - inset).coerceAtLeast(4.dp).toPx()
    drawRoundRect(
        color = color.copy(alpha = 0.65f),
        topLeft = androidx.compose.ui.geometry.Offset(insetPx, insetPx),
        size = androidx.compose.ui.geometry.Size(
            (size.width - insetPx * 2f).coerceAtLeast(1f),
            (size.height - insetPx * 2f).coerceAtLeast(1f)
        ),
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
        )
    )
}

@Composable
fun StitchedPaperCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CreamPaperLight,
    stitchColor: Color = StitchedThread,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, stitchColor.copy(alpha = 0.35f))
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.stitchedBorder(color = stitchColor, cornerRadius = cornerRadius)
        ) {
            content()
        }
    }
}
