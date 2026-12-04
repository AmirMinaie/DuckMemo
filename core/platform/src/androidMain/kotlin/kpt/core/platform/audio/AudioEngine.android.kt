package kpt.core.platform.audio

import android.media.MediaDataSource
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import java.io.IOException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual class AudioEngine {

    private companion object {
        const val POSITION_UPDATE_INTERVAL_MS = 50L
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    private var mediaPlayer: MediaPlayer? = null

    private var durationMs: Long = 0L

    /**
     * Last position requested by the user while a seek operation
     * is being completed asynchronously.
     *
     * This prevents the position updater from immediately replacing
     * the selected seek position with the old player position.
     */
    private var pendingSeekPositionMs: Long? = null

    private val _currentPositionMs = MutableStateFlow(0L)

    actual val currentPositionMs: StateFlow<Long> =
        _currentPositionMs.asStateFlow()

    private val positionUpdateRunnable = object : Runnable {

        override fun run() {
            val player = mediaPlayer
                ?: return

            try {
                /*
                 * While a seek is being completed, don't overwrite the
                 * selected position with the old playback position.
                 */
                if (pendingSeekPositionMs != null) {
                    mainHandler.postDelayed(
                        this,
                        POSITION_UPDATE_INTERVAL_MS,
                    )
                    return
                }

                if (player.isPlaying) {
                    val position = player.currentPosition
                        .toLong()
                        .coerceIn(
                            0L,
                            durationMs.takeIf { it > 0L }
                                ?: Long.MAX_VALUE,
                        )

                    _currentPositionMs.value = position

                    mainHandler.postDelayed(
                        this,
                        POSITION_UPDATE_INTERVAL_MS,
                    )
                }
            } catch (_: IllegalStateException) {
                /*
                 * MediaPlayer may already have been released.
                 */
            }
        }
    }

    // -------------------------------------------------------------------------
    // Play
    // -------------------------------------------------------------------------

    actual suspend fun play(
        audioData: ByteArray,
    ) {
        require(audioData.isNotEmpty()) {
            "Audio data must not be empty."
        }

        suspendCancellableCoroutine { continuation ->

            mainHandler.post {

                if (!continuation.isActive) {
                    return@post
                }

                releaseCurrentPlayer()

                val player = MediaPlayer()
                mediaPlayer = player

                val dataSource = ByteArrayMediaDataSource(
                    audioData,
                )

                player.setOnPreparedListener { preparedPlayer ->

                    if (mediaPlayer !== preparedPlayer) {
                        preparedPlayer.release()
                        return@setOnPreparedListener
                    }

                    if (!continuation.isActive) {
                        releaseCurrentPlayer()
                        return@setOnPreparedListener
                    }

                    try {
                        durationMs =
                            preparedPlayer.duration
                                .toLong()
                                .coerceAtLeast(0L)

                        pendingSeekPositionMs = null

                        _currentPositionMs.value = 0L

                        preparedPlayer.start()

                        startPositionUpdates()

                        continuation.resume(Unit)
                    } catch (exception: Exception) {

                        releaseCurrentPlayer()

                        if (continuation.isActive) {
                            continuation.resumeWithException(
                                IllegalStateException(
                                    "Unable to start audio playback.",
                                    exception,
                                ),
                            )
                        }
                    }
                }

                player.setOnSeekCompleteListener { seekPlayer ->

                    if (mediaPlayer !== seekPlayer) {
                        return@setOnSeekCompleteListener
                    }

                    val requestedPosition =
                        pendingSeekPositionMs

                    pendingSeekPositionMs = null

                    try {
                        val actualPosition =
                            seekPlayer.currentPosition
                                .toLong()
                                .coerceIn(
                                    0L,
                                    durationMs.takeIf { it > 0L }
                                        ?: Long.MAX_VALUE,
                                )

                        /*
                         * The seek operation has finished.
                         * Now it is safe to accept MediaPlayer's real
                         * position again.
                         */
                        _currentPositionMs.value =
                            if (requestedPosition != null) {
                                /*
                                 * Immediately after seek we prefer the
                                 * requested position because that is what
                                 * the user selected. The next 50ms update
                                 * will synchronize with MediaPlayer again.
                                 */
                                requestedPosition.coerceIn(
                                    0L,
                                    durationMs.takeIf { it > 0L }
                                        ?: Long.MAX_VALUE,
                                )
                            } else {
                                actualPosition
                            }

                    } catch (_: IllegalStateException) {
                        pendingSeekPositionMs = null
                    }
                }

                player.setOnCompletionListener { completedPlayer ->

                    if (mediaPlayer !== completedPlayer) {
                        try {
                            completedPlayer.release()
                        } catch (_: Exception) {
                            // Ignore cleanup failure.
                        }

                        return@setOnCompletionListener
                    }

                    stopPositionUpdates()
                    pendingSeekPositionMs = null

                    /*
                     * Keep MediaPlayer alive in PlaybackCompleted state.
                     *
                     * This is important because MediaPlayer allows seekTo()
                     * in PlaybackCompleted state.
                     */
                    _currentPositionMs.value =
                        durationMs.coerceAtLeast(0L)
                }

                player.setOnErrorListener { errorPlayer, what, extra ->

                    if (mediaPlayer === errorPlayer) {
                        stopPositionUpdates()
                        pendingSeekPositionMs = null

                        mediaPlayer = null
                        durationMs = 0L
                        _currentPositionMs.value = 0L
                    }

                    try {
                        errorPlayer.release()
                    } catch (_: Exception) {
                        // Ignore cleanup failure.
                    }

                    if (continuation.isActive) {
                        continuation.resumeWithException(
                            IllegalStateException(
                                "Unable to play audio. " +
                                        "MediaPlayer error: " +
                                        "what=$what, extra=$extra",
                            ),
                        )
                    }

                    true
                }

                try {
                    player.setDataSource(dataSource)
                    player.prepareAsync()
                } catch (exception: Exception) {

                    releaseCurrentPlayer()

                    if (continuation.isActive) {
                        continuation.resumeWithException(
                            IllegalStateException(
                                "Unable to prepare audio playback.",
                                exception,
                            ),
                        )
                    }
                }

                continuation.invokeOnCancellation {

                    mainHandler.post {

                        if (mediaPlayer === player) {
                            releaseCurrentPlayer()
                        } else {
                            try {
                                player.release()
                            } catch (_: Exception) {
                                // Ignore cleanup failure.
                            }
                        }
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Pause
    // -------------------------------------------------------------------------

    actual suspend fun pause() {
        runOnMain {

            val player = mediaPlayer
                ?: return@runOnMain

            try {
                if (player.isPlaying) {
                    player.pause()

                    stopPositionUpdates()

                    /*
                     * If a seek is still completing, the requested seek
                     * position is the valid position to expose.
                     */
                    val position =
                        pendingSeekPositionMs
                            ?: player.currentPosition
                                .toLong()

                    _currentPositionMs.value =
                        position.coerceIn(
                            0L,
                            durationMs.takeIf { it > 0L }
                                ?: Long.MAX_VALUE,
                        )
                }
            } catch (exception: Exception) {
                throw IllegalStateException(
                    "Unable to pause audio playback.",
                    exception,
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Resume
    // -------------------------------------------------------------------------

    actual suspend fun resume() {
        runOnMain {

            val player = mediaPlayer
                ?: return@runOnMain

            try {
                /*
                 * MediaPlayer.start() resumes from the current position
                 * after Pause.
                 *
                 * If playback reached the end, MediaPlayer is in the
                 * PlaybackCompleted state. In that state start() would
                 * restart from zero, so we intentionally do NOT call it.
                 *
                 * The Controller changes its state away from Playing when
                 * currentPositionMs reaches durationMs.
                 */
                if (player.isPlaying) {
                    return@runOnMain
                }

                val currentPosition =
                    pendingSeekPositionMs
                        ?: player.currentPosition.toLong()

                if (
                    durationMs > 0L &&
                    currentPosition >= durationMs
                ) {
                    _currentPositionMs.value = durationMs
                    stopPositionUpdates()
                    return@runOnMain
                }

                player.start()

                startPositionUpdates()

            } catch (exception: Exception) {
                throw IllegalStateException(
                    "Unable to resume audio playback.",
                    exception,
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Stop
    // -------------------------------------------------------------------------

    actual suspend fun stop() {
        runOnMain {
            releaseCurrentPlayer()
        }
    }

    // -------------------------------------------------------------------------
    // Seek
    // -------------------------------------------------------------------------

    actual suspend fun seek(
        positionMs: Long,
    ) {
        runOnMain {

            val player = mediaPlayer
                ?: return@runOnMain

            if (durationMs <= 0L) {
                return@runOnMain
            }

            val safePosition =
                positionMs.coerceIn(
                    0L,
                    durationMs,
                )

            try {
                /*
                 * Immediately expose the selected position.
                 */
                pendingSeekPositionMs = safePosition
                _currentPositionMs.value = safePosition

                /*
                 * API 26+ and minSdk of DuckMemo is 26.
                 *
                 * SEEK_CLOSEST gives the closest available frame rather
                 * than forcing a sync frame.
                 */
                player.seekTo(
                    safePosition,
                    MediaPlayer.SEEK_CLOSEST,
                )

            } catch (exception: Exception) {

                pendingSeekPositionMs = null

                /*
                 * Keep the previously available MediaPlayer position
                 * if seek fails.
                 */
                val currentPosition =
                    try {
                        player.currentPosition.toLong()
                    } catch (_: Exception) {
                        0L
                    }

                _currentPositionMs.value =
                    currentPosition.coerceIn(
                        0L,
                        durationMs,
                    )

                throw IllegalStateException(
                    "Unable to seek audio playback.",
                    exception,
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Main thread helpers
    // -------------------------------------------------------------------------

    private suspend fun runOnMain(
        action: () -> Unit,
    ) {
        suspendCancellableCoroutine { continuation ->

            mainHandler.post {

                if (!continuation.isActive) {
                    return@post
                }

                try {
                    action()
                    continuation.resume(Unit)
                } catch (exception: Exception) {
                    continuation.resumeWithException(
                        exception,
                    )
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Position updates
    // -------------------------------------------------------------------------

    private fun startPositionUpdates() {
        mainHandler.removeCallbacks(
            positionUpdateRunnable,
        )

        mainHandler.post(
            positionUpdateRunnable,
        )
    }

    private fun stopPositionUpdates() {
        mainHandler.removeCallbacks(
            positionUpdateRunnable,
        )
    }

    // -------------------------------------------------------------------------
    // Cleanup
    // -------------------------------------------------------------------------

    private fun releaseCurrentPlayer() {
        stopPositionUpdates()

        pendingSeekPositionMs = null

        mediaPlayer?.let { player ->
            mediaPlayer = null

            try {
                player.reset()
            } catch (_: Exception) {
                // Ignore reset failure during cleanup.
            }

            try {
                player.release()
            } catch (_: Exception) {
                // Ignore release failure during cleanup.
            }
        }

        durationMs = 0L
        _currentPositionMs.value = 0L
    }
}

// -----------------------------------------------------------------------------
// ByteArray MediaDataSource
// -----------------------------------------------------------------------------

private class ByteArrayMediaDataSource(
    private val data: ByteArray,
) : MediaDataSource() {

    override fun getSize(): Long {
        return data.size.toLong()
    }

    override fun readAt(
        position: Long,
        buffer: ByteArray,
        offset: Int,
        size: Int,
    ): Int {
        if (position < 0L) {
            throw IOException(
                "Position cannot be negative: $position",
            )
        }

        if (offset < 0 || offset > buffer.size) {
            throw IOException(
                "Invalid buffer offset: $offset",
            )
        }

        if (size < 0 || offset + size > buffer.size) {
            throw IOException(
                "Invalid buffer size: size=$size, offset=$offset, bufferSize=${buffer.size}",
            )
        }

        if (size == 0) {
            return 0
        }

        if (position >= data.size.toLong()) {
            return -1
        }

        val sourcePosition = position.toInt()

        val bytesToRead = minOf(
            size,
            data.size - sourcePosition,
        )

        data.copyInto(
            destination = buffer,
            destinationOffset = offset,
            startIndex = sourcePosition,
            endIndex = sourcePosition + bytesToRead,
        )

        return bytesToRead
    }

    override fun close() {
        // No resource to release.
    }
}