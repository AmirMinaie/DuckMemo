package kpt.feature.flashcard.wizard

import co.touchlab.kermit.Logger
import kpt.core.domain.flashcard.DownloadSoundUseCase
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.SoundDownloadStatus
import kpt.core.model.flashcard.SoundInput
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kpt.core.common.fileDownloader.Mp3LinkExtractor
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json


class FlashcardSoundController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<FlashcardWizardState>,
    private val downloadSoundUseCase: DownloadSoundUseCase,
    private val mp3LinkExtractor: Mp3LinkExtractor,

    ) {

    private companion object {
        const val TAG = "FlashcardSoundController"
    }

    private val logger = Logger.withTag(TAG)
    private val downloadJobs = mutableMapOf<String, Job>()

    fun addSounds(sounds: List<SoundInput>) {
        logger.d {
            "Adding sounds: count=${sounds.size}"
        }

        val newSongs = sounds.map { input ->
            FlashcardFormState.Song(
                id = null,
                fileId = null,
                fileName = null,
                fileSize = null,
                durationMs = 0L,
                title = input.title,
                waveform = emptyList(),
                type = null,
                downloadStatus = SoundDownloadStatus.Pending,
                downloadProgress = 0f,
                downloadError = null,
                address = input.url,
            )
        }

        state.update { current ->
            current.copy(
                flashcard = current.flashcard.copy(
                    songs = current.flashcard.songs + newSongs,
                ),
            )
        }
    }

    fun delete(
        song: FlashcardFormState.Song,
    ): Boolean {
        val key = songKey(song)

        logger.d {
            "Deleting sound: key=$key, title=${song.title}"
        }

        downloadJobs.remove(key)?.cancel()

        var deleted = false

        state.update { current ->

            val newSongs = current.flashcard.songs.filterNot { currentSong ->
                if (isSameSong(currentSong, song)) {
                    deleted = true
                    true
                } else {
                    false
                }
            }

            current.copy(
                flashcard = current.flashcard.copy(
                    songs = newSongs,
                ),
            )
        }

        logger.d {
            "Delete sound result: key=$key, deleted=$deleted"
        }

        return deleted
    }

    fun download(
        song: FlashcardFormState.Song,
    ) {
        val key = songKey(song)

        if (song.downloadStatus == SoundDownloadStatus.Downloading) {
            logger.d {
                "Download already in progress: key=$key"
            }
            return
        }

        downloadJobs.remove(key)?.cancel()

        logger.d {
            "Starting sound download: " + "key=$key, " + "title=${song.title}, " + "url=${song.address}"
        }

        val job = scope.launch(
            Dispatchers.Default,
        ) {
            updateSongDownloadState(
                song = song,
                status = SoundDownloadStatus.Downloading,
                downloadProgress = 0f,
                error = null,
            )

            try {
                val downloadedSong = downloadSoundUseCase(
                    song = song,
                    onProgress = { progress ->

                        updateSongDownloadState(
                            song = song,
                            status = SoundDownloadStatus.Downloading,
                            downloadProgress = progress,
                            error = null,
                        )
                    },
                )

                logger.d {
                    "Download use case completed: " + "key=$key, " + "status=${downloadedSong.downloadStatus}, " + "fileId=${downloadedSong.fileId}, " + "fileName=${downloadedSong.fileName}, " + "fileSize=${downloadedSong.fileSize}"
                }

                updateSongAfterDownload(
                    downloadedSong = downloadedSong,
                )

                logger.d {
                    "Sound state updated successfully: key=$key"
                }

            } catch (cancel: CancellationException) {

                logger.d {
                    "Sound download cancelled: key=$key"
                }

                throw cancel

            } catch (e: Exception) {

                logger.e(e) {
                    "Sound download failed: key=$key"
                }

                updateSongDownloadState(
                    song = song,
                    status = SoundDownloadStatus.Failed,
                    downloadProgress = 0f,
                    error = e.message?.takeIf { it.isNotBlank() } ?: "Unable to download file",
                )

            } finally {

                if (downloadJobs[key] === coroutineContext[Job]) {
                    downloadJobs.remove(key)
                }

                logger.d {
                    "Download job finished: key=$key"
                }
            }
        }

        downloadJobs[key] = job

        logger.d {
            "Download job created: key=$key"
        }
    }

    fun cancel(
        song: FlashcardFormState.Song,
    ) {
        val key = songKey(song)

        logger.d {
            "Cancelling sound download: key=$key"
        }

        val job = downloadJobs.remove(key)

        if (job != null) {
            job.cancel()

            updateSongDownloadState(
                song = song,
                status = SoundDownloadStatus.Pending,
                downloadProgress = 0f,
                error = null,
            )

            logger.d {
                "Sound download cancelled successfully: key=$key"
            }
        } else {
            logger.d {
                "No active download job found: key=$key"
            }
        }
    }

    fun retry(
        song: FlashcardFormState.Song,
    ) {
        logger.d {
            "Retrying sound download: key=${songKey(song)}"
        }

        download(song)
    }

    fun cancelAll() {
        logger.d {
            "Cancelling all downloads: count=${downloadJobs.size}"
        }

        downloadJobs.values.forEach { job ->
            job.cancel()
        }

        downloadJobs.clear()
    }

    private fun updateSongAfterDownload(
        downloadedSong: FlashcardFormState.Song,
    ) {
        state.update { current ->
            current.copy(
                flashcard = current.flashcard.copy(
                    songs = current.flashcard.songs.map { currentSong ->
                        if (
                            isSameSong(
                                currentSong,
                                downloadedSong,
                            )
                        ) {
                            downloadedSong
                        } else {
                            currentSong
                        }
                    },
                ),
            )
        }
    }

    private fun updateSongDownloadState(
        song: FlashcardFormState.Song,
        status: SoundDownloadStatus,
        downloadProgress: Float,
        error: String?,
    ) {
        val safeProgress = downloadProgress.coerceIn(0f, 1f)

        state.update { current ->
            current.copy(
                flashcard = current.flashcard.copy(
                    songs = current.flashcard.songs.map { currentSong ->

                        if (isSameSong(
                                currentSong,
                                song,
                            )
                        ) {
                            currentSong.copy(
                                downloadStatus = status,
                                downloadProgress = safeProgress,
                                downloadError = error,
                            )
                        } else {
                            currentSong
                        }
                    },
                ),
            )
        }
    }

    private fun isSameSong(
        first: FlashcardFormState.Song,
        second: FlashcardFormState.Song,
    ): Boolean {
        return if (first.id != null && second.id != null) {
            first.id == second.id
        } else {
            first.address == second.address
        }
    }


    suspend fun onExtractFromUrl(url: String): String {
        val listOfUrl = mp3LinkExtractor.extract(pageUrl = url)

        return Json.encodeToString(listOfUrl)
    }

    private fun songKey(
        song: FlashcardFormState.Song,
    ): String {
        return song.id?.let {
            "id:$it"
        } ?: "url:${song.address}"
    }
}