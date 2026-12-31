package com.hkemtrentainment.cinthiasquestr.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RoyalMatchColors = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    secondary = RoyalGold,
    onSecondary = RoyalCreamInk,
    tertiary = RoyalEmerald,
    onTertiary = Color.White,
    background = RoyalBlueDeep,
    onBackground = Color.White,
    surface = RoyalCream,
    onSurface = RoyalCreamInk,
    surfaceVariant = RoyalCreamWarm,
    onSurfaceVariant = Color(0xFF5D4029),
    error = RoyalCrimson,
    onError = Color.White
)

@Composable
fun CinthiasQuestTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = RoyalMatchColors, typography = Typography, content = content)
}
