package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.SoundEffectType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural sound synthesizer (chimes, water splash flood gag, victory fanfare)
 * using Android AudioTrack PCM synthesis with zero external media assets or permissions.
 */
object SoundEffectPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val SAMPLE_RATE = 22050

    fun play(effect: SoundEffectType) {
        scope.launch {
            runCatching {
                val pcm = when (effect) {
                    SoundEffectType.CHIME -> synthesizeChime()
                    SoundEffectType.WATER_SPLASH -> synthesizeWaterSplash()
                    SoundEffectType.VICTORY -> synthesizeVictoryFanfare()
                }
                playPcm(pcm)
            }
        }
    }

    private fun synthesizeChime(): ShortArray {
        val durationSec = 0.42
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        val freqs = doubleArrayOf(880.0, 1108.73, 1318.51) // A5 - C#6 - E6 warm holiday triad
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 6.5)
            var sum = 0.0
            for (k in freqs.indices) {
                val delay = k * 0.045
                if (t >= delay) {
                    val lt = t - delay
                    sum += sin(2.0 * PI * freqs[k] * lt) * exp(-lt * 7.0)
                }
            }
            samples[i] = ((sum / 3.0) * env * Short.MAX_VALUE * 0.45).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthesizeWaterSplash(): ShortArray {
        val durationSec = 0.75
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        val rng = Random(42)
        var lowPass = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val noise = rng.nextDouble(-1.0, 1.0)
            // Sweeping low-pass filter to sound like pressurized water jets hitting tile
            val alpha = (0.28 - t * 0.20).coerceIn(0.05, 0.30)
            lowPass += alpha * (noise - lowPass)
            val bubble = sin(2.0 * PI * (180.0 + 90.0 * sin(2.0 * PI * 9.0 * t)) * t) * 0.25
            val attack = (t / 0.05).coerceIn(0.0, 1.0)
            val decay = exp(-t * 3.0)
            val v = (lowPass * 1.6 + bubble) * attack * decay
            samples[i] = (v * Short.MAX_VALUE * 0.55).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthesizeVictoryFanfare(): ShortArray {
        val durationSec = 0.72
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5 - E5 - G5 - C6
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            for (k in notes.indices) {
                val start = k * 0.09
                if (t >= start) {
                    val lt = t - start
                    sum += sin(2.0 * PI * notes[k] * lt) * exp(-lt * 5.2)
                }
            }
            samples[i] = ((sum / 3.2) * Short.MAX_VALUE * 0.45).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun playPcm(pcm: ShortArray) {
        val bufferBytes = pcm.size * 2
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
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / SAMPLE_RATE) + 60L)
        } finally {
            runCatching { track.stop() }
            track.release()
        }
    }
}
