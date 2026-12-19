package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeStyle(
    val label: String,
    val isVipOnly: Boolean,
    val previewColor: Color,
    val isDarkBase: Boolean
) {
    DARK("Mode sombre", false, Color(0xFF0B1220), true),
    LIGHT("Mode clair", false, Color(0xFFF5F8FD), false),
    GAMING_ORANGE("Gaming Orange", true, Color(0xFFFF6B00), true),
    NEON_BLUE("Neon Blue", true, Color(0xFF00D4FF), true),
    CYBER_PURPLE("Cyber Purple", true, Color(0xFFA855F7), true),
    GAMING_RED("Gaming Red", true, Color(0xFFEF4444), true),
    GOLD_PREMIUM("Gold Premium", true, Color(0xFFFFB800), true),
    DARK_NEON("Dark Neon", true, Color(0xFF10B981), true);

    companion object {
        fun fromRaw(raw: String?): AppThemeStyle =
            entries.firstOrNull { it.name == raw } ?: DARK
    }
}

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnPrimary
)

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    error = LightError,
    onError = LightOnPrimary
)

private fun darkAccentScheme(
    primary: Color,
    primaryContainer: Color,
    secondary: Color,
    background: Color = Color(0xFF050811),
    surface: Color = Color(0xFF0A101E),
    surfaceContainer: Color = Color(0xFF11192B),
    surfaceContainerHigh: Color = Color(0xFF172238),
    outline: Color = primary.copy(alpha = 0.32f)
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryContainer,
    onPrimaryContainer = Color.White,
    secondary = secondary,
    onSecondary = Color(0xFF050912),
    secondaryContainer = primaryContainer,
    onSecondaryContainer = Color.White,
    tertiary = Color.White,
    onTertiary = Color(0xFF050912),
    background = background,
    onBackground = Color(0xFFF8FAFC),
    surface = surface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = surfaceContainerHigh,
    onSurfaceVariant = Color(0xFFA5B4CE),
    surfaceContainerLowest = background,
    surfaceContainerLow = surface,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    outline = outline,
    error = DarkError,
    onError = Color.White
)

private fun colorSchemeFor(style: AppThemeStyle): ColorScheme = when (style) {
    AppThemeStyle.DARK -> DarkColors
    AppThemeStyle.LIGHT -> LightColors
    AppThemeStyle.GAMING_ORANGE -> darkAccentScheme(
        primary = Color(0xFFFF6B00),
        primaryContainer = Color(0xFF5A2500),
        secondary = Color(0xFFFFB020),
        background = Color(0xFF0B0705),
        surface = Color(0xFF140D09),
        surfaceContainer = Color(0xFF1E140E),
        surfaceContainerHigh = Color(0xFF281B13)
    )
    AppThemeStyle.NEON_BLUE -> darkAccentScheme(
        primary = Color(0xFF00C2FF),
        primaryContainer = Color(0xFF003B5C),
        secondary = Color(0xFF38BDF8),
        background = Color(0xFF030914),
        surface = Color(0xFF071326),
        surfaceContainer = Color(0xFF0C1D38),
        surfaceContainerHigh = Color(0xFF12274A)
    )
    AppThemeStyle.CYBER_PURPLE -> darkAccentScheme(
        primary = Color(0xFFA855F7),
        primaryContainer = Color(0xFF3B1366),
        secondary = Color(0xFFEC4899),
        background = Color(0xFF090512),
        surface = Color(0xFF120B22),
        surfaceContainer = Color(0xFF1B1233),
        surfaceContainerHigh = Color(0xFF251845)
    )
    AppThemeStyle.GAMING_RED -> darkAccentScheme(
        primary = Color(0xFFEF4444),
        primaryContainer = Color(0xFF601212),
        secondary = Color(0xFFF97316),
        background = Color(0xFF0C0506),
        surface = Color(0xFF170B0D),
        surfaceContainer = Color(0xFF221114),
        surfaceContainerHigh = Color(0xFF2E171B)
    )
    AppThemeStyle.GOLD_PREMIUM -> darkAccentScheme(
        primary = Color(0xFFEAB308),
        primaryContainer = Color(0xFF523C00),
        secondary = Color(0xFFFDE047),
        background = Color(0xFF080704),
        surface = Color(0xFF121009),
        surfaceContainer = Color(0xFF1C180E),
        surfaceContainerHigh = Color(0xFF272113)
    )
    AppThemeStyle.DARK_NEON -> darkAccentScheme(
        primary = Color(0xFF10B981),
        primaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFF22D3EE),
        background = Color(0xFF030A09),
        surface = Color(0xFF071412),
        surfaceContainer = Color(0xFF0C1F1C),
        surfaceContainerHigh = Color(0xFF112B27)
    )
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HAGamingProTheme(
    darkTheme: Boolean = true,
    themeStyle: AppThemeStyle = if (darkTheme) AppThemeStyle.DARK else AppThemeStyle.LIGHT,
    content: @Composable () -> Unit
) {
    val resolvedStyle = if (themeStyle == AppThemeStyle.DARK && !darkTheme) {
        AppThemeStyle.LIGHT
    } else {
        themeStyle
    }
    val colorScheme = colorSchemeFor(resolvedStyle)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
