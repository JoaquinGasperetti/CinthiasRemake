package com.hkemtrentainment.cinthiasquestr.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val QuestColors = darkColorScheme(
    primary = Color(0xFFFFCA62),
    onPrimary = Color(0xFF302000),
    secondary = Color(0xFF79DDE5),
    onSecondary = Color(0xFF00383D),
    tertiary = Color(0xFFFFA6CD),
    onTertiary = Color(0xFF4D1231),
    background = Color(0xFF19182D),
    onBackground = Color(0xFFFFF3DA),
    surface = Color(0xFF25213B),
    onSurface = Color(0xFFFFF3DA),
    surfaceVariant = Color(0xFF39345A),
    onSurfaceVariant = Color(0xFFE3DDF5),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4E0C08)
)

@Composable
fun CinthiasQuestTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = QuestColors, typography = Typography, content = content)
}
