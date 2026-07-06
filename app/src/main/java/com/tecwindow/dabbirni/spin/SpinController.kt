package com.tecwindow.dabbirni.spin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tecwindow.dabbirni.util.HapticManager
import com.tecwindow.dabbirni.util.SoundManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Drives the spinning overlay. Direct port of the iOS `SpinViewModel`: an easing
 * tick loop that shuffles a reel of options, fires a light haptic on each tick,
 * then settles on a randomly chosen result with a success haptic.
 *
 * @param announce posts a one-off accessibility announcement (TalkBack). Only the
 *        start and the final result are announced — never the rapid reel shuffle —
 *        to avoid flooding the screen reader, matching the iOS behavior.
 */
class SpinController(
    private val haptics: HapticManager,
    private val sound: SoundManager,
    private val announce: (String) -> Unit,
    private val spinningMessage: String,
    private val resultMessage: (String) -> String
) {
    var isSpinning by mutableStateOf(false)
        private set
    var shuffleText by mutableStateOf("")
        private set
    var result by mutableStateOf<SpinResult?>(null)
        private set
    var showResult by mutableStateOf(false)
        private set
    var showOverlay by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun spin(items: List<SpinResult>, scope: CoroutineScope) {
        if (items.isEmpty() || isSpinning) return

        val chosen = items.random()
        isSpinning = true
        showResult = false
        showOverlay = true
        result = null
        shuffleText = items.random().displayName

        announce(spinningMessage)

        job = scope.launch {
            // 38 ticks: starts fast (~70 ms), slows to ~350 ms via quadratic easing.
            val totalTicks = 38
            for (tick in 0 until totalTicks) {
                val progress = tick.toDouble() / totalTicks
                val interval = 0.07 + progress * progress * 0.35
                delay((interval * 1000).toLong())

                haptics.tick()
                sound.tick()

                shuffleText = if (tick < totalTicks - 4) {
                    items.random().displayName
                } else {
                    if (Random.nextBoolean()) chosen.displayName else items.random().displayName
                }
            }

            shuffleText = chosen.displayName
            result = chosen
            isSpinning = false
            showResult = true

            sound.result()
            haptics.success()
            announce(resultMessage(chosen.displayName))
        }
    }

    fun dismiss() {
        job?.cancel()
        job = null
        showOverlay = false
        showResult = false
        result = null
        shuffleText = ""
        isSpinning = false
    }
}
