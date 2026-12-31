package com.example.game

import com.example.audio.AmbientSoundSynthesizer

/**
 * Compatibility wrapper delegating live division engine/environment synthesis
 * to the modular audio engine (`AmbientSoundSynthesizer`).
 */
class VehicleSoundEngine {
    private val synthesizer = AmbientSoundSynthesizer()

    fun start(mode: TransportMode, isMoving: Boolean) {
        synthesizer.startCompositeForMode(mode, isMoving)
    }

    fun stop() {
        synthesizer.stop()
    }
}
