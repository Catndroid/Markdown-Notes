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
import com.example.data.SettingsManager

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF63B3ED),
    secondary = Color(0xFF90CDF4),
    tertiary = Color(0xFFE2E8F0),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3182CE),
    secondary = Color(0xFF4299E1),
    tertiary = Color(0xFF4A5568),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF)
)

private val XiaomiLightColorScheme = lightColorScheme(
    primary = Color(0xFFFF6700), // Xiaomi orange
    secondary = Color(0xFF4A5568),
    tertiary = Color(0xFF718096),
    background = Color(0xFFF6F6F6),
    surface = Color(0xFFFFFFFF)
)

private val XiaomiDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF6700), // Xiaomi orange
    secondary = Color(0xFFE2E8F0),
    tertiary = Color(0xFFA0AEC0),
    background = Color(0xFF121212),
    surface = Color(0xFF1C1C1C)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: String = SettingsManager.THEME_MATERIAL_YOU,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeMode) {
        SettingsManager.THEME_XIAOMI -> {
            if (darkTheme) XiaomiDarkColorScheme else XiaomiLightColorScheme
        }
        SettingsManager.THEME_IOS_LIQUID -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF007AFF),
                    background = Color(0xFF111115),
                    surface = Color(0xFF1E1E24)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF007AFF),
                    background = Color(0xFFF3F4F6),
                    surface = Color(0xFFFFFFFF)
                )
            }
        }
        else -> {
            when {
                dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    val context = LocalContext.current
                    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                }
                darkTheme -> DarkColorScheme
                else -> LightColorScheme
            }
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
