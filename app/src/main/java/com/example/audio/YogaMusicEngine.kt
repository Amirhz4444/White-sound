package com.example.audio

import com.example.data.YogaInstrument
import com.example.data.YogaMusicCatalog
import com.example.data.YogaTrackProfile
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Polyphonic generative instrumental yoga & meditation synthesizer.
 * Renders any of the 100 YogaTrackProfile entries offline with distinct instrument timbre,
 * modal scale progressions, breathy flute envelopes, plucked harps, warm tanpura drones,
 * and evolving non-repeating phrases well beyond 10 minutes.
 */
internal class YogaMusicEngine(private val rng: Random) {

    private class NoteVoice {
        var active = false
        var phase1 = 0.0
        var phase2 = 0.0
        var phase3 = 0.0
        var freq = 220.0
        var ageSec = 0.0
        var durationSec = 4.0
        var amp = 0.3
        var breathLp = 0.0
    }

    private val voices = Array(6) { NoteVoice() }
    private val dronePhases = DoubleArray(4) { rng.nextDouble() * DSP_TWO_PI }
    private var droneLp = 0.0
    private var currentTrackId: String? = null
    private var currentProfile: YogaTrackProfile = YogaMusicCatalog.allTracks.first()
    private var nextNoteWait = DSP_SAMPLE_RATE / 2
    private var chordTimer = DSP_SAMPLE_RATE * 20
    private var chordRootMult = 1.0
    private var targetRootMult = 1.0
    private var breathPhase = 0.0

    fun next(trackId: String): Double {
        if (trackId != currentTrackId) {
            currentTrackId = trackId
            currentProfile = YogaMusicCatalog.byId[trackId] ?: YogaMusicCatalog.allTracks.first()
            chordRootMult = 1.0
            targetRootMult = 1.0
            nextNoteWait = DSP_SAMPLE_RATE / 3
            chordTimer = DSP_SAMPLE_RATE * currentProfile.chordCycleSec
        }

        val p = currentProfile
        val sr = DSP_SAMPLE_RATE.toDouble()

        // Slow harmonic root progression across consonant modal intervals
        chordTimer--
        if (chordTimer <= 0) {
            val shifts = doubleArrayOf(1.0, 0.8909, 1.1225, 0.7492, 1.3348) // root, -2, +2, -5, +5 semitones
            targetRootMult = shifts[rng.nextInt(shifts.size)]
            chordTimer = (p.chordCycleSec + rng.nextInt(14)) * DSP_SAMPLE_RATE
        }
        chordRootMult += (targetRootMult - chordRootMult) * 0.00004

        // Breathing warm drone bed tuned to track root & instrument
        breathPhase += DSP_TWO_PI * 0.14 / sr
        val breath = 0.62 + 0.38 * sin(breathPhase)
        val root = p.rootHz * chordRootMult
        val droneRatios = when (p.instrument) {
            YogaInstrument.TANPURA_DRONE -> doubleArrayOf(1.0, 1.498, 2.0, 2.004)
            YogaInstrument.CELLO_DRONE -> doubleArrayOf(0.5, 1.0, 1.5, 2.0)
            else -> doubleArrayOf(1.0, 1.498, 1.999, 2.996)
        }
        var rawDrone = 0.0
        for (d in dronePhases.indices) {
            dronePhases[d] += DSP_TWO_PI * (root * droneRatios[d]) / sr
            val wave = if (p.instrument == YogaInstrument.CELLO_DRONE || p.instrument == YogaInstrument.TANPURA_DRONE) {
                sin(dronePhases[d]) * 0.72 + sin(dronePhases[d] * 2.0) * 0.22 + sin(dronePhases[d] * 3.0) * 0.06
            } else {
                sin(dronePhases[d]) * 0.85 + sin(dronePhases[d] * 2.0) * 0.15
            }
            rawDrone += wave * (if (d == 0) 0.36 else 0.20)
        }
        droneLp += (rawDrone - droneLp) * (p.warmthCutoff * (0.75 + 0.5 * breath))
        val droneOut = droneLp * p.droneLevel * (0.78 + 0.22 * breath)

        // Trigger fresh melodic note according to track cadence & scale
        nextNoteWait--
        if (nextNoteWait <= 0) {
            spawnNote(p, root)
            val pauseSec = p.noteIntervalMinSec + rng.nextDouble() * (p.noteIntervalMaxSec - p.noteIntervalMinSec)
            nextNoteWait = (pauseSec * DSP_SAMPLE_RATE).toInt().coerceAtLeast(DSP_SAMPLE_RATE / 2)
        }

        // Render polyphonic melodic voices with authentic instrument envelopes
        var notesOut = 0.0
        for (v in voices) {
            if (!v.active) continue
            v.ageSec += 1.0 / sr
            val prog = (v.ageSec / v.durationSec).coerceIn(0.0, 1.0)
            if (prog >= 1.0) {
                v.active = false
                continue
            }

            v.phase1 += DSP_TWO_PI * v.freq / sr
            v.phase2 += DSP_TWO_PI * (v.freq * 2.0) / sr
            v.phase3 += DSP_TWO_PI * (v.freq * 3.0) / sr

            val tone = when (p.instrument) {
                YogaInstrument.SOFT_PIANO -> {
                    val env = (prog / 0.025).coerceAtMost(1.0) * exp(-prog * 4.2)
                    (sin(v.phase1) * 0.68 + sin(v.phase2) * 0.24 + sin(v.phase3) * 0.08) * env
                }
                YogaInstrument.CELESTIAL_HARP -> {
                    val env = (prog / 0.015).coerceAtMost(1.0) * exp(-prog * 3.6)
                    (sin(v.phase1) * 0.72 + sin(v.phase2) * 0.20 + sin(v.phase3) * 0.08) * env
                }
                YogaInstrument.BAMBOO_FLUTE -> {
                    val env = sin(prog * PI).let { it * it }
                    val vib = 1.0 + 0.008 * sin(v.ageSec * 28.0)
                    val white = rng.nextDouble() * 2.0 - 1.0
                    v.breathLp += (white - v.breathLp) * 0.14
                    (sin(v.phase1 * vib) * 0.78 + sin(v.phase2) * 0.10 + v.breathLp * 0.16) * env
                }
                YogaInstrument.TIBETAN_BELLS -> {
                    val env = (prog / 0.02).coerceAtMost(1.0) * exp(-prog * 2.4)
                    val shimmer = sin(v.phase1 * 2.756) * 0.14 * exp(-prog * 3.8)
                    (sin(v.phase1) * 0.70 + sin(v.phase2 * 1.003) * 0.20 + shimmer) * env
                }
                YogaInstrument.GLASS_MARIMBA -> {
                    val env = (prog / 0.01).coerceAtMost(1.0) * exp(-prog * 5.2)
                    (sin(v.phase1) * 0.80 + sin(v.phase2 * 2.0) * 0.14) * env
                }
                YogaInstrument.TANPURA_DRONE, YogaInstrument.CELLO_DRONE -> {
                    val env = sin(prog * PI)
                    (sin(v.phase1) * 0.62 + sin(v.phase2) * 0.26 + sin(v.phase3) * 0.12) * env
                }
                YogaInstrument.WARM_PAD -> {
                    val env = sin(prog * PI).let { it * it }
                    (sin(v.phase1) * 0.75 + sin(v.phase2 * 1.002) * 0.25) * env
                }
            }
            notesOut += tone * v.amp
        }

        return (droneOut + notesOut * 0.42).coerceIn(-1.0, 1.0)
    }

