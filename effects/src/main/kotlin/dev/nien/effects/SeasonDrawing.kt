package dev.nien.effects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val Turn = 2 * PI.toFloat()

/** Positions and speeds are parts of the screen, sizes are dp. */
private class Flake(random: Random) {
    val x = random.nextFloat()
    val y = random.nextFloat()

    /** Near flakes are larger, faster and clearer. */
    val near = random.nextFloat()
    val sway = random.nextFloat() * Turn
}

private val flakes = Random(24).let { random -> List(45) { Flake(random) } }

internal fun DrawScope.snow(time: Float, dark: Boolean, accent: Color) {
    // White snow is invisible on a light background, so it takes a pale app color there.
    val color = if (dark) Color.White else lerp(accent, Color.White, 0.35f)
    flakes.forEach { flake ->
        val radius = (1.2f + 1.8f * flake.near).dp.toPx()
        val fallen = time * (14 + 20 * flake.near).dp.toPx()
        val height = size.height + 2 * radius
        val y = (flake.y * height + fallen) % height - radius
        val x = flake.x * size.width + sin(time * 0.5f + flake.sway) * 14.dp.toPx()
        drawCircle(color, radius, Offset(x, y), alpha = (0.18f + 0.27f * flake.near))
    }
}

private class Rocket(val start: Float, val x: Float, val y: Float, val color: Int, val size: Float)

private val rockets = listOf(
    Rocket(start = 0.3f, x = 0.25f, y = 0.24f, color = 0, size = 1f),
    Rocket(start = 1.1f, x = 0.76f, y = 0.17f, color = 1, size = 1.2f),
    Rocket(start = 2.0f, x = 0.48f, y = 0.32f, color = 2, size = 0.9f),
    Rocket(start = 2.9f, x = 0.18f, y = 0.14f, color = 1, size = 1.1f),
    Rocket(start = 3.5f, x = 0.82f, y = 0.29f, color = 0, size = 1f),
    Rocket(start = 4.5f, x = 0.5f, y = 0.18f, color = 1, size = 1.4f),
)
private const val Rise = 0.8f
private const val Burst = 1.8f

/** Seconds until the last spark is gone. */
internal val FireworksEnd = rockets.maxOf { it.start } + Rise + Burst

private val darkSparks = listOf(Color(0xFFFFD166), Color(0xFFFF8FAB), Color(0xFF7CC6FF))
private val lightSparks = listOf(Color(0xFFD98E04), Color(0xFFD6336C), Color(0xFF2F7DD1))

internal fun DrawScope.fireworks(time: Float, dark: Boolean) {
    val colors = if (dark) darkSparks else lightSparks
    val strength = if (dark) 0.75f else 0.6f
    rockets.forEach { rocket ->
        val age = time - rocket.start
        val color = colors[rocket.color]
        val top = Offset(rocket.x * size.width, rocket.y * size.height)
        if (age in 0f..Rise) {
            val left = 1 - age / Rise
            // Slows down toward the top.
            val y = top.y + (size.height * 0.75f - top.y) * left * left
            val tail = 26.dp.toPx() * left
            drawLine(color, Offset(top.x, y), Offset(top.x, y + tail), 2.dp.toPx(), alpha = strength * 0.7f)
        }
        val burst = age - Rise
        if (burst in 0f..Burst) sparks(top, burst, rocket.size, color, strength)
    }
}

private fun DrawScope.sparks(center: Offset, age: Float, scale: Float, color: Color, strength: Float) {
    val fade = 1 - age / Burst
    val spread = 1 - exp(-3.2f * age)
    val fall = 22.dp.toPx() * age * age
    for (ring in 1..2) {
        val count = 9 * ring
        val reach = 38.dp.toPx() * ring * scale * spread
        repeat(count) { index ->
            val angle = Turn * (index + ring * 0.25f) / count
            fun at(distance: Float) = center + Offset(cos(angle) * distance, sin(angle) * distance + fall)
            val width = (1.2f + 1.4f * fade).dp.toPx()
            // The trail gets shorter while the spark slows down.
            drawLine(color, at(reach * (1 - 0.35f * fade)), at(reach), width, StrokeCap.Round, alpha = strength * fade)
        }
    }
}

