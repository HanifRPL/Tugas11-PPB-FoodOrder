package com.foodorder.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.foodorder.app.domain.ThemeMode

private val LightColors = lightColorScheme(
    primary = Coral,
    onPrimary = Navy,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDAD3),
    onPrimaryContainer = Navy,
    secondary = Navy,
    onSecondary = Cream,
    secondaryContainer = CreamDark,
    onSecondaryContainer = Navy,
    background = Cream,
    onBackground = Navy,
    surface = CreamLight,
    onSurface = Navy,
    surfaceVariant = CreamDark,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF4A5470),
    outline = androidx.compose.ui.graphics.Color(0xFF8A8FA0),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFFD8C9B3),
    error = Danger,
    onError = androidx.compose.ui.graphics.Color.White,
    surfaceContainerLowest = CreamLowest,
    surfaceContainerLow = CreamLight,
    surfaceContainer = CreamLight,
    surfaceContainerHigh = CreamHigh,
    surfaceContainerHighest = CreamDark
)

private val DarkColors = darkColorScheme(
    primary = Coral,
    onPrimary = NavyNight,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF7A3A31),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDAD3),
    secondary = NavyNight,
    onSecondary = Cream,
    secondaryContainer = NavySoft,
    onSecondaryContainer = Cream,
    background = NavyDeep,
    onBackground = Cream,
    surface = Navy,
    onSurface = Cream,
    surfaceVariant = NavySoft,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFCBBFAE),
    outline = androidx.compose.ui.graphics.Color(0xFF8A93AB),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF3A4766),
    error = DangerLight,
    onError = androidx.compose.ui.graphics.Color(0xFF690005),
    surfaceContainerLowest = NavyNight,
    surfaceContainerLow = Navy,
    surfaceContainer = Navy,
    surfaceContainerHigh = NavySoft,
    surfaceContainerHighest = NavySoft
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FoodOrderTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false // top bars are always navy
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
