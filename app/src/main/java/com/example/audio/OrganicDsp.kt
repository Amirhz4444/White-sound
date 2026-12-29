package com.example.audio

import com.example.data.BirdArchetype
import com.example.data.BirdCatalog
import com.example.data.BirdProfile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

internal const val DSP_SAMPLE_RATE = 22050
internal const val DSP_TWO_PI = 2.0 * PI

/**
 * Smooth random-walk value-noise oscillator producing continuously fresh,
 * non-repeating organic modulation over arbitrary multi-minute timescales (10+ min / hours).
 */
internal class OrganicDrift(
    private val intervalSamples: Int,
    private val rng: Random,
    private val minValue: Double = 0.0,
    private val maxValue: Double = 1.0
) {
    private var prevTarget = rng.nextDouble()
    private var nextTarget = rng.nextDouble()
    private var pos = rng.nextInt(intervalSamples.coerceAtLeast(1))

    fun next(): Double {
        pos++
        if (pos >= intervalSamples) {
            pos = 0
            prevTarget = nextTarget
            nextTarget = rng.nextDouble()
        }
        val t = pos.toDouble() / intervalSamples.toDouble()
        // Smoothstep cubic interpolation eliminates corners/robotic linear ramps
        val s = t * t * (3.0 - 2.0 * t)
        val norm = prevTarget + (nextTarget - prevTarget) * s
        return minValue + (maxValue - minValue) * norm
    }
}

/**
 * Paul Kellet refined pink noise generator (natural 1/f spectral balance).
 */
internal class PinkNoise {
    private var b0 = 0.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var b3 = 0.0
    private var b4 = 0.0
    private var b5 = 0.0
    private var b6 = 0.0

    fun next(rng: Random): Double {
        val white = rng.nextDouble() * 2.0 - 1.0
        b0 = 0.99886 * b0 + white * 0.0555179
        b1 = 0.99332 * b1 + white * 0.0750759
        b2 = 0.96900 * b2 + white * 0.1538520
        b3 = 0.86650 * b3 + white * 0.3104856
        b4 = 0.55000 * b4 + white * 0.5329522
        b5 = -0.7616 * b5 - white * 0.0168980
        val out = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11
        b6 = white * 0.115926
        return out.coerceIn(-1.0, 1.0)
    }
}

/**
 * Fast, numerically stable resonant Biquad filter (BandPass / LowPass)
 * updated periodically for smooth, natural wind/rain/purr spectral motion.
 */
internal class BiquadFilter {
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun setLowPass(freqHz: Double, q: Double = 0.707) {
        val f = freqHz.coerceIn(30.0, DSP_SAMPLE_RATE * 0.44)
        val w0 = DSP_TWO_PI * f / DSP_SAMPLE_RATE
        val alpha = sin(w0) / (2.0 * q.coerceAtLeast(0.25))
        val cosW0 = cos(w0)
        val invA0 = 1.0 / (1.0 + alpha)
        b0 = ((1.0 - cosW0) * 0.5) * invA0
        b1 = (1.0 - cosW0) * invA0
        b2 = b0
        a1 = (-2.0 * cosW0) * invA0
        a2 = (1.0 - alpha) * invA0
    }

    fun setBandPass(freqHz: Double, q: Double = 1.4) {
        val f = freqHz.coerceIn(40.0, DSP_SAMPLE_RATE * 0.44)
        val w0 = DSP_TWO_PI * f / DSP_SAMPLE_RATE
        val alpha = sin(w0) / (2.0 * q.coerceAtLeast(0.3))
        val cosW0 = cos(w0)
        val invA0 = 1.0 / (1.0 + alpha)
        b0 = alpha * invA0
        b1 = 0.0
        b2 = -alpha * invA0
        a1 = (-2.0 * cosW0) * invA0
        a2 = (1.0 - alpha) * invA0
    }

    fun process(x: Double): Double {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return if (y.isFinite()) y else 0.0
    }
}

/**
 * Polyphonic physical water droplet / aquarium bubble resonator (Minnaert chirp model).
 * Produces realistic rising water plinks and micro-splashes with randomized timing and resonance.
 */
internal class MinnaertDropPool(maxDrops: Int = 10) {
    private class Drop {
        var active = false
        var phase = 0.0
        var freq = 1000.0
        var glidePerSample = 0.0
        var env = 0.0
        var decay = 0.996
        var amp = 0.0
    }

    private val drops = Array(maxDrops) { Drop() }

    fun spawn(freqHz: Double, glideHz: Double, amp: Double, decayPerSample: Double) {
        val slot = drops.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.phase = 0.0
        slot.freq = freqHz.coerceIn(180.0, 6200.0)
        slot.glidePerSample = glideHz / DSP_SAMPLE_RATE
        slot.env = 1.0
        slot.decay = decayPerSample.coerceIn(0.985, 0.9996)
        slot.amp = amp
    }

