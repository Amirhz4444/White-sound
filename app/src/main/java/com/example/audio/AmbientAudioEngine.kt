package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import com.example.data.SoundId
import com.example.data.YogaMusicCatalog
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Offline real-time acoustic engine supporting:
 * - 4-layer evolving Rain & Thunderstorm
 * - Gentle / Strong / Desert / Autumn Wind
 * - Polyphonic 100-bird syrinx chorus
 * - 7 pet soundscapes
 * - 13 distinct noise colors & cozy textures
 * - 100 generative instrumental yoga music tracks
 */
class AmbientAudioEngine(context: Context) {

    companion object {
        private const val CHUNK_SAMPLES = 1024
        private const val CTRL_UPDATE_MASK = 63
    }

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val activeVolumes = ConcurrentHashMap<SoundId, Float>()
    private val smoothedVolumes = FloatArray(SoundId.entries.size)
    private val selectedYogaTrackRef = AtomicReference(YogaMusicCatalog.defaultTrackId)

    @Volatile private var masterVolume = 0.8f
    @Volatile private var fadeMultiplier = 1.0f
    private val isRunning = AtomicBoolean(false)
    private var workerThread: Thread? = null
    private var audioTrack: AudioTrack? = null
    private var focusRequest: AudioFocusRequest? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> fadeMultiplier = 0f
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> fadeMultiplier = 0.35f
            AudioManager.AUDIOFOCUS_GAIN -> fadeMultiplier = 1.0f
        }
    }

    fun updateMix(
        layers: Map<SoundId, Float>,
        selectedYogaTrackId: String,
        master: Float,
        shouldPlay: Boolean,
        timerFade: Float = 1.0f
    ) {
        masterVolume = master.coerceIn(0f, 1f)
        fadeMultiplier = timerFade.coerceIn(0f, 1f)
        selectedYogaTrackRef.set(selectedYogaTrackId)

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
        workerThread = Thread(::renderLoop, "AvaOrganicAudio").apply {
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
            // Ignored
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
            DSP_SAMPLE_RATE,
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
            .setSampleRate(DSP_SAMPLE_RATE)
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
        val sr = DSP_SAMPLE_RATE

        // Multi-minute non-repeating drift oscillators
        val rainIntensityDrift = OrganicDrift(sr * 53, rng, 0.72, 1.18)
        val rainAirDrift = OrganicDrift(sr * 29, rng, 520.0, 1280.0)
        val rainLeafDrift = OrganicDrift(sr * 19, rng, 1450.0, 3200.0)
        val rainClusterDrift = OrganicDrift(sr * 11, rng, 0.4, 1.55)
        val gentleWindMacro = OrganicDrift(sr * 47, rng, 0.42, 1.0)
        val gentleWindFreq1 = OrganicDrift(sr * 23, rng, 190.0, 480.0)
        val gentleWindFreq2 = OrganicDrift(sr * 37, rng, 460.0, 920.0)
        val strongWindMacro = OrganicDrift(sr * 41, rng, 0.48, 1.15)
        val strongWindGust = OrganicDrift(sr * 13, rng, 0.30, 1.25)
        val strongWindHowl1 = OrganicDrift(sr * 17, rng, 210.0, 620.0)
        val strongWindHowl2 = OrganicDrift(sr * 29, rng, 480.0, 1180.0)
        val desertDrift = OrganicDrift(sr * 61, rng, 0.45, 1.08)
        val desertFreq = OrganicDrift(sr * 31, rng, 160.0, 560.0)
        val autumnGust = OrganicDrift(sr * 15, rng, 0.35, 1.15)
        val autumnFreq = OrganicDrift(sr * 21, rng, 700.0, 2100.0)
        val riverFlowDrift = OrganicDrift(sr * 27, rng, 0.75, 1.12)
        val riverFreq1 = OrganicDrift(sr * 17, rng, 260.0, 680.0)
        val riverFreq2 = OrganicDrift(sr * 9, rng, 650.0, 1650.0)
        val forestBreezeDrift = OrganicDrift(sr * 43, rng, 0.42, 1.05)
        val noiseBreathDrift = OrganicDrift(sr * 71, rng, 0.88, 1.08)
        val noiseToneDrift = OrganicDrift(sr * 59, rng, 0.32, 0.58)
        val fireDraftDrift = OrganicDrift(sr * 33, rng, 0.70, 1.15)
        val spaceDrift = OrganicDrift(sr * 67, rng, 70.0, 190.0)

        // Noise sources & filters
        val pinkRain = PinkNoise()
        val pinkStorm = PinkNoise()
        val pinkRiver = PinkNoise()
        val pinkGentleWind = PinkNoise()
        val pinkStrongWind = PinkNoise()
        val pinkDesert = PinkNoise()
        val pinkAutumn = PinkNoise()
        val pinkForest = PinkNoise()
        val pinkNoise = PinkNoise()
        val pinkExtra = PinkNoise()

        val rainSheetBp = BiquadFilter()
        val rainLeafBp = BiquadFilter()
        val rainDistantLp = BiquadFilter()
        val stormLp = BiquadFilter()
        val gentleWindBp1 = BiquadFilter()
        val gentleWindBp2 = BiquadFilter()
        val strongWindBp1 = BiquadFilter()
        val strongWindBp2 = BiquadFilter()
        val strongWindSubLp = BiquadFilter()
        val desertBp = BiquadFilter()
        val autumnBp = BiquadFilter()
        val riverBp1 = BiquadFilter()
        val riverBp2 = BiquadFilter()
        val catPurrLp = BiquadFilter()
        val catMeowBp = BiquadFilter()
        val dogBarkLp = BiquadFilter()
        val dogBreathLp = BiquadFilter()
        val aquaFilterLp = BiquadFilter()
        val greenNoiseBp = BiquadFilter()
        val fanBp = BiquadFilter()
        val cabinLp = BiquadFilter()
        val trainLp = BiquadFilter()
        val spaceBp = BiquadFilter()

        // Polyphonic engines
        val rainDrops = MinnaertDropPool(maxDrops = 12)
        val roofDrips = MinnaertDropPool(maxDrops = 4)
        val aquaBubbles = MinnaertDropPool(maxDrops = 8)
        val petBirdPool = BirdSyrinxPool(maxVoices = 2, rng = rng)
        val parrotIds = listOf("bird_83", "bird_84", "bird_85", "bird_86", "bird_87")
        val yogaEngine = YogaMusicEngine(rng)

        // States
        var thunderBrown = 0.0
        var thunderEnv = 0.0
        var thunderEchoEnv = 0.0
        var thunderWait = sr * (4 + rng.nextInt(5))
        var thunderEchoWait = 0
        var oceanPhase = 0.0
        var oceanPeriodSec = 7.5 + rng.nextDouble() * 5.0
        var oceanPeakScale = 0.8 + rng.nextDouble() * 0.35
        var oceanLp = 0.0
        var oceanFoamLp = 0.0
        var whiteLp = 0.0
        var brownState = 0.0
        var prevBlue = 0.0
        var prevViolet1 = 0.0
        var prevViolet2 = 0.0
        var grayLp = 0.0
        var velvetLp = 0.0
        var fanPhase = 0.0
        var trainTimer = 0
        var trainClackEnv = 0.0
        var vinylPopEnv = 0.0
        var vinylHissLp = 0.0
        var spacePhase1 = 0.0
        var spacePhase2 = 0.0

        var forestLp = 0.0
        var c1Phase = 0.0
        var c2Phase = 0.0
        var c1Env = 0.0
        var c2Env = 0.0
        var c1Timer = rng.nextInt(sr)
        var c2Timer = rng.nextInt(sr)
        var fireRumble = 0.0
        var fireCrackEnv = 0.0
        var firePopEnv = 0.0
        var firePopPhase = 0.0
        var firePopFreq = 260.0

        var purrBreathPhase = 0.0
        var purrBreathRate = 0.24
        var purrMotorPhase = 0.0
        var purrMotorFreq = 25.5
        var meowActive = false
        var meowProgress = 0.0
        var meowDur = sr
        var meowBaseFreq = 460.0
        var meowPhase = 0.0
        var meowWait = sr * (3 + rng.nextInt(5))
        var meowNoise = 0.0
        var dogBreathPhase = 0.0
        var dogBreathRate = 0.19
        var dogSighEnv = 0.0
        var dogSighWait = sr * 18
        var barkEnv = 0.0
        var barkPhase = 0.0
        var barkFreq = 280.0
        var barkLeft = 0
        var barkWait = sr * (6 + rng.nextInt(10))
        var hamsterRustleEnv = 0.0
        var hamsterNibbleEnv = 0.0
        var hamsterLp = 0.0

        // Evolving modal pad
        val chords = arrayOf(
            doubleArrayOf(146.83, 220.00, 293.66, 329.63, 440.00),
            doubleArrayOf(116.54, 174.61, 220.00, 293.66, 349.23),
            doubleArrayOf(130.81, 196.00, 261.63, 293.66, 392.00),
            doubleArrayOf(196.00, 233.08, 293.66, 349.23, 440.00)
        )
        var chordIndex = rng.nextInt(chords.size)
        val curPadFreqs = chords[chordIndex].copyOf()
        val padPhases = DoubleArray(5) { rng.nextDouble() * DSP_TWO_PI }
        var chordChangeTimer = sr * (24 + rng.nextInt(26))
        var padLp = 0.0

        val bowlRoots = doubleArrayOf(164.81, 174.61, 196.00, 220.00, 246.94)
        var bowlRoot = bowlRoots[rng.nextInt(bowlRoots.size)]
        var bowlPhase1 = 0.0
        var bowlPhase2 = 0.0
        var bowlPhase3 = 0.0
        var bowlEnv = 0.28
        var bowlWait = sr * (9 + rng.nextInt(7))

        val chimeScale = doubleArrayOf(523.25, 587.33, 659.25, 698.46, 783.99, 880.00, 1046.50, 1174.66)
        var chimePhase = 0.0
        var chimeEnv = 0.0
        var chimeFreq = 587.33
        var chimeWait = sr * (2 + rng.nextInt(4))

        var sampleIndex = 0L
        var smoothMaster = masterVolume * fadeMultiplier

        while (isRunning.get() && !Thread.currentThread().isInterrupted) {
            val targetMaster = masterVolume * fadeMultiplier
            val currentYogaTrack = selectedYogaTrackRef.get()
            val targets = FloatArray(soundEntries.size) { activeVolumes[soundEntries[it]] ?: 0f }

            for (s in 0 until CHUNK_SAMPLES) {
                sampleIndex++
                val t = sampleIndex.toDouble() / sr.toDouble()
                smoothMaster += (targetMaster - smoothMaster) * 0.0015f

                val rInt = rainIntensityDrift.next()
                val rAir = rainAirDrift.next()
                val rLeaf = rainLeafDrift.next()
                val rCluster = rainClusterDrift.next()
                val gwMacro = gentleWindMacro.next()
                val gwF1 = gentleWindFreq1.next()
                val gwF2 = gentleWindFreq2.next()
                val swMacro = strongWindMacro.next()
                val swGust = strongWindGust.next()
                val swF1 = strongWindHowl1.next()
                val swF2 = strongWindHowl2.next()
                val desD = desertDrift.next()
                val desF = desertFreq.next()
                val autG = autumnGust.next()
                val autF = autumnFreq.next()
                val rivD = riverFlowDrift.next()
                val rivF1 = riverFreq1.next()
                val rivF2 = riverFreq2.next()
                val forD = forestBreezeDrift.next()
                val nBreath = noiseBreathDrift.next()
                val nTone = noiseToneDrift.next()
                val fireD = fireDraftDrift.next()
                val spFreq = spaceDrift.next()

                if ((sampleIndex.toInt() and CTRL_UPDATE_MASK) == 0) {
                    rainSheetBp.setBandPass(rAir, q = 0.85)
                    rainLeafBp.setBandPass(rLeaf, q = 1.15)
                    rainDistantLp.setLowPass(520.0 + rInt * 240.0, q = 0.7)
                    stormLp.setLowPass(140.0 + thunderEnv * 190.0, q = 0.8)
                    gentleWindBp1.setBandPass(gwF1, q = 1.5)
                    gentleWindBp2.setBandPass(gwF2, q = 1.2)
                    strongWindBp1.setBandPass(swF1, q = 2.6 + swGust * 1.4)
                    strongWindBp2.setBandPass(swF2, q = 3.2)
                    strongWindSubLp.setLowPass(160.0 + swGust * 140.0, q = 0.7)
                    desertBp.setBandPass(desF, q = 2.2)
                    autumnBp.setBandPass(autF, q = 1.25)
                    riverBp1.setBandPass(rivF1, q = 1.1)
                    riverBp2.setBandPass(rivF2, q = 1.3)
                    catPurrLp.setLowPass(240.0, q = 0.9)
                    catMeowBp.setBandPass(880.0 + 750.0 * sin(meowProgress * PI), q = 2.4)
                    dogBarkLp.setLowPass(620.0, q = 0.7)
                    dogBreathLp.setLowPass(420.0, q = 0.65)
                    aquaFilterLp.setLowPass(220.0, q = 0.7)
                    greenNoiseBp.setBandPass(480.0 + nBreath * 90.0, q = 0.85)
                    fanBp.setBandPass(310.0, q = 0.75)
                    cabinLp.setLowPass(260.0, q = 0.7)
                    trainLp.setLowPass(190.0, q = 0.75)
                    spaceBp.setBandPass(spFreq, q = 2.4)
                }

                var mix = 0.0

                for (i in soundEntries.indices) {
                    val cur = smoothedVolumes[i] + (targets[i] - smoothedVolumes[i]) * 0.002f
                    smoothedVolumes[i] = cur
                    if (cur < 0.0008f) continue

                    val sample = when (soundEntries[i]) {
                        SoundId.SOFT_RAIN -> {
                            val p = pinkRain.next(rng)
                            val sheet = rainDistantLp.process(p) * 0.42
                            val air = rainSheetBp.process(p) * 0.44
                            val leaf = rainLeafBp.process(rng.nextDouble() * 2.0 - 1.0) * 0.16 * rCluster
                            val dropChance = (950 / rCluster).toInt().coerceAtLeast(320)
                            if (rng.nextInt(dropChance) == 0) {
                                rainDrops.spawn(850.0 + rng.nextDouble() * 3100.0, 280.0 + rng.nextDouble() * 480.0, 0.09 + rng.nextDouble() * 0.18, 0.9945 + rng.nextDouble() * 0.003)
                            }
                            if (rng.nextInt(9800) == 0) {
                                roofDrips.spawn(360.0 + rng.nextDouble() * 340.0, 220.0, 0.22 + rng.nextDouble() * 0.16, 0.9972)
                            }
                            (sheet + air + leaf + rainDrops.next() * 0.55 + roofDrips.next() * 0.45) * rInt
                        }

                        SoundId.THUNDERSTORM -> {
                            val p = pinkStorm.next(rng)
                            val heavyWash = (rainDistantLp.process(p) * 0.38 + p * 0.26) * rInt
                            if (rng.nextInt(540) == 0) {
                                rainDrops.spawn(750.0 + rng.nextDouble() * 2900.0, 320.0, 0.14 + rng.nextDouble() * 0.16, 0.995)
                            }
                            thunderBrown = (thunderBrown + (rng.nextDouble() * 2.0 - 1.0) * 0.048) * 0.9955
                            if (thunderEnv < 0.003 && thunderEchoEnv < 0.003) {
                                thunderWait--
                                if (thunderWait <= 0) {
                                    thunderEnv = 0.65 + rng.nextDouble() * 0.45
                                    thunderEchoWait = (sr * (1.2 + rng.nextDouble() * 1.8)).toInt()
                                    thunderWait = sr * (9 + rng.nextInt(15))
                                }
                            } else {
                                thunderEnv *= 0.999935
                                if (thunderEchoWait > 0) {
                                    thunderEchoWait--
                                    if (thunderEchoWait == 0) thunderEchoEnv = 0.42 + rng.nextDouble() * 0.3
                                }
                                thunderEchoEnv *= 0.999945
                            }
                            heavyWash + rainDrops.next() * 0.35 + stormLp.process(thunderBrown) * (thunderEnv + thunderEchoEnv * 0.7) * 6.8
                        }

                        SoundId.RIVER -> {
                            val n = pinkRiver.next(rng)
                            if (rng.nextInt(2600) == 0) {
                                aquaBubbles.spawn(480.0 + rng.nextDouble() * 880.0, 620.0, 0.10 + rng.nextDouble() * 0.1, 0.996)
                            }
                            (riverBp1.process(n) * 0.68 + riverBp2.process(n) * 0.52 + aquaBubbles.next() * 0.25) * rivD * 0.85
                        }

                        SoundId.OCEAN -> {
                            oceanPhase += (1.0 / (oceanPeriodSec * sr))
                            if (oceanPhase >= 1.0) {
                                oceanPhase -= 1.0
                                oceanPeriodSec = 6.2 + rng.nextDouble() * 6.5
                                oceanPeakScale = 0.68 + rng.nextDouble() * 0.48
                            }
                            val env = if (oceanPhase < 0.38) sin((oceanPhase / 0.38) * (PI / 2.0)).let { it * it }
                            else ((1.0 - (oceanPhase - 0.38) / 0.62).let { it * it * 0.92 + 0.08 })
                            val w = rng.nextDouble() * 2.0 - 1.0
                            oceanLp += (w - oceanLp) * (0.03 + env * oceanPeakScale * 0.17)
                            oceanFoamLp += (w - oceanFoamLp) * (0.015 + env * oceanPeakScale * 0.09)
                            (oceanLp * 0.62 + (w - oceanFoamLp) * 0.11) * (0.20 + 0.80 * env * oceanPeakScale)
                        }

                        SoundId.GENTLE_WIND -> (gentleWindBp1.process(pinkGentleWind.next(rng)) * 0.75 + gentleWindBp2.process(pinkGentleWind.next(rng)) * 0.48) * gwMacro * 0.78
                        SoundId.STRONG_WIND -> {
                            val n = pinkStrongWind.next(rng)
                            (strongWindSubLp.process(n) * 0.95 * (0.6 + 0.5 * swGust) + strongWindBp1.process(n) * 0.85 * swGust + strongWindBp2.process(n) * 0.52 * (0.4 + 0.6 * swGust)) * swMacro * 0.82
                        }
                        SoundId.DESERT -> {
                            val n = pinkDesert.next(rng)
                            (desertBp.process(n) * 0.82 + n * 0.25) * desD * 0.78
                        }
                        SoundId.AUTUMN_WIND -> {
                            val n = pinkAutumn.next(rng)
                            autumnBp.process(n) * autG * 0.75 + if (rng.nextInt(3200) == 0) (rng.nextDouble() * 2.0 - 1.0) * 0.16 * autG else 0.0
                        }

                        SoundId.CAT_PURR -> {
                            purrBreathPhase += DSP_TWO_PI * purrBreathRate / sr
                            if (purrBreathPhase >= DSP_TWO_PI) {
                                purrBreathPhase -= DSP_TWO_PI
                                purrBreathRate = 0.19 + rng.nextDouble() * 0.09
                                purrMotorFreq = 23.5 + rng.nextDouble() * 4.5
                            }
                            val bs = sin(purrBreathPhase)
                            val inf = if (bs >= 0) 0.55 + 0.45 * bs else 0.35 + 0.38 * (-bs)
                            purrMotorPhase += DSP_TWO_PI * purrMotorFreq / sr
                            val motor = (0.5 + 0.5 * sin(purrMotorPhase)).let { it * it }
                            catPurrLp.process(((rng.nextDouble() * 2.0 - 1.0) * 0.36 + pinkNoise.next(rng) * 0.34) * (0.25 + 1.45 * motor)) * inf * 1.15
                        }

                        SoundId.CAT_MEOW -> {
                            if (!meowActive) {
                                meowWait--
                                if (meowWait <= 0) {
                                    meowActive = true; meowProgress = 0.0
                                    meowDur = (sr * (0.55 + rng.nextDouble() * 0.55)).toInt()
                                    meowBaseFreq = 390.0 + rng.nextDouble() * 210.0
                                    meowWait = sr * (5 + rng.nextInt(9))
                                }
                                0.0
                            } else {
                                meowProgress += 1.0 / meowDur.toDouble()
                                if (meowProgress >= 1.0) { meowActive = false; 0.0 }
                                else {
                                    meowPhase += DSP_TWO_PI * (meowBaseFreq * (0.86 + 0.36 * sin(meowProgress * PI) - 0.12 * meowProgress)) / sr
                                    val w = rng.nextDouble() * 2.0 - 1.0
                                    meowNoise += (w - meowNoise) * 0.18
                                    catMeowBp.process(sin(meowPhase) * 0.55 + sin(meowPhase * 2.0) * 0.28 + meowNoise * 0.22) * sin(meowProgress * PI).let { it * it } * 0.42
                                }
                            }
                        }

                        SoundId.DOG_BREATH -> {
                            dogBreathPhase += DSP_TWO_PI * dogBreathRate / sr
                            if (dogBreathPhase >= DSP_TWO_PI) { dogBreathPhase -= DSP_TWO_PI; dogBreathRate = 0.16 + rng.nextDouble() * 0.08 }
                            dogSighWait--; if (dogSighWait <= 0) { dogSighEnv = 0.85; dogSighWait = sr * (20 + rng.nextInt(25)) }
                            dogSighEnv *= 0.99991
                            dogBreathLp.process(pinkNoise.next(rng) * ((0.5 + 0.5 * sin(dogBreathPhase)).let { it * it * it } * 0.72 + dogSighEnv * 0.55)) * 1.1
                        }

                        SoundId.DOG_DISTANT -> {
                            if (barkEnv < 0.005) {
                                barkWait--
                                if (barkWait <= 0) {
                                    if (barkLeft <= 0) { barkLeft = 1 + rng.nextInt(3); barkFreq = 220.0 + rng.nextDouble() * 140.0 }
                                    barkEnv = 0.55 + rng.nextDouble() * 0.35; barkLeft--
                                    barkWait = if (barkLeft > 0) (sr * (0.28 + rng.nextDouble() * 0.25)).toInt() else sr * (8 + rng.nextInt(15))
                                }
                                0.0
                            } else {
                                barkEnv *= 0.99955
                                barkPhase += DSP_TWO_PI * (barkFreq * (0.85 + 0.3 * barkEnv)) / sr
                                dogBarkLp.process(sin(barkPhase) * 0.55 + (rng.nextDouble() * 2.0 - 1.0) * 0.32) * barkEnv * 0.36
                            }
                        }

                        SoundId.PET_PARROT -> petBirdPool.next(parrotIds, masterGain = 0.82)

                        SoundId.HAMSTER_HOME -> {
                            if (rng.nextInt(2200) == 0) hamsterRustleEnv = 0.45 + rng.nextDouble() * 0.4
                            hamsterRustleEnv *= 0.9985
                            if (rng.nextInt(4600) == 0) hamsterNibbleEnv = 0.55 + rng.nextDouble() * 0.3
                            hamsterNibbleEnv *= 0.993
                            val w = rng.nextDouble() * 2.0 - 1.0
                            hamsterLp += (w - hamsterLp) * 0.25
                            (w - hamsterLp) * hamsterRustleEnv * 0.42 + w * hamsterNibbleEnv * 0.24 + pinkNoise.next(rng) * 0.06
                        }

                        SoundId.AQUARIUM -> {
                            if (rng.nextInt(820) == 0) {
                                aquaBubbles.spawn(360.0 + rng.nextDouble() * 950.0, 420.0 + rng.nextDouble() * 680.0, 0.14 + rng.nextDouble() * 0.16, 0.995 + rng.nextDouble() * 0.003)
                            }
                            aquaFilterLp.process(pinkNoise.next(rng)) * 0.38 + aquaBubbles.next() * 0.62
                        }

                        SoundId.FOREST -> {
                            val n = pinkForest.next(rng)
                            forestLp += (n - forestLp) * (0.07 + forD * 0.11)
                            c1Timer--; if (c1Timer <= 0) c1Timer = sr * (1 + rng.nextInt(3))
                            c1Env += ((if (c1Timer < sr / 3 && sin(t * 21.0) > 0.1) 0.022 else 0.0) - c1Env) * 0.02
                            c1Phase += DSP_TWO_PI * 3560.0 / sr
                            c2Timer--; if (c2Timer <= 0) c2Timer = sr * (2 + rng.nextInt(4))
                            c2Env += ((if (c2Timer < sr / 4 && sin(t * 26.5) > 0.15) 0.016 else 0.0) - c2Env) * 0.02
                            c2Phase += DSP_TWO_PI * 4120.0 / sr
                            forestLp * 0.52 * forD + sin(c1Phase) * c1Env + sin(c2Phase) * c2Env
                        }

                        SoundId.CAMPFIRE -> {
                            val w = rng.nextDouble() * 2.0 - 1.0
                            fireRumble = (fireRumble + w * 0.035) * 0.992
                            if (fireCrackEnv < 0.005 && rng.nextInt(420) == 0) fireCrackEnv = 0.22 + rng.nextDouble() * 0.48
                            fireCrackEnv *= 0.986
                            if (firePopEnv < 0.005 && rng.nextInt(3600) == 0) { firePopEnv = 0.50 + rng.nextDouble() * 0.45; firePopFreq = 190.0 + rng.nextDouble() * 210.0 }
                            firePopEnv *= 0.9935; firePopPhase += DSP_TWO_PI * firePopFreq / sr
                            (fireRumble * 2.1 + (rng.nextDouble() * 2.0 - 1.0) * fireCrackEnv * 0.52 + sin(firePopPhase) * firePopEnv * 0.42) * fireD
                        }

                        // === 13 DISTINCT NOISE COLORS & TEXTURES ===
                        SoundId.WHITE_NOISE -> {
                            whiteLp += ((rng.nextDouble() * 2.0 - 1.0) - whiteLp) * nTone
                            whiteLp * 0.29 * nBreath
                        }
                        SoundId.BROWN_NOISE -> {
                            brownState = (brownState + (rng.nextDouble() * 2.0 - 1.0) * 0.032) * 0.994
                            brownState * 1.85 * nBreath
                        }
                        SoundId.PINK_NOISE -> pinkNoise.next(rng) * 0.36 * nBreath
                        SoundId.BLUE_NOISE -> {
                            val w = pinkExtra.next(rng)
                            val diff = w - prevBlue
                            prevBlue = w
                            diff * 0.62 * nBreath
                        }
                        SoundId.VIOLET_NOISE -> {
                            val w = rng.nextDouble() * 2.0 - 1.0
                            val d1 = w - prevViolet1; prevViolet1 = w
                            val d2 = d1 - prevViolet2; prevViolet2 = d1
                            d2 * 0.095 * nBreath
                        }
                        SoundId.GREEN_NOISE -> greenNoiseBp.process(pinkExtra.next(rng)) * 0.92 * nBreath
                        SoundId.GRAY_NOISE -> {
                            val p = pinkExtra.next(rng)
                            grayLp += (p - grayLp) * 0.22
                            (p * 0.24 + grayLp * 0.22) * nBreath
                        }
                        SoundId.VELVET_NOISE -> {
                            val impulse = if (rng.nextInt(14) == 0) (if (rng.nextBoolean()) 1.0 else -1.0) * (0.4 + rng.nextDouble() * 0.6) else 0.0
                            velvetLp += (impulse - velvetLp) * 0.08
                            velvetLp * 1.65 * nBreath
                        }
                        SoundId.FAN_NOISE -> {
                            fanPhase += DSP_TWO_PI * 1.1 / sr
                            val blade = 0.86 + 0.14 * sin(fanPhase)
                            val hum = sin(t * DSP_TWO_PI * 60.0) * 0.04
                            (fanBp.process(pinkExtra.next(rng)) * 0.95 + hum) * blade
                        }
                        SoundId.AIRPLANE_CABIN -> {
                            val rush = cabinLp.process(pinkExtra.next(rng)) * 1.15
                            val turbine = (sin(t * DSP_TWO_PI * 92.0) + sin(t * DSP_TWO_PI * 93.2)) * 0.028
                            (rush + turbine) * nBreath
                        }
                        SoundId.TRAIN_NOISE -> {
                            trainTimer++
                            val cycle = trainTimer % (sr * 3)
                            if (cycle == 0 || cycle == sr / 4) trainClackEnv = 0.65
                            trainClackEnv *= 0.994
                            val bed = trainLp.process(pinkExtra.next(rng)) * 1.10
                            val clack = (rng.nextDouble() * 2.0 - 1.0) * trainClackEnv * 0.24
                            (bed + clack) * nBreath
                        }
                        SoundId.VINYL_CRACKLE -> {
                            vinylHissLp += ((rng.nextDouble() * 2.0 - 1.0) - vinylHissLp) * 0.28
                            if (rng.nextInt(2600) == 0) vinylPopEnv = 0.35 + rng.nextDouble() * 0.55
                            vinylPopEnv *= 0.92
                            vinylHissLp * 0.11 + (rng.nextDouble() * 2.0 - 1.0) * vinylPopEnv * 0.36
                        }
                        SoundId.DEEP_SPACE -> {
                            spacePhase1 += DSP_TWO_PI * 55.0 / sr
                            spacePhase2 += DSP_TWO_PI * 82.4 / sr
                            val shimmer = spaceBp.process(pinkExtra.next(rng)) * 0.72
                            val sub = (sin(spacePhase1) * 0.18 + sin(spacePhase2) * 0.12) * nBreath
                            shimmer + sub
                        }

                        // === YOGA MUSIC & AMBIENT ===
                        SoundId.YOGA_MUSIC -> yogaEngine.next(currentYogaTrack)
                        SoundId.AMBIENT_PAD -> {
                            chordChangeTimer--
                            if (chordChangeTimer <= 0) {
                                chordIndex = (chordIndex + 1 + rng.nextInt(chords.size - 1)) % chords.size
                                chordChangeTimer = sr * (24 + rng.nextInt(28))
                            }
                            var chord = 0.0
                            for (p in curPadFreqs.indices) {
                                curPadFreqs[p] += (chords[chordIndex][p] - curPadFreqs[p]) * 0.00008
                                padPhases[p] += DSP_TWO_PI * (curPadFreqs[p] * (1.0 + 0.0022 * sin(t * (0.14 + p * 0.03)))) / sr
                                chord += sin(padPhases[p]) * (if (p == 0) 0.30 else 0.16)
                            }
                            padLp += (chord - padLp) * (0.03 + 0.06 * nBreath)
                            padLp * 0.36
                        }
                        SoundId.SINGING_BOWL -> {
                            bowlWait--
                            if (bowlWait <= 0) { bowlRoot = bowlRoots[rng.nextInt(bowlRoots.size)]; bowlEnv = 0.92; bowlWait = sr * (10 + rng.nextInt(8)) }
                            bowlEnv *= 0.99993
                            bowlPhase1 += DSP_TWO_PI * bowlRoot / sr
                            bowlPhase2 += DSP_TWO_PI * (bowlRoot + 1.45) / sr
                            bowlPhase3 += DSP_TWO_PI * (bowlRoot * 2.98) / sr
                            (sin(bowlPhase1) * 0.42 + sin(bowlPhase2) * 0.34 + sin(bowlPhase3) * 0.08) * (0.12 + 0.36 * bowlEnv)
                        }
                        SoundId.NIGHT_CHIMES -> {
                            chimeWait--
                            if (chimeWait <= 0 && chimeEnv < 0.02) {
                                chimeFreq = chimeScale[rng.nextInt(chimeScale.size)]
                                chimeEnv = 0.46 + rng.nextDouble() * 0.22; chimePhase = 0.0; chimeWait = sr * (2 + rng.nextInt(5))
                            }
                            chimeEnv *= 0.99973; chimePhase += DSP_TWO_PI * chimeFreq / sr
                            (sin(chimePhase) + 0.2 * sin(chimePhase * 2.0)) * chimeEnv * 0.28
                        }
                    }

                    mix += sample * cur.toDouble()
                }

                val finalSample = tanh(mix * smoothMaster.toDouble() * 0.94)
                pcm[s] = (finalSample * 24500.0).toInt().coerceIn(-32767, 32767).toShort()
            }

            try {
                track.write(pcm, 0, CHUNK_SAMPLES)
            } catch (_: Exception) {
                break
            }
        }
        releaseTrack()
    }
}
