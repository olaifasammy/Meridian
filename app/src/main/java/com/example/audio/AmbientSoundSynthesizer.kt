package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.TransportMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural multi-scene ambient synthesizer covering:
 * - Truck Diesel Cab, Highway Motorway Traffic, Inside Cargo Plane, Ship Marine Engine, Sea Ocean Waves
 * - Plus automatic composite division soundscapes (Road = Truck+Highway, Sea = Ship+Ocean, Air = Plane).
 */
class AmbientSoundSynthesizer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(Dispatchers.Default)
    private var playJob: Job? = null
    private var activeKey: String? = null

    fun startScene(scene: AmbientScene, isMoving: Boolean = true) {
        val key = "SCENE_${scene.name}_$isMoving"
        if (activeKey == key && playJob?.isActive == true) return
        startInternal(key) { tStep, state ->
            synthesizeSceneSample(scene, isMoving, tStep, state)
        }
    }

    fun startCompositeForMode(mode: TransportMode, isMoving: Boolean) {
        val key = "MODE_${mode.name}_$isMoving"
        if (activeKey == key && playJob?.isActive == true) return
        startInternal(key) { tStep, state ->
            when (mode) {
                TransportMode.ROAD -> {
                    val engine = synthesizeSceneSample(AmbientScene.TRUCK_DIESEL, isMoving, tStep, state)
                    if (isMoving) {
                        val road = synthesizeHighwayLayer(tStep, state)
                        engine * 0.65 + road * 0.45
                    } else {
                        engine * 0.78
                    }
                }
                TransportMode.SEA -> {
                    val hull = synthesizeSceneSample(AmbientScene.SHIP_ENGINE, isMoving, tStep, state)
                    val sea = synthesizeSeaWavesLayer(tStep, state)
                    hull * 0.58 + sea * 0.46
                }
                TransportMode.AIR -> {
                    synthesizeSceneSample(AmbientScene.PLANE_INTERIOR, isMoving, tStep, state)
                }
            }
        }
    }

    fun stop() {
        activeKey = null
        playJob?.cancel()
        playJob = null
    }

    private fun startInternal(key: String, sampler: (Double, SynthState) -> Double) {
        stop()
        activeKey = key
        playJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val buffer = ShortArray(1024)
            val state = SynthState()
            val tStep = 1.0 / sampleRate

            runCatching {
                track.play()
                while (isActive) {
                    for (i in buffer.indices) {
                        val s = sampler(tStep, state).coerceIn(-0.92, 0.92)
                        buffer[i] = (s * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            }

            runCatching {
                track.pause()
                track.flush()
                track.release()
            }
        }
    }

    private class SynthState {
        var phase1 = 0.0
        var phase2 = 0.0
        var phase3 = 0.0
        var lfo1 = 0.0
        var lfo2 = 0.0
        var lpNoise1 = 0.0
        var lpNoise2 = 0.0
        var passTimer = 0.0
    }

    private fun synthesizeSceneSample(
        scene: AmbientScene,
        isMoving: Boolean,
        tStep: Double,
        st: SynthState,
    ): Double {
        val white = Random.nextDouble(-1.0, 1.0)
        val throttle = if (isMoving) 1.0 else 0.48
        return when (scene) {
            AmbientScene.TRUCK_DIESEL -> {
                val rpmHz = if (isMoving) 56.0 else 34.0
                val fireLfoHz = if (isMoving) 10.5 else 5.4
                st.phase1 += 2.0 * PI * rpmHz * tStep
                st.phase2 += 2.0 * PI * (rpmHz * 2.01) * tStep
                st.phase3 += 2.0 * PI * (if (isMoving) 980.0 else 540.0) * tStep
                st.lfo1 += 2.0 * PI * fireLfoHz * tStep
                st.lpNoise1 += (white - st.lpNoise1) * 0.07
                val pulse = 0.72 + 0.28 * sin(st.lfo1)
                val turboWhine = if (isMoving) sin(st.phase3) * 0.045 else 0.0
                (sin(st.phase1) * 0.42 + sin(st.phase2) * 0.19 + st.lpNoise1 * 0.28 + turboWhine) * pulse * 0.36 * throttle
            }

            AmbientScene.HIGHWAY_TRAFFIC -> synthesizeHighwayLayer(tStep, st)

            AmbientScene.PLANE_INTERIOR -> {
                // Pressurized jet cargo cockpit: twin turbine hum + conditioned cabin air + 400Hz avionics
                val turbineHz = if (isMoving) 268.0 else 142.0
                st.phase1 += 2.0 * PI * turbineHz * tStep
                st.phase2 += 2.0 * PI * (turbineHz * 0.505) * tStep
                st.phase3 += 2.0 * PI * 400.0 * tStep
                st.lfo1 += 2.0 * PI * 0.35 * tStep
                st.lpNoise1 += (white - st.lpNoise1) * 0.16
                val cabinRush = st.lpNoise1 * 0.52
                val turbines = sin(st.phase1) * 0.09 + sin(st.phase2) * 0.16
                val avionics = sin(st.phase3) * 0.025
                val airSwell = 0.90 + 0.10 * sin(st.lfo1)
                (cabinRush + turbines + avionics) * airSwell * 0.38 * throttle
            }

            AmbientScene.SHIP_ENGINE -> {
                // Deep slow-RPM two-stroke marine diesel + steel bulkhead hum
                val marineHz = if (isMoving) 31.0 else 23.0
                st.phase1 += 2.0 * PI * marineHz * tStep
                st.phase2 += 2.0 * PI * (marineHz * 2.0) * tStep
                st.lfo1 += 2.0 * PI * (if (isMoving) 2.3 else 1.1) * tStep
                st.lpNoise1 += (white - st.lpNoise1) * 0.04
                val throb = 0.74 + 0.26 * sin(st.lfo1)
                (sin(st.phase1) * 0.50 + sin(st.phase2) * 0.20 + st.lpNoise1 * 0.22) * throb * 0.38 * throttle
            }

            AmbientScene.SEA_WAVES -> synthesizeSeaWavesLayer(tStep, st)
        }
    }

    private fun synthesizeHighwayLayer(tStep: Double, st: SynthState): Double {
        val white = Random.nextDouble(-1.0, 1.0)
        st.lpNoise2 += (white - st.lpNoise2) * 0.15
        st.lfo2 += 2.0 * PI * 0.18 * tStep
        st.passTimer += tStep
        if (st.passTimer > 5.8) st.passTimer = 0.0
        // Smooth Doppler pass-by swell around t = 2.6s
        val dtPass = st.passTimer - 2.6
        val passEnvelope = exp(-(dtPass * dtPass) / (2.0 * 0.38 * 0.38))
        val passWhoosh = st.lpNoise2 * passEnvelope * 0.34
        val tireWash = st.lpNoise2 * (0.28 + 0.08 * sin(st.lfo2))
        return (tireWash + passWhoosh) * 0.55
    }

    private fun synthesizeSeaWavesLayer(tStep: Double, st: SynthState): Double {
        val white = Random.nextDouble(-1.0, 1.0)
        st.lpNoise2 += (white - st.lpNoise2) * 0.085
        st.lfo2 += 2.0 * PI * 0.14 * tStep // ~7.1s natural ocean swell cadence
        val swell = ((sin(st.lfo2) + 1.0) * 0.5).pow(1.7)
        val surf = st.lpNoise2 * (0.14 + 0.44 * swell)
        val deepRoll = sin(st.lfo2 * 0.5) * 0.04
        return (surf + deepRoll) * 0.62
    }
}
