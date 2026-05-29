package com.marblesolitaire.ui

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Minimal sound effects using the system [ToneGenerator] so the app ships no
 * audio assets. Every call is guarded — on devices where tone generation is
 * unavailable it simply does nothing.
 */
class SoundManager {

    private val tone: ToneGenerator? =
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME) }.getOrNull()

    fun playMove() {
        runCatching { tone?.startTone(ToneGenerator.TONE_PROP_BEEP, MOVE_MS) }
    }

    fun playWin() {
        runCatching { tone?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, WIN_MS) }
    }

    fun release() {
        runCatching { tone?.release() }
    }

    private companion object {
        const val VOLUME = 70 // 0..100
        const val MOVE_MS = 60
        const val WIN_MS = 250
    }
}
