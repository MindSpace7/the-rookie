package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class MatchSoundCue {
    PITCH_WHOOSH,
    MITT_POP,
    GLOVE_CATCH,
    BAT_CRACK,
    BAT_MISHIT,
    FOUL_CALL,
    HOME_RUN,
    SWING_MISS,
    OUT_CALL,
    RUN_SCORED,
    INNING_CHANGE,
    CROWD_CHEER
}

/**
 * Procedural real baseball audio synthesizer using Android AudioTrack.
 * Generates bat cracks (aluminum vs wood), catcher mitt pops, swing-and-miss
 * whooshes, stadium crowd swells, UI clicks, and level-up fanfare with zero
 * external audio assets. Safe on headless JVMs (no-op on audio unavailability).
 */
class SoundEngine(
    @Volatile var enabled: Boolean = true
) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playClick() {
        if (!enabled) return
        playAsync(55) {
            val n = (sampleRate * 0.055).toInt()
            val out = ShortArray(n)
            var phase = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val freq = 580.0 * Math.pow(880.0 / 580.0, (t / 0.045).coerceAtMost(1.0))
                phase += freq / sampleRate
                val tri = 4.0 * kotlin.math.abs((phase % 1.0) - 0.5) - 1.0
                val env = 0.14 * exp(-t * 55.0)
                out[i] = (tri * env * Short.MAX_VALUE).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            out
        }
    }

    fun playMittPop() {
        if (!enabled) return
        playAsync(130) {
            val n = (sampleRate * 0.13).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var phase = 0.0
            var lp = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val freq = 165.0 * Math.pow(42.0 / 165.0, (t / 0.11).coerceAtMost(1.0))
                phase += 2.0 * PI * freq / sampleRate
                val thump = sin(phase) * 0.42 * exp(-t * 28.0)

                val white = rng.nextDouble() * 2.0 - 1.0
                lp = lp * 0.65 + white * 0.35
                val snap = if (t < 0.06) lp * 0.35 * exp(-t * 55.0) else 0.0
                val sample = (thump + snap).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playBatCrack(isHomeRun: Boolean = false, isHighSchool: Boolean = true) {
        if (!enabled) return
        val durMs = if (isHomeRun) 260L else 155L
        playAsync(durMs) {
            val n = (sampleRate * (durMs / 1000.0)).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var phase = 0.0
            var prev = 0.0
            val startFreq = if (isHighSchool) {
                if (isHomeRun) 1480.0 else 1260.0
            } else {
                if (isHomeRun) 620.0 else 480.0
            }
            val endFreq = if (isHighSchool) 740.0 else 180.0
            val rampSec = if (isHomeRun) 0.24 else 0.14

            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val white = rng.nextDouble() * 2.0 - 1.0
                val hp = white - prev
                prev = white * 0.55
                val crack = if (t < 0.085) hp * (if (isHomeRun) 0.52 else 0.38) * exp(-t * 58.0) else 0.0

                val freq = startFreq * Math.pow(endFreq / startFreq, (t / rampSec).coerceAtMost(1.0))
                phase += freq / sampleRate
                val body = if (isHighSchool) {
                    sin(2.0 * PI * phase)
                } else {
                    4.0 * kotlin.math.abs((phase % 1.0) - 0.5) - 1.0
                }
                val env = (if (isHomeRun) 0.38 else 0.26) * exp(-t * (if (isHomeRun) 14.0 else 24.0))
                val sample = (crack + body * env).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
        if (isHomeRun) {
            scope.launch {
                delay(120L)
                playHomeRunHorn()
                delay(100L)
                playCrowdCheer(1.05f)
            }
        }
    }

    fun playSwingMiss() {
        if (!enabled) return
        playAsync(165) {
            val n = (sampleRate * 0.165).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var bp = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val white = rng.nextDouble() * 2.0 - 1.0
                val alpha = if (t < 0.08) 0.15 + (t / 0.08) * 0.35 else 0.50 - ((t - 0.08) / 0.085) * 0.35
                bp = bp * (1.0 - alpha) + white * alpha
                val env = kotlin.math.sin(PI * (t / 0.165).coerceIn(0.0, 1.0)) * 0.28
                out[i] = (bp * env * Short.MAX_VALUE).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            out
        }
    }

    fun playCrowdCheer(durationSec: Float = 0.75f) {
        if (!enabled) return
        val durMs = (durationSec * 1000f).toLong().coerceIn(250L, 1400L)
        playAsync(durMs) {
            val n = (sampleRate * (durMs / 1000.0)).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var lp = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val white = rng.nextDouble() * 2.0 - 1.0
                b0 = 0.99765 * b0 + white * 0.0990460
                b1 = 0.96300 * b1 + white * 0.2965164
                b2 = 0.57000 * b2 + white * 1.0526913
                val pink = (b0 + b1 + b2 + white * 0.1848) * 0.12
                lp = lp * 0.72 + pink * 0.28
                val swell = if (t < 0.18) (t / 0.18) else exp(-(t - 0.18) * 3.2)
                val sample = (lp * swell * 1.4).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playLevelUp() {
        if (!enabled) return
        playAsync(430) {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            val totalSamples = (sampleRate * 0.43).toInt()
            val out = ShortArray(totalSamples)
            notes.forEachIndexed { idx, freq ->
                val startSample = (idx * 0.065 * sampleRate).toInt()
                val noteLen = (0.22 * sampleRate).toInt()
                var phase = 0.0
                for (j in 0 until noteLen) {
                    val pos = startSample + j
                    if (pos >= totalSamples) break
                    val localT = j.toDouble() / sampleRate
                    phase += freq / sampleRate
                    val tri = 4.0 * kotlin.math.abs((phase % 1.0) - 0.5) - 1.0
                    val env = 0.16 * exp(-localT * 14.0)
                    val mixed = out[pos] + (tri * env * Short.MAX_VALUE).roundToInt()
                    out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            out
        }
    }

    fun playPitchWhoosh() {
        if (!enabled) return
        playAsync(145) {
            val n = (sampleRate * 0.145).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var bp = 0.0
            var phase = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val prog = (t / 0.145).coerceIn(0.0, 1.0)
                val white = rng.nextDouble() * 2.0 - 1.0
                val alpha = 0.18 + sin(prog * PI) * 0.58
                bp = bp * (1.0 - alpha) + white * alpha
                // Subtle Doppler whistle layer for fastball zip
                val whistleFreq = 980.0 - prog * 540.0
                phase += whistleFreq / sampleRate
                val whistle = sin(2.0 * PI * phase) * 0.07 * sin(prog * PI)
                val env = sin(PI * prog) * 0.28
                val sample = (bp * env + whistle).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playGloveCatch() {
        if (!enabled) return
        playAsync(130) {
            val n = (sampleRate * 0.13).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var phase = 0.0
            var lp = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val freq = 148.0 * Math.pow(46.0 / 148.0, (t / 0.10).coerceAtMost(1.0))
                phase += 2.0 * PI * freq / sampleRate
                val leather = sin(phase) * 0.44 * exp(-t * 30.0)
                val white = rng.nextDouble() * 2.0 - 1.0
                lp = lp * 0.48 + white * 0.52
                val smack = if (t < 0.032) lp * 0.36 * exp(-t * 78.0) else 0.0
                val webSnap = if (t in 0.018..0.07) lp * 0.16 * exp(-(t - 0.018) * 55.0) else 0.0
                val sample = (leather + smack + webSnap).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playBatMishit(isHighSchool: Boolean = true) {
        if (!enabled) return
        playAsync(150) {
            val n = (sampleRate * 0.15).toInt()
            val out = ShortArray(n)
            val rng = Random(System.nanoTime())
            var phase = 0.0
            var rattlePhase = 0.0
            var prev = 0.0
            val baseFreq = if (isHighSchool) 380.0 else 195.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val white = rng.nextDouble() * 2.0 - 1.0
                val hp = white - prev
                prev = white * 0.42
                val dullSnap = if (t < 0.045) hp * 0.24 * exp(-t * 62.0) else 0.0
                val freq = baseFreq * Math.pow(95.0 / baseFreq, (t / 0.13).coerceAtMost(1.0))
                phase += freq / sampleRate
                // Choked handle vibration buzz
                rattlePhase += 128.0 / sampleRate
                val rattle = sin(2.0 * PI * rattlePhase) * 0.12 * exp(-t * 22.0)
                val body = sin(2.0 * PI * phase) * 0.26 * exp(-t * 26.0)
                val sample = (dullSnap + body + rattle).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playFoulCall(isHighSchool: Boolean = true) {
        if (!enabled) return
        playAsync(230) {
            val n = (sampleRate * 0.23).toInt()
            val out = ShortArray(n)
            var p1 = 0.0
            var p2 = 0.0
            var p3 = 0.0
            val pingFreq = if (isHighSchool) 1040.0 else 610.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                p1 += pingFreq / sampleRate
                val tap = if (t < 0.075) sin(2.0 * PI * p1) * 0.20 * exp(-t * 36.0) else 0.0
                val chime1 = if (t >= 0.065) {
                    p2 += 880.0 / sampleRate
                    sin(2.0 * PI * p2) * 0.14 * exp(-(t - 0.065) * 24.0)
                } else 0.0
                val chime2 = if (t >= 0.12) {
                    p3 += 659.25 / sampleRate
                    sin(2.0 * PI * p3) * 0.14 * exp(-(t - 0.12) * 22.0)
                } else 0.0
                val sample = (tap + chime1 + chime2).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playHomeRunHorn() {
        if (!enabled) return
        playAsync(520) {
            val n = (sampleRate * 0.52).toInt()
            val out = ShortArray(n)
            val freqs = doubleArrayOf(220.0, 277.18, 329.63)
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val env = when {
                    t < 0.04 -> t / 0.04
                    t < 0.34 -> 1.0
                    else -> exp(-(t - 0.34) * 14.0)
                } * 0.14
                var chord = 0.0
                freqs.forEach { f ->
                    chord += sin(2.0 * PI * f * t) + 0.35 * sin(4.0 * PI * f * t)
                }
                val sample = (chord * env / freqs.size * 1.4).coerceIn(-1.0, 1.0)
                out[i] = (sample * Short.MAX_VALUE).roundToInt().toShort()
            }
            out
        }
    }

    fun playOutCall() {
        if (!enabled) return
        playAsync(240) {
            val n = (sampleRate * 0.24).toInt()
            val out = ShortArray(n)
            val tones = doubleArrayOf(415.30, 311.13, 233.08)
            tones.forEachIndexed { idx, freq ->
                val start = (idx * 0.065 * sampleRate).toInt()
                val len = (0.11 * sampleRate).toInt()
                var phase = 0.0
                for (j in 0 until len) {
                    val pos = start + j
                    if (pos >= n) break
                    val lt = j.toDouble() / sampleRate
                    phase += freq / sampleRate
                    val tri = 4.0 * kotlin.math.abs((phase % 1.0) - 0.5) - 1.0
                    val env = 0.16 * exp(-lt * 19.0)
                    val mixed = out[pos] + (tri * env * Short.MAX_VALUE).roundToInt()
                    out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            out
        }
    }

    fun playRunScored() {
        if (!enabled) return
        playAsync(360) {
            val n = (sampleRate * 0.36).toInt()
            val out = ShortArray(n)
            val notes = doubleArrayOf(587.33, 739.99, 880.00, 1174.66)
            notes.forEachIndexed { idx, freq ->
                val start = (idx * 0.06 * sampleRate).toInt()
                val len = (0.17 * sampleRate).toInt()
                var phase = 0.0
                for (j in 0 until len) {
                    val pos = start + j
                    if (pos >= n) break
                    val lt = j.toDouble() / sampleRate
                    phase += freq / sampleRate
                    val tri = 4.0 * kotlin.math.abs((phase % 1.0) - 0.5) - 1.0
                    val env = 0.16 * exp(-lt * 14.0)
                    val mixed = out[pos] + (tri * env * Short.MAX_VALUE).roundToInt()
                    out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            out
        }
    }

    fun playInningChange() {
        if (!enabled) return
        playAsync(380) {
            val n = (sampleRate * 0.38).toInt()
            val out = ShortArray(n)
            val notes = doubleArrayOf(392.00, 493.88, 587.33)
            notes.forEachIndexed { idx, freq ->
                val start = (idx * 0.09 * sampleRate).toInt()
                val len = (0.20 * sampleRate).toInt()
                var phase = 0.0
                for (j in 0 until len) {
                    val pos = start + j
                    if (pos >= n) break
                    val lt = j.toDouble() / sampleRate
                    phase += freq / sampleRate
                    val organ = sin(2.0 * PI * phase) + 0.25 * sin(4.0 * PI * phase)
                    val env = 0.14 * exp(-lt * 11.0)
                    val mixed = out[pos] + (organ * env * Short.MAX_VALUE).roundToInt()
                    out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            out
        }
    }

    fun playMatchCue(cue: MatchSoundCue, isHighSchool: Boolean) {
        when (cue) {
            MatchSoundCue.PITCH_WHOOSH -> playPitchWhoosh()
            MatchSoundCue.MITT_POP -> playMittPop()
            MatchSoundCue.GLOVE_CATCH -> playGloveCatch()
            MatchSoundCue.BAT_CRACK -> playBatCrack(isHomeRun = false, isHighSchool = isHighSchool)
            MatchSoundCue.BAT_MISHIT -> playBatMishit(isHighSchool = isHighSchool)
            MatchSoundCue.FOUL_CALL -> playFoulCall(isHighSchool = isHighSchool)
            MatchSoundCue.HOME_RUN -> playBatCrack(isHomeRun = true, isHighSchool = isHighSchool)
            MatchSoundCue.SWING_MISS -> playSwingMiss()
            MatchSoundCue.OUT_CALL -> playOutCall()
            MatchSoundCue.RUN_SCORED -> playRunScored()
            MatchSoundCue.INNING_CHANGE -> playInningChange()
            MatchSoundCue.CROWD_CHEER -> playCrowdCheer(0.6f)
        }
    }

    private fun playAsync(durationMs: Long, synthesizer: () -> ShortArray) {
        scope.launch {
            runCatching {
                val pcm = synthesizer()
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(durationMs + 60L)
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
