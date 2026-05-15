package com.gymtracker.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Paleta de colores ──────────────────────────────────────────────────────────
val GymPrimary     = Color(0xFF1A1A2E)   // Azul marino profundo (fondo)
val GymSecondary   = Color(0xFF16213E)   // Azul marino medio
val GymAccent      = Color(0xFFE94560)   // Rojo energético (botones, énfasis)
val GymAccentLight = Color(0xFFFF6B6B)   // Rojo claro (iconos de eliminar)
val GymSurface     = Color(0xFF0F3460)   // Azul oscuro (superficies)
val GymBackground  = Color(0xFF1A1A2E)   // Fondo principal
val GymOnPrimary   = Color(0xFFFFFFFF)   // Texto sobre fondo primario
val GymOnSurface   = Color(0xFFE2E8F0)   // Texto principal
val GymSubtext     = Color(0xFF94A3B8)   // Texto secundario / hints
val GymCard        = Color(0xFF16213E)   // Fondo de tarjetas
val GymDivider     = Color(0xFF0F3460)   // Líneas divisoras

// ── Esquema de colores oscuro ──────────────────────────────────────────────────
private val GymColorScheme = darkColorScheme(
    primary        = GymAccent,
    onPrimary      = GymOnPrimary,
    secondary      = GymSurface,
    onSecondary    = GymOnPrimary,
    background     = GymBackground,
    onBackground   = GymOnSurface,
    surface        = GymCard,
    onSurface      = GymOnSurface,
    error          = GymAccentLight,
    outline        = GymDivider
)

// ── Tema principal de la app ───────────────────────────────────────────────────
@Composable
fun GymTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GymColorScheme,
        content = content
    )
}