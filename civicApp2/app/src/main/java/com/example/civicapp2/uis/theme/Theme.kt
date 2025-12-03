package com.example.civicapp2.uis.theme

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

val Primary = Color(0xFF2E7D32)
val PrimaryLight = Color(0xFF43A047)
val Secondary = Color(0xFF66BB6A)
val SecondaryLight = Color(0xFF81C784)
val Info = Color(0xFF1976D2)
val Background = Color(0xFFFAFAFA)
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFE0E0E0)
val DarkGray = Color(0xFF424242)
val Error = Color(0xFFB00020)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,
    primaryContainer = Primary,
    secondary = SecondaryLight,
    secondaryContainer = Secondary,
    tertiary = Info,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFF2C2C2C),
    error = Error,
    onPrimary = Color(0xFF0066CC),
    onSecondary = Secondary,
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0),
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    primaryContainer = PrimaryLight,
    secondary = Secondary,
    secondaryContainer = SecondaryLight,
    tertiary = Info,
    background = Background,
    surface = White,
    surfaceVariant = LightGray,
    error = Error,
    onPrimary = White,
    onSecondary = White,
    onBackground = DarkGray,
    onSurface = DarkGray,
)

@Composable
fun CivicAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}