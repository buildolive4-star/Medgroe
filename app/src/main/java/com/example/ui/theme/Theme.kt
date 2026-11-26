package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MediCareLightColorScheme = lightColorScheme(
    primary = MediTeal,
    onPrimary = Color.White,
    primaryContainer = MediTealSoft,
    onPrimaryContainer = MediTealDark,
    secondary = MediAqua,
    onSecondary = Color.White,
    secondaryContainer = MediTealContainer,
    onSecondaryContainer = MediTealDeep,
    tertiary = MediInfo,
    onTertiary = Color.White,
    tertiaryContainer = MediInfoBg,
    onTertiaryContainer = MediNavy,
    background = MediBackground,
    onBackground = MediNavy,
    surface = MediSurface,
    onSurface = MediNavy,
    surfaceVariant = MediSurfaceVariant,
    onSurfaceVariant = MediMuted,
    outline = MediBorder,
    outlineVariant = Color(0xFFEDF2F7),
    error = MediDanger,
    onError = Color.White,
    errorContainer = MediDangerBg,
    onErrorContainer = MediDanger
)

private val MediCareDarkColorScheme = darkColorScheme(
    primary = MediAqua,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = MediTealContainer,
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = MediTealContainer,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF082F49),
    background = MediDarkBackground,
    onBackground = MediDarkText,
    surface = MediDarkSurface,
    onSurface = MediDarkText,
    surfaceVariant = MediDarkSurfaceVariant,
    onSurfaceVariant = MediDarkMuted,
    outline = MediDarkBorder,
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val MediCareShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MediCareTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MediCareDarkColorScheme else MediCareLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MediCareTypography,
        shapes = MediCareShapes,
        content = content
    )
}
