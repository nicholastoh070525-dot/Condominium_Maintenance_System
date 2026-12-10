package com.example.condominium_maintenance_system.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = BluePale,
    onPrimaryContainer = BlueDeep,
    secondary = InkMuted,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAF0F8),
    onSecondaryContainer = Ink,
    tertiary = Purple,
    onTertiary = Color.White,
    tertiaryContainer = PurplePale,
    onTertiaryContainer = Color(0xFF30245B),
    background = Canvas,
    onBackground = Ink,
    surface = SurfaceSoft,
    onSurface = Ink,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkMuted,
    outline = OutlineSoft,
    outlineVariant = OutlineVariantSoft,
    error = DangerStrong,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = DangerOnContainer,
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    inversePrimary = BlueBright,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FBFE),
    surfaceContainer = Color(0xFFF0F4FA),
    surfaceContainerHigh = Color(0xFFEAF0F7),
    surfaceContainerHighest = Color(0xFFE3EBF4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB8FF),
    onPrimary = BlueDeep,
    primaryContainer = Color(0xFF243E75),
    onPrimaryContainer = Color(0xFFE8EEFF),
    secondary = Color(0xFFB8C4D8),
    onSecondary = NightBackground,
    secondaryContainer = Color(0xFF27354B),
    onSecondaryContainer = Color(0xFFE8EEF9),
    tertiary = Color(0xFFC5B9FF),
    onTertiary = Color(0xFF2D2455),
    tertiaryContainer = Color(0xFF443774),
    onTertiaryContainer = Color(0xFFE7DFFF),
    background = NightBackground,
    onBackground = Color(0xFFF3F6FC),
    surface = NightSurface,
    onSurface = Color(0xFFF3F6FC),
    surfaceVariant = NightSurfaceSoft,
    onSurfaceVariant = Color(0xFFC0CADB),
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = Color(0xFFFFB4A8),
    onError = Color(0xFF5C190F),
    errorContainer = NightDangerContainer,
    onErrorContainer = NightDangerOnContainer,
    inverseSurface = Color(0xFFE8EDF5),
    inverseOnSurface = NightBackground,
    inversePrimary = BluePrimary,
    surfaceContainerLowest = Color(0xFF0A111D),
    surfaceContainerLow = NightBackground,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHighest
)

@Composable
fun Condominium_Maintenance_SystemTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CondoTypography,
        content = content
    )
}

@Composable
fun condoCardBorderColor(strong: Boolean = false): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    return when {
        !isLightTheme -> MaterialTheme.colorScheme.outline
        strong -> CardOutlineStrong
        else -> CardOutline
    }
}
