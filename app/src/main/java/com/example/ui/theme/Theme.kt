package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CamBuzzLightColors = lightColorScheme(
    primary = HiveInk,
    onPrimary = Color.White,
    primaryContainer = HoneyBright,
    onPrimaryContainer = HiveInk,
    secondary = AccentOrange,
    onSecondary = Color.White,
    secondaryContainer = HoneySoft,
    onSecondaryContainer = HiveInk,
    tertiary = TagPurpleFg,
    tertiaryContainer = TagPurpleBg,
    onTertiaryContainer = TagPurpleFg,
    background = HiveCream,
    onBackground = HiveInk,
    surface = HiveSurface,
    onSurface = HiveInk,
    surfaceVariant = HiveTint,
    onSurfaceVariant = HiveMuted,
    outline = HiveBorder,
    outlineVariant = HiveBorder,
    error = AccentDanger,
    onError = Color.White,
    errorContainer = AccentDangerBg,
    onErrorContainer = AccentDanger
)

private val CamBuzzDarkColors = darkColorScheme(
    primary = HoneyPrimary,
    onPrimary = HiveInk,
    primaryContainer = HoneyDeep,
    onPrimaryContainer = HoneyBright,
    secondary = AccentOrange,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkText,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFFFB4AB),
    onError = AccentDanger
)

val CamBuzzShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun CamBuzzTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) CamBuzzDarkColors else CamBuzzLightColors,
        typography = CamBuzzTypography,
        shapes = CamBuzzShapes,
        content = content
    )
}