    fun next(): Double {
        var sum = 0.0
        for (d in drops) {
            if (!d.active) continue
            d.freq += d.glidePerSample
            if (d.freq > 6800.0 || d.freq < 120.0) {
                d.active = false
                continue
            }
            d.phase += DSP_TWO_PI * d.freq / DSP_SAMPLE_RATE
            val attack = (1.0 - d.env).coerceAtMost(0.18) / 0.18
            sum += sin(d.phase) * d.env * attack * d.amp
            d.env *= d.decay
            if (d.env < 0.002) d.active = false
        }
        return sum
    }
}

/**
 * Polyphonic naturalistic bird syrinx voice engine capable of organically rotating
 * through any subset of the 100 BirdCatalog profiles with non-repeating phrases,
 * subtle breath turbulence, harmonic warmth, and spatial near/far volume depth.
 */
internal class BirdSyrinxPool(maxVoices: Int = 8, private val rng: Random) {

    private class Voice {
        var active = false
        var profile: BirdProfile? = null
        var phase1 = 0.0
        var phase2 = 0.0
        var vibratoPhase = 0.0
        var noiseLp = 0.0
        var syllablesLeft = 0
        var sampleInUnit = 0
        var unitLength = 1000
        var inGap = false
        var fStart = 2000.0
        var fMid = 2400.0
        var fEnd = 1800.0
        var distanceGain = 0.8
        var woodFilter = 0.0
        var phraseIndex = 0
    }

    private val voices = Array(maxVoices) { Voice() }
    private val nextSpawnCountdown = IntArray(maxVoices) { rng.nextInt(DSP_SAMPLE_RATE / 2, DSP_SAMPLE_RATE * 3) }
    private var lastBirdIndex = 0

    fun next(selectedBirdIds: List<String>, masterGain: Double): Double {
        if (selectedBirdIds.isEmpty()) return 0.0
        val count = selectedBirdIds.size
        // Scale concurrent voices gently so a 100-bird forest feels lush & natural, not noisy
        val maxConcurrent = when {
            count == 1 -> 1
            count <= 3 -> count
            count <= 10 -> 4
            count <= 30 -> 6
            else -> voices.size
        }

        var sum = 0.0
        for (vi in 0 until maxConcurrent) {
            val v = voices[vi]
            if (!v.active) {
                nextSpawnCountdown[vi]--
                if (nextSpawnCountdown[vi] <= 0) {
                    val birdId = pickNextBird(selectedBirdIds)
                    val profile = BirdCatalog.byId[birdId]
                    if (profile != null) {
                        startPhrase(v, profile)
                    } else {
                        nextSpawnCountdown[vi] = DSP_SAMPLE_RATE * 2
                    }
                }
                continue
            }

            val profile = v.profile ?: run {
                v.active = false
                continue
            }

            if (v.inGap) {
                v.sampleInUnit++
                if (v.sampleInUnit >= v.unitLength) {
                    v.inGap = false
                    v.sampleInUnit = 0
                    prepareSyllable(v, profile)
                }
                continue
            }

            val progress = (v.sampleInUnit.toDouble() / v.unitLength.coerceAtLeast(1).toDouble()).coerceIn(0.0, 1.0)
            // Quadratic Bezier pitch contour per syllable
            val oneMinus = 1.0 - progress
            var freq = oneMinus * oneMinus * v.fStart + 2.0 * oneMinus * progress * v.fMid + progress * progress * v.fEnd

            v.vibratoPhase += DSP_TWO_PI * (profile.vibratoHz * (0.9 + 0.2 * sin(v.phraseIndex.toDouble()))) / DSP_SAMPLE_RATE
            val vibMod = sin(v.vibratoPhase) * profile.vibratoDepth * freq
            freq = (freq + vibMod).coerceIn(140.0, 6200.0)

            // Smooth organic envelope (avoid harsh clicks & robotic rectangular starts)
            val env = when (profile.archetype) {
                BirdArchetype.WOODPECKER_TAP -> exp(-progress * 9.5) * sin(progress * PI).coerceAtLeast(0.0) * 1.8
                BirdArchetype.OWL_HOOT, BirdArchetype.COO -> sin(progress * PI).let { it * it }
                else -> {
                    val atk = (progress / 0.14).coerceAtMost(1.0)
                    val rel = ((1.0 - progress) / 0.24).coerceAtMost(1.0)
                    atk * rel * (0.85 + 0.15 * sin(progress * PI))
                }
            }

            val sample = if (profile.archetype == BirdArchetype.WOODPECKER_TAP) {
                val impulse = (rng.nextDouble() * 2.0 - 1.0)
                v.woodFilter += (impulse - v.woodFilter) * (freq / 2200.0).coerceIn(0.06, 0.35)
                v.woodFilter * env * 0.9
            } else {
                v.phase1 += DSP_TWO_PI * freq / DSP_SAMPLE_RATE
                v.phase2 += DSP_TWO_PI * (freq * 2.0) / DSP_SAMPLE_RATE
                val white = rng.nextDouble() * 2.0 - 1.0
                v.noiseLp += (white - v.noiseLp) * 0.22
                val core = sin(v.phase1) * (1.0 - profile.harmonicMix) + sin(v.phase2) * profile.harmonicMix
                val breath = v.noiseLp * profile.breathiness
                (core + breath) * env * 0.32
            }

            sum += sample * v.distanceGain * profile.loudness

            v.sampleInUnit++
            if (v.sampleInUnit >= v.unitLength) {
                v.syllablesLeft--
                v.sampleInUnit = 0
                if (v.syllablesLeft <= 0) {
                    v.active = false
                    val densityScale = when {
                        count <= 2 -> 1.0
                        count <= 10 -> 1.25
                        else -> 1.65
                    }
                    val pauseSec = (profile.pauseMinSec + rng.nextDouble() * (profile.pauseMaxSec - profile.pauseMinSec)) * densityScale
                    nextSpawnCountdown[vi] = (pauseSec * DSP_SAMPLE_RATE).toInt().coerceAtLeast(DSP_SAMPLE_RATE)
                } else {
                    v.inGap = true
                    val gapMs = when (profile.archetype) {
                        BirdArchetype.TRILL, BirdArchetype.RAPID_TWITTER -> 18.0 + rng.nextDouble() * 35.0
                        BirdArchetype.WOODPECKER_TAP -> 45.0 + rng.nextDouble() * 30.0
                        BirdArchetype.OWL_HOOT, BirdArchetype.COO -> 180.0 + rng.nextDouble() * 260.0
                        else -> 40.0 + rng.nextDouble() * 95.0
                    }
                    v.unitLength = (gapMs * DSP_SAMPLE_RATE / 1000.0).toInt().coerceAtLeast(180)
                }
            }
        }

        // Soft global normalization so chorus never clips
        return sum * masterGain * 0.72
    }

