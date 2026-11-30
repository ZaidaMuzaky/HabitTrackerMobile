package com.porto.habittracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.porto.habittracker.domain.model.AppThemeMode

private val CleanLightColorScheme = lightColorScheme(
    primary = WarmOrange,
    onPrimary = Color.White,
    primaryContainer = WarmOrangeLight,
    onPrimaryContainer = TextPrimary,
    secondary = TealGreen,
    onSecondary = Color.White,
    secondaryContainer = TealLight,
    onSecondaryContainer = TextPrimary,
    tertiary = SoftBlue,
    onTertiary = Color.White,
    tertiaryContainer = SoftBlueLight,
    onTertiaryContainer = TextPrimary,
    background = SoftBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = SoftBackground,
    onSurfaceVariant = TextSecondary,
    outline = SoftDivider,
    outlineVariant = TrackInactive
)

private val CleanDarkColorScheme = darkColorScheme(
    primary = WarmOrange,
    onPrimary = Color.White,
    primaryContainer = DarkWarmOrangeContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = TealMint,
    onSecondary = Color.Black,
    secondaryContainer = DarkTealContainer,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SoftBlue,
    onTertiary = Color.White,
    tertiaryContainer = DarkSoftBlueContainer,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkDivider,
    outlineVariant = DarkTrackInactive
)

@Composable
fun HabitTrackerTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    },
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CleanDarkColorScheme else CleanLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HabitTypography,
        shapes = HabitShapes,
        content = content
    )
}
