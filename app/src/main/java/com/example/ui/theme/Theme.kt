package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NovaDarkColorScheme = darkColorScheme(
    primary = SolarOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF38180E),
    onPrimaryContainer = SolarOrangeGlow,
    secondary = SolarMagenta,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF34103B),
    onSecondaryContainer = Color(0xFFF5D0FE),
    tertiary = SolarEmerald,
    onTertiary = VoidObsidian,
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = VoidObsidian,
    onBackground = TextDarkPrimary,
    surface = VoidObsidian,
    onSurface = TextDarkPrimary,
    surfaceVariant = SurfaceDark1,
    onSurfaceVariant = TextDarkSecondary,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = MidnightCharcoal,
    surfaceContainer = SurfaceDark1,
    surfaceContainerHigh = SurfaceDark2,
    surfaceContainerHighest = SurfaceDark3,
    outline = BorderDark,
    outlineVariant = BorderDarkSubtle,
    error = SolarRose,
    onError = Color.White,
    errorContainer = Color(0xFF4C0519),
    onErrorContainer = Color(0xFFFECDD3),
)

private val NovaLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFAE8FF),
    onSecondaryContainer = Color(0xFF701A75),
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = PearlWhite,
    onBackground = TextLightPrimary,
    surface = PearlWhite,
    onSurface = TextLightPrimary,
    surfaceVariant = SurfaceLight1,
    onSurfaceVariant = TextLightSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SurfaceLight1,
    surfaceContainer = Color(0xFFEFE4DD),
    surfaceContainerHigh = SurfaceLight2,
    surfaceContainerHighest = Color(0xFFE2D6CE),
    outline = BorderLight,
    outlineVariant = Color(0xFFE7DDD6),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
)

val NovaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NovaLiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NovaDarkColorScheme else NovaLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NovaShapes,
        content = content
    )
}
