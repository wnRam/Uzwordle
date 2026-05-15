package uz.angrykitten.uzwordle.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = UzTeal,
    onPrimary = Color.White,
    primaryContainer = UzTealLight,
    onPrimaryContainer = Color.White,
    secondary = UzGold,
    onSecondary = Color.White,
    secondaryContainer = UzGoldLight,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = UzTealDark,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = CardLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = TileBorderLight,
    outlineVariant = TileBorderFilledLight
)

private val DarkColorScheme = darkColorScheme(
    primary = UzTealLight,
    onPrimary = Color.White,
    primaryContainer = UzTealDark,
    onPrimaryContainer = Color.White,
    secondary = UzGoldLight,
    onSecondary = TextPrimaryDark,
    secondaryContainer = UzGold,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = UzTealLight,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = TileBorderDark,
    outlineVariant = TileBorderFilledDark
)

/** Custom game-specific colors accessible via LocalGameColors. */
data class GameColors(
    val tileCorrect: Color,
    val tilePresent: Color,
    val tileAbsent: Color,
    val tileEmpty: Color,
    val tileBorder: Color,
    val tileBorderFilled: Color,
    val tileTextDefault: Color,
    val tileTextEvaluated: Color,
    val keyDefault: Color,
    val keyCorrect: Color,
    val keyPresent: Color,
    val keyAbsent: Color,
    val keyText: Color
)

val LightGameColors = GameColors(
    tileCorrect = TileCorrectLight,
    tilePresent = TilePresentLight,
    tileAbsent = TileAbsentLight,
    tileEmpty = TileEmptyLight,
    tileBorder = TileBorderLight,
    tileBorderFilled = TileBorderFilledLight,
    tileTextDefault = TextPrimaryLight,
    tileTextEvaluated = Color.White,
    keyDefault = KeyDefaultLight,
    keyCorrect = KeyCorrectLight,
    keyPresent = KeyPresentLight,
    keyAbsent = KeyAbsentLight,
    keyText = KeyTextLight
)

val DarkGameColors = GameColors(
    tileCorrect = TileCorrectDark,
    tilePresent = TilePresentDark,
    tileAbsent = TileAbsentDark,
    tileEmpty = TileEmptyDark,
    tileBorder = TileBorderDark,
    tileBorderFilled = TileBorderFilledDark,
    tileTextDefault = TextPrimaryDark,
    tileTextEvaluated = Color.White,
    keyDefault = KeyDefaultDark,
    keyCorrect = KeyCorrectDark,
    keyPresent = KeyPresentDark,
    keyAbsent = KeyAbsentDark,
    keyText = KeyTextDark
)

val LocalGameColors = compositionLocalOf { LightGameColors }

@Composable
fun UzWordleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val gameColors = if (darkTheme) DarkGameColors else LightGameColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalGameColors provides gameColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