private class Egg(val x: Float, val size: Float, val tilt: Float, val color: Color, val pattern: Color)

private val eggs = listOf(
    Egg(x = 0.035f, size = 1f, tilt = -12f, color = Color(0xFFF2A7B8), pattern = Color(0xFFFFF1C9)),
    Egg(x = 0.09f, size = 0.8f, tilt = 14f, color = Color(0xFF9CCBEA), pattern = Color(0xFFFFFFFF)),
    Egg(x = 0.905f, size = 0.85f, tilt = -10f, color = Color(0xFFF5D27A), pattern = Color(0xFFE79AB0)),
    Egg(x = 0.965f, size = 1.05f, tilt = 9f, color = Color(0xFFA8D8A0), pattern = Color(0xFFFFF1C9)),
)

private const val BunnyFirst = 3f
private const val BunnyEvery = 40f
private const val BunnyCrossing = 9f
private const val Hops = 14

internal fun DrawScope.easter(time: Float, dark: Boolean, ground: Float, bar: Float) {
    val alpha = if (dark) 0.7f else 0.9f
    val sinceBunny = time - BunnyFirst
    if (sinceBunny >= 0) {
        val round = (sinceBunny / BunnyEvery).toInt()
        val part = (sinceBunny % BunnyEvery) / BunnyCrossing
        if (part < 1f) bunny(part, toRight = round % 2 == 0, dark, ground - bar)
    }
    eggs.forEach { egg(it, ground, alpha) }
}

private fun DrawScope.egg(egg: Egg, ground: Float, alpha: Float) {
    val height = 22.dp.toPx() * egg.size
    val width = height * 0.76f
    val left = egg.x * size.width - width / 2
    rotate(egg.tilt, Offset(left + width / 2, ground)) {
        drawOval(egg.color, Offset(left, ground - height), Size(width, height), alpha = alpha)
        repeat(3) {
            val dot = Offset(left + width * (0.27f + 0.23f * it), ground - height * (0.5f + 0.08f * (it % 2)))
            drawCircle(egg.pattern, height * 0.065f, dot, alpha = alpha)
        }
    }
}

/** Hops once across the screen. */
private fun DrawScope.bunny(part: Float, toRight: Boolean, dark: Boolean, ground: Float) {
    val unit = 1.dp.toPx()
    val room = 40 * unit
    val hop = part * Hops
    // Moves only while it is in the air.
    val step = hop.toInt() + ((hop % 1f - 0.25f) / 0.75f).coerceIn(0f, 1f)
    val lift = abs(sin(PI.toFloat() * (step % 1f)))
    val way = -room + (size.width + 2 * room) * step / Hops
    val fur = if (dark) Color(0xFFB9AFA8) else Color(0xFFA08C7E)
    val light = if (dark) Color(0xFFE9E3DF) else Color(0xFFF6EEE8)
    val x = if (toRight) way else size.width - way
    translate(x, ground - lift * 16 * unit) {
        scale(if (toRight) unit else -unit, unit, pivot = Offset.Zero) {
            fun oval(color: Color, x: Float, y: Float, w: Float, h: Float, turn: Float = 0f) =
                rotate(turn, Offset(x, y)) { drawOval(color, Offset(x - w / 2, y - h / 2), Size(w, h)) }
            rotate(-14 * lift, Offset.Zero) {
                oval(light, -12f, -9f, 7f, 7f)
                oval(fur, -6f, -2f, 11f, 4f, turn = 12 * lift)
                oval(fur, 7f, -2f, 7f, 3.5f, turn = -20 * lift)
                oval(fur, -2f, -9f, 21f, 15f)
                oval(fur, 5f, -25f, 4f, 14f, turn = -22f)
                oval(fur, 9f, -25f, 4f, 14f, turn = -8f)
                oval(fur, 9f, -15f, 12f, 11f)
                oval(Color(0xFF2B2320), 11.5f, -16.5f, 1.8f, 1.8f)
            }
        }
    }
}
