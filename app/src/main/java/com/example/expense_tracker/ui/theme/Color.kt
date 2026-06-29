package com.example.expense_tracker.ui.theme

import androidx.compose.ui.graphics.Color

// --- Brand palette ---------------------------------------------------------
val Violet = Color(0xFF6C5CE7)
val VioletLight = Color(0xFFB9AEFF)
val VioletDark = Color(0xFF3A2E8C)
val Teal = Color(0xFF00B894)
val TealLight = Color(0xFF6FE0C6)
val Coral = Color(0xFFFF7A8A)

// Dark-scheme surfaces
val DarkBackground = Color(0xFF120F1C)
val DarkSurface = Color(0xFF1C1830)

// Vertical gradient stops (top → middle → bottom)
val GradientDarkTop = Color(0xFF2A1F47)
val GradientDarkMid = Color(0xFF15121F)
val GradientDarkBottom = Color(0xFF14282A)

val GradientLightTop = Color(0xFFEDE7FF)
val GradientLightMid = Color(0xFFF9F6FF)
val GradientLightBottom = Color(0xFFE6FBF5)

// --- Chart palette ---------------------------------------------------------
// Extra hues so adjacent donut slices stay distinct, plus brighter variants for
// dark mode where the deep brand colors would otherwise read as muddy.
val CoralLight = Color(0xFFFFB0BB)
val Amber = Color(0xFFF6A609)
val AmberLight = Color(0xFFFFCF66)
val Sky = Color(0xFF2E9BFF)
val SkyLight = Color(0xFF7FC4FF)

/** Saturated palette for light surfaces. */
val LightChartColors = listOf(Violet, Teal, Coral, Amber, Sky)

/** Lighter palette for dark surfaces, so slices/bars stay legible on the dark gradient. */
val DarkChartColors = listOf(VioletLight, TealLight, CoralLight, AmberLight, SkyLight)
