package com.faiz.ternakku.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9AD49A),
    onPrimary = Color(0xFF123817),
    secondary = Color(0xFFB8D8A8),
    tertiary = Color(0xFFD3E8C8),
    background = Color(0xFF111811),
    surface = Color(0xFF182118),
    onBackground = Color(0xFFE1E9DE),
    onSurface = Color(0xFFE1E9DE),
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    secondary = Color(0xFF52734C),
    onSecondary = Color.White,
    tertiary = Color(0xFF607D50),
    background = Color(0xFFF2F7EF),
    surface = Color.White,
    onBackground = Color(0xFF1B251A),
    onSurface = Color(0xFF1B251A),
    error = Color(0xFFB3261E)
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = false,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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
