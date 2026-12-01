package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

/** Mood of the Lumo mascot. */
enum class LumoMood { HAPPY, CHEER, SAD }

/** One mascot reaction. A new [tick] restarts the reaction even when the mood repeats. */
data class LumoReaction(val mood: LumoMood, val tick: Int, val message: String)

/**
 * Free, dependency-free feedback: a short tone from the platform ToneGenerator and the
 * system haptic effect. No permissions are needed. Everything is wrapped in try/catch so a
 * device without audio or haptics never crashes a lesson.
 */
object LingoFeedback {
    private fun tone(type: Int, ms: Int) {
        try {
            val gen = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
            gen.startTone(type, ms)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try { gen.release() } catch (_: Throwable) {}
            }, ms + 150L)
        } catch (_: Throwable) {
        }
    }

    private fun haptic(view: View, good: Boolean) {
        try {
            val code = if (Build.VERSION.SDK_INT >= 30) {
                if (good) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT
            } else {
                HapticFeedbackConstants.VIRTUAL_KEY
            }
            view.performHapticFeedback(code)
        } catch (_: Throwable) {
        }
    }

    fun answer(view: View, correct: Boolean) {
        haptic(view, correct)
        if (correct) tone(ToneGenerator.TONE_PROP_ACK, 160) else tone(ToneGenerator.TONE_PROP_NACK, 220)
    }

    fun win(view: View) {
        haptic(view, true)
        tone(ToneGenerator.TONE_PROP_BEEP2, 350)
    }
}

private val ConfettiColors = listOf(
    Color(0xFF58CC02), Color(0xFFFFC800), Color(0xFFFF9600),
    Color(0xFF1CB0F6), Color(0xFFFF4B4B), Color(0xFFCE82FF)
)

/** A one-shot confetti burst drawn on a Canvas. Fills its parent and ignores touches. */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, seed: Int = 7) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(2600, easing = LinearEasing)) }
    val pieces = remember(seed) {
        val r = Random(seed)
        List(70) {
            floatArrayOf(r.nextFloat(), r.nextFloat() * .5f, .4f + r.nextFloat() * .8f, r.nextFloat() * 360f, r.nextFloat() * 6f, it.toFloat())
        }
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        pieces.forEach { c ->
            val x = size.width * c[0] + sin((p * 6f + c[4]).toDouble()).toFloat() * 24f
            val y = (-size.height * .1f) + (size.height * 1.2f) * (p * c[2] + c[1] * .2f)
            val col = ConfettiColors[c[5].toInt() % ConfettiColors.size].copy(alpha = (1f - p * .6f))
            rotate(c[3] + p * 540f, Offset(x, y)) {
                drawRect(col, Offset(x, y), Size(14f, 9f))
            }
        }
    }
}

/** Mascot in a round badge with an optional speech bubble, used for answer reactions. */
@Composable
fun LumoReactionBubble(reaction: LumoReaction, modifier: Modifier = Modifier) {
    val good = reaction.mood != LumoMood.SAD
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (good) Color(0xFF2E9E2E) else Color(0xFFE0603A),
            shadowElevation = 4.dp
        ) {
            Text(
                reaction.message,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Box(
            Modifier.padding(start = 6.dp).size(64.dp).clip(CircleShape)
                .background(if (good) Color(0xFF2E9E2E) else Color(0xFFE0603A)),
            contentAlignment = Alignment.Center
        ) {
            LumoCompanion(Modifier.size(58.dp), reaction.mood)
        }
    }
}
