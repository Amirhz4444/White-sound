package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import com.example.data.SoundId
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Real-time procedural ambient sound synthesizer using Android AudioTrack.
 * Generates 14 distinct organic soundscapes offline with zero external audio files.
 */
class AmbientAudioEngine(context: Context) {

    companion object {
        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SAMPLES = 1024
        private const val TWO_PI = 2.0 * PI
    }

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val activeVolumes = ConcurrentHashMap<SoundId, Float>()
    private val smoothedVolumes = FloatArray(SoundId.entries.size)
    @Volatile private var masterVolume = 0.8f
    @Volatile private var fadeMultiplier = 1.0f
    private val isRunning = AtomicBoolean(false)
    private var workerThread: Thread? = null
    private var audioTrack: AudioTrack? = null
    private var focusRequest: AudioFocusRequest? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                // Keep quiet gently via fade multiplier rather than crashing state
                fadeMultiplier = 0f
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                fadeMultiplier = 0.35f
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                fadeMultiplier = 1.0f
            }
        }
    }

    fun updateMix(
        layers: Map<SoundId, Float>,
        master: Float,
        shouldPlay: Boolean,
        timerFade: Float = 1.0f
    ) {
        masterVolume = master.coerceIn(0f, 1f)
        fadeMultiplier = timerFade.coerceIn(0f, 1f)
        SoundId.entries.forEach { id ->
            val v = layers[id]?.coerceIn(0f, 1f) ?: 0f
            if (v > 0f) {
                activeVolumes[id] = v
            } else {
                activeVolumes.remove(id)
            }
        }

        if (shouldPlay && activeVolumes.isNotEmpty()) {
            startIfNeeded()
        } else {
            stop()
        }
    }

    fun setTimerFade(multiplier: Float) {
        fadeMultiplier = multiplier.coerceIn(0f, 1f)
    }

    private fun startIfNeeded() {
        if (isRunning.get()) return
        requestAudioFocus()
        isRunning.set(true)
        workerThread = Thread(::renderLoop, "AvaAudioSynth").apply {
            priority = Thread.MAX_PRIORITY - 1
            isDaemon = true
            start()
        }
    }

    fun stop() {
        if (!isRunning.getAndSet(false)) return
        workerThread?.interrupt()
        try {
            workerThread?.join(300)
        } catch (_: InterruptedException) {
            // Ignored during teardown
        }
        workerThread = null
        releaseTrack()
        abandonAudioFocus()
    }

    fun release() {
        stop()
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
            focusRequest = req
            audioManager.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusChangeListener)
        }
    }

    private fun createTrack(): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(minBuf * 2, CHUNK_SAMPLES * 8)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        return AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private fun releaseTrack() {
        try {
            audioTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    it.pause()
                    it.flush()
                }
                it.stop()
                it.release()
            }
        } catch (_: Exception) {
            // Safe teardown
        }
        audioTrack = null
    }

    private fun renderLoop() {
        val track = try {
            createTrack().also {
                audioTrack = it
                it.play()
            }
        } catch (_: Exception) {
            isRunning.set(false)
            return
        }

        val rng = Random(System.nanoTime())
        val pcm = ShortArray(CHUNK_SAMPLES)
        val soundEntries = SoundId.entries

        // DSP state variables
        val pinkRain = PinkNoise()
        val pinkRiver = PinkNoise()
        val pinkForest = PinkNoise()
        val pinkDesert = PinkNoise()
        val pinkNoise = PinkNoise()
        val pinkAutumn = PinkNoise()

        // Filter states
        var whiteLp = 0.0
        var brownState = 0.0
        var rainLp = 0.0
        var rainHp = 0.0
        var rainDropEnv = 0.0
        var rainDropPhase = 0.0
        var rainDropFreq = 1600.0

        var thunderBrown = 0.0
        var thunderLp = 0.0
        var thunderEnv = 0.0
        var thunderWait = SAMPLE_RATE * 5

        var riverLp1 = 0.0
        var riverLp2 = 0.0
        var riverBp = 0.0

        var oceanLp = 0.0
        var oceanFoamLp = 0.0

        var forestLp = 0.0
        var cricketEnv = 0.0
        var cricketPhase = 0.0
        var cricketBurstTimer = 0

        var desertLp = 0.0
        var desertRes = 0.0
        var desertResVel = 0.0

        var fireRumble = 0.0
        var fireCrackEnv = 0.0
        var firePopEnv = 0.0
        var firePopPhase = 0.0

        var autumnLp = 0.0
        var autumnHp = 0.0

        // Ambient music phases (D minor9/add2 serene Persian-inspired voicing)
        val padFreqs = doubleArrayOf(146.83, 220.00, 293.66, 329.63, 440.00) // D3, A3, D4, E4, A4
        val padPhases = DoubleArray(padFreqs.size) { rng.nextDouble() * TWO_PI }
        var padLp = 0.0

        // Singing bowl harmonics
        var bowlPhase1 = 0.0
        var bowlPhase2 = 0.0
        var bowlPhase3 = 0.0
        var bowlStrikeEnv = 0.25
        var bowlWait = SAMPLE_RATE * 7

        // Night chimes (pentatonic soft bell)
        val chimeNotes = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)
        var chimePhase = 0.0
        var chimeEnv = 0.0
        var chimeFreq = 587.33
        var chimeWait = SAMPLE_RATE * 2

        var sampleIndex = 0L
        var smoothMaster = masterVolume * fadeMultiplier

        while (isRunning.get() && !Thread.currentThread().isInterrupted) {
            val targetMaster = masterVolume * fadeMultiplier

            // Update per-sound smoothed target volumes per chunk
            val targets = FloatArray(soundEntries.size)
            for (i in soundEntries.indices) {
                targets[i] = activeVolumes[soundEntries[i]] ?: 0f
            }

            for (s in 0 until CHUNK_SAMPLES) {
                val t = sampleIndex.toDouble() / SAMPLE_RATE.toDouble()
                sampleIndex++
                smoothMaster += (targetMaster - smoothMaster) * 0.0015f

                var mix = 0.0

                for (i in soundEntries.indices) {
                    val cur = smoothedVolumes[i] + (targets[i] - smoothedVolumes[i]) * 0.002f
                    smoothedVolumes[i] = cur
                    if (cur < 0.0008f) continue

                    val sample = when (soundEntries[i]) {
                        SoundId.SOFT_RAIN -> {
                            val n = pinkRain.next(rng)
                            rainLp += (n - rainLp) * 0.34
                            rainHp += (rainLp - rainHp) * 0.04
                            val bed = (rainLp - rainHp) * 0.55
                            if (rainDropEnv < 0.001 && rng.nextInt(1400) == 0) {
                                rainDropEnv = 0.14 + rng.nextDouble() * 0.16
                                rainDropFreq = 1100.0 + rng.nextDouble() * 1400.0
                            }
                            rainDropEnv *= 0.9965
                            rainDropPhase += TWO_PI * rainDropFreq / SAMPLE_RATE
                            val drop = sin(rainDropPhase) * rainDropEnv * 0.45
                            bed + drop
                        }

                        SoundId.THUNDERSTORM -> {
                            val n = pinkRain.next(rng)
                            val heavyRain = n * 0.42
                            thunderBrown = (thunderBrown + (rng.nextDouble() * 2.0 - 1.0) * 0.04) * 0.995
                            thunderLp += (thunderBrown - thunderLp) * 0.03
                            if (thunderEnv < 0.002) {
                                thunderWait--
                                if (thunderWait <= 0) {
                                    thunderEnv = 0.6 + rng.nextDouble() * 0.45
                                    thunderWait = SAMPLE_RATE * (6 + rng.nextInt(8))
                                }
                            } else {
                                thunderEnv *= 0.99994
                            }
                            val swell = thunderLp * thunderEnv * 5.2
                            heavyRain + swell
                        }

                        SoundId.RIVER -> {
                            val n = pinkRiver.next(rng)
                            val mod1 = 0.14 + 0.09 * sin(t * 1.15)
                            val mod2 = 0.28 + 0.12 * sin(t * 2.4 + 1.3)
                            riverLp1 += (n - riverLp1) * mod1
                            riverLp2 += (n - riverLp2) * mod2
                            val ripple = (riverLp2 - riverLp1) * 0.95
                            riverBp += (riverLp1 - riverBp) * 0.05
                            (riverLp1 * 0.50 + ripple * 0.55) * 0.72
                        }

                        SoundId.OCEAN -> {
                            val waveLfo = 0.5 + 0.5 * sin(t * TWO_PI / 8.5 - PI / 2.0)
                            val waveShape = waveLfo * waveLfo * (0.28 + 0.72 * waveLfo)
                            val w = rng.nextDouble() * 2.0 - 1.0
                            oceanLp += (w - oceanLp) * (0.04 + waveShape * 0.18)
                            oceanFoamLp += (w - oceanFoamLp) * (0.015 + waveShape * 0.08)
                            (oceanLp * 0.65 + (w - oceanFoamLp) * 0.08) * (0.22 + 0.78 * waveShape)
                        }

                        SoundId.FOREST -> {
                            val n = pinkForest.next(rng)
                            val breeze = 0.55 + 0.45 * sin(t * 0.35 + sin(t * 0.13))
                            forestLp += (n - forestLp) * (0.08 + breeze * 0.10)
                            val canopy = forestLp * 0.52 * (0.6 + 0.4 * breeze)
                            cricketBurstTimer++
                            val inBurst = (cricketBurstTimer % (SAMPLE_RATE / 2)) < (SAMPLE_RATE / 9)
                            val targetC = if (inBurst && sin(t * 24.0) > 0.0) 0.025 else 0.0
                            cricketEnv += (targetC - cricketEnv) * 0.02
                            cricketPhase += TWO_PI * 3680.0 / SAMPLE_RATE
                            val cricket = sin(cricketPhase) * cricketEnv
                            canopy + cricket
                        }

                        SoundId.DESERT -> {
                            val n = pinkDesert.next(rng)
                            val lfo = 0.5 + 0.5 * sin(t * 0.22 + 0.6 * sin(t * 0.08))
                            val cutoff = 0.03 + 0.11 * lfo
                            desertLp += (n - desertLp) * cutoff
                            // Resonant dune whistling harmonic
                            val w = 0.045 + 0.035 * sin(t * 0.19)
                            val force = (n * 0.12 - desertRes) * (w * w) - desertResVel * 0.045
                            desertResVel += force
                            desertRes += desertResVel
                            (desertLp * 0.65 + desertRes * 0.42) * (0.55 + 0.45 * lfo)
                        }

                        SoundId.CAMPFIRE -> {
                            val w = rng.nextDouble() * 2.0 - 1.0
                            fireRumble = (fireRumble + w * 0.035) * 0.992
                            if (fireCrackEnv < 0.005 && rng.nextInt(480) == 0) {
                                fireCrackEnv = 0.25 + rng.nextDouble() * 0.45
                            }
                            fireCrackEnv *= 0.985
                            val crackle = (rng.nextDouble() * 2.0 - 1.0) * fireCrackEnv * 0.55
                            if (firePopEnv < 0.005 && rng.nextInt(3800) == 0) {
                                firePopEnv = 0.55 + rng.nextDouble() * 0.4
                            }
                            firePopEnv *= 0.994
                            firePopPhase += TWO_PI * 240.0 / SAMPLE_RATE
                            val pop = sin(firePopPhase) * firePopEnv * 0.45
                            fireRumble * 2.2 + crackle + pop
                        }

                        SoundId.AUTUMN_WIND -> {
                            val n = pinkAutumn.next(rng)
                            val gust = 0.35 + 0.65 * (0.5 + 0.5 * sin(t * 0.48 + sin(t * 0.17) * 1.4))
                            autumnLp += (n - autumnLp) * (0.18 + gust * 0.22)
                            autumnHp += (autumnLp - autumnHp) * 0.06
                            (autumnLp - autumnHp) * 0.72 * gust
                        }

                        SoundId.WHITE_NOISE -> {
                            val w = rng.nextDouble() * 2.0 - 1.0
                            // Soft warmth roll-off so it feels pleasant & non-fatiguing
                            whiteLp += (w - whiteLp) * 0.55
                            whiteLp * 0.28
                        }

                        SoundId.BROWN_NOISE -> {
                            val w = rng.nextDouble() * 2.0 - 1.0
                            brownState = (brownState + w * 0.032) * 0.994
                            brownState * 1.85
                        }

                        SoundId.PINK_NOISE -> {
                            pinkNoise.next(rng) * 0.36
                        }

                        SoundId.AMBIENT_PAD -> {
                            var chord = 0.0
                            for (p in padFreqs.indices) {
                                val detune = 1.0 + 0.002 * sin(t * 0.18 + p)
                                padPhases[p] += TWO_PI * (padFreqs[p] * detune) / SAMPLE_RATE
                                chord += sin(padPhases[p]) * (if (p == 0) 0.32 else 0.17)
                            }
                            val breath = 0.55 + 0.45 * sin(t * 0.21)
                            padLp += (chord - padLp) * (0.04 + 0.06 * breath)
                            padLp * (0.34 + 0.18 * breath)
                        }

                        SoundId.SINGING_BOWL -> {
                            bowlWait--
                            if (bowlWait <= 0) {
                                bowlStrikeEnv = 0.9
                                bowlWait = SAMPLE_RATE * (9 + rng.nextInt(5))
                            }
                            bowlStrikeEnv *= 0.99992
                            bowlPhase1 += TWO_PI * 174.0 / SAMPLE_RATE
                            bowlPhase2 += TWO_PI * 175.6 / SAMPLE_RATE // subtle warm shimmer beat
                            bowlPhase3 += TWO_PI * 522.0 / SAMPLE_RATE
                            val drone = (sin(bowlPhase1) * 0.4 + sin(bowlPhase2) * 0.35 + sin(bowlPhase3) * 0.09)
                            drone * (0.14 + 0.36 * bowlStrikeEnv)
                        }

                        SoundId.NIGHT_CHIMES -> {
                            chimeWait--
                            if (chimeWait <= 0 && chimeEnv < 0.02) {
                                chimeFreq = chimeNotes[rng.nextInt(chimeNotes.size)]
                                chimeEnv = 0.48 + rng.nextDouble() * 0.22
                                chimePhase = 0.0
                                chimeWait = SAMPLE_RATE * (2 + rng.nextInt(4))
                            }
                            chimeEnv *= 0.99972
                            chimePhase += TWO_PI * chimeFreq / SAMPLE_RATE
                            val bell = sin(chimePhase) + 0.22 * sin(chimePhase * 2.0) * exp(-0.001)
                            bell * chimeEnv * 0.30
                        }
                    }

                    mix += sample * cur.toDouble()
                }

                // Gentle saturation prevents harsh digital clipping even with many layers active
                val finalSample = tanh(mix * smoothMaster.toDouble() * 0.95)
                val out = (finalSample * 24000.0).toInt().coerceIn(-32767, 32767).toShort()
                pcm[s] = out
            }

            try {
                track.write(pcm, 0, CHUNK_SAMPLES)
            } catch (_: Exception) {
                break
            }
        }
        releaseTrack()
    }

    /**
     * Paul Kellet's refined pink noise approximation (smooth 1/f spectral roll-off).
     */
    private class PinkNoise {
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
}
