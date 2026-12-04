package kpt.core.platform.audio

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AudioPlaybackController(
    private val audioEngine: AudioEngine,
    private val audioDataProvider: suspend (Long) -> ByteArray,
    private val onPlaybackCompleted: suspend (Long) -> Unit = {},
) {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Default,
    )

    private val _state = MutableStateFlow(AudioPlaybackState(),)

    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    init {
        observePlaybackPosition()
    }

    private fun observePlaybackPosition() {
        scope.launch {
            audioEngine.currentPositionMs.collect { positionMs ->
                val currentState = _state.value
                val audioId = currentState.currentAudioId ?: return@collect

                val duration = currentState.durationMs

                val safePosition = if (duration > 0L) {
                    positionMs.coerceIn(0L, duration)
                } else {
                    positionMs.coerceAtLeast(0L)
                }

                val playbackCompleted =
                    duration > 0L &&
                            safePosition >= duration &&
                            currentState.status == AudioPlaybackStatus.Playing

                _state.update { state ->
                    if (state.currentAudioId != audioId) {
                        state
                    } else {
                        state.copy(
                            currentPositionMs = safePosition,
                            status = if (
                                playbackCompleted &&
                                state.status == AudioPlaybackStatus.Playing
                            ) {
                                AudioPlaybackStatus.Idle
                            } else {
                                state.status
                            }
                        )
                    }
                }

                if (playbackCompleted) {
                    scope.launch {
                        try {
                            state.value.songId?.let { onPlaybackCompleted(it) }
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (_: Exception) {
                        }
                    }
                }
            }
        }
    }

    suspend fun play(
        audioId: Long,
        songId: Long?,
        durationMs: Long,
    ) {
        val currentState = _state.value

        when {
            currentState.currentAudioId == audioId &&
                    currentState.status == AudioPlaybackStatus.Playing -> {
                return
            }

            currentState.currentAudioId == audioId &&
                    currentState.status == AudioPlaybackStatus.Paused -> {
                resume()
                return
            }
        }

        audioEngine.stop()

        val safeDuration = durationMs.coerceAtLeast(0L)

        _state.value = AudioPlaybackState(
            currentAudioId = audioId,
            songId = songId,
            status = AudioPlaybackStatus.Loading,
            currentPositionMs = 0L,
            durationMs = safeDuration,
            error = null,
        )

        try {
            val audioData = audioDataProvider(audioId)

            audioEngine.play(audioData)

            _state.update {
                it.copy(
                    status = AudioPlaybackStatus.Playing,
                    currentPositionMs = 0L,
                    error = null,
                )
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    status = AudioPlaybackStatus.Idle,
                    error = AudioPlaybackError.PlaybackFailed,
                )
            }
        }
    }

    suspend fun pause() {
        val currentState = _state.value

        if (
            currentState.currentAudioId == null ||
            currentState.status != AudioPlaybackStatus.Playing
        ) {
            return
        }

        audioEngine.pause()

        _state.update {
            it.copy(
                status = AudioPlaybackStatus.Paused,
            )
        }
    }

    suspend fun resume() {
        val currentState = _state.value

        if (
            currentState.currentAudioId == null ||
            currentState.status != AudioPlaybackStatus.Paused
        ) {
            return
        }

        /*
         * AudioEngine is responsible for preserving the actual
         * playback position and continuing from that position.
         */
        audioEngine.resume()

        _state.update {
            it.copy(
                status = AudioPlaybackStatus.Playing,
                error = null,
            )
        }
    }

    suspend fun seek(positionMs: Long) {
        val currentState = _state.value

        if (
            currentState.currentAudioId == null ||
            currentState.durationMs <= 0L
        ) {
            return
        }

        val safePosition = positionMs.coerceIn(
            0L,
            currentState.durationMs,
        )

        audioEngine.seek(safePosition)

        _state.update {
            it.copy(
                currentPositionMs = safePosition,
                error = null,
            )
        }
    }

    suspend fun stop() {
        audioEngine.stop()

        _state.value = AudioPlaybackState()
    }
}