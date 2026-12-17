package com.myhome.aidesign.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val WarmWhite = Color(0xFFFAF8F5)
val SoftBeige = Color(0xFFF1EAE0)
val CardCream = Color(0xFFFFFFFF)
val CharcoalBlack = Color(0xFF1A1816)
val WarmGray = Color(0xFF6B635B)
val AntiqueGold = Color(0xFFB88933)
val DeepBronze = Color(0xFF8C631E)
val SoftBorder = Color(0xFFE6DDD1)
val ErrorCrimson = Color(0xFFB3261E)

private val LuxuryColorScheme = lightColorScheme(
    primary = AntiqueGold,
    onPrimary = Color.White,
    primaryContainer = SoftBeige,
    onPrimaryContainer = CharcoalBlack,
    secondary = DeepBronze,
    onSecondary = Color.White,
    background = WarmWhite,
    onBackground = CharcoalBlack,
    surface = CardCream,
    onSurface = CharcoalBlack,
    surfaceVariant = SoftBeige,
    onSurfaceVariant = WarmGray,
    outline = SoftBorder,
    error = ErrorCrimson
)

private val LuxuryTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = CharcoalBlack
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = CharcoalBlack
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = CharcoalBlack
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = CharcoalBlack
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = CharcoalBlack
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = WarmGray
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    )
)

@Composable
fun MyHomeAIDesignTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuxuryColorScheme,
        typography = LuxuryTypography,
        content = content
    )
}