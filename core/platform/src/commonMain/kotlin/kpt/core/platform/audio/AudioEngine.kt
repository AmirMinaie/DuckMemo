package kpt.core.platform.audio

import kotlinx.coroutines.flow.StateFlow

expect class AudioEngine {

    val currentPositionMs: StateFlow<Long>

    suspend fun play(audioData: ByteArray)

    suspend fun pause()

    suspend fun resume()

    suspend fun stop()

    suspend fun seek(positionMs: Long)
}