package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// --- FOREST JADE PALETTE (DEFAULT) ---
private val ForestJadeLight = lightColorScheme(
    primary = Color(0xFF386A20),
    secondary = Color(0xFF43493E),
    tertiary = Color(0xFFD7E8CD),
    background = Color(0xFFF7F9F2),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF191C19),
    onBackground = Color(0xFF191C19),
    onSurface = Color(0xFF191C19)
)

private val ForestJadeDark = darkColorScheme(
    primary = Color(0xFF9CD67D),
    secondary = Color(0xFFC1C9BA),
    tertiary = Color(0xFF314E23),
    background = Color(0xFF11140E),
    surface = Color(0xFF1A1D18),
    onPrimary = Color(0xFF11140E),
    onSecondary = Color(0xFF11140E),
    onTertiary = Color(0xFFFFFFFF),
    onBackground = Color(0xFFE1E9D7),
    onSurface = Color(0xFFE1E9D7)
)

// --- SAPPHIRE BREEZE PALETTE ---
private val SapphireBreezeLight = lightColorScheme(
    primary = Color(0xFF0F52BA),
    secondary = Color(0xFF3B5998),
    tertiary = Color(0xFFD0E1FD),
    background = Color(0xFFF0F4FA),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF111318),
    onBackground = Color(0xFF111318),
    onSurface = Color(0xFF111318)
)

private val SapphireBreezeDark = darkColorScheme(
    primary = Color(0xFF6FA1F6),
    secondary = Color(0xFFBAC7DB),
    tertiary = Color(0xFF1A355E),
    background = Color(0xFF0C1017),
    surface = Color(0xFF151922),
    onPrimary = Color(0xFF051120),
    onSecondary = Color(0xFF051120),
    onTertiary = Color(0xFFFFFFFF),
    onBackground = Color(0xFFE2E6EE),
    onSurface = Color(0xFFE2E6EE)
)

// --- BYZANTIUM PURPLE PALETTE ---
private val ByzantiumPurpleLight = lightColorScheme(
    primary = Color(0xFF702963),
    secondary = Color(0xFF5E4955),
    tertiary = Color(0xFFF0DBEB),
    background = Color(0xFFFAF2F7),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF1A1518),
    onBackground = Color(0xFF1A1518),
    onSurface = Color(0xFF1A1518)
)

private val ByzantiumPurpleDark = darkColorScheme(
    primary = Color(0xFFE29CD4),
    secondary = Color(0xFFD5C1CD),
    tertiary = Color(0xFF4C153E),
    background = Color(0xFF140E12),
    surface = Color(0xFF1C1419),
    onPrimary = Color(0xFF20051B),
    onSecondary = Color(0xFF20051B),
    onTertiary = Color(0xFFFFFFFF),
    onBackground = Color(0xFFEEE2EA),
    onSurface = Color(0xFFEEE2EA)
)

// --- SUNSET COPPER PALETTE ---
private val SunsetCopperLight = lightColorScheme(
    primary = Color(0xFFD27D2D),
    secondary = Color(0xFF6F5943),
    tertiary = Color(0xFFFBEADB),
    background = Color(0xFFFAF5F0),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF1F1812),
    onBackground = Color(0xFF1F1812),
    onSurface = Color(0xFF1F1812)
)

private val SunsetCopperDark = darkColorScheme(
    primary = Color(0xFFF6B77F),
    secondary = Color(0xFFDAC7B5),
    tertiary = Color(0xFF5E3512),
    background = Color(0xFF17110C),
    surface = Color(0xFF211913),
    onPrimary = Color(0xFF2B1002),
    onSecondary = Color(0xFF2B1002),
    onTertiary = Color(0xFFFFFFFF),
    onBackground = Color(0xFFEFE6DF),
    onSurface = Color(0xFFEFE6DF)
)

// --- COSMIC SLATE DARK (PURE DARK PALETTE) ---
private val CosmicSlateColorTheme = darkColorScheme(
    primary = Color(0xFF38BDF8), // Bright Slate Sky Blue
    secondary = Color(0xFF94A3B8), // Cool gray
    tertiary = Color(0xFF1E293B), // Dark Navy Slate
    background = Color(0xFF0F172A), // Slate Black/Dark Blue
    surface = Color(0xFF1E293B), // Dark slate surfaces
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color(0xFF0F172A),
    onTertiary = Color(0xFFFFFFFF),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9)
)

@Composable
fun MyApplicationTheme(
  themeIndex: Int = 0,
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when (themeIndex) {
      1 -> if (darkTheme) SapphireBreezeDark else SapphireBreezeLight
      2 -> if (darkTheme) ByzantiumPurpleDark else ByzantiumPurpleLight
      3 -> if (darkTheme) SunsetCopperDark else SunsetCopperLight
      4 -> CosmicSlateColorTheme
      else -> if (darkTheme) ForestJadeDark else ForestJadeLight
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
