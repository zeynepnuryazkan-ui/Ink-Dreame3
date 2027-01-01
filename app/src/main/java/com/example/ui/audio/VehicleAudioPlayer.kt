package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight, zero-permission procedural sound synthesizer for Istanbul vehicle ambiance:
 * ferry foghorn, gull cry, car horn, and soft boarding/parking chimes.
 */
object VehicleAudioPlayer {
    private const val SAMPLE_RATE = 22050
    private val executor = Executors.newSingleThreadExecutor()

    fun playFerryHorn() {
        playAsync {
            val durSec = 1.15f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val env = when {
                    t < 0.14f -> t / 0.14f
                    t > durSec - 0.35f -> ((durSec - t) / 0.35f).coerceAtLeast(0f)
                    else -> 1f
                }
                val tone = sin(2.0 * PI * 110.0 * t) * 0.45 +
                    sin(2.0 * PI * 165.0 * t) * 0.32 +
                    sin(2.0 * PI * 220.0 * t) * 0.15 +
                    sin(2.0 * PI * 330.0 * t) * 0.08
                pcm[i] = (tone * env * 12500.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playSeagullCry() {
        playAsync {
            val durSec = 0.55f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            var phase = 0.0
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val env = sin(PI * (t / durSec)).toFloat().coerceAtLeast(0f)
                val freq = 1480.0 - 520.0 * (t / durSec) + 95.0 * sin(2.0 * PI * 7.0 * t)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val tone = sin(phase) * 0.6 + sin(phase * 2.0) * 0.18
                pcm[i] = (tone * env * 5200.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playCarHorn() {
        playAsync {
            val durSec = 0.34f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val env = when {
                    t < 0.025f -> t / 0.025f
                    t > durSec - 0.05f -> ((durSec - t) / 0.05f).coerceAtLeast(0f)
                    else -> 1f
                }
                val tone = sin(2.0 * PI * 415.0 * t) * 0.48 +
                    sin(2.0 * PI * 523.0 * t) * 0.42 +
                    sin(2.0 * PI * 830.0 * t) * 0.10
                pcm[i] = (tone * env * 9000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playBoardChime() {
        playAsync {
            val durSec = 0.24f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val env = ((durSec - t) / durSec).coerceAtLeast(0f)
                val freq = if (t < 0.10f) 523.25 else 659.25
                val tone = sin(2.0 * PI * freq * t)
                pcm[i] = (tone * env * 6500.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playTrainWhistle() {
        playAsync {
            val durSec = 1.35f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val burst1 = if (t < 0.45f) sin(PI * (t / 0.45f)) else 0.0
                val burst2 = if (t >= 0.58f) sin(PI * ((t - 0.58f) / 0.77f)).coerceAtLeast(0.0) else 0.0
                val env = (burst1 + burst2).toFloat().coerceIn(0f, 1f)
                val chord = sin(2.0 * PI * 277.18 * t) * 0.42 +
                    sin(2.0 * PI * 349.23 * t) * 0.35 +
                    sin(2.0 * PI * 440.0 * t) * 0.23
                pcm[i] = (chord * env * 11000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playPassportStamp() {
        playAsync {
            val durSec = 0.28f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val decay = kotlin.math.exp(-t * 24.0).toFloat()
                val tone = sin(2.0 * PI * 220.0 * t) * 0.5 + sin(2.0 * PI * 587.33 * t) * 0.35
                pcm[i] = (tone * decay * 10500.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    fun playGavelStrike() {
        playAsync {
            val durSec = 0.42f
            val n = (SAMPLE_RATE * durSec).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / SAMPLE_RATE
                val tap1 = if (t < 0.12f) {
                    val dt = t
                    val decay = kotlin.math.exp(-dt * 42.0).toFloat()
                    (sin(2.0 * PI * 195.0 * dt) * 0.65 + sin(2.0 * PI * 420.0 * dt) * 0.35) * decay
                } else 0.0
                val tap2 = if (t >= 0.19f && t < 0.36f) {
                    val dt = t - 0.19f
                    val decay = kotlin.math.exp(-dt * 38.0).toFloat()
                    (sin(2.0 * PI * 185.0 * dt) * 0.68 + sin(2.0 * PI * 410.0 * dt) * 0.32) * decay
                } else 0.0
                pcm[i] = ((tap1 + tap2) * 14500.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            pcm
        }
    }

    private fun playAsync(builder: () -> ShortArray) {
        executor.execute {
            runCatching {
                val samples = builder()
                val bytes = samples.size * 2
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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bytes.coerceAtLeast(1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((samples.size * 1000L / SAMPLE_RATE) + 60L)
                track.stop()
                track.release()
            }
        }
    }
}
