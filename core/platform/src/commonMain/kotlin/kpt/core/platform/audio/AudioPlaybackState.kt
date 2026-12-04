package kpt.core.platform.audio

data class AudioPlaybackState(
    val currentAudioId: Long? = null,
    val songId: Long? = null,
    val status: AudioPlaybackStatus = AudioPlaybackStatus.Idle,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: AudioPlaybackError? = null,
) {
    val progress: Float
        get() = if (durationMs > 0L) {
            (currentPositionMs.toFloat() / durationMs.toFloat())
                .coerceIn(0f, 1f)
        } else {
            0f
        }
}

enum class AudioPlaybackStatus {
    Idle,
    Loading,
    Playing,
    Paused,
    Completed,
}

sealed interface AudioPlaybackError {
    data object FileNotFound : AudioPlaybackError
    data object PlaybackFailed : AudioPlaybackError
    data object UnsupportedFormat : AudioPlaybackError
}