    private fun spawnNote(p: YogaTrackProfile, rootHz: Double) {
        val slot = voices.firstOrNull { !it.active } ?: return
        val semitones = p.scale.intervals
        val interval = semitones[rng.nextInt(semitones.size)]
        val octaveMult = when (p.instrument) {
            YogaInstrument.GLASS_MARIMBA, YogaInstrument.TIBETAN_BELLS -> if (rng.nextBoolean()) 2.0 else 4.0
            YogaInstrument.CELLO_DRONE -> if (rng.nextBoolean()) 1.0 else 2.0
            YogaInstrument.BAMBOO_FLUTE -> 2.0
            else -> if (rng.nextDouble() < 0.35) 1.0 else 2.0
        }
        val freq = (rootHz * 2.0.pow(interval / 12.0) * octaveMult).coerceIn(130.0, 1480.0)
        slot.active = true
        slot.phase1 = 0.0
        slot.phase2 = 0.0
        slot.phase3 = 0.0
        slot.freq = freq
        slot.ageSec = 0.0
        slot.durationSec = when (p.instrument) {
            YogaInstrument.WARM_PAD, YogaInstrument.CELLO_DRONE -> 5.5 + rng.nextDouble() * 4.5
            YogaInstrument.TIBETAN_BELLS -> 4.8 + rng.nextDouble() * 4.0
            YogaInstrument.GLASS_MARIMBA -> 2.2 + rng.nextDouble() * 1.6
            else -> 3.0 + rng.nextDouble() * 3.0
        }
        slot.amp = 0.24 + rng.nextDouble() * 0.22
    }
}
