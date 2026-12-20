package com.openlearn.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF006C4E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF8DF8C9),
    onPrimaryContainer = Color(0xFF002116),
    secondary = Color(0xFF4B635A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCEE9DE),
    onSecondaryContainer = Color(0xFF082018),
    tertiary = Color(0xFF5B4B8A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE9DDFF),
    onTertiaryContainer = Color(0xFF1C0B4A),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF6FBF4),
    onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDCE5DD),
    onSurfaceVariant = Color(0xFF404943),
    outline = Color(0xFF707972),
    outlineVariant = Color(0xFFBFC9C0),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2B322F),
    inverseOnSurface = Color(0xFFEDF3EC),
    inversePrimary = Color(0xFF70DDB0),
    surfaceDim = Color(0xFFD6DCD5),
    surfaceBright = Color(0xFFF6FBF4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EF),
    surfaceContainer = Color(0xFFEAEFE9),
    surfaceContainerHigh = Color(0xFFE4EAE3),
    surfaceContainerHighest = Color(0xFFDEE4DD),
    surfaceTint = Color(0xFF006C4E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ADBB9),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF00513C),
    onPrimaryContainer = Color(0xFF9DF8D6),
    secondary = Color(0xFFB4CCC0),
    onSecondary = Color(0xFF20352D),
    secondaryContainer = Color(0xFF364B43),
    onSecondaryContainer = Color(0xFFD0E8DC),
    tertiary = Color(0xFFC7C4FF),
    onTertiary = Color(0xFF2D2B60),
    tertiaryContainer = Color(0xFF45427A),
    onTertiaryContainer = Color(0xFFE4DFFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFDEE4DF),
    surface = Color(0xFF0F1512),
    onSurface = Color(0xFFDEE4DF),
    surfaceVariant = Color(0xFF404943),
    onSurfaceVariant = Color(0xFFBFC9C1),
    outline = Color(0xFF89938B),
    outlineVariant = Color(0xFF404943),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDEE4DF),
    inverseOnSurface = Color(0xFF2B322F),
    inversePrimary = Color(0xFF006C4E),
    surfaceDim = Color(0xFF0F1512),
    surfaceBright = Color(0xFF353B38),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B211E),
    surfaceContainerHigh = Color(0xFF252B28),
    surfaceContainerHighest = Color(0xFF303633),
    surfaceTint = Color(0xFF7ADBB9),
)

val OpenLearnShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenLearnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        motionScheme = MotionScheme.expressive(),
        shapes = OpenLearnShapes,
        content = content,
    )
}

data class UnitPalette(
    val container: Color,
    val onContainer: Color,
    val accent: Color,
)

private data class PaletteSpec(
    val lightContainer: Long, val lightOn: Long, val lightAccent: Long,
    val darkContainer: Long, val darkOn: Long, val darkAccent: Long,
)

private val UnitPalettes = listOf(
    PaletteSpec(0xFFC9F5DF, 0xFF00382A, 0xFF007A5A, 0xFF0E3B2D, 0xFFA4F5D6, 0xFF6FE0B8),
    PaletteSpec(0xFFD6E3FF, 0xFF10305F, 0xFF2B5AA8, 0xFF17305A, 0xFFBFD3FF, 0xFF9FC2FF),
    PaletteSpec(0xFFEADDFF, 0xFF32175F, 0xFF6837B0, 0xFF37215C, 0xFFE2D0FF, 0xFFD2B5FF),
    PaletteSpec(0xFFFFE0C7, 0xFF4A2208, 0xFFA84A12, 0xFF4A2912, 0xFFFFD4B5, 0xFFFFB07A),
    PaletteSpec(0xFFFFD9E4, 0xFF4F1028, 0xFFAA2E5F, 0xFF4D1830, 0xFFFFB8CC, 0xFFFFA1BF),
    PaletteSpec(0xFFC7F0EC, 0xFF003735, 0xFF086B67, 0xFF0D3B39, 0xFFA0F0EA, 0xFF74DDD6),
    PaletteSpec(0xFFFFEFB8, 0xFF3F2E00, 0xFF7A5800, 0xFF423507, 0xFFFFE38A, 0xFFF5D466),
    PaletteSpec(0xFFE0DFFF, 0xFF191A5E, 0xFF4443A5, 0xFF2A2960, 0xFFC9C8FF, 0xFFB3B1FF),
    PaletteSpec(0xFFDDF0BC, 0xFF223500, 0xFF4D6816, 0xFF293A0E, 0xFFD3F0A5, 0xFFBFE485),
    PaletteSpec(0xFFFFDAD5, 0xFF4C140D, 0xFFA23A2E, 0xFF4C1C16, 0xFFFFB8AE, 0xFFFFA69A),
)

fun unitPalette(index: Int, dark: Boolean): UnitPalette {
    val spec = UnitPalettes[((index % UnitPalettes.size) + UnitPalettes.size) % UnitPalettes.size]
    return if (dark) {
        UnitPalette(Color(spec.darkContainer), Color(spec.darkOn), Color(spec.darkAccent))
    } else {
        UnitPalette(Color(spec.lightContainer), Color(spec.lightOn), Color(spec.lightAccent))
    }
}
