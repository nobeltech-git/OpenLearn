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
    green = Color(0xFF2FBE5A), onGreen = Color(0xFFFFFFFF), greenDark = Color(0xFF1E9645),
    greenSoft = Color(0xFFD8F6E0), onGreenSoft = Color(0xFF0B3A1C),
    yellow = Color(0xFFFFC42E), onYellow = Color(0xFF3D2C00), yellowDark = Color(0xFFD99E00),
    yellowSoft = Color(0xFFFFF1CC), onYellowSoft = Color(0xFF573D00),
    orange = Color(0xFFFF8B2C), orangeDark = Color(0xFFD96A0E), orangeSoft = Color(0xFFFFE8D3),
    onOrangeSoft = Color(0xFF5A2B00),
    sky = Color(0xFF22A7F0), skyDark = Color(0xFF1484C2), skySoft = Color(0xFFD8F0FF),
    onSkySoft = Color(0xFF093651),
    rose = Color(0xFFFF5478), roseDark = Color(0xFFD93A5E), roseSoft = Color(0xFFFFDFE7),
    onRoseSoft = Color(0xFF5C1024),
    violet = Color(0xFF8A5CF5), violetDark = Color(0xFF6B3FD4), violetSoft = Color(0xFFECE3FF),
    onVioletSoft = Color(0xFF2D1568),
    red = Color(0xFFE5484D), onRed = Color(0xFFFFFFFF), redDark = Color(0xFFBF3439),
    redSoft = Color(0xFFFFE2E2), onRedSoft = Color(0xFF5E1315),
    lip = Color(0xFFDCE4DC), cardBorder = Color(0xFFE1E8E0), navBorder = Color(0xFFE1E8E0),
)

private val DarkBrand = BrandColors(
    green = Color(0xFF4ED47C), onGreen = Color(0xFF06301A), greenDark = Color(0xFF2B9F55),
    greenSoft = Color(0xFF1B4529), onGreenSoft = Color(0xFFBDF5CE),
    yellow = Color(0xFFFFCE4A), onYellow = Color(0xFF3D2C00), yellowDark = Color(0xFFC99912),
    yellowSoft = Color(0xFF3F330F), onYellowSoft = Color(0xFFFFE9A8),
    orange = Color(0xFFFF9A45), orangeDark = Color(0xFFC96A16), orangeSoft = Color(0xFF44290F),
    onOrangeSoft = Color(0xFFFFD9B8),
    sky = Color(0xFF45B8F5), skyDark = Color(0xFF1F86C0), skySoft = Color(0xFF123247),
    onSkySoft = Color(0xFFBFE6FF),
    rose = Color(0xFFFF6B8B), roseDark = Color(0xFFC94464), roseSoft = Color(0xFF451B27),
    onRoseSoft = Color(0xFFFFC9D6),
    violet = Color(0xFFA483FF), violetDark = Color(0xFF7654D6), violetSoft = Color(0xFF2C1F52),
    onVioletSoft = Color(0xFFDDD0FF),
    red = Color(0xFFFF6B6F), onRed = Color(0xFF3A0608), redDark = Color(0xFFC44145),
    redSoft = Color(0xFF4A1B1D), onRedSoft = Color(0xFFFFC9CA),
    lip = Color(0xFF24312A), cardBorder = Color(0xFF24332B), navBorder = Color(0xFF223129),
)

val LocalBrand = staticCompositionLocalOf { LightBrand }

private val LightColors = lightColorScheme(
    primary = LightBrand.green,
    onPrimary = LightBrand.onGreen,
    primaryContainer = LightBrand.greenSoft,
    onPrimaryContainer = LightBrand.onGreenSoft,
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
    background = Color(0xFFF6FAF5),
    onBackground = Color(0xFF16251B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF16251B),
    surfaceVariant = Color(0xFFE9F0E8),
    onSurfaceVariant = Color(0xFF58685D),
    outline = Color(0xFF7C8C81),
    outlineVariant = Color(0xFFD5DFD4),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF1D2B22),
    inverseOnSurface = Color(0xFFEDF5EE),
    inversePrimary = Color(0xFF7BE09A),
    surfaceDim = Color(0xFFDCE5DB),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EF),
    surfaceContainer = Color(0xFFE9F0E8),
    surfaceContainerHigh = Color(0xFFE1EAE0),
    surfaceContainerHighest = Color(0xFFD8E3D7),
    surfaceTint = LightBrand.green,
)

