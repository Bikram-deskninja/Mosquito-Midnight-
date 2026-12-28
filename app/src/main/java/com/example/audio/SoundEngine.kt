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
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural zero-asset audio engine using Android AudioTrack.
 */
class SoundEngine(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    private val musicPlayer = CozyMusicPlayer()

    @Volatile
    var isMuted: Boolean = false
        set(value) {
            field = value
            musicPlayer.setMuted(value)
        }

    private val buzzPcm: ShortArray by lazy { generateBuzzPcm(durationMs = 180, baseHz = 325.0) }
    private val whooshPcm: ShortArray by lazy { generateWhooshPcm() }
    private val thwackPcm: ShortArray by lazy { generateSelfSlapThwackPcm() }
    private val zapPcm: ShortArray by lazy { generateZapPcm() }
    private val groanPcm: ShortArray by lazy { generateGroanPcm() }
    private val snorePcm: ShortArray by lazy { generateSnorePcm() }
    private val lampClickPcm: ShortArray by lazy { generateClickPcm() }
    private val squashedPcm: ShortArray by lazy { generateSquashedPcm() }
    private val catHissPcm: ShortArray by lazy { generateCatHissPcm() }
    private val thunderPcm: ShortArray by lazy { generateThunderPcm() }
    private val victoryPcm: ShortArray by lazy { generateChimePcm(doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 1318.51)) }
    private val bellPcm: ShortArray by lazy { generateChimePcm(doubleArrayOf(659.25, 523.25, 659.25, 783.99, 1046.5)) }
    private val smokeWarnPcm: ShortArray by lazy { generateSmokeWarnPcm() }
    private val breakdownShoutPcm: ShortArray by lazy { generateBreakdownShoutPcm() }
    private val breakdownSobPcm: ShortArray by lazy { generateBreakdownSobPcm() }
    private val paperSlamPcm: ShortArray by lazy { generatePaperSlamPcm() }
    private val yippieCheerPcm: ShortArray by lazy { generateYippieCheerPcm() }
    private val newspaperFanfarePcm: ShortArray by lazy { generateNewspaperFanfarePcm() }
    private val megaBuzzPcm: ShortArray by lazy { generateMegaBuzzPcm() }
    private val swarmBuzzPcm: ShortArray by lazy { generateBuzzPcm(durationMs = 200, baseHz = 415.0) }
    private val powerUpActivatePcm: ShortArray by lazy { generateChimePcm(doubleArrayOf(587.33, 783.99, 1046.5, 1396.91)) }

    @Volatile
    private var isHighTension: Boolean = false

    private val buzzTensionPcm: ShortArray by lazy { generateBuzzPcm(durationMs = 180, baseHz = 390.0) }

    fun playHoldBuzz() {
        if (!isMuted) {
            if (isHighTension) playBuffer(buzzTensionPcm, volume = 0.38f)
            else playBuffer(buzzPcm, volume = 0.24f)
        }
    }

    fun playMegaBuzzPulse() {
        if (!isMuted) playBuffer(megaBuzzPcm, volume = 0.86f)
        vibrateShort(35L, 110)
    }

    fun playSwarmBuzzPulse() {
        if (!isMuted) playBuffer(swarmBuzzPcm, volume = 0.42f)
    }

    fun playPowerUpActivate() {
        if (!isMuted) playBuffer(powerUpActivatePcm, volume = 0.72f)
        vibrateShort(50L, 180)
    }

    fun playDodgeWhoosh() {
        if (!isMuted) playBuffer(whooshPcm, volume = 0.42f)
    }

    fun playSelfSlapThwack(isElectric: Boolean = false) {
        if (!isMuted) {
            playBuffer(if (isElectric) zapPcm else thwackPcm, volume = 0.88f)
        }
        vibrateDouble()
    }

    fun playCaughtSquash(isElectric: Boolean = false) {
        if (!isMuted) {
            playBuffer(if (isElectric) zapPcm else squashedPcm, volume = 0.85f)
        }
        vibrateShort(75L, 240)
    }

    fun playTeacherGroan() {
        if (!isMuted) playBuffer(groanPcm, volume = 0.44f)
    }

    fun playSnore() {
        if (!isMuted) playBuffer(snorePcm, volume = 0.26f)
    }

    fun playLampClick() {
        if (!isMuted) playBuffer(lampClickPcm, volume = 0.55f)
    }

    fun playSmokeWarning() {
        if (!isMuted) playBuffer(smokeWarnPcm, volume = 0.35f)
    }

    fun playCatHiss() {
        if (!isMuted) playBuffer(catHissPcm, volume = 0.72f)
        vibrateDouble()
    }

    fun playThunder() {
        if (!isMuted) playBuffer(thunderPcm, volume = 0.68f)
        vibrateShort(80L, 200)
    }

    fun playVictoryChime() {
        if (!isMuted) playBuffer(victoryPcm, volume = 0.66f)
    }

    fun playClassroomBell() {
        if (!isMuted) playBuffer(bellPcm, volume = 0.68f)
    }

    fun playBreakdownShout(nightNumber: Int) {
        if (!isMuted) {
            val useSob = nightNumber == 5 || nightNumber == 9
            playBuffer(if (useSob) breakdownSobPcm else breakdownShoutPcm, volume = 0.85f)
            if (nightNumber == 8) playBuffer(zapPcm, volume = 0.55f)
        }
        vibrateBreakdown()
    }

    fun playPaperSlam() {
        if (!isMuted) playBuffer(paperSlamPcm, volume = 0.90f)
        vibrateShort(90L, 255)
    }

    fun playYippieCheer() {
        if (!isMuted) playBuffer(yippieCheerPcm, volume = 0.92f)
        vibrateHappyCheer()
    }

    fun playNewspaperFanfare() {
        if (!isMuted) playBuffer(newspaperFanfarePcm, volume = 0.90f)
        vibrateHappyCheer()
    }

    fun startBackgroundMusic() {
        musicPlayer.start()
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicPlayer.setMusicEnabled(enabled)
    }

    fun setMusicLifecyclePaused(paused: Boolean) {
        musicPlayer.setLifecyclePaused(paused)
    }

    fun setMusicAdPaused(paused: Boolean) {
        musicPlayer.setAdPaused(paused)
    }

    fun setMusicDucked(ducked: Boolean) {
        musicPlayer.setDucked(ducked)
    }

    fun setHighTension(high: Boolean) {
        isHighTension = high
        musicPlayer.setHighTension(high)
    }

    fun release() {
        musicPlayer.release()
        scope.cancel()
    }

    private fun playBuffer(pcm: ShortArray, volume: Float) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(volume.coerceIn(0f, 1f))
                track.play()
                Thread.sleep((pcm.size * 1000L) / SAMPLE_RATE + 50L)
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun vibrateShort(durationMs: Long, amplitude: Int) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibrateDouble() {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 50, 40, 85), intArrayOf(0, 255, 0, 210), -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0, 50, 40, 85), -1)
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibrateBreakdown() {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 70, 45, 95, 45, 130),
                        intArrayOf(0, 220, 0, 255, 0, 240),
                        -1
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0, 70, 45, 95, 45, 130), -1)
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibrateHappyCheer() {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 45, 50, 45, 55, 80),
                        intArrayOf(0, 170, 0, 210, 0, 255),
                        -1
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0, 45, 50, 45, 55, 80), -1)
            }
        } catch (_: Throwable) {
        }
    }

    private fun generateBuzzPcm(durationMs: Int, baseHz: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / SAMPLE_RATE
            val env = (p / 0.12).coerceAtMost(1.0) * ((1.0 - p) / 0.2).coerceAtMost(1.0)
            phase += (baseHz + sin(2.0 * PI * 18.0 * t) * 45.0) / SAMPLE_RATE
            val frac = phase - phase.toLong()
            val sample = ((2.0 * frac - 1.0) * 0.42 + sin(2.0 * PI * frac) * 0.58) * env * 0.55
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateMegaBuzzPcm(): ShortArray {
        val count = (SAMPLE_RATE * 230) / 1000
        val out = ShortArray(count)
        var phaseA = 0.0
        var phaseB = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / SAMPLE_RATE
            val env = (p / 0.08).coerceAtMost(1.0) * ((1.0 - p) / 0.14).coerceAtMost(1.0)
            val vib = sin(2.0 * PI * 32.0 * t) * 70.0
            phaseA += (355.0 + vib) / SAMPLE_RATE
            phaseB += (710.0 - vib * 0.6) / SAMPLE_RATE
            val fracA = phaseA - phaseA.toLong()
            val fracB = phaseB - phaseB.toLong()
            val sawA = 2.0 * fracA - 1.0
            val sawB = 2.0 * fracB - 1.0
            val grit = sin(2.0 * PI * 112.0 * t) * 0.25
            val sample = (sawA * 0.50 + sawB * 0.34 + grit + sin(2.0 * PI * fracA) * 0.28) * env * 0.90
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateWhooshPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.14).toInt()
        val out = ShortArray(count)
        val rng = Random(12)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = 360.0 + p * 780.0
            phase += freq / SAMPLE_RATE
            val env = sin(p * PI)
            val s = (sin(2.0 * PI * phase) * 0.48 + rng.nextDouble(-0.35, 0.35)) * env
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateSelfSlapThwackPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.24).toInt()
        val out = ShortArray(count)
        val rng = Random(99)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 15.0)
            val slap = rng.nextDouble(-1.0, 1.0) * exp(-t * 36.0)
            val thud = sin(2.0 * PI * (190.0 * exp(-t * 12.0) + 56.0) * t) * env
            val s = (slap * 0.72 + thud * 0.80).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateZapPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.26).toInt()
        val out = ShortArray(count)
        val rng = Random(222)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 14.0)
            val buzz = sin(2.0 * PI * 120.0 * t) * sin(2.0 * PI * 920.0 * t)
            val crackle = rng.nextDouble(-1.0, 1.0) * (if (i % 9 < 3) 0.9 else 0.2)
            out[i] = (((buzz * 0.65 + crackle * 0.55) * env).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateSquashedPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.22).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            phase += (480.0 * exp(-p * 3.0) + 70.0) / SAMPLE_RATE
            val s = sin(2.0 * PI * phase) * (1.0 - p)
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateGroanPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.28).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val env = sin(p * PI)
            phase += (145.0 - p * 45.0 + sin(p * 18.0) * 6.0) / SAMPLE_RATE
            val frac = phase - phase.toLong()
            val s = ((2.0 * frac - 1.0) * 0.35 + sin(2.0 * PI * frac) * 0.65) * env * 0.55
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateSnorePcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.38).toInt()
        val out = ShortArray(count)
        val rng = Random(5)
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val env = sin(p * PI)
            val s = (sin(2.0 * PI * 92.0 * i / SAMPLE_RATE) * 0.5 + rng.nextDouble(-0.22, 0.22)) * env * 0.4
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateClickPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.05).toInt()
        val out = ShortArray(count)
        val rng = Random(7)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val s = rng.nextDouble(-1.0, 1.0) * exp(-t * 95.0)
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateSmokeWarnPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.16).toInt()
        val out = ShortArray(count)
        val rng = Random(404)
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val s = rng.nextDouble(-0.7, 0.7) * sin(p * PI)
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateCatHissPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.32).toInt()
        val out = ShortArray(count)
        val rng = Random(808)
        var prev = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val raw = rng.nextDouble(-1.0, 1.0)
            val hp = raw - prev * 0.78
            prev = raw
            val yowl = sin(2.0 * PI * (680.0 - 240.0 * p) * i / SAMPLE_RATE) * 0.35
            out[i] = (((hp * 0.7 + yowl) * sin(p * PI)).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateThunderPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.60).toInt()
        val out = ShortArray(count)
        val rng = Random(313)
        var lp = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val env = sin(p * PI) * exp(-p * 1.4)
            lp = lp * 0.91 + rng.nextDouble(-1.0, 1.0) * 0.09
            val s = (lp * 2.8 * env).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateChimePcm(notesHz: DoubleArray): ShortArray {
        val noteDur = 0.09
        val totalSec = notesHz.size * noteDur + 0.22
        val count = (SAMPLE_RATE * totalSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var mix = 0.0
            for (n in notesHz.indices) {
                val lt = t - n * noteDur
                if (lt >= 0.0) {
                    mix += (sin(2.0 * PI * notesHz[n] * lt) * 0.75) * exp(-lt * 9.5)
                }
            }
            out[i] = ((mix * 0.48).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateBreakdownShoutPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.68).toInt()
        val out = ShortArray(count)
        val rng = Random(77)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val env = (p / 0.06).coerceAtMost(1.0) * (1.0 - (p * 0.72))
            val freq = 230.0 - p * 85.0 + sin(p * 26.0) * 18.0
            phase += freq / SAMPLE_RATE
            val frac = phase - phase.toLong()
            val voice = (2.0 * frac - 1.0) * 0.42 + sin(2.0 * PI * frac) * 0.48
            val rasp = rng.nextDouble(-0.22, 0.22) * (1.0 - p * 0.5)
            out[i] = (((voice + rasp) * env * 0.85).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateBreakdownSobPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.78).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val wailEnv = sin(p * PI) * (0.55 + 0.45 * sin(p * 16.0 * PI).coerceAtLeast(0.0))
            val freq = 340.0 - p * 160.0 + sin(p * 20.0) * 28.0
            phase += freq / SAMPLE_RATE
            val frac = phase - phase.toLong()
            val s = (sin(2.0 * PI * frac) * 0.68 + (2.0 * frac - 1.0) * 0.28) * wailEnv
            out[i] = ((s * 0.82).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generatePaperSlamPcm(): ShortArray {
        val count = (SAMPLE_RATE * 0.34).toInt()
        val out = ShortArray(count)
        val rng = Random(515)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val slap = rng.nextDouble(-1.0, 1.0) * exp(-t * 28.0) * 0.75
            val deskBoom = sin(2.0 * PI * (120.0 * exp(-t * 10.0) + 42.0) * t) * exp(-t * 11.0) * 0.90
            out[i] = ((slap + deskBoom).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /**
     * Happy, bouncy cartoon "YIP-PIEEE!" victory cheer layered with playful "yay!" chimes
     * and bright sparkling classroom celebration noise.
     */
    private fun generateYippieCheerPcm(): ShortArray {
        val totalSec = 1.65
        val count = (SAMPLE_RATE * totalSec).toInt()
        val mix = DoubleArray(count)
        val rng = Random(2026)

        // Voice helper: bright happy vocal glide with harmonic formant sparkle & vibrato
        fun addHappyVoice(
            startSec: Double,
            durSec: Double,
            fStart: Double,
            fPeak: Double,
            fEnd: Double,
            amp: Double,
            vibratoHz: Double = 6.5
        ) {
            val s0 = (startSec * SAMPLE_RATE).toInt()
            val len = (durSec * SAMPLE_RATE).toInt()
            var phase = 0.0
            for (i in 0 until len) {
                val idx = s0 + i
                if (idx !in 0 until count) continue
                val p = i.toDouble() / len
                val t = i.toDouble() / SAMPLE_RATE
                val pitch = if (p < 0.35) {
                    fStart + (fPeak - fStart) * (p / 0.35)
                } else {
                    fPeak + (fEnd - fPeak) * ((p - 0.35) / 0.65)
                }
                val vib = if (p > 0.25) sin(2.0 * PI * vibratoHz * t) * pitch * 0.025 else 0.0
                phase += (pitch + vib) / SAMPLE_RATE
                val env = (p / 0.08).coerceAtMost(1.0) * ((1.0 - p) / 0.22).coerceAtMost(1.0)
                val wave = sin(2.0 * PI * phase) * 0.56 +
                    sin(4.0 * PI * phase) * 0.28 +
                    sin(6.0 * PI * phase) * 0.12 +
                    sin(8.0 * PI * phase) * 0.04
                mix[idx] += wave * env * amp
            }
        }

        // Main cheerful "YIP-PIEEE!" lead cheer
        addHappyVoice(0.02, 0.22, fStart = 540.0, fPeak = 980.0, fEnd = 900.0, amp = 0.42, vibratoHz = 5.0)
        addHappyVoice(0.28, 0.58, fStart = 760.0, fPeak = 1320.0, fEnd = 1140.0, amp = 0.48, vibratoHz = 7.2)

        // Second & third playful classmate "Yay!" echoes right behind!
        addHappyVoice(0.18, 0.34, fStart = 620.0, fPeak = 1060.0, fEnd = 990.0, amp = 0.24, vibratoHz = 6.0)
        addHappyVoice(0.46, 0.54, fStart = 880.0, fPeak = 1480.0, fEnd = 1320.0, amp = 0.22, vibratoHz = 7.8)
        addHappyVoice(0.76, 0.46, fStart = 700.0, fPeak = 1180.0, fEnd = 1046.5, amp = 0.20, vibratoHz = 6.5)

        // Soft classroom crowd applause / happy cheering shimmer
        var prev = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val swell = sin((p * PI).coerceIn(0.0, PI)) * exp(-p * 0.85)
            val noise = rng.nextDouble(-1.0, 1.0)
            val hp = noise - prev * 0.55
            prev = noise
            val clapPulse = 0.65 + 0.35 * sin(2.0 * PI * 9.5 * i / SAMPLE_RATE)
            mix[i] += hp * swell * clapPulse * 0.14
        }

        // Joyful sparkling victory arpeggio (C5 - E5 - G5 - C6 - E6 - G6)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 1318.51, 1567.98)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var chime = 0.0
            for (n in notes.indices) {
                val lt = t - (0.04 + n * 0.085)
                if (lt >= 0.0) {
                    chime += (sin(2.0 * PI * notes[n] * lt) * 0.78 + sin(4.0 * PI * notes[n] * lt) * 0.18) *
                        exp(-lt * 5.2)
                }
            }
            mix[i] += chime * 0.20
        }

        val out = ShortArray(count)
        for (i in 0 until count) {
            out[i] = (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /**
     * Party-popper pop + happy brassy bell fanfare for the Victory Newspaper Card.
     */
    private fun generateNewspaperFanfarePcm(): ShortArray {
        val totalSec = 1.45
        val count = (SAMPLE_RATE * totalSec).toInt()
        val mix = DoubleArray(count)
        val rng = Random(909)

        // Crisp party-popper "POP!" right at t = 0
        for (i in 0 until (SAMPLE_RATE * 0.14).toInt().coerceAtMost(count)) {
            val t = i.toDouble() / SAMPLE_RATE
            val pop = sin(2.0 * PI * (340.0 * exp(-t * 22.0) + 95.0) * t) * exp(-t * 24.0) * 0.55
            val burst = rng.nextDouble(-1.0, 1.0) * exp(-t * 32.0) * 0.35
            mix[i] += pop + burst
        }

        // Cheerful "Ta-da!" triumphant major chord fanfare (F5 - A5 - C6 - F6)
        val fanfareNotes = listOf(
            0.08 to 523.25,
            0.18 to 659.25,
            0.28 to 783.99,
            0.40 to 1046.50
        )
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            for ((start, freq) in fanfareNotes) {
                val lt = t - start
                if (lt >= 0.0) {
                    val decay = if (start >= 0.40) 2.2 else 5.0
                    val attack = (lt / 0.015).coerceAtMost(1.0)
                    val tone = sin(2.0 * PI * freq * lt) * 0.65 +
                        sin(4.0 * PI * freq * lt) * 0.22 +
                        sin(6.0 * PI * freq * lt) * 0.08
                    mix[i] += tone * attack * exp(-lt * decay) * 0.28
                }
            }
            // Extra little joyful twinkle on top
            if (t >= 0.42) {
                val st = t - 0.42
                mix[i] += sin(2.0 * PI * 1318.51 * st) * exp(-st * 4.5) * 0.14
                mix[i] += sin(2.0 * PI * 1567.98 * st) * exp(-st * 5.2) * 0.12
            }
        }

        val out = ShortArray(count)
        for (i in 0 until count) {
            out[i] = (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
