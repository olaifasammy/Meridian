package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.game.TransportMode
import java.util.EnumMap

/**
 * Unified Meridian Audio Controller handling:
 * 1) 4 seamless loopable Music Tracks (MeridianMusicPlayer)
 * 2) 5 Vehicle & World Ambient Soundscapes (AmbientSoundSynthesizer)
 * 3) 8 low-latency Action & Reaction SoundPool SFX (res/raw/sfx_*.wav)
 */
object MeridianAudioManager {
    private var initialized = false
    private var soundPool: SoundPool? = null
    private val loadedSfxIds = EnumMap<GameSfx, Int>(GameSfx::class.java)
    private val musicPlayer = MeridianMusicPlayer()
    private val ambientPlayer = AmbientSoundSynthesizer()

    private var masterEnabled = true
    private var musicEnabled = true
    private var ambientEnabled = true
    private var sfxEnabled = true
    private var inForeground = true
    private var inGameSession = false
    private var currentTrack = MusicTrack.HORIZON_CRUISE

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
            GameSfx.entries.forEach { sfx ->
                loadedSfxIds[sfx] = pool.load(context.applicationContext, sfx.rawResId, 1)
            }
            soundPool = pool
        }
    }

    fun setOnTrackAutoAdvanced(listener: ((MusicTrack) -> Unit)?) {
        musicPlayer.onTrackAdvanced = if (listener != null) {
            { next ->
                currentTrack = next
                listener(next)
            }
        } else null
    }

    fun updateSettings(
        soundEnabled: Boolean,
        musicEnabled: Boolean,
        ambientEnabled: Boolean,
        sfxEnabled: Boolean,
        musicTrack: MusicTrack,
        inGameSession: Boolean,
    ) {
        this.masterEnabled = soundEnabled
        this.musicEnabled = musicEnabled
        this.ambientEnabled = ambientEnabled
        this.sfxEnabled = sfxEnabled
        this.currentTrack = musicTrack
        this.inGameSession = inGameSession
        syncMusicPlayback()
        if (!soundEnabled || !ambientEnabled) {
            ambientPlayer.stop()
            musicPlayer.duckFactor = 1.0f
        }
    }

    fun onForegroundChanged(isForeground: Boolean) {
        inForeground = isForeground
        if (!isForeground) {
            musicPlayer.stop()
            ambientPlayer.stop()
        } else {
            syncMusicPlayback()
        }
    }

    fun playSfx(sfx: GameSfx) {
        if (!masterEnabled || !sfxEnabled) return
        val id = loadedSfxIds[sfx] ?: return
        runCatching {
            val vol = if (sfx == GameSfx.TAP_CLICK) 0.42f else 0.78f
            soundPool?.play(id, vol, vol, 1, 0, 1.0f)
        }
    }

    fun startAmbientScene(scene: AmbientScene, isMoving: Boolean = true) {
        if (!masterEnabled || !ambientEnabled || !inForeground) {
            ambientPlayer.stop()
            musicPlayer.duckFactor = 1.0f
            return
        }
        musicPlayer.duckFactor = 0.42f
        ambientPlayer.startScene(scene, isMoving)
    }

    fun startDivisionAmbient(mode: TransportMode, isMoving: Boolean) {
        if (!masterEnabled || !ambientEnabled || !inForeground) {
            ambientPlayer.stop()
            musicPlayer.duckFactor = 1.0f
            return
        }
        musicPlayer.duckFactor = 0.42f
        ambientPlayer.startCompositeForMode(mode, isMoving)
    }

    fun stopAmbient() {
        ambientPlayer.stop()
        musicPlayer.duckFactor = 1.0f
    }

    private fun syncMusicPlayback() {
        if (masterEnabled && musicEnabled && inForeground && inGameSession) {
            musicPlayer.start(currentTrack)
        } else {
            musicPlayer.stop()
        }
    }
}
