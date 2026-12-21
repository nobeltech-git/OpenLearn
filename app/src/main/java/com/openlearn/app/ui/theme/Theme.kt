package com.openlearn.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.R

/**
 * Brand palette used by the chunky, playful components (buttons with a 3D "lip", stat pills,
 * progress bars, unit banners). It is provided through [LocalBrand] so every screen can use it.
 */
@Immutable
data class BrandColors(
    val green: Color,
    val onGreen: Color,
    val greenDark: Color,
    val greenSoft: Color,
    val onGreenSoft: Color,
    val yellow: Color,
    val onYellow: Color,
    val yellowDark: Color,
    val yellowSoft: Color,
    val onYellowSoft: Color,
    val orange: Color,
    val orangeDark: Color,
    val orangeSoft: Color,
    val onOrangeSoft: Color,
    val sky: Color,
    val skyDark: Color,
    val skySoft: Color,
    val onSkySoft: Color,
    val rose: Color,
    val roseDark: Color,
    val roseSoft: Color,
    val onRoseSoft: Color,
    val violet: Color,
    val violetDark: Color,
    val violetSoft: Color,
    val onVioletSoft: Color,
    val red: Color,
    val onRed: Color,
    val redDark: Color,
    val redSoft: Color,
    val onRedSoft: Color,
    val lip: Color,
    val cardBorder: Color,
    val navBorder: Color,
)

private val LightBrand = BrandColors(
    // Monochrome palette: black / greys / white everywhere (red kept only for errors & hearts).
    green = Color(0xFF111111), onGreen = Color(0xFFFFFFFF), greenDark = Color(0xFF000000),
    greenSoft = Color(0xFFEDEDED), onGreenSoft = Color(0xFF111111),
    yellow = Color(0xFF4A4A4A), onYellow = Color(0xFFFFFFFF), yellowDark = Color(0xFF2E2E2E),
    yellowSoft = Color(0xFFF0F0F0), onYellowSoft = Color(0xFF1A1A1A),
    orange = Color(0xFF5E5E5E), orangeDark = Color(0xFF3D3D3D), orangeSoft = Color(0xFFF1F1F1),
    onOrangeSoft = Color(0xFF1A1A1A),
    sky = Color(0xFF3A3A3A), skyDark = Color(0xFF1F1F1F), skySoft = Color(0xFFE9E9E9),
    onSkySoft = Color(0xFF111111),
    rose = Color(0xFF6B6B6B), roseDark = Color(0xFF484848), roseSoft = Color(0xFFECECEC),
    onRoseSoft = Color(0xFF161616),
    violet = Color(0xFF262626), violetDark = Color(0xFF111111), violetSoft = Color(0xFFE7E7E7),
    onVioletSoft = Color(0xFF111111),
    red = Color(0xFFB3261E), onRed = Color(0xFFFFFFFF), redDark = Color(0xFF8C1D18),
    redSoft = Color(0xFFF3E7E6), onRedSoft = Color(0xFF5E1315),
    lip = Color(0xFFD9D9D9), cardBorder = Color(0xFFDEDEDE), navBorder = Color(0xFFDEDEDE),
)

