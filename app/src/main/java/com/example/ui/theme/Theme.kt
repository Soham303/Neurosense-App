package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeuroSenseColorScheme = lightColorScheme(
    primary = BrandPurpleStart,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E8FF),
    onPrimaryContainer = BrandPurpleStart,
    secondary = ClinicalBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1D4ED8),
    tertiary = ClinicalCyan,
    onTertiary = Color.White,
    background = MedicalBg,
    onBackground = Slate900,
    surface = CardWhite,
    onSurface = Slate900,
    surfaceVariant = MedicalBgAlt,
    onSurfaceVariant = Slate700,
    error = HighRiskText,
    onError = Color.White,
    errorContainer = HighRiskBg,
    onErrorContainer = HighRiskText,
    outline = Slate300
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeuroSenseColorScheme,
        typography = Typography,
        content = content
    )
}
