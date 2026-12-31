package dev.nien.effects

import android.animation.ValueAnimator
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import java.time.LocalDate

/**
 * Snow in winter, fireworks at New Year, eggs and a bunny at Easter. Drawn behind the content, so it never
 * covers text or takes touches. Rests while [visible] is false, in battery saver and without system animations.
 *
 * @param toolbarTop the height of a floating toolbar with its distance to the navigation bar. The bunny hops along its top.
 */
@Composable
fun SeasonalEffects(visible: Boolean, modifier: Modifier = Modifier, toolbarTop: Dp = 80.dp) {
    val context = LocalContext.current
    var season by remember { mutableStateOf<Season?>(null) }
    var allowed by remember { mutableStateOf(false) }
    var visits by remember { mutableIntStateOf(0) }
    LifecycleStartEffect(context) {
        // Read on every return, because the app can stay open for days.
        season = seasonOn(LocalDate.now())
        allowed = context.allowsEffects()
        visits++
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                allowed = context.allowsEffects()
            }
        }
        // Only the system can send this broadcast, so the receiver needs no export flag.
        context.registerReceiver(receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        onStopOrDispose {
            allowed = false
            context.unregisterReceiver(receiver)
        }
    }

    val current = season ?: return
    // Counts only while something is shown. A visit starts from the beginning, a return from a form goes on.
    var time by remember(current, visits) { mutableFloatStateOf(0f) }
    if (!visible || !allowed) return
    LaunchedEffect(current, visits) {
        var last = 0L
        while (current != Season.Fireworks || time < FireworksEnd) {
            withInfiniteAnimationFrameNanos { now ->
                if (last != 0L) time += (now - last) / 1e9f
                last = now
            }
        }
    }

    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val bottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toFloat() }
    // The time is read only while drawing, so a frame never recomposes anything.
    Canvas(modifier) {
        when (current) {
            Season.Snow -> snow(time, dark, colors.primary)
            Season.Fireworks -> fireworks(time, dark)
            Season.Easter -> easter(time, dark, ground = size.height - bottom - 2.dp.toPx(), bar = toolbarTop.toPx())
        }
    }
}

private fun Context.allowsEffects(): Boolean =
    ValueAnimator.areAnimatorsEnabled() && !getSystemService(PowerManager::class.java).isPowerSaveMode
