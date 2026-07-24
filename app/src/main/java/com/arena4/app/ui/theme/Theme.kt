package com.arena4.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Arena.ai brand colors
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Arena brand colors from analysis
val ArenaDarkBlue = Color(0xFF1A1A2E)
val ArenaMidBlue = Color(0xFF16213E)
val ArenaAccent = Color(0xFF0F3460)
val ArenaGold = Color(0xFFE94560)
val ArenaPurple = Color(0xFF667eea)
val ArenaDeepPurple = Color(0xFF764ba2)
val ArenaSurface = Color(0xFF1E1E2E)
val ArenaSurfaceLight = Color(0xFFF5F7FA)
val ArenaCardDark = Color(0xFF2A2A3E)
val ArenaCardLight = Color(0xFFFFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary = ArenaPurple,
    onPrimary = Color.White,
    secondary = ArenaDeepPurple,
    onSecondary = Color.White,
    tertiary = ArenaGold,
    background = ArenaSurface,
    surface = ArenaCardDark,
    surfaceVariant = ArenaDarkBlue,
    onBackground = Color.White,
    onSurface = Color.White,
    outline = Color(0xFF3A3A4E),
)

private val LightColorScheme = lightColorScheme(
    primary = ArenaPurple,
    onPrimary = Color.White,
    secondary = ArenaDeepPurple,
    onSecondary = Color.White,
    tertiary = ArenaGold,
    background = ArenaSurfaceLight,
    surface = ArenaCardLight,
    surfaceVariant = Color(0xFFE8EAF6),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    outline = Color(0xFFDDDDE0),
)

@Composable
fun ArenaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