private val DarkBrand = BrandColors(
    green = Color(0xFFFFFFFF), onGreen = Color(0xFF111111), greenDark = Color(0xFFBDBDBD),
    greenSoft = Color(0xFF2A2A2A), onGreenSoft = Color(0xFFFFFFFF),
    yellow = Color(0xFFCFCFCF), onYellow = Color(0xFF111111), yellowDark = Color(0xFF9A9A9A),
    yellowSoft = Color(0xFF333333), onYellowSoft = Color(0xFFFFFFFF),
    orange = Color(0xFFB5B5B5), orangeDark = Color(0xFF8A8A8A), orangeSoft = Color(0xFF2E2E2E),
    onOrangeSoft = Color(0xFFFFFFFF),
    sky = Color(0xFFD6D6D6), skyDark = Color(0xFF9E9E9E), skySoft = Color(0xFF262626),
    onSkySoft = Color(0xFFFFFFFF),
    rose = Color(0xFFABABAB), roseDark = Color(0xFF7D7D7D), roseSoft = Color(0xFF2B2B2B),
    onRoseSoft = Color(0xFFFFFFFF),
    violet = Color(0xFFE8E8E8), violetDark = Color(0xFFB0B0B0), violetSoft = Color(0xFF303030),
    onVioletSoft = Color(0xFFFFFFFF),
    red = Color(0xFFFF8A80), onRed = Color(0xFF3A0608), redDark = Color(0xFFC44145),
    redSoft = Color(0xFF4A1B1D), onRedSoft = Color(0xFFFFC9CA),
    lip = Color(0xFF2E2E2E), cardBorder = Color(0xFF333333), navBorder = Color(0xFF333333),
)

val LocalBrand = staticCompositionLocalOf { LightBrand }

private val LightColors = lightColorScheme(
    primary = Color(0xFF111111),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDEDED),
    onPrimaryContainer = Color(0xFF111111),
    secondary = LightBrand.sky,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = LightBrand.skySoft,
    onSecondaryContainer = LightBrand.onSkySoft,
    tertiary = LightBrand.violet,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = LightBrand.violetSoft,
    onTertiaryContainer = LightBrand.onVioletSoft,
    error = LightBrand.red,
    onError = LightBrand.onRed,
    errorContainer = LightBrand.redSoft,
    onErrorContainer = LightBrand.onRedSoft,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF5C5C5C),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFFDCDCDC),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF111111),
    inverseOnSurface = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE8E8E8),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFFE7E7E7),
    surfaceContainerHighest = Color(0xFFDDDDDD),
    surfaceTint = Color(0xFF111111),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF111111),
    primaryContainer = Color(0xFF2A2A2A),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = DarkBrand.sky,
    onSecondary = Color(0xFF06263A),
    secondaryContainer = DarkBrand.skySoft,
    onSecondaryContainer = DarkBrand.onSkySoft,
    tertiary = DarkBrand.violet,
    onTertiary = Color(0xFF1D0F45),
    tertiaryContainer = DarkBrand.violetSoft,
    onTertiaryContainer = DarkBrand.onVioletSoft,
    error = DarkBrand.red,
    onError = DarkBrand.onRed,
    errorContainer = DarkBrand.redSoft,
    onErrorContainer = DarkBrand.onRedSoft,
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF111111),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1C1C1C),
    onSurfaceVariant = Color(0xFFB5B5B5),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFF3A3A3A),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF111111),
    inversePrimary = Color(0xFF111111),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF2A2A2A),
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = Color(0xFF1C1C1C),
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = Color(0xFF2E2E2E),
    surfaceTint = Color(0xFFFFFFFF),
)

val OpenLearnShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

// ------------------------------------------------------------------ typography

@OptIn(ExperimentalTextApi::class)
private fun nunito(weight: Int, fontWeight: FontWeight): Font =
    Font(
        resId = R.font.nunito,
        weight = fontWeight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )

private val Nunito = FontFamily(
    nunito(400, FontWeight.Normal),
    nunito(500, FontWeight.Medium),
    nunito(600, FontWeight.SemiBold),
    nunito(700, FontWeight.Bold),
    nunito(800, FontWeight.ExtraBold),
    nunito(900, FontWeight.Black),
)

private fun TextStyle.nunito(weight: FontWeight, size: Int, lineHeight: Int, spacing: Double = 0.0) = copy(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = spacing.sp,
)

