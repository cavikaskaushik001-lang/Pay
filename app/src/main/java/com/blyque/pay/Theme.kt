package com.blyque.pay

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

enum class ThemeMode(val label: String) { System("System"), Light("Light"), Dark("Dark") }

/** p = main brand colour, p2 = gradient end, sDark/sLight = icon + highlight colour per mode, h1/h2 = hero card gradient. */
enum class Accent(
    val label: String,
    val p: Color, val p2: Color,
    val sDark: Color, val sLight: Color,
    val h1: Color, val h2: Color
) {
    Blue("Blue", Color(0xFF007AFF), Color(0xFF0051D5), Color(0xFF0A84FF), Color(0xFF007AFF), Color(0xFF007AFF), Color(0xFF00245C))
}

@Immutable
class BlyqueColors(
    val dark: Boolean,
    val bg: Color,            // screen background
    val surface: Color,       // cards, panels, bottom bar
    val surfaceHigh: Color,   // icon wells, inactive tracks
    val elevated: Color,      // dialogs
    val border: Color,        // hairlines
    val outline: Color,       // input borders, unchecked controls
    val text: Color,          // primary text
    val textSec: Color,       // secondary text
    val textTer: Color,       // hints, chevrons, inactive nav
    val primary: Color,       // filled controls (switch, selected pill)
    val accent: Color,        // icons / selected nav
    val green: Color,
    val red: Color,
    val grad: Brush,          // buttons, avatars
    val hero: Brush           // balance card
)

fun blyqueColors(dark: Boolean, a: Accent): BlyqueColors {
    val grad = Brush.linearGradient(listOf(a.p, a.p2))
    val hero = Brush.linearGradient(listOf(a.h1, a.h2))
    return if (dark) BlyqueColors(
        dark = true,
        bg = Color(0xFF000000), surface = Color(0xFF111111), surfaceHigh = Color(0xFF1F1F1F), elevated = Color(0xFF1F1F1F),
        border = Color(0xFF2A2A2A), outline = Color(0xFF3D3D3D),
        text = Color(0xFFFFFFFF), textSec = Color(0xFFA6A6A6), textTer = Color(0xFF777777),
        primary = a.p, accent = a.sDark, green = a.p, red = a.p,
        grad = grad, hero = hero
    ) else BlyqueColors(
        dark = false,
        bg = Color(0xFFFFFFFF), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFF0F0F0), elevated = Color(0xFFFFFFFF),
        border = Color(0xFFE6E6E6), outline = Color(0xFFC4C4C4),
        text = Color(0xFF000000), textSec = Color(0xFF595959), textTer = Color(0xFF8A8A8A),
        primary = a.p, accent = a.sLight, green = a.p, red = a.p,
        grad = grad, hero = hero
    )
}

val LocalBlyque = staticCompositionLocalOf<BlyqueColors> { error("BlyqueColors not provided") }

object BQ {
    val c: BlyqueColors
        @Composable @ReadOnlyComposable get() = LocalBlyque.current
}

fun materialScheme(c: BlyqueColors): ColorScheme =
    if (c.dark) darkColorScheme(
        primary = c.primary, onPrimary = Color.White,
        secondary = c.accent, onSecondary = Color.Black,
        background = c.bg, onBackground = c.text,
        surface = c.surface, onSurface = c.text,
        surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.textSec,
        surfaceTint = Color.Transparent,
        outline = c.outline, outlineVariant = c.border,
        error = c.red, onError = Color.Black,
        surfaceContainerLowest = c.bg, surfaceContainerLow = c.surface, surfaceContainer = c.surface,
        surfaceContainerHigh = c.elevated, surfaceContainerHighest = c.surfaceHigh
    ) else lightColorScheme(
        primary = c.primary, onPrimary = Color.White,
        secondary = c.accent, onSecondary = Color.White,
        background = c.bg, onBackground = c.text,
        surface = c.surface, onSurface = c.text,
        surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.textSec,
        surfaceTint = Color.Transparent,
        outline = c.outline, outlineVariant = c.border,
        error = c.red, onError = Color.White,
        surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface, surfaceContainer = c.surface,
        surfaceContainerHigh = c.elevated, surfaceContainerHighest = c.surfaceHigh
    )

/** Coloured glow: strong in dark mode, softer in light mode so it doesn't look muddy on white. */
fun Modifier.glow(c: BlyqueColors, elevation: Dp, shape: Shape): Modifier =
    shadow(
        elevation = elevation / 3,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = .25f),
        spotColor = Color.Black.copy(alpha = .35f)
    )