private val DarkColors = darkColorScheme(
    primary = DarkBrand.green,
    onPrimary = DarkBrand.onGreen,
    primaryContainer = DarkBrand.greenSoft,
    onPrimaryContainer = DarkBrand.onGreenSoft,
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
    background = Color(0xFF0D1511),
    onBackground = Color(0xFFE4EFE7),
    surface = Color(0xFF141F19),
    onSurface = Color(0xFFE4EFE7),
    surfaceVariant = Color(0xFF1C2A23),
    onSurfaceVariant = Color(0xFFA3B5A8),
    outline = Color(0xFF7E9185),
    outlineVariant = Color(0xFF33443A),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE4EFE7),
    inverseOnSurface = Color(0xFF1D2B22),
    inversePrimary = Color(0xFF1E9645),
    surfaceDim = Color(0xFF0D1511),
    surfaceBright = Color(0xFF2A3A31),
    surfaceContainerLowest = Color(0xFF0A110D),
    surfaceContainerLow = Color(0xFF18241E),
    surfaceContainer = Color(0xFF1C2A23),
    surfaceContainerHigh = Color(0xFF223129),
    surfaceContainerHighest = Color(0xFF2A3A31),
    surfaceTint = DarkBrand.green,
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
    PaletteSpec(0xFFD8F6E0, 0xFF0B3A1C, 0xFF1F9645, 0xFF183F27, 0xFFB4F2C8, 0xFF4ED47C),
    PaletteSpec(0xFFD8F0FF, 0xFF093651, 0xFF1484C2, 0xFF123247, 0xFFBFE6FF, 0xFF45B8F5),
    PaletteSpec(0xFFECE3FF, 0xFF2D1568, 0xFF6B3FD4, 0xFF2C1F52, 0xFFDDD0FF, 0xFFA483FF),
    PaletteSpec(0xFFFFE8D3, 0xFF5A2B00, 0xFFD96A0E, 0xFF44290F, 0xFFFFD9B8, 0xFFFFA04F),
    PaletteSpec(0xFFFFDFE7, 0xFF5C1024, 0xFFD93A5E, 0xFF451B27, 0xFFFFC9D6, 0xFFFF7391),
    PaletteSpec(0xFFD3F3EF, 0xFF063B37, 0xFF0E8A80, 0xFF0F3A36, 0xFFB6F0EA, 0xFF3CCFC3),
    PaletteSpec(0xFFFFF1CC, 0xFF573D00, 0xFFD99E00, 0xFF3F330F, 0xFFFFE9A8, 0xFFFFCE4A),
    PaletteSpec(0xFFE0E4FF, 0xFF1A2260, 0xFF4453C4, 0xFF212A5C, 0xFFCBD2FF, 0xFF8A97FF),
    PaletteSpec(0xFFE8F5CC, 0xFF2B3D06, 0xFF66871A, 0xFF2A3A10, 0xFFD8F0A2, 0xFFA5CC4C),
    PaletteSpec(0xFFFFE3DC, 0xFF571C11, 0xFFCC4B34, 0xFF4A1E15, 0xFFFFC9BE, 0xFFFF8B72),
)

fun unitPalette(index: Int, dark: Boolean): UnitPalette {
    val spec = UnitPalettes[((index % UnitPalettes.size) + UnitPalettes.size) % UnitPalettes.size]
    return if (dark) {
        UnitPalette(Color(spec.darkContainer), Color(spec.darkOn), Color(spec.darkAccent))
    } else {
        UnitPalette(Color(spec.lightContainer), Color(spec.lightOn), Color(spec.lightAccent))
    }
}
