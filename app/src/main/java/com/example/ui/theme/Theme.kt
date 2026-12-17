package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = HighwayGreenLight,
    onPrimary = OnHighwayGreenLight,
    primaryContainer = HighwayGreenContainerLight,
    onPrimaryContainer = OnHighwayGreenContainerLight,
    secondary = SafetyAmberLight,
    onSecondary = OnSafetyAmberLight,
    secondaryContainer = SafetyAmberContainerLight,
    onSecondaryContainer = OnSafetyAmberContainerLight,
    tertiary = BlueprintSteelLight,
    onTertiary = OnBlueprintSteelLight,
    tertiaryContainer = BlueprintSteelContainerLight,
    onTertiaryContainer = OnBlueprintSteelContainerLight,
    background = FieldBackgroundLight,
    onBackground = FieldOnSurfaceLight,
    surface = FieldSurfaceLight,
    onSurface = FieldOnSurfaceLight,
    surfaceVariant = FieldSurfaceVariantLight,
    onSurfaceVariant = FieldOnSurfaceVariantLight,
    surfaceContainerHigh = FieldSurfaceContainerHighLight,
    outline = FieldOutlineLight,
    outlineVariant = FieldOutlineVariantLight,
    error = AlertRedLight,
    onError = OnAlertRedLight,
    errorContainer = AlertRedContainerLight,
    onErrorContainer = OnAlertRedContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = HighwayGreenDark,
    onPrimary = OnHighwayGreenDark,
    primaryContainer = HighwayGreenContainerDark,
    onPrimaryContainer = OnHighwayGreenContainerDark,
    secondary = SafetyAmberDark,
    onSecondary = OnSafetyAmberDark,
    secondaryContainer = SafetyAmberContainerDark,
    onSecondaryContainer = OnSafetyAmberContainerDark,
    tertiary = BlueprintSteelDark,
    onTertiary = OnBlueprintSteelDark,
    tertiaryContainer = BlueprintSteelContainerDark,
    onTertiaryContainer = OnBlueprintSteelContainerDark,
    background = FieldBackgroundDark,
    onBackground = FieldOnSurfaceDark,
    surface = FieldSurfaceDark,
    onSurface = FieldOnSurfaceDark,
    surfaceVariant = FieldSurfaceVariantDark,
    onSurfaceVariant = FieldOnSurfaceVariantDark,
    surfaceContainerHigh = FieldSurfaceContainerHighDark,
    outline = FieldOutlineDark,
    outlineVariant = FieldOutlineVariantDark,
    error = AlertRedDark,
    onError = OnAlertRedDark,
    errorContainer = AlertRedContainerDark,
    onErrorContainer = OnAlertRedContainerDark
)

private val PostCalcShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PostCalcTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val diagramColors = if (darkTheme) DarkDiagramColors else LightDiagramColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalDiagramColors provides diagramColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PostCalcTypography,
            shapes = PostCalcShapes,
            content = content
        )
    }
}
