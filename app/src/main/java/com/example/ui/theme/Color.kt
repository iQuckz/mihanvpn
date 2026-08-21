package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Sleek Interface Dark Palette (#0A0A0B Root)
val SleekBackground = Color(0xFF0A0A0B)
val SleekSurface900 = Color(0xFF0F172A)
val SleekSurface800 = Color(0xFF1E293B)
val SleekSurface700 = Color(0xFF334155)
val SleekSurface600 = Color(0xFF475569)

// Translucent Glass Surfaces
val SleekGlassCard = Color(0x0DFFFFFF) // bg-white/5
val SleekGlassBorder = Color(0x1AFFFFFF) // border-white/10
val SleekCardSurface = Color(0x661E293B) // bg-slate-800/40
val SleekCardBorder = Color(0x80334155) // border-slate-700/50
val SleekPillBg = Color(0x1A10B981) // bg-emerald-500/10
val SleekPillBorder = Color(0x3310B981) // border-emerald-500/20

// Accents (Emerald & Indigo from Sleek Interface HTML)
val SleekEmerald = Color(0xFF10B981) // emerald-500
val SleekEmeraldLight = Color(0xFF34D399) // emerald-400
val SleekEmeraldGlow = Color(0xFF059669)
val SleekIndigo = Color(0xFF6366F1) // indigo-500
val SleekIndigoLight = Color(0xFF818CF8) // indigo-400
val SleekCyan = Color(0xFF06B6D4)
val SleekSky = Color(0xFF38BDF8)

val AmberWarning = Color(0xFFF59E0B)
val AmberGlow = Color(0xFFD97706)
val CoralRed = Color(0xFFEF4444)

// Typography Palette
val Slate100 = Color(0xFFF1F5F9)
val Slate200 = Color(0xFFE2E8F0)
val Slate400 = Color(0xFF94A3B8)
val Slate500 = Color(0xFF64748B)
val Slate600 = SleekSurface600
val Slate700 = SleekSurface700
val Slate800 = SleekSurface800
val Slate900 = SleekSurface900
val Slate950 = SleekBackground

// Aliases for compatibility
val SlateDark950 = SleekBackground
val SlateDark900 = SleekSurface900
val SlateDark850 = SleekSurface800
val SlateDark800 = SleekSurface800
val SlateDark700 = SleekSurface700
val SlateDark600 = SleekSurface600

val GlassSurfaceDark = SleekCardSurface
val GlassSurfaceBorder = SleekGlassBorder
val GlassSurfaceLightBorder = SleekGlassBorder
val GlassCardBackground = SleekGlassCard
val GlassCardHover = Color(0x80334155)

val NeonEmerald = SleekEmerald
val NeonEmeraldGlow = SleekEmeraldGlow
val NeonMint = SleekEmeraldLight
val NeonCyan = SleekCyan
val NeonCyanGlow = Color(0xFF0891B2)
val NeonSky = SleekSky
val NeonBlue = SleekIndigo
val PurpleAccent = SleekIndigo

val TextPrimary = Slate100
val TextSecondary = Slate400
val TextMuted = Slate500

// Gradients
val SleekBrandGradient = Brush.linearGradient(
    colors = listOf(SleekIndigo, SleekEmerald)
)

val SleekButtonOuterGradient = Brush.verticalGradient(
    colors = listOf(SleekSurface700, SleekSurface900)
)

val EmeraldCyanGradient = Brush.linearGradient(
    colors = listOf(SleekIndigo, SleekEmerald)
)

val DisconnectedGradient = Brush.linearGradient(
    colors = listOf(SleekSurface700, SleekSurface800)
)

val ConnectingGradient = Brush.linearGradient(
    colors = listOf(AmberWarning, SleekIndigo)
)

val GlassBorderGradient = Brush.linearGradient(
    colors = listOf(Color(0x33818CF8), Color(0x3310B981), Color(0x1AFFFFFF))
)

val BackgroundMeshGradient = Brush.verticalGradient(
    colors = listOf(SleekBackground, SleekSurface900, SleekBackground)
)

