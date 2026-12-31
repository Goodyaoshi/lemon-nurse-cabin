package io.github.goodyaoshi.lemonnursecabin.ui.theme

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

private val LightColors = lightColorScheme(
    primary = LeafGreen,
    onPrimary = Color.White,
    primaryContainer = LemonSoft,
    onPrimaryContainer = LeafGreenDark,
    secondary = LeafGreenLight,
    onSecondary = Color.White,
    secondaryContainer = SuccessSoft,
    onSecondaryContainer = LeafGreenDark,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberSoft,
    onTertiaryContainer = Color(0xFF5A3412),
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF4EDDD),
    onSurfaceVariant = InkMuted,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFEEE5D2),
    error = Coral,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = Color(0xFF7A281F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFCF5),
    surfaceContainer = Color(0xFFFBF5E8),
    surfaceContainerHigh = Color(0xFFF7F0E1),
    surfaceContainerHighest = Color(0xFFF1E9D8),
    surfaceBright = Color(0xFFFFFCF5),
    surfaceDim = Color(0xFFE8DFCC),
    inverseSurface = Color(0xFF2C3932),
    inverseOnSurface = Color(0xFFF3F2EB),
    inversePrimary = LemonYellow,
    scrim = Color.Black
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF2CF63),
    onPrimary = Color(0xFF2B260E),
    primaryContainer = Color(0xFF3C4D38),
    onPrimaryContainer = Color(0xFFFFE9A3),
    secondary = Color(0xFF9AC7AE),
    onSecondary = Color(0xFF123526),
    secondaryContainer = Color(0xFF234A38),
    onSecondaryContainer = Color(0xFFC6EBD8),
    tertiary = Color(0xFFE9B37A),
    onTertiary = Color(0xFF48280A),
    tertiaryContainer = Color(0xFF5A3618),
    onTertiaryContainer = Color(0xFFFFDDBD),
    background = Color(0xFF111813),
    onBackground = Color(0xFFE8EDE7),
    surface = Color(0xFF17201A),
    onSurface = Color(0xFFE8EDE7),
    surfaceVariant = Color(0xFF2A352D),
    onSurfaceVariant = Color(0xFFB8C4BA),
    outline = Color(0xFF455248),
    outlineVariant = Color(0xFF2E3A31),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceContainerLowest = Color(0xFF0C120E),
    surfaceContainerLow = Color(0xFF141C17),
    surfaceContainer = Color(0xFF1A251E),
    surfaceContainerHigh = Color(0xFF202D25),
    surfaceContainerHighest = Color(0xFF28362D),
    surfaceBright = Color(0xFF34443A),
    surfaceDim = Color(0xFF111813),
    inverseSurface = Color(0xFFE8EDE7),
    inverseOnSurface = Color(0xFF1F2A24),
    inversePrimary = LeafGreen,
    scrim = Color.Black
)

private val CabinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val LocalCabinColors = staticCompositionLocalOf { LightCabinColors }

object CabinTheme {
    val colors: CabinExtraColors
        @Composable get() = LocalCabinColors.current
}

@Composable
fun LemonNurseCabinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extraColors = if (darkTheme) DarkCabinColors else LightCabinColors

    CompositionLocalProvider(LocalCabinColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CabinTypography,
            shapes = CabinShapes,
            content = content
        )
    }
}
