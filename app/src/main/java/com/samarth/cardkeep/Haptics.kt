package com.samarth.cardkeep

import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Small haptic vocabulary for the app. Uses the vibration motor's "primitives" (variable-strength
 * ticks and clicks, Android 11+) when the phone supports them, otherwise the standard system haptics.
 * Respects the phone's touch-vibration setting.
 */
class Haptics(private val view: View) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        view.context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        view.context.getSystemService(Vibrator::class.java)
    }

    private val primitives: Boolean = Build.VERSION.SDK_INT >= 30 && vibrator?.hasVibrator() == true &&
        vibrator.areAllPrimitivesSupported(
            VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
            VibrationEffect.Composition.PRIMITIVE_TICK,
            VibrationEffect.Composition.PRIMITIVE_CLICK,
        )

    /** Pull-to-refresh progress tick; [strength] 0..1 grows as the pull gets longer. */
    fun pullTick(strength: Float) =
        play(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.08f + 0.40f * strength.coerceIn(0f, 1f),
            HapticFeedbackConstants.CLOCK_TICK)

    /** Pulled far enough: releasing will refresh. */
    fun pullArmed() = play(VibrationEffect.Composition.PRIMITIVE_TICK, 0.7f, HapticFeedbackConstants.CLOCK_TICK)

    /** Pulled back above the release point. */
    fun pullDisarmed() = play(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.3f, HapticFeedbackConstants.CLOCK_TICK)

    /** Details list settled on a new card: a crisp, medium tick. */
    fun cardTick() = play(VibrationEffect.Composition.PRIMITIVE_TICK, 0.6f, HapticFeedbackConstants.CLOCK_TICK)

    fun reveal() = play(VibrationEffect.Composition.PRIMITIVE_TICK, 0.8f, HapticFeedbackConstants.VIRTUAL_KEY)

    fun conceal() = play(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.6f, HapticFeedbackConstants.CLOCK_TICK)

    fun copied() = play(
        VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f,
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY,
    )

    private fun play(primitive: Int, scale: Float, fallback: Int) {
        if (primitives && Build.VERSION.SDK_INT >= 30) {
            val effect = VibrationEffect.startComposition().addPrimitive(primitive, scale).compose()
            try {
                if (Build.VERSION.SDK_INT >= 33) {
                    vibrator!!.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
                } else {
                    vibrator!!.vibrate(effect)
                }
                return
            } catch (_: Exception) {
            }
        }
        view.performHapticFeedback(fallback)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}
