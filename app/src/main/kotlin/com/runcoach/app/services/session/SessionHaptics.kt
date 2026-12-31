package com.runcoach.app.services.session

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Vibra como notificação, de modo que o Android aplica as preferências de vibração e o modo
 * silencioso do aparelho, e aceita o aviso com a tela bloqueada.
 */
class SessionHaptics(context: Context) {
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        context.getSystemService(Vibrator::class.java)
    }

    fun stepChanged() = vibrate(longArrayOf(0, 300, 150, 300))

    fun completed() = vibrate(longArrayOf(0, 300, 150, 300, 150, 700))

    private fun vibrate(timings: LongArray) {
        if (!vibrator.hasVibrator()) return
        val effect = VibrationEffect.createWaveform(timings, -1)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(
                effect,
                VibrationAttributes.createForUsage(VibrationAttributes.USAGE_NOTIFICATION),
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(
                effect,
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build(),
            )
        }
    }
}
