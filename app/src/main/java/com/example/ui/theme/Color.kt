package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// NeuroSense Brand Palette
val BrandPurpleStart = Color(0xFF6A0DAD)
val BrandPurpleEnd = Color(0xFF8A2BE2)

val ClinicalPurple = Color(0xFF9333EA)
val ClinicalBlue = Color(0xFF3B82F6)
val ClinicalCyan = Color(0xFF06B6D4)

val AuthIndigoStart = Color(0xFF4F46E5)
val AuthIndigoEnd = Color(0xFF6366F1)

val QuizAmberStart = Color(0xFFF59E0B)
val QuizAmberEnd = Color(0xFFFBBF24)

val SuccessGreenStart = Color(0xFF22C55E)
val SuccessTealEnd = Color(0xFF17A2B8)

// Surfaces & Text
val MedicalBg = Color(0xFFF0F4F8)
val MedicalBgAlt = Color(0xFFF0F7FF)
val CardWhite = Color(0xFFFFFFFF)
val Slate900 = Color(0xFF0F172A)
val Slate700 = Color(0xFF334155)
val Slate500 = Color(0xFF64748B)
val Slate300 = Color(0xFFCBD5E1)
val Slate200 = Color(0xFFE2E8F0)
val Slate100 = Color(0xFFF1F5F9)

// Status Semantics
val HealthyBg = Color(0xFFDCFCE7)
val HealthyGreen = Color(0xFF22C55E)
val HealthyText = Color(0xFF15803D)
val HealthyBorder = Color(0xFF86EFAC)

val ModerateBg = Color(0xFFFEF08A)
val ModerateText = Color(0xFFA16207)
val ModerateBorder = Color(0xFFFDE047)

val HighRiskBg = Color(0xFFFEE2E2)
val HighRiskText = Color(0xFFB91C1C)
val HighRiskBorder = Color(0xFFFCA5A5)
val HighRiskRed = Color(0xFFEF4444)

// Stage Chart Colors (0 to 5)
val Stage0Green = Color(0xFF4CAF50)
val Stage1LightGreen = Color(0xFF8BC34A)
val Stage2Yellow = Color(0xFFF59E0B)
val Stage3Orange = Color(0xFFFF9800)
val Stage4DeepOrange = Color(0xFFFF5722)
val Stage5Red = Color(0xFFF44336)

// Gradients
val PrimaryBrandGradient = Brush.linearGradient(
    colors = listOf(BrandPurpleStart, BrandPurpleEnd)
)

val ClinicalTechGradient = Brush.linearGradient(
    colors = listOf(ClinicalPurple, ClinicalBlue, ClinicalCyan)
)

val AuthIndigoGradient = Brush.linearGradient(
    colors = listOf(AuthIndigoStart, AuthIndigoEnd)
)

val QuizAmberGradient = Brush.linearGradient(
    colors = listOf(QuizAmberStart, QuizAmberEnd)
)

val SubmitGreenTealGradient = Brush.linearGradient(
    colors = listOf(SuccessGreenStart, SuccessTealEnd)
)

val StarryCelebrationGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF0F0A1F), Color(0xFF1E1342), Color(0xFF121829))
)
