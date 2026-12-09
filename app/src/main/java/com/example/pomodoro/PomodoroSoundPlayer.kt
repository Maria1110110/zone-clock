package com.example.pomodoro

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes and plays a warm harmonic musical chime melody (music-box / marimba style)
 * when a Pomodoro study timer finishes, completely offline with zero external media files.
 */
object PomodoroSoundPlayer {

    private data class Note(val freqHz: Double, val startSec: Double, val durationSec: Double, val gain: Double)

    // Uplifting C-major9 melodic chime sequence (~3.2 seconds)
    private val melodyNotes = listOf(
        Note(523.25, 0.00, 0.70, 0.42), // C5
        Note(659.25, 0.22, 0.70, 0.40), // E5
        Note(783.99, 0.44, 0.80, 0.40), // G5
        Note(987.77, 0.66, 0.85, 0.36), // B5
        Note(1046.50, 0.88, 1.15, 0.45), // C6
        // Gentle echo resolution chord
        Note(783.99, 1.65, 0.90, 0.34), // G5
        Note(1046.50, 1.90, 1.10, 0.42), // C6
        Note(1318.51, 2.15, 1.15, 0.38)  // E6
    )

    @Volatile
    private var isPlaying = false

    fun playCompletionMelody(context: Context, onComplete: (() -> Unit)? = null) {
        triggerGentleVibration(context)
        if (isPlaying) {
            onComplete?.invoke()
            return
        }
        isPlaying = true
        val appContext = context.applicationContext
        thread(start = true, name = "PomodoroMelodyThread") {
            var track: AudioTrack? = null
            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            var focusRequest: AudioFocusRequest? = null
            try {
                val sampleRate = 44100
                val totalSeconds = 3.45
                val numSamples = (sampleRate * totalSeconds).toInt()
                val mixBuffer = DoubleArray(numSamples)

                for (note in melodyNotes) {
                    val startSample = (note.startSec * sampleRate).toInt()
                    val lengthSamples = (note.durationSec * sampleRate).toInt()
                    val attackSamples = (0.015 * sampleRate).toInt().coerceAtLeast(1)

                    for (i in 0 until lengthSamples) {
                        val idx = startSample + i
                        if (idx >= numSamples) break
                        val t = i.toDouble() / sampleRate.toDouble()
                        val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                        val decay = exp(-3.4 * t)
                        val env = attack * decay * note.gain

                        // Fundamental + soft warm 2nd and 3rd harmonics for a bell/piano timbre
                        val wave = sin(2.0 * PI * note.freqHz * t) +
                            0.35 * sin(2.0 * PI * (note.freqHz * 2.0) * t) * exp(-2.0 * t) +
                            0.12 * sin(2.0 * PI * (note.freqHz * 3.0) * t) * exp(-3.5 * t)

                        mixBuffer[idx] += wave * env
                    }
                }

                // Normalize safely to 16-bit PCM without clipping
                val pcm = ShortArray(numSamples)
                var maxAbs = 0.001
                for (sample in mixBuffer) {
                    val a = kotlin.math.abs(sample)
                    if (a > maxAbs) maxAbs = a
                }
                val scale = (Short.MAX_VALUE * 0.85) / maxAbs.coerceAtLeast(1.0)
                for (i in 0 until numSamples) {
                    pcm[i] = (mixBuffer[i] * scale).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioManager != null) {
                    focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(attrs)
                        .build()
                    audioManager.requestAudioFocus(focusRequest)
                }

                val format = AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                val byteLength = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteLength)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()

                Thread.sleep((totalSeconds * 1000).toLong() + 120L)
            } catch (_: Exception) {
                // Gracefully ignore audio focus/hardware failures on headless devices
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
                    try {
                        audioManager?.abandonAudioFocusRequest(focusRequest)
                    } catch (_: Exception) {
                    }
                }
                isPlaying = false
                onComplete?.invoke()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerGentleVibration(context: Context) {
        try {
            val pattern = longArrayOf(0, 180, 120, 220, 120, 300)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    vibrator?.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) {
        }
    }
}
