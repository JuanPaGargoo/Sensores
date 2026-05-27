package com.example.sensores.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Esquema oscuro: el look principal de la app (panel tipo "instrumento").
private val DarkColors = darkColorScheme(
    primary = SensorCyan,
    onPrimary = NavyDeep,
    secondary = SensorTeal,
    onSecondary = NavyDeep,
    tertiary = SensorViolet,
    background = NavyDeep,
    onBackground = OnDark,
    surface = NavySurface,
    onSurface = OnDark,
    surfaceVariant = NavyCard,
    onSurfaceVariant = OnDarkMuted,
    error = DangerRed,
    outline = Color(0xFF2C4763)
)

// Esquema claro coherente con la misma marca.
private val LightColors = lightColorScheme(
    primary = Color(0xFF006876),
    onPrimary = Color.White,
    secondary = SensorTeal,
    tertiary = SensorViolet,
    background = Color(0xFFF3F7FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFE2ECF5),
    error = Color(0xFFC4314B)
)

@Composable
fun SensoresTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Forzamos nuestra paleta de marca (sin dynamic color) para una identidad propia.
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
