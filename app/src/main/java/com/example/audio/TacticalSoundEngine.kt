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
    var masterVolume: Float = 1.0f
    var sfxVolume: Float = 1.0f
    var voiceVolume: Float = 1.0f
    var ambientVolume: Float = 0.8f

    fun playShotSound(heavy: Boolean = false, isSuppressed: Boolean = false) {
        if (hapticsEnabled) {
            triggerVibration(if (heavy) 120 else 70, if (heavy) 255 else 180)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = if (isSuppressed) 220 else (if (heavy) 620 else 460)
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                val random = Random(42)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val decayRate = if (isSuppressed) 28.0 else (if (heavy) 7.0 else 11.0)
                    val envelope = kotlin.math.exp(-t * decayRate)
                    val noise = (random.nextDouble() * 2.0 - 1.0) * (if (isSuppressed) 0.35 else 0.75)
                    val subBass = sin(2.0 * PI * (if (isSuppressed) 80.0 else (60.0 - t * 30.0)) * t) * (if (isSuppressed) 0.2 else 0.6)
                    val punch = sin(2.0 * PI * (if (isSuppressed) 400.0 else (220.0 - t * 110.0)) * t) * 0.45
                    val sample = (noise + subBass + punch) * envelope * masterVolume * sfxVolume
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playFootstep(surface: String = "CONCRETE") {
        if (!soundEnabled) return
        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 120
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                val random = Random(System.currentTimeMillis())

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = kotlin.math.exp(-t * 35.0)
                    val sample = when (surface.uppercase()) {
                        "METAL" -> {
                            val ring = sin(2.0 * PI * 1400.0 * t) * 0.4
                            val thud = sin(2.0 * PI * 180.0 * t) * 0.5
                            (ring + thud + (random.nextDouble() * 0.2)) * envelope
                        }
                        "DIRT", "SAND" -> {
                            val crunch = (random.nextDouble() * 2.0 - 1.0) * 0.6
                            val thud = sin(2.0 * PI * 90.0 * t) * 0.4
                            (crunch + thud) * envelope
                        }
                        "WATER" -> {
                            val splash = sin(2.0 * PI * (600.0 + t * 400.0) * t) * 0.5
                            val noise = (random.nextDouble() * 2.0 - 1.0) * 0.4
                            (splash + noise) * envelope
                        }
                        "WOOD" -> {
                            val clack = sin(2.0 * PI * 350.0 * t) * 0.7
                            val noise = (random.nextDouble() * 0.2)
                            (clack + noise) * envelope
                        }
                        else -> { // CONCRETE
                            val heel = sin(2.0 * PI * 140.0 * t) * 0.7
                            val grit = (random.nextDouble() * 2.0 - 1.0) * 0.3
                            (heel + grit) * envelope
                        }
                    } * masterVolume * (sfxVolume * 0.75f)
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playMaterialImpact(material: com.example.model.HitMaterial) {
        if (hapticsEnabled) {
            triggerVibration(35, 150)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = when (material) {
                    com.example.model.HitMaterial.METAL -> 300
                    com.example.model.HitMaterial.GLASS -> 280
                    com.example.model.HitMaterial.WOOD -> 200
                    com.example.model.HitMaterial.CONCRETE -> 220
                    com.example.model.HitMaterial.DIRT -> 190
                    com.example.model.HitMaterial.WATER -> 250
                    com.example.model.HitMaterial.FLESH -> 180
                }
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                val random = Random(System.currentTimeMillis())

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val sample = when (material) {
                        com.example.model.HitMaterial.METAL -> {
                            val env = kotlin.math.exp(-t * 15.0)
                            val ping1 = sin(2.0 * PI * 3200.0 * t) * 0.6
                            val ping2 = sin(2.0 * PI * 6100.0 * t) * 0.35
                            (ping1 + ping2) * env
                        }
                        com.example.model.HitMaterial.GLASS -> {
                            val env = kotlin.math.exp(-t * 20.0)
                            val shatter1 = sin(2.0 * PI * 4400.0 * t) * 0.5
                            val shatter2 = (random.nextDouble() * 2.0 - 1.0) * 0.5
                            (shatter1 + shatter2) * env
                        }
                        com.example.model.HitMaterial.WOOD -> {
                            val env = kotlin.math.exp(-t * 22.0)
                            val splinter = sin(2.0 * PI * 480.0 * t) * 0.7 + (random.nextDouble() * 0.3)
                            splinter * env
                        }
                        com.example.model.HitMaterial.CONCRETE -> {
                            val env = kotlin.math.exp(-t * 24.0)
                            val dust = (random.nextDouble() * 2.0 - 1.0) * 0.6
                            val thud = sin(2.0 * PI * 130.0 * t) * 0.6
                            (dust + thud) * env
                        }
                        com.example.model.HitMaterial.DIRT -> {
                            val env = kotlin.math.exp(-t * 26.0)
                            val sand = (random.nextDouble() * 2.0 - 1.0) * 0.5
                            val thud = sin(2.0 * PI * 85.0 * t) * 0.7
                            (sand + thud) * env
                        }
                        com.example.model.HitMaterial.WATER -> {
                            val env = kotlin.math.exp(-t * 18.0)
                            val plop = sin(2.0 * PI * (400.0 - t * 300.0).coerceAtLeast(80.0) * t) * 0.7
                            plop * env
                        }
                        com.example.model.HitMaterial.FLESH -> {
                            val env = kotlin.math.exp(-t * 25.0)
                            val thud = sin(2.0 * PI * 105.0 * t) * 0.8
                            thud * env
                        }
                    } * masterVolume * sfxVolume
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playReloadStep(step: Int) {
        if (hapticsEnabled) {
            triggerVibration(25, 100)
        }
        if (!soundEnabled) return

        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 160
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = kotlin.math.exp(-t * 25.0)
                    val freq = when (step) {
                        0 -> 650.0 // Mag out clack
                        1 -> 950.0 // Mag in snap
                        else -> 1500.0 // Slide rack / bolt cock
                    }
                    val sample = (sin(2.0 * PI * freq * t) * 0.5 + (if (i < 200) 0.3 else 0.0)) * env * masterVolume * sfxVolume
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playWeaponSwitchSound() {
        if (hapticsEnabled) triggerVibration(20, 80)
        if (!soundEnabled) return
        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 180
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = kotlin.math.exp(-t * 18.0)
                    val sling = sin(2.0 * PI * (320.0 + t * 400.0) * t) * 0.4
                    val sample = sling * env * masterVolume * sfxVolume
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playSlideSound() {
        if (hapticsEnabled) triggerVibration(50, 120)
        if (!soundEnabled) return
        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 380
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                val random = Random(123)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val progress = t / (durationMs / 1000.0)
                    val env = sin(PI * progress)
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.5
                    val friction = sin(2.0 * PI * (160.0 - t * 60.0) * t) * 0.4
                    val sample = (noise + friction) * env * masterVolume * sfxVolume
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun playJumpSound() {
        if (hapticsEnabled) triggerVibration(30, 90)
        if (!soundEnabled) return
        scope.launch {
            try {
                val sampleRate = 44100
                val durationMs = 150
                val numSamples = (sampleRate * durationMs / 1000)
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = kotlin.math.exp(-t * 22.0)
                    val thump = sin(2.0 * PI * (120.0 - t * 40.0) * t) * 0.6
                    val sample = thump * env * masterVolume * sfxVolume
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
