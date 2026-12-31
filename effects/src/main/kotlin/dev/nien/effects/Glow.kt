package dev.nien.effects

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.hypot

/**
 * A faint glow from both upper corners that fades out in the upper third of the screen. It colors the
 * space behind the title and leaves lists and the toolbar calm.
 *
 * @param background the color that is already behind the glow.
 */
@Composable
fun Modifier.glow(background: Color = MaterialTheme.colorScheme.surface): Modifier {
    val colors = MaterialTheme.colorScheme
    val start = remember(colors, background) { glowColor(colors.primaryContainer, background) }
    val end = remember(colors, background) { glowColor(colors.tertiaryContainer, background) }
    return drawBehind {
        fun light(color: Color, x: Float) = drawRect(
            Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = Offset(x, 0f),
                radius = size.maxDimension * 0.36f,
            ),
        )
        light(start, x = 0f)
        light(end, x = size.width)
    }
}

/**
 * Moves the [surface] a fixed distance toward the hue of [accent]. A bright and a dark accent therefore
 * glow equally strong, also when the surface already has a tint. Oklab measures distances as people see them.
 */
internal fun glowColor(accent: Color, surface: Color): Color {
    val (lightness, tintA, tintB) = surface.convert(ColorSpaces.Oklab)
    val (_, a, b) = accent.convert(ColorSpaces.Oklab)
    val dark = lightness < 0.5f
    val saturation = if (dark) 0.04f else 0.038f
    // A gray accent has no real hue, so it stays gray.
    val scale = saturation / hypot(a, b).coerceAtLeast(0.03f)
    var step = if (dark) 0.06f else 0.047f
    val distance = hypot(saturation, step)

    var glow = surface
    // A screen cannot show every color. What is missing in saturation is made up for in lightness.
    repeat(5) {
        glow = Color(
            red = lightness + if (dark) step else -step,
            green = tintA + a * scale,
            blue = tintB + b * scale,
            colorSpace = ColorSpaces.Oklab,
        ).convert(ColorSpaces.Srgb)
        step += distance - glow.distanceTo(surface)
    }
    return glow
}

/** How different two colors look. */
internal fun Color.distanceTo(other: Color): Float {
    val (light, a, b) = convert(ColorSpaces.Oklab)
    val (otherLight, otherA, otherB) = other.convert(ColorSpaces.Oklab)
    return hypot(light - otherLight, hypot(a - otherA, b - otherB))
}
