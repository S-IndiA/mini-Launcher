package com.minimal.launcher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimal.launcher.data.ComponentBorderStyle
import com.minimal.launcher.data.ComponentSurfaceConfig
import com.minimal.launcher.data.LauncherFontStyle
import com.minimal.launcher.data.LauncherThemeMode
import java.time.LocalTime

data class LauncherPalette(
    val pureBlack: Color,
    val surfaceDark: Color,
    val surfaceElevated: Color,
    val hairlineBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentWhite: Color
)

val DarkLauncherPalette = LauncherPalette(
    pureBlack = Color(0xFF000000),
    surfaceDark = Color(0xFF0E0E0F),
    surfaceElevated = Color(0xFF171719),
    hairlineBorder = Color(0xFF262629),
    textPrimary = Color(0xFFF4F4F5),
    textSecondary = Color(0xFF9A9AA0),
    textMuted = Color(0xFF636369),
    accentWhite = Color(0xFFFFFFFF)
)

val LightLauncherPalette = LauncherPalette(
    pureBlack = Color(0xFFF5F5F7),
    surfaceDark = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEAEAEF),
    hairlineBorder = Color(0xFFD4D4DC),
    textPrimary = Color(0xFF111114),
    textSecondary = Color(0xFF52525B),
    textMuted = Color(0xFF71717A),
    accentWhite = Color(0xFF111114)
)

val LocalLauncherPalette = staticCompositionLocalOf { DarkLauncherPalette }
val LocalLauncherIsDark = staticCompositionLocalOf { true }
val LocalComponentSurfaceConfig = staticCompositionLocalOf { ComponentSurfaceConfig() }

@Composable
@ReadOnlyComposable
fun resolveComponentContainerColor(alphaBoost: Float = 0f): Color {
    val config = LocalComponentSurfaceConfig.current
    val isDark = LocalLauncherIsDark.current
    val base = Color(if (isDark) config.colorPreset.darkArgb else config.colorPreset.lightArgb)
    val baseOpacity = config.opaqueFilterPercent.coerceIn(0, 100) / 100f
    val opacity = (baseOpacity + alphaBoost).coerceIn(0f, 1f)
    return base.copy(alpha = opacity)
}

@Composable
@ReadOnlyComposable
fun resolveComponentBorder(highlighted: Boolean = false): BorderStroke? {
    val config = LocalComponentSurfaceConfig.current
    val palette = LocalLauncherPalette.current
    if (highlighted) return BorderStroke(2.dp, palette.accentWhite)
    return when (config.borderStyle) {
        ComponentBorderStyle.NONE -> null
        ComponentBorderStyle.HAIRLINE -> BorderStroke(1.dp, palette.hairlineBorder)
        ComponentBorderStyle.ACCENT -> BorderStroke(1.5.dp, palette.accentWhite.copy(alpha = 0.55f))
    }
}

val PureBlack: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.pureBlack

val SurfaceDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.surfaceDark

val SurfaceElevated: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.surfaceElevated

val HairlineBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.hairlineBorder

val TextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.textPrimary

val TextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.textSecondary

val TextMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.textMuted

val AccentWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.accentWhite

@Composable
fun resolveIsDarkTheme(themeMode: LauncherThemeMode): Boolean = when (themeMode) {
    LauncherThemeMode.DARK -> true
    LauncherThemeMode.LIGHT -> false
    LauncherThemeMode.SYSTEM -> isSystemInDarkTheme()
    LauncherThemeMode.SCHEDULED -> {
        val hour = LocalTime.now().hour
        hour !in 7 until 19
    }
}

private fun resolveFontFamily(fontStyle: LauncherFontStyle): FontFamily = when (fontStyle) {
    LauncherFontStyle.SYSTEM -> FontFamily.Default
    LauncherFontStyle.SANS_CLEAN -> FontFamily.SansSerif
    LauncherFontStyle.SERIF -> FontFamily.Serif
    LauncherFontStyle.MONOSPACE -> FontFamily.Monospace
}

private fun minimalTypography(palette: LauncherPalette, fontStyle: LauncherFontStyle): Typography {
    val family = resolveFontFamily(fontStyle)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = family,
            fontSize = 52.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = (-1.5).sp,
            color = palette.textPrimary
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.5).sp,
            color = palette.textPrimary
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = palette.textPrimary
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = palette.textSecondary
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
            color = palette.textSecondary
        )
    )
}

@Composable
fun MinimalLauncherTheme(
    themeMode: LauncherThemeMode = LauncherThemeMode.DARK,
    surfaceConfig: ComponentSurfaceConfig = ComponentSurfaceConfig(),
    fontStyle: LauncherFontStyle = LauncherFontStyle.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = resolveIsDarkTheme(themeMode)
    val palette = if (isDark) DarkLauncherPalette else LightLauncherPalette
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accentWhite,
            onPrimary = palette.pureBlack,
            secondary = Color(0xFFD4D4D8),
            onSecondary = palette.pureBlack,
            background = palette.pureBlack,
            onBackground = palette.textPrimary,
            surface = palette.surfaceDark,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.hairlineBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accentWhite,
            onPrimary = palette.pureBlack,
            secondary = Color(0xFF3F3F46),
            onSecondary = palette.pureBlack,
            background = palette.pureBlack,
            onBackground = palette.textPrimary,
            surface = palette.surfaceDark,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.hairlineBorder
        )
    }

    CompositionLocalProvider(
        LocalLauncherPalette provides palette,
        LocalLauncherIsDark provides isDark,
        LocalComponentSurfaceConfig provides surfaceConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = minimalTypography(palette, fontStyle),
            content = content
        )
    }
}
