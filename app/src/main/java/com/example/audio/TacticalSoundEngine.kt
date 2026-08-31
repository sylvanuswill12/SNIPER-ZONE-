package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.math.PI
import kotlin.random.Random

class TacticalSoundEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var soundEnabled: Boolean = true
    var hapticsEnabled: Boolean = true

    fun playShotSound(heavy: Boolean = false) {
        if (hapticsEnabled) {
            triggerVibration(if (heavy) 120 else 80, if (heavy) 255 else 180)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = if (heavy) 600 else 450
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                val random = Random(42)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * (if (heavy) 7.0 else 10.0))
                    // Noise + low thud + metallic resonance
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.7
                    val subBass = sin(2.0 * PI * (60.0 - t * 30.0) * t) * 0.6
                    val punch = sin(2.0 * PI * (180.0 - t * 90.0) * t) * 0.4
                    val sample = (noise + subBass + punch) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playHeadshotDing() {
        if (hapticsEnabled) {
            triggerVibration(50, 200)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 400
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 9.0)
                    val tone1 = sin(2.0 * PI * 1850.0 * t) * 0.6
                    val tone2 = sin(2.0 * PI * 3700.0 * t) * 0.3
                    val sample = (tone1 + tone2) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playHeartbeat() {
        if (hapticsEnabled) {
            triggerVibration(40, 90)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 250
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 16.0)
                    val sub = sin(2.0 * PI * 55.0 * t) * 0.8
                    val sample = sub * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playBoltReload() {
        if (hapticsEnabled) {
            triggerVibration(30, 100)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 300
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 12.0)
                    val metal = sin(2.0 * PI * (800.0 + t * 400.0) * t) * 0.4
                    val click = if (i < 400) 0.5 else 0.0
                    val sample = (metal + click) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playZoomClick() {
        if (hapticsEnabled) {
            triggerVibration(15, 70)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 60
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 40.0)
                    val tone = sin(2.0 * PI * 2200.0 * t) * 0.5
                    buffer[i] = (tone * envelope * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playVictoryFanfare() {
        if (hapticsEnabled) {
            triggerVibration(100, 180)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 800
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                val notes = listOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
                val noteSamples = numSamples / notes.size

                for (i in 0 until numSamples) {
                    val noteIndex = (i / noteSamples).coerceAtMost(notes.size - 1)
                    val freq = notes[noteIndex]
                    val t = (i % noteSamples).toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 5.0)
                    val tone = sin(2.0 * PI * freq * t) * 0.4
                    buffer[i] = (tone * envelope * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playCashSound() {
        if (hapticsEnabled) {
            triggerVibration(25, 120)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 350
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 10.0)
                    val coin = sin(2.0 * PI * (987.77 + (if (t > 0.1) 329.63 else 0.0)) * t) * 0.5
                    buffer[i] = (coin * envelope * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playExplosionSound() {
        if (hapticsEnabled) {
            triggerVibration(180, 255)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 900
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                val random = Random(1337)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 3.5)
                    val rumble = sin(2.0 * PI * (45.0 - t * 20.0).coerceAtLeast(15.0) * t) * 0.8
                    val blastNoise = (random.nextDouble() * 2.0 - 1.0) * 0.9 * kotlin.math.exp(-t * 7.0)
                    val subBass = sin(2.0 * PI * 30.0 * t) * 0.5
                    val sample = (rumble + blastNoise + subBass) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playFleshImpact() {
        if (hapticsEnabled) {
            triggerVibration(40, 140)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 180
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 22.0)
                    val thud = sin(2.0 * PI * 110.0 * t) * 0.7
                    val snap = sin(2.0 * PI * 420.0 * t) * 0.4 * kotlin.math.exp(-t * 40.0)
                    val sample = (thud + snap) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playSteelImpact() {
        if (hapticsEnabled) {
            triggerVibration(30, 220)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 280
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 14.0)
                    val ping1 = sin(2.0 * PI * 2800.0 * t) * 0.6
                    val ping2 = sin(2.0 * PI * 5400.0 * t) * 0.3
                    val sample = (ping1 + ping2) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playBreathingGasp() {
        if (!soundEnabled) return
        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 320
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                val random = Random(999)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = (sin(PI * t / (durationMs / 1000.0))).coerceIn(0.0, 1.0)
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.4
                    val air = sin(2.0 * PI * (320.0 + t * 200.0) * t) * 0.3
                    val sample = (noise + air) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playAlertAlarm() {
        if (hapticsEnabled) {
            triggerVibration(60, 160)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 450
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = if ((t * 8).toInt() % 2 == 0) 880.0 else 1174.66 // A5 / D6 pulsing siren
                    val sample = sin(2.0 * PI * freq * t) * 0.35
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playCinematicWhoosh() {
        if (hapticsEnabled) {
            triggerVibration(90, 150)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 800
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                val random = Random(404)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val progress = t / (durationMs / 1000.0)
                    val envelope = sin(PI * progress)
                    val freq = 120.0 + sin(PI * progress) * 260.0
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.4
                    val tone = sin(2.0 * PI * freq * t) * 0.6
                    val sample = (noise + tone) * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playRadioChirp() {
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 180
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = if (t < 0.08) 2400.0 else 1600.0
                    val envelope = kotlin.math.exp(-t * 12.0)
                    val sample = sin(2.0 * PI * freq * t) * 0.3 * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playBulletFlyby() {
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 600
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val progress = t / (durationMs / 1000.0)
                    val freq = 3400.0 * (1.0 - progress * 0.7)
                    val envelope = sin(PI * progress)
                    val sample = sin(2.0 * PI * freq * t) * 0.45 * envelope
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    private fun playBuffer(buffer: ShortArray, sampleRate: Int) {
        val audioTrack = AudioTrack.Builder()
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

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        scope.launch {
            kotlinx.coroutines.delay((buffer.size.toDouble() / sampleRate * 1000).toLong() + 50)
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Exception) {}
        }
    }

    private fun triggerVibration(durationMs: Long, amplitude: Int = VibrationEffect.DEFAULT_AMPLITUDE) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }
}
