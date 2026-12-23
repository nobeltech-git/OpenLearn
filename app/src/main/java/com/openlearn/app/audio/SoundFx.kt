package com.openlearn.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Tiny synthesized sound effects (no audio assets, fully offline).
 * Correct = bright rising "ding" (pitch climbs with the combo),
 * wrong = sad descending tones, button presses = soft tick.
 */
object SoundFx {
    private const val SAMPLE_RATE = 22050

    fun playClick() = play(listOf(880f to 0.045f), volume = 0.35f)

    fun playCorrect(combo: Int = 0) {
        val shift = 1f + minOf(combo, 12) * 0.035f
        play(
            listOf(
                (659.25f * shift) to 0.09f,
                (987.77f * shift) to 0.09f,
                (1318.51f * shift) to 0.20f,
            ),
            volume = 0.55f,
            brightness = 0.35f,
        )
    }

    fun playWrong() {
        play(
            listOf(
                392.00f to 0.16f,
                369.99f to 0.16f,
                349.23f to 0.16f,
                261.63f to 0.34f,
            ),
            volume = 0.5f,
            brightness = 0.12f,
        )
    }

    fun playComplete() {
        play(
            listOf(
                523.25f to 0.11f,
                659.25f to 0.11f,
                783.99f to 0.11f,
                1046.50f to 0.32f,
            ),
            volume = 0.55f,
            brightness = 0.3f,
        )
    }

    private fun play(notes: List<Pair<Float, Float>>, volume: Float, brightness: Float = 0.2f) {
        try {
            val totalSamples = notes.sumOf { (it.second * SAMPLE_RATE).toInt() }
            val buffer = ShortArray(totalSamples)
            var offset = 0
            for ((freq, seconds) in notes) {
                val count = (seconds * SAMPLE_RATE).toInt()
                for (i in 0 until count) {
                    if (offset + i >= totalSamples) break
                    val t = i.toFloat() / SAMPLE_RATE
                    val decay = exp(-3.2 * t / seconds.toDouble()).toFloat()
                    val fundamental = sin(2.0 * PI * freq * t)
                    val harmonic = sin(2.0 * PI * freq * 2.0 * t) * brightness
                    val value = ((fundamental + harmonic) * 0.82 * decay * volume * Short.MAX_VALUE).toInt()
                    buffer[offset + i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            val durationMs = (totalSamples * 1000L / SAMPLE_RATE) + 120L
            Thread {
                try {
                    Thread.sleep(durationMs)
                } catch (_: InterruptedException) {
                }
                try {
                    track.release()
                } catch (_: Exception) {
                }
            }.start()
        } catch (_: Exception) {
            // Sound is decorative: never crash the lesson because of audio.
        }
    }
}
