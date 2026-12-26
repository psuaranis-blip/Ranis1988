package com.example.kolobok.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine {
    private val sampleRate = 22050
    var enabled: Boolean = true
    private var musicThread: Thread? = null
    @Volatile private var playingMusic = false

    fun playTone(freqHz: Double, durationMs: Int, volume: Double = 0.25) {
        if (!enabled) return
        Thread {
            try {
                val count = (sampleRate * durationMs / 1000.0).toInt()
                val buffer = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 6.5)
                    val sample = (sin(2 * PI * freqHz * t) * 0.7 + sin(4 * PI * freqHz * t) * 0.3) * env * volume
                    buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 40L)
                track.release()
            } catch (_: Exception) {}
        }.start()
    }

    fun playJump() = playTone(520.0, 140, 0.28)
    fun playRoll() = playTone(260.0, 110, 0.22)
    fun playHit() = playTone(130.0, 260, 0.35)
    fun playWin() {
        playTone(523.25, 160, 0.24)
        playTone(659.25, 220, 0.24)
    }

    fun startFolkMusic() {
        if (playingMusic || !enabled) return
        playingMusic = true
        val melody = doubleArrayOf(293.66, 329.63, 392.00, 440.00, 523.25, 440.00, 392.00, 329.63)
        musicThread = Thread {
            var idx = 0
            while (playingMusic && enabled) {
                playTone(melody[idx % melody.size], 420, 0.12)
                idx++
                try { Thread.sleep(460L) } catch (_: InterruptedException) { break }
            }
            playingMusic = false
        }
        musicThread?.start()
    }

    fun stopFolkMusic() {
        playingMusic = false
        musicThread?.interrupt()
        musicThread = null
    }
}
