package com.francisco.servidocpro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.francisco.servidocpro.data.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F4C81),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E8FA),
    onPrimaryContainer = Color(0xFF072A49),
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF3EE),
    onSecondaryContainer = Color(0xFF00332C),
    tertiary = Color(0xFF6A3FB5),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE5FA),
    onTertiaryContainer = Color(0xFF2A0F5C),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF141B24),
    surface = Color.White,
    onSurface = Color(0xFF141B24),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF445061),
    outline = Color(0xFFC4CDDA),
    outlineVariant = Color(0xFFDDE3EC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F4F8),
    surfaceContainerHigh = Color(0xFFEBEFF4),
    surfaceContainerHighest = Color(0xFFE5EAF0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6BB4F8),
    onPrimary = Color(0xFF042645),
    primaryContainer = Color(0xFF113C66),
    onPrimaryContainer = Color(0xFFD6E8FA),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF003630),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFCFF3EE),
    tertiary = Color(0xFFC6B1F0),
    onTertiary = Color(0xFF2A0F5C),
    tertiaryContainer = Color(0xFF3E2A6B),
    onTertiaryContainer = Color(0xFFEDE5FA),
    background = Color(0xFF0F141B),
    onBackground = Color(0xFFE7EDF5),
    surface = Color(0xFF161D26),
    onSurface = Color(0xFFE7EDF5),
    surfaceVariant = Color(0xFF212B38),
    onSurfaceVariant = Color(0xFFA9B7C9),
    outline = Color(0xFF3C4C61),
    outlineVariant = Color(0xFF2A3646),
    surfaceContainerLowest = Color(0xFF0B1016),
    surfaceContainerLow = Color(0xFF131A22),
    surfaceContainer = Color(0xFF18202A),
    surfaceContainerHigh = Color(0xFF1E2731),
    surfaceContainerHighest = Color(0xFF26303C)
)

/** true si el tema efectivo es oscuro (considera "Sistema"). */
@Composable
fun isAppInDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun ServiDocProTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkColors else LightColors,
        content = content
    )
}