private val OpenLearnTypography = Typography(
    displayLarge = TextStyle.Default.nunito(FontWeight.Black, 42, 48, -0.8),
    displayMedium = TextStyle.Default.nunito(FontWeight.Black, 36, 42, -0.6),
    displaySmall = TextStyle.Default.nunito(FontWeight.Black, 30, 36, -0.4),
    headlineLarge = TextStyle.Default.nunito(FontWeight.ExtraBold, 28, 34, -0.3),
    headlineMedium = TextStyle.Default.nunito(FontWeight.ExtraBold, 24, 30, -0.2),
    headlineSmall = TextStyle.Default.nunito(FontWeight.ExtraBold, 21, 27),
    titleLarge = TextStyle.Default.nunito(FontWeight.ExtraBold, 20, 26),
    titleMedium = TextStyle.Default.nunito(FontWeight.Bold, 17, 23),
    titleSmall = TextStyle.Default.nunito(FontWeight.Bold, 15, 20),
    bodyLarge = TextStyle.Default.nunito(FontWeight.Medium, 16, 23),
    bodyMedium = TextStyle.Default.nunito(FontWeight.Medium, 14, 20),
    bodySmall = TextStyle.Default.nunito(FontWeight.Medium, 12, 17),
    labelLarge = TextStyle.Default.nunito(FontWeight.Bold, 14, 18, 0.1),
    labelMedium = TextStyle.Default.nunito(FontWeight.Bold, 12, 16, 0.2),
    labelSmall = TextStyle.Default.nunito(FontWeight.Bold, 11, 14, 0.3),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenLearnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val brand = if (darkTheme) DarkBrand else LightBrand
    androidx.compose.runtime.CompositionLocalProvider(LocalBrand provides brand) {
        MaterialExpressiveTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            motionScheme = MotionScheme.expressive(),
            shapes = OpenLearnShapes,
            typography = OpenLearnTypography,
            content = content,
        )
    }
}

// ------------------------------------------------------------------ unit palettes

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
    // Greyscale ramp (no coloured accents anywhere in the app).
    PaletteSpec(0xFFECECEC, 0xFF111111, 0xFF111111, 0xFF262626, 0xFFFFFFFF, 0xFFFFFFFF),
    PaletteSpec(0xFFE2E2E2, 0xFF161616, 0xFF2B2B2B, 0xFF2E2E2E, 0xFFFFFFFF, 0xFFD6D6D6),
    PaletteSpec(0xFFD8D8D8, 0xFF1A1A1A, 0xFF3A3A3A, 0xFF363636, 0xFFFFFFFF, 0xFFCFCFCF),
    PaletteSpec(0xFFCFCFCF, 0xFF161616, 0xFF484848, 0xFF3D3D3D, 0xFFFFFFFF, 0xFFC2C2C2),
    PaletteSpec(0xFFC6C6C6, 0xFF111111, 0xFF555555, 0xFF454545, 0xFFFFFFFF, 0xFFB5B5B5),
    PaletteSpec(0xFFBBBBBB, 0xFF111111, 0xFF666666, 0xFF4D4D4D, 0xFFFFFFFF, 0xFFABABAB),
    PaletteSpec(0xFFB1B1B1, 0xFF111111, 0xFF737373, 0xFF555555, 0xFF111111, 0xFF9E9E9E),
    PaletteSpec(0xFFA8A8A8, 0xFF111111, 0xFF808080, 0xFF5E5E5E, 0xFF111111, 0xFF8A8A8A),
    PaletteSpec(0xFF9E9E9E, 0xFF111111, 0xFF8C8C8C, 0xFF666666, 0xFF111111, 0xFF7A7A7A),
    PaletteSpec(0xFF949494, 0xFF111111, 0xFF9A9A9A, 0xFF707070, 0xFF111111, 0xFF6E6E6E),
)

fun unitPalette(index: Int, dark: Boolean): UnitPalette {
    val spec = UnitPalettes[((index % UnitPalettes.size) + UnitPalettes.size) % UnitPalettes.size]
    return if (dark) {
        UnitPalette(Color(spec.darkContainer), Color(spec.darkOn), Color(spec.darkAccent))
    } else {
        UnitPalette(Color(spec.lightContainer), Color(spec.lightOn), Color(spec.lightAccent))
    }
}
