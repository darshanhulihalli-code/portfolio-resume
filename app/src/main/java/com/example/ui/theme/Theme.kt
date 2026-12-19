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

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF60A5FA),      // Soft Sapphire Sky
    onPrimary = Color(0xFF040712),    // Midnight Canvas
    secondary = Color(0xFF2DD4BF),    // Glacier Teal
    onSecondary = Color(0xFF040712),
    tertiary = Color(0xFFC4B5FD),     // Soft Lavender
    background = Color(0xFF050814),   // Deep Midnight
    onBackground = Color(0xFFF8FAFC), // Pearl White
    surface = Color(0xFF0E162A),      // Frosted Midnight Surface
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF17223D),
    onSurfaceVariant = Color(0xFF94A3B8),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = Color(0xFF2563EB),      // Royal Slate Blue
    onPrimary = Color.White,
    secondary = Color(0xFF0D9488),    // Deep Teal
    onSecondary = Color.White,
    tertiary = Color(0xFF7C3AED),     // Soft Violet
    background = Color(0xFFF5F7FB),   // Soft Cloud
    onBackground = Color(0xFF0F172A), // Deep Ink
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEAEFF8),
    onSurfaceVariant = Color(0xFF475569),
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
