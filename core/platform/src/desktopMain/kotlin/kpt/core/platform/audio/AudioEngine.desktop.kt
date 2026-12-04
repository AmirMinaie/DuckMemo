package kpt.core.platform.audio

import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.atomic.AtomicReference
import javazoom.jlgui.basicplayer.BasicController
import javazoom.jlgui.basicplayer.BasicPlayer
import javazoom.jlgui.basicplayer.BasicPlayerEvent
import javazoom.jlgui.basicplayer.BasicPlayerListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

actual class AudioEngine : BasicPlayerListener {

    private val lock = Any()

    private val player = BasicPlayer()

    private val currentAudioFile = AtomicReference<Path?>(null)

    private val _currentPositionMs = MutableStateFlow(0L)
    actual val currentPositionMs: StateFlow<Long> =
        _currentPositionMs.asStateFlow()

    @Volatile
    private var positionOffsetMs: Long = 0L

    @Volatile
    private var lastKnownPositionMs: Long = 0L

    @Volatile
    private var durationMs: Long = 0L

    init {
        player.addBasicPlayerListener(this)
    }

    // -------------------------------------------------------------------------
    // Playback
    // -------------------------------------------------------------------------

    actual suspend fun play(audioData: ByteArray) {
        require(audioData.isNotEmpty()) {
            "Audio data must not be empty."
        }

        withContext(Dispatchers.IO) {
            synchronized(lock) {
                stopInternal()
                cleanupCurrentAudioFile()

                val audioFile = Files.createTempFile(
                    "duckmemo-audio-",
                    ".mp3",
                )

                try {
                    Files.write(
                        audioFile,
                        audioData,
                    )

                    currentAudioFile.set(audioFile)

                    positionOffsetMs = 0L
                    lastKnownPositionMs = 0L
                    durationMs = 0L
                    _currentPositionMs.value = 0L

                    player.open(audioFile.toFile())
                    player.play()
                } catch (exception: Exception) {
                    cleanupCurrentAudioFile()

                    positionOffsetMs = 0L
                    lastKnownPositionMs = 0L
                    durationMs = 0L
                    _currentPositionMs.value = 0L

                    throw IllegalStateException(
                        "Unable to play audio data.",
                        exception,
                    )
                }
            }
        }
    }

    actual suspend fun pause() {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                try {
                    player.pause()

                    /*
                     * BasicPlayer keeps the current audio line position
                     * while paused, so the latest position remains valid.
                     */
                    _currentPositionMs.value =
                        lastKnownPositionMs
                            .coerceAtLeast(0L)
                            .coerceAtMost(
                                durationMs.takeIf { it > 0L }
                                    ?: Long.MAX_VALUE,
                            )
                } catch (exception: Exception) {
                    throw IllegalStateException(
                        "Unable to pause audio playback.",
                        exception,
                    )
                }
            }
        }
    }

    actual suspend fun resume() {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                try {
                    when (player.status) {

                        /*
                         * Normal Pause -> Resume.
                         *
                         * BasicPlayer continues from the position where
                         * it was paused.
                         */
                        BasicPlayer.PAUSED -> {
                            player.resume()
                        }

                        /*
                         * Rebuild playback from the last known position.
                         *
                         * This is important when BasicPlayer has already
                         * entered STOPPED but we still have a valid audio
                         * position.
                         */
                        BasicPlayer.STOPPED -> {
                            val audioFile =
                                currentAudioFile.get()
                                    ?: return@synchronized

                            if (durationMs <= 0L) {
                                return@synchronized
                            }

                            val position =
                                lastKnownPositionMs.coerceIn(
                                    0L,
                                    durationMs,
                                )

                            /*
                             * Do not restart a completed file from zero.
                             */
                            if (position >= durationMs) {
                                _currentPositionMs.value = durationMs
                                return@synchronized
                            }

                            player.open(audioFile.toFile())

                            val fileSize =
                                Files.size(audioFile)

                            if (fileSize <= 0L) {
                                return@synchronized
                            }

                            val targetBytes =
                                (
                                        fileSize.toDouble() *
                                                position.toDouble() /
                                                durationMs.toDouble()
                                        )
                                    .toLong()
                                    .coerceIn(
                                        0L,
                                        fileSize,
                                    )

                            /*
                             * The newly opened BasicPlayer stream starts
                             * from zero, so this position becomes its base.
                             */
                            positionOffsetMs = position

                            player.seek(targetBytes)
                            player.play()

                            _currentPositionMs.value = position
                        }

                        else -> Unit
                    }
                } catch (exception: Exception) {
                    throw IllegalStateException(
                        "Unable to resume audio playback.",
                        exception,
                    )
                }
            }
        }
    }

    actual suspend fun stop() {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                stopInternal()
                cleanupCurrentAudioFile()

                positionOffsetMs = 0L
                lastKnownPositionMs = 0L
                durationMs = 0L
                _currentPositionMs.value = 0L
            }
        }
    }

    actual suspend fun seek(positionMs: Long) {
        withContext(Dispatchers.IO) {
            synchronized(lock) {

                val audioFile =
                    currentAudioFile.get()
                        ?: return@synchronized

                val duration =
                    durationMs.takeIf { it > 0L }
                        ?: return@synchronized

                val fileSize =
                    Files.size(audioFile)

                if (fileSize <= 0L) {
                    return@synchronized
                }

                val safePositionMs =
                    positionMs.coerceIn(
                        0L,
                        duration,
                    )

                val targetBytes =
                    (
                            fileSize.toDouble() *
                                    safePositionMs.toDouble() /
                                    duration.toDouble()
                            )
                        .toLong()
                        .coerceIn(
                            0L,
                            fileSize,
                        )

                val previousOffset = positionOffsetMs
                val previousPosition = lastKnownPositionMs

                try {
                    /*
                     * BasicPlayer starts the new stream from relative 0.
                     *
                     * Therefore the selected position becomes the new
                     * base position.
                     */
                    positionOffsetMs = safePositionMs
                    lastKnownPositionMs = safePositionMs
                    _currentPositionMs.value = safePositionMs

                    player.seek(targetBytes)
                } catch (exception: Exception) {
                    /*
                     * Restore previous valid position if seek fails.
                     */
                    positionOffsetMs = previousOffset
                    lastKnownPositionMs = previousPosition
                    _currentPositionMs.value = previousPosition

                    throw IllegalStateException(
                        "Unable to seek audio playback.",
                        exception,
                    )
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private fun stopInternal() {
        try {
            player.stop()
        } catch (_: Exception) {
            // Ignore stop failure.
        }
    }

    private fun cleanupCurrentAudioFile() {
        val audioFile =
            currentAudioFile.getAndSet(null)
                ?: return

        try {
            Files.deleteIfExists(audioFile)
        } catch (_: Exception) {
            // Ignore cleanup failure.
        }
    }

    override fun opened(
        stream: Any?,
        properties: MutableMap<Any?, Any?>?,
    ) {
        durationMs = extractDurationMs(properties)
    }

    override fun progress(
        bytesread: Int,
        microseconds: Long,
        pcmdata: ByteArray?,
        properties: MutableMap<Any?, Any?>?,
    ) {
        val relativePositionMs =
            (microseconds / 1_000L)
                .coerceAtLeast(0L)

        val actualPositionMs =
            if (durationMs > 0L) {
                (
                        positionOffsetMs +
                                relativePositionMs
                        )
                    .coerceIn(
                        0L,
                        durationMs,
                    )
            } else {
                (
                        positionOffsetMs +
                                relativePositionMs
                        )
                    .coerceAtLeast(0L)
            }

        lastKnownPositionMs = actualPositionMs
        _currentPositionMs.value = actualPositionMs
    }

    override fun stateUpdated(event: BasicPlayerEvent) {
        when (event.code) {

            BasicPlayerEvent.EOM -> {
                val duration = durationMs

                if (duration > 0L) {
                    lastKnownPositionMs = duration
                    _currentPositionMs.value = duration
                }
            }

            BasicPlayerEvent.SEEKED -> Unit
            BasicPlayerEvent.STOPPED -> Unit

            else -> Unit
        }
    }

    override fun setController(
        controller: BasicController?,
    ) {

    }

    private fun extractDurationMs(
        properties: Map<Any?, Any?>?,
    ): Long {
        val durationMicros =
            properties
                ?.get("duration")
                ?.let { it as? Number }
                ?.toLong()
                ?: 0L

        return (durationMicros / 1_000L)
            .coerceAtLeast(0L)
    }
}