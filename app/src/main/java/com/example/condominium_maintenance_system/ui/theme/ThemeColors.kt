package com.example.condominium_maintenance_system.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp

@Composable
fun isDarkColorScheme(): Boolean =
    MaterialTheme.colorScheme.background.luminance() < 0.35f

@Composable
fun accentContainer(accent: Color): Color =
    if (isDarkColorScheme()) {
        lerp(accent, MaterialTheme.colorScheme.surface, 0.80f)
    } else {
        lerp(accent, MaterialTheme.colorScheme.surface, 0.88f)
    }

@Composable
fun accentContent(accent: Color): Color =
    if (isDarkColorScheme()) {
        lerp(accent, MaterialTheme.colorScheme.onSurface, 0.58f)
    } else {
        lerp(accent, MaterialTheme.colorScheme.onSurface, 0.42f)
    }

@Composable
fun accentBorder(accent: Color): Color =
    if (isDarkColorScheme()) {
        lerp(accent, MaterialTheme.colorScheme.surface, 0.42f)
    } else {
        lerp(accent, MaterialTheme.colorScheme.surface, 0.58f)
    }