    private fun pickNextBird(selectedBirdIds: List<String>): String {
        if (selectedBirdIds.size == 1) return selectedBirdIds[0]
        // Mix rotational sweep + randomness so all selected birds appear freshly over 10+ minutes
        return if (rng.nextBoolean()) {
            lastBirdIndex = (lastBirdIndex + 1 + rng.nextInt(3)) % selectedBirdIds.size
            selectedBirdIds[lastBirdIndex]
        } else {
            selectedBirdIds[rng.nextInt(selectedBirdIds.size)]
        }
    }

    private fun startPhrase(v: Voice, p: BirdProfile) {
        v.active = true
        v.profile = p
        v.inGap = false
        v.sampleInUnit = 0
        v.phraseIndex++
        v.distanceGain = 0.42 + rng.nextDouble() * 0.58 // Natural near & far spatial depth
        v.syllablesLeft = p.syllableMin + rng.nextInt((p.syllableMax - p.syllableMin + 1).coerceAtLeast(1))
        prepareSyllable(v, p)
    }

    private fun prepareSyllable(v: Voice, p: BirdProfile) {
        val driftOctave = 0.88 + rng.nextDouble() * 0.24 // Fresh variation every phrase!
        val base = p.baseFreqHz * driftOctave
        val span = p.freqSpanHz * (0.6 + rng.nextDouble() * 0.65)
        val durJitter = 0.76 + rng.nextDouble() * 0.52
        v.unitLength = ((p.syllableDurMs * durJitter) * DSP_SAMPLE_RATE / 1000.0).toInt().coerceAtLeast(450)

        when (p.archetype) {
            BirdArchetype.WHISTLE_DESCEND -> {
                v.fStart = base + span * 0.7
                v.fMid = base + span * 0.35
                v.fEnd = base * 0.85
            }
            BirdArchetype.TRILL -> {
                val up = rng.nextBoolean()
                v.fStart = base + rng.nextDouble() * span * 0.5
                v.fMid = v.fStart + (if (up) span * 0.42 else -span * 0.3)
                v.fEnd = v.fStart + (if (up) -span * 0.1 else span * 0.25)
            }
            BirdArchetype.FLUTE_SONG -> {
                val step = (v.syllablesLeft % 3) * 0.28
                v.fStart = base + span * step
                v.fMid = v.fStart + span * (if (rng.nextBoolean()) 0.32 else -0.24)
                v.fEnd = base + span * (0.1 + rng.nextDouble() * 0.55)
            }
            BirdArchetype.COO -> {
                v.fStart = base * 0.96
                v.fMid = base * 1.12 + span * 0.22
                v.fEnd = base * 0.92
            }
            BirdArchetype.OWL_HOOT -> {
                v.fStart = base * (0.98 + rng.nextDouble() * 0.06)
                v.fMid = v.fStart * 1.04
                v.fEnd = v.fStart * 0.90
            }
            BirdArchetype.WOODPECKER_TAP -> {
                v.fStart = base + rng.nextDouble() * span
                v.fMid = v.fStart
                v.fEnd = v.fStart * 0.85
            }
            else -> {
                v.fStart = base + rng.nextDouble() * span * 0.55
                v.fMid = base + rng.nextDouble() * span * 0.95
                v.fEnd = base + rng.nextDouble() * span * 0.55
            }
        }
    }
}
