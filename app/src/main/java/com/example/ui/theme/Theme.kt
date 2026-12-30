package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DrishtiLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = GoldPrimary,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = SlateSecondary,
    onTertiary = Color.White,
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = OnSlateContainer,
    background = ParchmentBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceWarmLow,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceWarmLow,
    surfaceContainer = SurfaceWarmHigh,
    surfaceContainerHigh = Color(0xFFE6DEC9),
    outline = OutlineWarm,
    outlineVariant = OutlineSubtle,
    error = LiveCrimson,
    onError = Color.White,
    errorContainer = LiveContainer,
    onErrorContainer = LiveCrimson
)

private val DrishtiDarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = NavyDeep,
    primaryContainer = Color(0xFF3E3007),
    onPrimaryContainer = GoldContainer,
    secondary = Color(0xFF8DB4DE),
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF1A3656),
    onSecondaryContainer = Color(0xFFD5E6FA),
    tertiary = Color(0xFFA7C4BC),
    onTertiary = NavyDeep,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF1E3758),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1B304D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF6B1A15),
    onErrorContainer = Color(0xFFFFDAD6)
)

val DrishtiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DrishtiAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Keep intentional branded navy & gold theme instead of generic wallpaper dynamic colors
    val colorScheme = if (darkTheme) DrishtiDarkColorScheme else DrishtiLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DrishtiTypography,
        shapes = DrishtiShapes,
        content = content
    )
}
