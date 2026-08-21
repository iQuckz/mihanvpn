package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SuperVpnDarkColorScheme = darkColorScheme(
    primary = SleekEmerald,
    onPrimary = Color(0xFF041E15),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = SleekIndigo,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = SleekIndigoLight,
    onTertiary = Color(0xFF1E1B4B),
    background = SleekBackground,
    onBackground = Slate100,
    surface = SleekSurface900,
    onSurface = Slate100,
    surfaceVariant = SleekSurface800,
    onSurfaceVariant = Slate400,
    outline = SleekSurface600,
    outlineVariant = SleekGlassBorder,
    error = CoralRed,
    onError = Color.White
)

@Composable
fun SuperVpnTheme(
    darkTheme: Boolean = true, // VPN apps look best in sleek dark glass aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = SuperVpnDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = SleekBackground.toArgb()
                window.navigationBarColor = SleekBackground.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
