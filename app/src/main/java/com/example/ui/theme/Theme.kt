package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import com.example.core.localization.AppLocale
import com.example.core.localization.tr

enum class ThemeMode(val labelId: String, val labelEn: String) {
    SYSTEM("Sistem", "System"),
    LIGHT("Terang", "Light"),
    DARK("Gelap", "Dark");

    fun label(locale: AppLocale = AppLocale.EN): String = tr(locale, labelId, labelEn)
}

data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        success = StatusSuccessLight,
        successContainer = StatusSuccessContainerLight,
        warning = StatusWarningLight,
        warningContainer = StatusWarningContainerLight,
        error = StatusErrorLight,
        errorContainer = StatusErrorContainerLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BlueprintPrimaryLight,
    onPrimary = OnBlueprintPrimaryLight,
    primaryContainer = BlueprintPrimaryContainerLight,
    onPrimaryContainer = OnBlueprintPrimaryContainerLight,
    secondary = OscilloscopeSecondaryLight,
    onSecondary = OnOscilloscopeSecondaryLight,
    secondaryContainer = OscilloscopeSecondaryContainerLight,
    onSecondaryContainer = OnOscilloscopeSecondaryContainerLight,
    tertiary = CopperTertiaryLight,
    onTertiary = OnCopperTertiaryLight,
    tertiaryContainer = CopperTertiaryContainerLight,
    onTertiaryContainer = OnCopperTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = StatusErrorLight,
    errorContainer = StatusErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = BlueprintPrimaryDark,
    onPrimary = OnBlueprintPrimaryDark,
    primaryContainer = BlueprintPrimaryContainerDark,
    onPrimaryContainer = OnBlueprintPrimaryContainerDark,
    secondary = OscilloscopeSecondaryDark,
    onSecondary = OnOscilloscopeSecondaryDark,
    secondaryContainer = OscilloscopeSecondaryContainerDark,
    onSecondaryContainer = OnOscilloscopeSecondaryContainerDark,
    tertiary = CopperTertiaryDark,
    onTertiary = OnCopperTertiaryDark,
    tertiaryContainer = CopperTertiaryContainerDark,
    onTertiaryContainer = OnCopperTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = StatusErrorDark,
    errorContainer = StatusErrorContainerDark
)

val PocketLabShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PocketLabTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        SemanticColors(
            success = StatusSuccessDark,
            successContainer = StatusSuccessContainerDark,
            warning = StatusWarningDark,
            warningContainer = StatusWarningContainerDark,
            error = StatusErrorDark,
            errorContainer = StatusErrorContainerDark
        )
    } else {
        SemanticColors(
            success = StatusSuccessLight,
            successContainer = StatusSuccessContainerLight,
            warning = StatusWarningLight,
            warningContainer = StatusWarningContainerLight,
            error = StatusErrorLight,
            errorContainer = StatusErrorContainerLight
        )
    }

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PocketLabTypography,
            shapes = PocketLabShapes,
            content = content
        )
    }
}
