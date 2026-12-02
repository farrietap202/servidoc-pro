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
    tertiary = Color(0xFF5E35B1),
    onTertiary = Color.White,
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF141B24),
    surface = Color.White,
    onSurface = Color(0xFF141B24),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF445061),
    outline = Color(0xFFCBD4E1)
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
    tertiary = Color(0xFFB39DDB),
    onTertiary = Color(0xFF281052),
    background = Color(0xFF0F141B),
    onBackground = Color(0xFFE7EDF5),
    surface = Color(0xFF161D26),
    onSurface = Color(0xFFE7EDF5),
    surfaceVariant = Color(0xFF212B38),
    onSurfaceVariant = Color(0xFFA9B7C9),
    outline = Color(0xFF344356)
)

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
