package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Seamless polyphonic procedural Music Playlist synthesizer via Android AudioTrack.
 * Plays 4 distinct background songs continuously — when one track completes its 4-phrase
 * arrangement (~40-52s), it smoothly crossfades straight into the next song in order
 * and notifies [onTrackAdvanced] so the UI stays synchronized.
 */
class MeridianMusicPlayer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(Dispatchers.Default)
    private var playJob: Job? = null

    @Volatile
    private var currentTrack: MusicTrack? = null

    @Volatile
    var duckFactor: Float = 1.0f

    @Volatile
    var onTrackAdvanced: ((MusicTrack) -> Unit)? = null

    fun start(track: MusicTrack) {
        if (currentTrack == track && playJob?.isActive == true) return
        stop()
        currentTrack = track
        playJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(2048)

            val audioTrack = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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

            var activeTrack = track
            val buffer = ShortArray(1024)
            val tStep = 1.0 / sampleRate
            var noiseLp = 0.0

            // Each song plays 4 passes of its 4-bar chord progression (16 bars total)
            val phrasesPerSong = 4
            val fadeSec = 0.65

            fun computeSongTiming(t: MusicTrack): Triple<List<DoubleArray>, Double, Double> {
                val c = chordProgressionFor(t)
                val spb = 60.0 / t.bpm
                return Triple(c, spb, spb * 4.0)
            }

            var (chords, secPerBeat, barDuration) = computeSongTiming(activeTrack)
            var phraseDuration = barDuration * chords.size
            var songDuration = phraseDuration * phrasesPerSong
            var tSong = 0.0

            runCatching {
                audioTrack.play()
                while (isActive) {
                    for (i in buffer.indices) {
                        tSong += tStep
                        if (tSong >= songDuration) {
                            tSong = 0.0
                            val entries = MusicTrack.entries
                            activeTrack = entries[(activeTrack.ordinal + 1) % entries.size]
                            currentTrack = activeTrack
                            val timing = computeSongTiming(activeTrack)
                            chords = timing.first
                            secPerBeat = timing.second
                            barDuration = timing.third
                            phraseDuration = barDuration * chords.size
                            songDuration = phraseDuration * phrasesPerSong
                            val callback = onTrackAdvanced
                            if (callback != null) {
                                scope.launch(Dispatchers.Main.immediate) {
                                    callback(activeTrack)
                                }
                            }
                        }

                        val phraseIdx = (tSong / phraseDuration).toInt().coerceIn(0, phrasesPerSong - 1)
                        val tPhrase = tSong - phraseIdx * phraseDuration
                        val barIdx = (tPhrase / barDuration).toInt().coerceIn(0, chords.lastIndex)
                        val barT = tPhrase - barIdx * barDuration
                        val beatPos = barT / secPerBeat // 0..4
                        val stepIdx = (beatPos * 2.0).toInt().coerceIn(0, 7) // 8th notes
                        val stepT = (beatPos * 2.0 - stepIdx) * (secPerBeat * 0.5)

                        val chord = chords[barIdx]
                        // Smooth pad/Rhodes envelope resetting cleanly at each bar start
                        val padEnv = (1.0 - exp(-barT * 8.0)) * exp(-barT * 0.24)
                        var chordVoice = 0.0
                        for (idx in 1 until chord.size) {
                            val freq = chord[idx]
                            chordVoice += sin(2.0 * PI * freq * barT) * 0.24 +
                                sin(2.0 * PI * (freq * 2.0) * barT) * 0.05 * exp(-barT * 1.4)
                        }

                        // Warm root bass on beats 1 & 3
                        val bassT = barT % (secPerBeat * 2.0)
                        val bassFreq = chord[0]
                        val bassEnv = (1.0 - exp(-bassT * 35.0)) * exp(-bassT * 1.9)
                        val bassVoice = (sin(2.0 * PI * bassFreq * bassT) * 0.35 +
                            sin(2.0 * PI * bassFreq * 2.0 * bassT) * 0.08) * bassEnv

                        // Evolving melodic arpeggio across the 4 phrases so every song feels alive
                        val octaveLift = if (phraseIdx == 2 && stepIdx >= 2) 2.0 else if (stepIdx >= 4) 2.0 else 1.0
                        val arpGain = when (phraseIdx) {
                            0 -> 0.72
                            1 -> 1.00
                            2 -> 1.15
                            else -> 0.80
                        }
                        val arpNote = chord[1 + (stepIdx % (chord.size - 1))] * octaveLift
                        val arpEnv = (1.0 - exp(-stepT * 80.0)) * exp(-stepT * 5.2)
                        val arpVoice = sin(2.0 * PI * arpNote * stepT) * arpEnv * arpGain * when (activeTrack) {
                            MusicTrack.EURO_EXPRESS -> 0.16
                            MusicTrack.HORIZON_CRUISE -> 0.12
                            MusicTrack.OCEAN_PASSAGE -> 0.09
                            MusicTrack.NIGHT_SHIFT -> 0.11
                        }

                        // Soft brushed rhythm / lo-fi pulse (drops gently in intro & outro)
                        val white = Random.nextDouble(-1.0, 1.0)
                        noiseLp += (white - noiseLp) * 0.22
                        val perc = if (activeTrack != MusicTrack.OCEAN_PASSAGE && phraseIdx in 1..2 && (stepIdx % 2 == 1)) {
                            (white - noiseLp * 0.6) * exp(-stepT * 42.0) * 0.055
                        } else 0.0

                        // Smooth fade-in and fade-out transitions between songs
                        val songEdge = when {
                            tSong < fadeSec -> tSong / fadeSec
                            tSong > songDuration - fadeSec -> (songDuration - tSong) / fadeSec
                            else -> 1.0
                        }

                        val mix = (chordVoice * padEnv * 0.42 + bassVoice + arpVoice + perc) *
                            0.36 * duckFactor.toDouble() * songEdge
                        buffer[i] = (mix.coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt().toShort()
                    }
                    audioTrack.write(buffer, 0, buffer.size)
                }
            }

            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.release()
            }
        }
    }

    fun stop() {
        currentTrack = null
        playJob?.cancel()
        playJob = null
    }

    // Frequencies in Hz: [BassRoot, ChordTone1, ChordTone2, ChordTone3, ChordColor]
    private fun chordProgressionFor(track: MusicTrack): List<DoubleArray> = when (track) {
        MusicTrack.HORIZON_CRUISE -> listOf(
            // Cmaj9 -> Am9 -> Fmaj7 -> G6
            doubleArrayOf(65.41, 261.63, 329.63, 392.00, 493.88),
            doubleArrayOf(55.00, 220.00, 261.63, 329.63, 493.88),
            doubleArrayOf(87.31, 261.63, 349.23, 440.00, 523.25),
            doubleArrayOf(98.00, 246.94, 293.66, 392.00, 440.00),
        )
        MusicTrack.EURO_EXPRESS -> listOf(
            // Dm9 -> Bbmaj7 -> Gm7 -> A7sus4
            doubleArrayOf(73.42, 293.66, 349.23, 440.00, 523.25),
            doubleArrayOf(58.27, 233.08, 293.66, 349.23, 440.00),
            doubleArrayOf(98.00, 233.08, 293.66, 392.00, 466.16),
            doubleArrayOf(55.00, 220.00, 293.66, 329.63, 392.00),
        )
        MusicTrack.OCEAN_PASSAGE -> listOf(
            // Ebmaj7 -> Cm9 -> Abmaj7 -> Bb6
            doubleArrayOf(77.78, 233.08, 311.13, 392.00, 466.16),
            doubleArrayOf(65.41, 261.63, 311.13, 392.00, 587.33),
            doubleArrayOf(51.91, 207.65, 261.63, 311.13, 392.00),
            doubleArrayOf(58.27, 233.08, 293.66, 349.23, 392.00),
        )
        MusicTrack.NIGHT_SHIFT -> listOf(
            // Fm9 -> Dbmaj7 -> Bbm7 -> C7
            doubleArrayOf(87.31, 261.63, 311.13, 415.30, 523.25),
            doubleArrayOf(69.30, 207.65, 277.18, 349.23, 415.30),
            doubleArrayOf(58.27, 233.08, 277.18, 349.23, 415.30),
            doubleArrayOf(65.41, 233.08, 261.63, 329.63, 392.00),
        )
    }
}
