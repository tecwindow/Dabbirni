package com.tecwindow.dabbirni.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.tecwindow.dabbirni.R

/**
 * Plays the short UI sounds used during a spin, mirroring the iOS `SoundManager`.
 *
 * The rapid [tick] uses a [SoundPool] (lightweight, built for fast overlapping
 * repeats). The result chime uses a separate [MediaPlayer] on purpose — the same
 * reasoning as iOS keeping the chime off the AudioServices path: the two sounds
 * live on independent audio paths so the result never swallows the tick and both
 * can coexist with the vibration fired at the same moment.
 */
class SoundManager(context: Context) {

    private val appContext = context.applicationContext

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    @Volatile private var tickLoaded = false
    private val tickId: Int = soundPool.load(appContext, R.raw.spin_tick, 1).also {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (sampleId == it && status == 0) tickLoaded = true
        }
    }

    /** Prepared once and rewound on each play; a short bright chime. */
    private val resultPlayer: MediaPlayer? =
        runCatching { MediaPlayer.create(appContext, R.raw.result) }.getOrNull()

    /** A single ratchet "click" — played on every tick while the wheel spins. */
    fun tick() {
        if (!tickLoaded) return
        soundPool.play(tickId, 1f, 1f, 1, 0, 1f)
    }

    /** A bright chime — played once when the result is revealed. */
    fun result() {
        val player = resultPlayer ?: return
        runCatching {
            player.seekTo(0)
            player.start()
        }
    }

    /** Frees the audio resources. Safe to call once when the owner is disposed. */
    fun release() {
        soundPool.release()
        resultPlayer?.release()
    }
}
