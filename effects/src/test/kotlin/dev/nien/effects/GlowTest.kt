package dev.nien.effects

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Test

class GlowTest {

    private val surfaces = listOf(0xFF111318, 0xFF00110C, 0xFFF9F9FF, 0xFFE6FFF4).map { Color(it) }

    private fun Color.oklab() = convert(ColorSpaces.Oklab)

    @Test
    fun `bright and dark accents glow equally strong`() = surfaces.forEach { surface ->
        val accents = listOf(0xFF00201C, 0xFF00429B, 0xFF6F2A41, 0xFFFFD8E1, 0xFFFFE94D, 0xFF7DFFB2, 0xFF5A5A5A).map { Color(it) }
        val distances = accents.map { glowColor(it, surface).distanceTo(surface) }

        val average = distances.average().toFloat()
        distances.forEach { assertEquals(average, it, average * 0.1f) }
    }

    @Test
    fun `gray adds no color`() = surfaces.forEach { surface ->
        val (_, tintA, tintB) = surface.oklab()
        val (_, a, b) = glowColor(Color(0xFF5A5A5A), surface).oklab()

        assertEquals(0f, hypot(a - tintA, b - tintB), 0.005f)
    }
}
