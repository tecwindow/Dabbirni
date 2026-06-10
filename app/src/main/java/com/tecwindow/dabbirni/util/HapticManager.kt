package com.tecwindow.dabbirni.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Thin wrapper over the system [Vibrator] that mirrors the iOS `HapticManager`:
 * a light [tick] during the spin reel, a celebratory [success] pulse on the result,
 * and a generic [impact] when a spin is triggered.
 */
class HapticManager(context: Context) {

    private val vibrator: Vibrator? = run {
        val appContext = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /** Light tap for each reel tick. */
    fun tick() {
        vibrate(durationMs = 12, amplitude = 60)
    }

    /** Stronger pulse for a generic action (button press / swipe spin). */
    fun impact() {
        vibrate(durationMs = 20, amplitude = 140)
    }

    /** Two quick pulses to celebrate the chosen result. */
    fun success() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val timings = longArrayOf(0, 30, 80, 60)
        val amplitudes = intArrayOf(0, 180, 0, 255)
        v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
    }
}
