package com.example.audio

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
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Cozy, slow, comforting procedural background music inspired by gentle match-3 puzzle themes.
 * Pre-renders one seamless 8-bar F Major loop (76 BPM) with soft marimba/kalimba melody,
 * rolled harp arpeggios, plush warm pad, subtle bass, and a seamless circular echo tail.
 */
class CozyMusicPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playbackJob: Job? = null

    @Volatile
    private var isMuted: Boolean = false

    @Volatile
    private var isMusicEnabled: Boolean = true

    @Volatile
    private var isLifecyclePaused: Boolean = false

    @Volatile
    private var isAdPaused: Boolean = false

    @Volatile
    private var isDucked: Boolean = false

    @Volatile
    private var isHighTension: Boolean = false

    @Volatile
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var currentGain: Float = BASE_VOLUME

    private val loopPcm: ShortArray by lazy { renderSeamlessCozyLoop() }

    fun start() {
        if (playbackJob?.isActive == true) return
        playbackJob = scope.launch {
            val pcm = loopPcm
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(CHUNK_SAMPLES * 2)
            val bufferBytes = maxOf(minBuf * 2, CHUNK_SAMPLES * 4)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufferBytes)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            audioTrack = track
            val chunk = ShortArray(CHUNK_SAMPLES)
            var cursor = 0
            var wasPlaying = false

            try {
                while (isActive) {
                    val shouldPlay = !isMuted && isMusicEnabled && !isLifecyclePaused && !isAdPaused
                    if (!shouldPlay) {
                        if (wasPlaying) {
                            try {
                                track.pause()
                                track.flush()
                            } catch (_: Throwable) {
                            }
                            wasPlaying = false
                        }
                        delay(80L)
                        continue
                    }

                    if (!wasPlaying) {
                        try {
                            track.play()
                            wasPlaying = true
                        } catch (_: Throwable) {
                            delay(150L)
                            continue
                        }
                    }

                    val targetGain = when {
                        isDucked -> DUCKED_VOLUME
                        isHighTension -> TENSION_VOLUME
                        else -> BASE_VOLUME
                    }
                    currentGain += (targetGain - currentGain) * 0.14f

                    for (i in 0 until CHUNK_SAMPLES) {
                        val s = (pcm[cursor] * currentGain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        chunk[i] = s.toShort()
                        cursor += if (isHighTension && (i % 12 == 0)) 2 else 1
                        if (cursor >= pcm.size) cursor %= pcm.size
                    }

                    try {
                        track.write(chunk, 0, chunk.size, AudioTrack.WRITE_BLOCKING)
                    } catch (_: Throwable) {
                        delay(50L)
                    }
                }
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun setMusicEnabled(enabled: Boolean) {
        isMusicEnabled = enabled
    }

    fun setLifecyclePaused(paused: Boolean) {
        isLifecyclePaused = paused
    }

    fun setAdPaused(paused: Boolean) {
        isAdPaused = paused
    }

    fun setDucked(ducked: Boolean) {
        isDucked = ducked
    }

    fun setHighTension(high: Boolean) {
        isHighTension = high
    }

    fun release() {
        playbackJob?.cancel()
        scope.cancel()
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
    }

    /**
     * Synthesizes a seamless 8-bar cozy lullaby/marimba loop in warm F Major at 76 BPM.
     * Delay/echo tails wrap cyclically around the buffer end so looping has zero seams.
     */
    private fun renderSeamlessCozyLoop(): ShortArray {
        val beatSec = 60.0 / BPM
        val bars = 8
        val beatsPerBar = 4
        val totalSec = bars * beatsPerBar * beatSec
        val totalSamples = (totalSec * SAMPLE_RATE).roundToInt()
        val dry = DoubleArray(totalSamples)

        // Note frequencies (Hz) in cozy F Major
        val f2 = 87.31; val g2 = 98.00; val a2 = 110.00; val bb2 = 116.54
        val c3 = 130.81; val d3 = 146.83; val e3 = 164.81; val f3 = 174.61; val g3 = 196.00; val a3 = 220.00; val bb3 = 233.08
        val c4 = 261.63; val d4 = 293.66; val e4 = 329.63; val f4 = 349.23; val g4 = 392.00; val a4 = 440.00; val bb4 = 466.16
        val c5 = 523.25; val d5 = 587.33; val e5 = 659.25; val f5 = 698.46; val g5 = 783.99

        data class ChordBar(
            val bass: Double,
            val pad: DoubleArray,
            val arp: DoubleArray,
            val melody: List<Triple<Double, Double, Double>> // (beatOffset, freq, amp)
        )

        val progression = listOf(
            // Bar 1: Fmaj7 — gentle warm welcome
            ChordBar(
                bass = f2,
                pad = doubleArrayOf(f3, a3, c4, e4),
                arp = doubleArrayOf(f3, a3, c4, e4, c4, a3),
                melody = listOf(
                    Triple(0.0, a4, 0.24),
                    Triple(1.0, c5, 0.22),
                    Triple(2.0, d5, 0.20),
                    Triple(3.0, c5, 0.19)
                )
            ),
            // Bar 2: Dm7 — soft comforting sigh
            ChordBar(
                bass = d3 * 0.5,
                pad = doubleArrayOf(d3, f3, a3, c4),
                arp = doubleArrayOf(d3, f3, a3, c4, a3, f3),
                melody = listOf(
                    Triple(0.0, a4, 0.23),
                    Triple(1.5, f4, 0.19),
                    Triple(2.5, g4, 0.20),
                    Triple(3.0, a4, 0.22)
                )
            ),
            // Bar 3: Bbmaj7 — sweet lift like glowing candies
            ChordBar(
                bass = bb2 * 0.5,
                pad = doubleArrayOf(bb2, d3, f3, a3),
                arp = doubleArrayOf(bb2, d3, f3, a3, f3, d3),
                melody = listOf(
                    Triple(0.0, f5, 0.20),
                    Triple(1.0, d5, 0.21),
                    Triple(2.0, c5, 0.21),
                    Triple(3.0, bb4, 0.19)
                )
            ),
            // Bar 4: Csus4 -> C — dreamy floating pause
            ChordBar(
                bass = c3 * 0.5,
                pad = doubleArrayOf(c3, e3, g3, bb3),
                arp = doubleArrayOf(c3, f3, g3, c4, e3, g3),
                melody = listOf(
                    Triple(0.0, c5, 0.22),
                    Triple(1.5, bb4, 0.18),
                    Triple(2.5, a4, 0.20),
                    Triple(3.25, g4, 0.21)
                )
            ),
            // Bar 5: Am7 — cozy starlight glow
            ChordBar(
                bass = a2,
                pad = doubleArrayOf(a3 * 0.5, c3, e3, g3),
                arp = doubleArrayOf(a3, c4, e4, g3, e4, c4),
                melody = listOf(
                    Triple(0.0, e5, 0.20),
                    Triple(1.0, c5, 0.22),
                    Triple(2.0, a4, 0.21),
                    Triple(3.0, c5, 0.20)
                )
            ),
            // Bar 6: Dm7 — gentle playful twinkle
            ChordBar(
                bass = d3 * 0.5,
                pad = doubleArrayOf(d3, f3, a3, c4),
                arp = doubleArrayOf(d3, a3, c4, f4, c4, a3),
                melody = listOf(
                    Triple(0.0, d5, 0.22),
                    Triple(1.0, c5, 0.21),
                    Triple(2.0, bb4, 0.19),
                    Triple(3.0, a4, 0.22)
                )
            ),
            // Bar 7: Gm7 — warm reassurance
            ChordBar(
                bass = g2,
                pad = doubleArrayOf(g2, bb2, d3, f3),
                arp = doubleArrayOf(g3, bb3, d4, f4, d4, bb3),
                melody = listOf(
                    Triple(0.0, bb4, 0.21),
                    Triple(1.0, d5, 0.22),
                    Triple(2.0, f5, 0.20),
                    Triple(3.0, e5, 0.18)
                )
            ),
            // Bar 8: C9 -> C resolving gently back to Fmaj7
            ChordBar(
                bass = c3 * 0.5,
                pad = doubleArrayOf(c3, e3, g3, bb3),
                arp = doubleArrayOf(c3, e3, g3, d4, c4, g3),
                melody = listOf(
                    Triple(0.0, d5, 0.21),
                    Triple(1.0, c5, 0.22),
                    Triple(2.0, g4, 0.20),
                    Triple(3.0, a4, 0.19),
                    Triple(3.5, g5, 0.08) // tiny sparkling music-box turnaround!
                )
            )
        )

        progression.forEachIndexed { barIdx, bar ->
            val barStartSec = barIdx * beatsPerBar * beatSec
            val barDurSec = beatsPerBar * beatSec

            // 1. Plush warm pad chord (soft breathing swell across the bar)
            addWarmPad(dry, barStartSec, barDurSec, bar.pad, amp = 0.045, totalSamples = totalSamples)

            // 2. Soft low warm bass note on beat 1 & gentle echo on beat 3
            addSoftBass(dry, barStartSec, beatSec * 2.4, bar.bass, amp = 0.14, totalSamples = totalSamples)
            addSoftBass(dry, barStartSec + beatSec * 2.0, beatSec * 2.0, bar.bass, amp = 0.08, totalSamples = totalSamples)

            // 3. Rolled harp / pizzicato arpeggio
            bar.arp.forEachIndexed { idx, freq ->
                val arpOffset = idx * (beatSec * 0.62)
                addSoftHarpPluck(dry, barStartSec + arpOffset, freq, amp = 0.095, totalSamples = totalSamples)
            }

            // 4. Sweet Candy-Crush-style marimba / music-box melody
            bar.melody.forEach { (beatOff, freq, amp) ->
                addMarimbaNote(dry, barStartSec + beatOff * beatSec, freq, amp = amp, totalSamples = totalSamples)
            }
        }

        // Seamless circular stereo-feel delay (340ms + 510ms taps) for dreamy cozy warmth
        val delay1 = (SAMPLE_RATE * 0.34).roundToInt()
        val delay2 = (SAMPLE_RATE * 0.56).roundToInt()
        val out = ShortArray(totalSamples)
        var maxAbs = 0.001
        val mixed = DoubleArray(totalSamples)

        for (i in 0 until totalSamples) {
            val d1 = dry[(i - delay1 + totalSamples) % totalSamples]
            val d2 = dry[(i - delay2 + totalSamples) % totalSamples]
            val sample = dry[i] + d1 * 0.24 + d2 * 0.13
            mixed[i] = sample
            val a = kotlin.math.abs(sample)
            if (a > maxAbs) maxAbs = a
        }

        // Gentle soft-limiting & normalization for warm broadcast polish
        val norm = 0.88 / maxAbs
        for (i in 0 until totalSamples) {
            val shaped = tanh(mixed[i] * norm * 1.1) / tanh(1.1)
            out[i] = (shaped * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun addWarmPad(
        buf: DoubleArray,
        startSec: Double,
        durSec: Double,
        freqs: DoubleArray,
        amp: Double,
        totalSamples: Int
    ) {
        val start = (startSec * SAMPLE_RATE).roundToInt()
        val count = (durSec * SAMPLE_RATE).roundToInt()
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / count
            // Smooth raised-sine breath envelope (zero clicks at bar seams)
            val env = sin(p * PI) * sin(p * PI)
            var mix = 0.0
            for (f in freqs) {
                mix += sin(2.0 * PI * f * t) + 0.10 * sin(2.0 * PI * f * 2.0 * t)
            }
            val idx = (start + i) % totalSamples
            buf[idx] += (mix / freqs.size) * env * amp
        }
    }

    private fun addSoftBass(
        buf: DoubleArray,
        startSec: Double,
        durSec: Double,
        freq: Double,
        amp: Double,
        totalSamples: Int
    ) {
        val start = (startSec * SAMPLE_RATE).roundToInt()
        val count = (durSec * SAMPLE_RATE).roundToInt()
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.045).coerceAtMost(1.0)
            val decay = exp(-t * 1.9)
            val sample = (sin(2.0 * PI * freq * t) * 0.88 + sin(2.0 * PI * freq * 2.0 * t) * 0.12) * attack * decay * amp
            val idx = (start + i) % totalSamples
            buf[idx] += sample
        }
    }

    private fun addSoftHarpPluck(
        buf: DoubleArray,
        startSec: Double,
        freq: Double,
        amp: Double,
        totalSamples: Int
    ) {
        val durSec = 1.65
        val start = (startSec * SAMPLE_RATE).roundToInt()
        val count = (durSec * SAMPLE_RATE).roundToInt()
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.014).coerceAtMost(1.0)
            val body = sin(2.0 * PI * freq * t) * exp(-t * 2.8)
            val shimmer = sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 6.5) * 0.22
            val idx = (start + i) % totalSamples
            buf[idx] += (body + shimmer) * attack * amp
        }
    }

    private fun addMarimbaNote(
        buf: DoubleArray,
        startSec: Double,
        freq: Double,
        amp: Double,
        totalSamples: Int
    ) {
        val durSec = 1.9
        val start = (startSec * SAMPLE_RATE).roundToInt()
        val count = (durSec * SAMPLE_RATE).roundToInt()
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (t / 0.009).coerceAtMost(1.0)
            // Classic warm rounded marimba/music-box blend
            val fundamental = sin(2.0 * PI * freq * t) * exp(-t * 2.9)
            val octave = sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 7.5) * 0.16
            val chime = sin(2.0 * PI * freq * 3.0 * t) * exp(-t * 14.0) * 0.06
            val idx = (start + i) % totalSamples
            buf[idx] += (fundamental + octave + chime) * attack * amp
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SAMPLES = 1024
        private const val BPM = 76.0
        private const val BASE_VOLUME = 0.28f
        private const val TENSION_VOLUME = 0.36f
        private const val DUCKED_VOLUME = 0.12f
    }
}
