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

// Bespoke Executive Clinical Sapphire-Emerald Theme for Doctor Panel
private val DoctorClinicalLightScheme = lightColorScheme(
    primary = DocSapphireMid,
    onPrimary = Color.White,
    primaryContainer = DocSurfaceTint,
    onPrimaryContainer = DocSapphireDeep,
    secondary = DocEmeraldHero,
    onSecondary = Color.White,
    secondaryContainer = MediTealSoft,
    onSecondaryContainer = MediTealDeep,
    tertiary = DocIndigoAccent,
    onTertiary = Color.White,
    tertiaryContainer = DocIndigoSoft,
    onTertiaryContainer = DocSapphireDeep,
    background = DocCanvasLight,
    onBackground = DocSapphireDeep,
    surface = DocSurfaceCard,
    onSurface = DocSapphireDeep,
    surfaceVariant = DocSurfaceTint,
    onSurfaceVariant = MediMuted,
    outline = Color(0xFFD5E3EC),
    outlineVariant = Color(0xFFE7F0F5),
    error = MediDanger,
    onError = Color.White,
    errorContainer = MediDangerBg,
    onErrorContainer = MediDanger
)

private val DoctorClinicalDarkScheme = darkColorScheme(
    primary = DocMintGlow,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = DocDarkElevated,
    onPrimaryContainer = MediTealContainer,
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF06283D),
    secondaryContainer = Color(0xFF0C3B54),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = DocAmberGold,
    onTertiary = Color(0xFF451A03),
    background = DocDarkCanvas,
    onBackground = MediDarkText,
    surface = DocDarkCard,
    onSurface = MediDarkText,
    surfaceVariant = DocDarkElevated,
    onSurfaceVariant = MediDarkMuted,
    outline = Color(0xFF213A52),
    outlineVariant = Color(0xFF16293D),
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

@Composable
fun DoctorClinicalTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DoctorClinicalDarkScheme else DoctorClinicalLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MediCareTypography,
        shapes = MediCareShapes,
        content = content
    )
}
