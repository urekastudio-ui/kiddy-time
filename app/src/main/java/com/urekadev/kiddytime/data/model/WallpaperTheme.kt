package com.urekadev.kiddytime.data.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class LauncherThemeMode(val displayName: String) {
    LIGHT("Light ☀️"),
    DARK("Dark 🌙"),
    SYSTEM("System Default 📱");

    companion object {
        fun fromString(value: String?): LauncherThemeMode {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
        }
    }
}

enum class WallpaperTheme(
    val id: String,
    val displayName: String,
    val emoji: String,
    val lightColors: List<Color>,
    val darkColors: List<Color>,
    val lightCardBg: Color,
    val darkCardBg: Color,
    val lightTextColor: Color,
    val darkTextColor: Color,
    val lightSubtextColor: Color,
    val darkSubtextColor: Color,
    val accentColor: Color
) {
    SKY_BLUE_CLOUD(
        id = "sky_blue_cloud",
        displayName = "Sky Blue Cloud",
        emoji = "☁️",
        lightColors = listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB), Color(0xFFE1F5FE)),
        darkColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F2942)),
        lightCardBg = Color.White.copy(alpha = 0.92f),
        darkCardBg = Color(0xFF1E293B).copy(alpha = 0.92f),
        lightTextColor = Color(0xFF0D47A1),
        darkTextColor = Color(0xFFE2E8F0),
        lightSubtextColor = Color(0xFF1976D2),
        darkSubtextColor = Color(0xFF94A3B8),
        accentColor = Color(0xFF2196F3)
    ),
    PASTEL_SUNSET(
        id = "pastel_sunset",
        displayName = "Pastel Sunset",
        emoji = "🌅",
        lightColors = listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2), Color(0xFFF8BBD0)),
        darkColors = listOf(Color(0xFF2D1527), Color(0xFF4A1A2C), Color(0xFF1F0E1C)),
        lightCardBg = Color.White.copy(alpha = 0.92f),
        darkCardBg = Color(0xFF381A2B).copy(alpha = 0.92f),
        lightTextColor = Color(0xFF4A148C),
        darkTextColor = Color(0xFFFCE7F3),
        lightSubtextColor = Color(0xFF880E4F),
        darkSubtextColor = Color(0xFFF472B6),
        accentColor = Color(0xFFFF7043)
    ),
    COSMIC_GALAXY(
        id = "cosmic_galaxy",
        displayName = "Cosmic Galaxy",
        emoji = "🌌",
        lightColors = listOf(Color(0xFF311B92), Color(0xFF4A148C), Color(0xFF1A237E)),
        darkColors = listOf(Color(0xFF0D0826), Color(0xFF1A0B2E), Color(0xFF070B1E)),
        lightCardBg = Color(0xFF1A1C38).copy(alpha = 0.88f),
        darkCardBg = Color(0xFF15172C).copy(alpha = 0.90f),
        lightTextColor = Color.White,
        darkTextColor = Color(0xFFF1F5F9),
        lightSubtextColor = Color(0xFFE0E0E0),
        darkSubtextColor = Color(0xFFCBD5E1),
        accentColor = Color(0xFFFFD54F)
    ),
    MINT_NATURE(
        id = "mint_nature",
        displayName = "Mint Nature",
        emoji = "🌿",
        lightColors = listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9), Color(0xFFA5D6A7)),
        darkColors = listOf(Color(0xFF062C18), Color(0xFF114227), Color(0xFF031E10)),
        lightCardBg = Color.White.copy(alpha = 0.92f),
        darkCardBg = Color(0xFF0F3822).copy(alpha = 0.92f),
        lightTextColor = Color(0xFF1B5E20),
        darkTextColor = Color(0xFFDCFCE7),
        lightSubtextColor = Color(0xFF33691E),
        darkSubtextColor = Color(0xFF86EFAC),
        accentColor = Color(0xFF4CAF50)
    ),
    PASTEL_LAVENDER(
        id = "pastel_lavender",
        displayName = "Pastel Lavender",
        emoji = "🪻",
        lightColors = listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7), Color(0xFFCE93D8)),
        darkColors = listOf(Color(0xFF26102D), Color(0xFF3B1745), Color(0xFF180A1D)),
        lightCardBg = Color.White.copy(alpha = 0.92f),
        darkCardBg = Color(0xFF2D1236).copy(alpha = 0.92f),
        lightTextColor = Color(0xFF4A148C),
        darkTextColor = Color(0xFFF3E8FF),
        lightSubtextColor = Color(0xFF6A1B9A),
        darkSubtextColor = Color(0xFFD8B4FE),
        accentColor = Color(0xFF9C27B0)
    ),
    DARK_COSMIC(
        id = "dark_cosmic",
        displayName = "Dark Cosmic",
        emoji = "🪐",
        lightColors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF020617)),
        darkColors = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF020617)),
        lightCardBg = Color(0xFF1E293B).copy(alpha = 0.92f),
        darkCardBg = Color(0xFF0F172A).copy(alpha = 0.92f),
        lightTextColor = Color(0xFFF8FAFC),
        darkTextColor = Color(0xFFF8FAFC),
        lightSubtextColor = Color(0xFF94A3B8),
        darkSubtextColor = Color(0xFF64748B),
        accentColor = Color(0xFF38BDF8)
    );

    fun getBackgroundGradient(isDark: Boolean): Brush {
        val colors = if (isDark) darkColors else lightColors
        return Brush.verticalGradient(colors)
    }

    fun getCardBackground(isDark: Boolean): Color {
        return if (isDark) darkCardBg else lightCardBg
    }

    fun getTextColor(isDark: Boolean): Color {
        return if (isDark) darkTextColor else lightTextColor
    }

    fun getSubtextColor(isDark: Boolean): Color {
        return if (isDark) darkSubtextColor else lightSubtextColor
    }

    companion object {
        fun fromId(id: String?): WallpaperTheme {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: SKY_BLUE_CLOUD
        }
    }
}
