package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.SettingsManager

object CustomThemes {
    // Custom Accent Colors
    val XiaomiOrange = Color(0xFFFF6700)
    val XiaomiGray = Color(0xFFF5F5F5)
    val XiaomiBorder = Color(0xFFE0E0E0)
    val XiaomiDarkCard = Color(0xFF1E1E1E)

    val IosLiquidBlue = Color(0xFF007AFF)
    val IosLiquidPink = Color(0xFFFF2D55)
    val IosGlassBackgroundLight = Color(0x66FFFFFF)
    val IosGlassBackgroundDark = Color(0x33000000)
    val IosGlassBorderLight = Color(0x4DFFFFFF)
    val IosGlassBorderDark = Color(0x24FFFFFF)

    // Base mesh gradients for iOS Liquid Glass Mode
    val IosLiquidGradientLight = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFE3F2FD),
            Color(0xFFFCE4EC),
            Color(0xFFEDE7F6)
        )
    )

    val IosLiquidGradientDark = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1A1F38),
            Color(0xFF2D1B2D),
            Color(0xFF121214)
        )
    )

    @Composable
    fun getNoteCardModifier(themeMode: String, isDark: Boolean): Modifier {
        return when (themeMode) {
            SettingsManager.THEME_IOS_LIQUID -> {
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isDark) IosGlassBackgroundDark else IosGlassBackgroundLight)
                    .border(
                        width = 1.dp,
                        color = if (isDark) IosGlassBorderDark else IosGlassBorderLight,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            }
            SettingsManager.THEME_XIAOMI -> {
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) XiaomiDarkCard else XiaomiGray)
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color(0x22FFFFFF) else XiaomiBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            }
            else -> {
                // Material You Card style
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(16.dp)
            }
        }
    }

    @Composable
    fun getAccentColor(themeMode: String): Color {
        return when (themeMode) {
            SettingsManager.THEME_IOS_LIQUID -> IosLiquidBlue
            SettingsManager.THEME_XIAOMI -> XiaomiOrange
            else -> MaterialTheme.colorScheme.primary
        }
    }

    @Composable
    fun getSidebarBackgroundBrush(themeMode: String, isDark: Boolean): Brush {
        return when (themeMode) {
            SettingsManager.THEME_IOS_LIQUID -> {
                if (isDark) {
                    Brush.verticalGradient(listOf(Color(0xFF1E1E24), Color(0xFF121214)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFF9FAFC), Color(0xFFEBF0F5)))
                }
            }
            SettingsManager.THEME_XIAOMI -> {
                if (isDark) {
                    Brush.verticalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF111111)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF0F0F0)))
                }
            }
            else -> {
                val surface = MaterialTheme.colorScheme.surface
                Brush.verticalGradient(listOf(surface, surface))
            }
        }
    }
}
