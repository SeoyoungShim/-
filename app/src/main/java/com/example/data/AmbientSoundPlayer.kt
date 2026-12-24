package com.example.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates gentle, fairy-tale music-box chimes without bundled audio files.
 */
class AmbientSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientJob: Job? = null
    @Volatile
    private var isEnabled: Boolean = true

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        if (enabled) {
            startAmbient()
        } else {
            stopAmbient()
        }
    }

    fun startAmbient() {
        if (!isEnabled || ambientJob?.isActive == true) return
        // Soft pentatonic lullaby frequencies (C5, D5, E5, G5, A5, B5, D6)
        val melody = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 587.33, 739.99, 880.0, 659.25)
        ambientJob = scope.launch {
            var idx = 0
            delay(800L)
            while (isActive && isEnabled) {
                playTone(freq = melody[idx % melody.size], durationMs = 680, volume = 0.055f)
                idx++
                delay(1850L)
            }
        }
    }

    fun stopAmbient() {
        ambientJob?.cancel()
        ambientJob = null
    }

    fun playSparkleChime() {
        if (!isEnabled) return
        scope.launch {
            playTone(freq = 783.99, durationMs = 260, volume = 0.09f)
            delay(90L)
            playTone(freq = 1046.50, durationMs = 380, volume = 0.08f)
        }
    }

    fun playEnvelopeOpen() {
        if (!isEnabled) return
        scope.launch {
            playTone(freq = 523.25, durationMs = 240, volume = 0.08f)
            delay(80L)
            playTone(freq = 659.25, durationMs = 280, volume = 0.08f)
            delay(80L)
            playTone(freq = 987.77, durationMs = 520, volume = 0.09f)
        }
    }

    private fun playTone(freq: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val numSamples = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 4.2) * (1.0 - exp(-t * 80.0))
            val wave = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
            buffer[i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((durationMs + 40).toLong())
            track.release()
        } catch (_: Throwable) {
            // Audio hardware may be unavailable in headless preview/test environments
        }
    }

    fun release() {
        stopAmbient()
        scope.cancel()
    }
}
