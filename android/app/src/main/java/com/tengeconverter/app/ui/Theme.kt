package com.tengeconverter.app.ui

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.tengeconverter.app.data.ThemeMode

@Immutable
data class TengePalette(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val cardAlt: Color,
    val cardBorder: Color,
    val divider: Color,
    val activeBorder: Color,
    val activeRing: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val symbolMuted: Color,
    val controlTrack: Color,
    val controlSelected: Color,
    val controlSelectedText: Color,
    val presetSelectedBg: Color,
    val presetSelectedText: Color,
    val rowSelectedBg: Color,
    val rowSelectedTitle: Color,
    val rowSelectedText: Color,
    val copiedBg: Color,
    val copiedText: Color,
    val errorText: Color
)

private val LightTengePalette = TengePalette(
    isDark = false,
    background = Color(0xFFF8FAFC),
    card = Color(0xFFFFFFFF),
    cardAlt = Color(0xFFF8FAFC),
    cardBorder = Color(0xFFE2E8F0),
    divider = Color(0xFFF1F5F9),
    activeBorder = Color(0xFF2563EB),
    activeRing = Color(0x142563EB),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    textMuted = Color(0xFF94A3B8),
    symbolMuted = Color(0xFF94A3B8),
    controlTrack = Color(0xB3E2E8F0),
    controlSelected = Color(0xFFFFFFFF),
    controlSelectedText = Color(0xFF0F172A),
    presetSelectedBg = Color(0xFF0F172A),
    presetSelectedText = Color(0xFFFFFFFF),
    rowSelectedBg = Color(0x99EFF6FF),
    rowSelectedTitle = Color(0xFF172554),
    rowSelectedText = Color(0xFF1E3A8A),
    copiedBg = Color(0xFFECFDF5),
    copiedText = Color(0xFF047857),
    errorText = Color(0xFFE11D48)
)

private val DarkOledTengePalette = TengePalette(
    isDark = true,
    background = Color(0xFF000000),
    card = Color(0xFF0A0A0A),
    cardAlt = Color(0xFF000000),
    cardBorder = Color(0xFF262626),
    divider = Color(0xFF171717),
    activeBorder = Color(0xFF3B82F6),
    activeRing = Color(0x333B82F6),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFFA3A3A3),
    textMuted = Color(0xFF737373),
    symbolMuted = Color(0xFF525252),
    controlTrack = Color(0xFF171717),
    controlSelected = Color(0xFF262626),
    controlSelectedText = Color(0xFFFAFAFA),
    presetSelectedBg = Color(0xFFF5F5F5),
    presetSelectedText = Color(0xFF000000),
    rowSelectedBg = Color(0x59172554),
    rowSelectedTitle = Color(0xFFDBEAFE),
    rowSelectedText = Color(0xFFBFDBFE),
    copiedBg = Color(0x99022C22),
    copiedText = Color(0xFF6EE7B7),
    errorText = Color(0xFFFB7185)
)

val LocalTengePalette = staticCompositionLocalOf { LightTengePalette }

@Composable
fun TengeConverterTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == ThemeMode.DARK
    val palette = if (isDark) DarkOledTengePalette else LightTengePalette
    val colorScheme = if (isDark) {
        darkColorScheme(
            background = palette.background,
            surface = palette.card,
            primary = palette.activeBorder,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            background = palette.background,
            surface = palette.card,
            primary = palette.activeBorder,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = palette.background.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = palette.background.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalTengePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
