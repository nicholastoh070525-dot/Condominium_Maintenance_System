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
        accent.copy(alpha = 0.22f)
    } else {
        accent.copy(alpha = 0.13f)
    }

@Composable
fun accentContent(accent: Color): Color =
    if (isDarkColorScheme()) {
        lerp(accent, Color.White, 0.32f)
    } else {
        lerp(accent, Color.Black, 0.14f)
    }
