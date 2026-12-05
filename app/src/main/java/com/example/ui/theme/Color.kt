package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Primary Biotechnology Teal & Emerald Palette
val TealPrimaryLight = Color(0xFF0F766E)
val TealOnPrimaryLight = Color(0xFFFFFFFF)
val TealContainerLight = Color(0xFFCCFBF1)
val TealOnContainerLight = Color(0xFF042F2E)

val EmeraldSecondaryLight = Color(0xFF15803D)
val EmeraldOnSecondaryLight = Color(0xFFFFFFFF)
val EmeraldContainerLight = Color(0xFFDCFCE7)
val EmeraldOnContainerLight = Color(0xFF052E16)

val AmberTertiaryLight = Color(0xFFB45309)
val AmberOnTertiaryLight = Color(0xFFFFFFFF)
val AmberContainerLight = Color(0xFFFEF3C7)
val AmberOnContainerLight = Color(0xFF451A03)

val ErrorLight = Color(0xFFB91C1C)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFEE2E2)
val OnErrorContainerLight = Color(0xFF450A0A)

val BackgroundLight = Color(0xFFF8FAFC)
val OnBackgroundLight = Color(0xFF0F172A)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF0F172A)
val SurfaceVariantLight = Color(0xFFF1F5F9)
val OnSurfaceVariantLight = Color(0xFF475569)
val OutlineLight = Color(0xFFCBD5E1)
val OutlineVariantLight = Color(0xFFE2E8F0)

// Dark Theme Palette
val TealPrimaryDark = Color(0xFF2DD4BF)
val TealOnPrimaryDark = Color(0xFF042F2E)
val TealContainerDark = Color(0xFF115E59)
val TealOnContainerDark = Color(0xFFCCFBF1)

val EmeraldSecondaryDark = Color(0xFF4ADE80)
val EmeraldOnSecondaryDark = Color(0xFF052E16)
val EmeraldContainerDark = Color(0xFF14532D)
val EmeraldOnContainerDark = Color(0xFFDCFCE7)

val AmberTertiaryDark = Color(0xFFFBBF24)
val AmberOnTertiaryDark = Color(0xFF451A03)
val AmberContainerDark = Color(0xFF78350F)
val AmberOnContainerDark = Color(0xFFFEF3C7)

val ErrorDark = Color(0xFFF87171)
val OnErrorDark = Color(0xFF450A0A)
val ErrorContainerDark = Color(0xFF7F1D1D)
val OnErrorContainerDark = Color(0xFFFEE2E2)

val BackgroundDark = Color(0xFF090D16)
val OnBackgroundDark = Color(0xFFF1F5F9)
val SurfaceDark = Color(0xFF111827)
val OnSurfaceDark = Color(0xFFF1F5F9)
val SurfaceVariantDark = Color(0xFF1E293B)
val OnSurfaceVariantDark = Color(0xFF94A3B8)
val OutlineDark = Color(0xFF334155)
val OutlineVariantDark = Color(0xFF1E293B)

@Immutable
data class GenesisExtendedColors(
    val accentCyan: Color,
    val accentViolet: Color,
    val accentSignal: Color,
    val accentGold: Color,
    val success: Color,
    val warning: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val dnaBgDark: Color,
    val dnaLane: Color,
    val baseA: Color,
    val baseT: Color,
    val baseG: Color,
    val baseC: Color,
    val bkashPink: Color,
    val nagadOrange: Color,
    val cardElevated: Color
)

val LightExtendedColors = GenesisExtendedColors(
    accentCyan = Color(0xFF0891B2),
    accentViolet = Color(0xFF6D28D9),
    accentSignal = Color(0xFFD97706),
    accentGold = Color(0xFFC5A059),
    success = Color(0xFF15803D),
    warning = Color(0xFFD97706),
    heroStart = Color(0xFF0B2F2D),
    heroEnd = Color(0xFF115E59),
    dnaBgDark = Color(0xFF06161B),
    dnaLane = Color(0xFF0C232A),
    baseA = Color(0xFF34D399),
    baseT = Color(0xFFFBBF24),
    baseG = Color(0xFF38BDF8),
    baseC = Color(0xFFA78BFA),
    bkashPink = Color(0xFFE2136E),
    nagadOrange = Color(0xFFF37021),
    cardElevated = Color(0xFFFFFFFF)
)

val DarkExtendedColors = GenesisExtendedColors(
    accentCyan = Color(0xFF22D3EE),
    accentViolet = Color(0xFFA78BFA),
    accentSignal = Color(0xFFF59E0B),
    accentGold = Color(0xFFD4AF37),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    heroStart = Color(0xFF071F1D),
    heroEnd = Color(0xFF0F4C46),
    dnaBgDark = Color(0xFF040D11),
    dnaLane = Color(0xFF0A1D24),
    baseA = Color(0xFF34D399),
    baseT = Color(0xFFFBBF24),
    baseG = Color(0xFF38BDF8),
    baseC = Color(0xFFA78BFA),
    bkashPink = Color(0xFFF43F8E),
    nagadOrange = Color(0xFFFB923C),
    cardElevated = Color(0xFF151F32)
)

@Immutable
data class CoverPaletteSpec(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val accentWarm: Color,
    val pageBg: Color,
    val cardBg: Color,
    val isDarkCard: Boolean
)

object CoverPalettes {
    val ALL = listOf(
        CoverPaletteSpec(
            id = "default",
            label = "SUST Teal",
            primary = Color(0xFF0F766E),
            secondary = Color(0xFF115E59),
            accentWarm = Color(0xFFC5A059),
            pageBg = Color(0xFFFFFFFF),
            cardBg = Color(0xFFF0FDFA),
            isDarkCard = false
        ),
        CoverPaletteSpec(
            id = "emerald",
            label = "Emerald Lab",
            primary = Color(0xFF064E3B),
            secondary = Color(0xFF047857),
            accentWarm = Color(0xFFD97706),
            pageBg = Color(0xFFFFFFFF),
            cardBg = Color(0xFFECFDF5),
            isDarkCard = false
        ),
        CoverPaletteSpec(
            id = "navy",
            label = "Academic Navy",
            primary = Color(0xFF1E3A8A),
            secondary = Color(0xFF1D4ED8),
            accentWarm = Color(0xFFB45309),
            pageBg = Color(0xFFFFFFFF),
            cardBg = Color(0xFFEFF6FF),
            isDarkCard = false
        ),
        CoverPaletteSpec(
            id = "burgundy",
            label = "Burgundy Crest",
            primary = Color(0xFF881337),
            secondary = Color(0xFFBE123C),
            accentWarm = Color(0xFFC5A059),
            pageBg = Color(0xFFFFFBF7),
            cardBg = Color(0xFFFFF1F2),
            isDarkCard = false
        ),
        CoverPaletteSpec(
            id = "bw",
            label = "Classic Print B&W",
            primary = Color(0xFF111827),
            secondary = Color(0xFF374151),
            accentWarm = Color(0xFF4B5563),
            pageBg = Color(0xFFFFFFFF),
            cardBg = Color(0xFFF3F4F6),
            isDarkCard = false
        )
    )

    fun byId(id: String): CoverPaletteSpec = ALL.firstOrNull { it.id == id } ?: ALL.first()
}

