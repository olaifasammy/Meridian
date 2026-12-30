package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural engine audio synthesizer using Android AudioTrack.
 * Generates realistic ambient soundscapes per transport division with zero bundled MP3 assets:
 * - ROAD: Deep turbo-diesel inline-6 / V8 rhythmic rumble
 * - SEA: Resonant low marine engine throb & distant hull hum
 * - AIR: Smooth pressurized jet turbine hum + high-altitude air rush
 */
class VehicleSoundEngine {
    private val sampleRate = 22050
    private var playJob: Job? = null
    private var currentMode: TransportMode? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun start(mode: TransportMode, isMoving: Boolean) {
        if (currentMode == mode && playJob?.isActive == true) return
        stop()
        currentMode = mode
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
            var phase = 0.0
            var phase2 = 0.0
            var lfoPhase = 0.0
            var noiseLp = 0.0
            val throttle = if (isMoving) 1.0 else 0.42

            runCatching {
                track.play()
                while (isActive) {
                    for (i in buffer.indices) {
                        val tStep = 1.0 / sampleRate
                        lfoPhase += 2.0 * PI * when (mode) {
                            TransportMode.ROAD -> if (isMoving) 9.5 else 5.2
                            TransportMode.SEA -> if (isMoving) 2.2 else 1.2
                            TransportMode.AIR -> 0.45
                        } * tStep

                        val white = Random.nextDouble(-1.0, 1.0)
                        noiseLp += (white - noiseLp) * when (mode) {
                            TransportMode.AIR -> 0.14
                            TransportMode.ROAD -> 0.07
                            TransportMode.SEA -> 0.035
                        }

                        val sample = when (mode) {
                            TransportMode.ROAD -> {
                                // Deep diesel chug + slight turbo whistle
                                val baseFreq = if (isMoving) 58.0 else 36.0
                                phase += 2.0 * PI * baseFreq * tStep
                                phase2 += 2.0 * PI * (baseFreq * 2.02) * tStep
                                val pulse = 0.72 + 0.28 * sin(lfoPhase)
                                (sin(phase) * 0.40 + sin(phase2) * 0.18 + noiseLp * 0.26) * pulse * 0.36 * throttle
                            }
                            TransportMode.SEA -> {
                                // Heavy low-RPM ship diesel throb + soft ocean wash
                                val baseFreq = if (isMoving) 34.0 else 25.0
                                phase += 2.0 * PI * baseFreq * tStep
                                phase2 += 2.0 * PI * 68.0 * tStep
                                val heave = 0.78 + 0.22 * sin(lfoPhase)
                                (sin(phase) * 0.46 + sin(phase2) * 0.16 + noiseLp * 0.32) * heave * 0.38 * throttle
                            }
                            TransportMode.AIR -> {
                                // Smooth twin-turbine whine + pressurized slipstream rush
                                val whineFreq = if (isMoving) 295.0 else 148.0
                                phase += 2.0 * PI * whineFreq * tStep
                                phase2 += 2.0 * PI * (whineFreq * 0.5) * tStep
                                val swell = 0.90 + 0.10 * sin(lfoPhase)
                                (noiseLp * 0.55 + sin(phase) * 0.09 + sin(phase2) * 0.14) * swell * 0.34 * throttle
                            }
                        }
                        buffer[i] = (sample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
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

    fun stop() {
        currentMode = null
        playJob?.cancel()
        playJob = null
    }
}
