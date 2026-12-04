package kpt.core.domain.flashcard

import co.touchlab.kermit.Logger
import kpt.core.common.audio.AudioMetadataExtractor
import kpt.core.common.fileDownloader.FileDownloader
import kpt.core.data.file.FileRepository
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.SoundDownloadStatus
import kotlin.coroutines.cancellation.CancellationException

class DownloadSoundUseCase(
    private val fileDownloader: FileDownloader,
    private val fileRepository: FileRepository,
    private val audioMetadataExtractor: AudioMetadataExtractor,
) {

    private val logger = Logger.withTag(TAG)

    suspend operator fun invoke(
        song: FlashcardFormState.Song,
        onProgress: (Float) -> Unit,
    ): FlashcardFormState.Song {

        logger.d {
            "Download started: id=${song.id}, title=${song.title}"
        }

        val url = song.address
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        if (url == null) {
            logger.e {
                "Download failed: sound URL is empty, id=${song.id}"
            }

            return song.failed(
                error = "Sound URL is empty",
            )
        }

        return try {
            // ---------------------------------------------------------
            // 1. Download
            // ---------------------------------------------------------

            logger.d {
                "Downloading sound: id=${song.id}, url=$url"
            }

            val downloadedFile = fileDownloader.download(
                url = url,
                onProgress = onProgress,
            )

            logger.d {
                "Download completed: " +
                        "id=${song.id}, " +
                        "fileName=${downloadedFile.fileName}, " +
                        "size=${downloadedFile.bytes.size} bytes"
            }

            // ---------------------------------------------------------
            // 2. Extract audio metadata
            // ---------------------------------------------------------

            logger.d {
                "Extracting audio metadata: id=${song.id}"
            }

            val audioMetadata = audioMetadataExtractor.analyze(
                bytes = downloadedFile.bytes,
                fileName = downloadedFile.fileName,
            )

            logger.d {
                "Audio metadata extracted: " +
                        "id=${song.id}, " +
                        "durationMs=${audioMetadata.durationMs}, " +
                        "waveformPoints=${audioMetadata.waveform.size}"
            }

            // ---------------------------------------------------------
            // 3. Save file
            // ---------------------------------------------------------

            logger.d {
                "Saving audio file to repository: id=${song.id}"
            }

            val fileId = fileRepository.create(
                content = downloadedFile.bytes,
            )

            logger.d {
                "Audio file saved: " +
                        "id=${song.id}, " +
                        "fileId=$fileId"
            }

            // ---------------------------------------------------------
            // 4. Build final song state
            // ---------------------------------------------------------

            onProgress(1f)

            song.copy(
                fileId = fileId,
                fileName = downloadedFile.fileName,
                fileSize = downloadedFile.bytes.size.toLong(),
                durationMs = audioMetadata.durationMs,
                waveform = audioMetadata.waveform,
                downloadStatus = SoundDownloadStatus.Downloaded,
                downloadProgress = 1f,
                downloadError = null,
            ).also {
                logger.d {
                    "Download process finished successfully: " +
                            "id=${song.id}, " +
                            "fileId=$fileId"
                }
            }

        } catch (e: CancellationException) {
            logger.d {
                "Download cancelled: id=${song.id}"
            }

            throw e

        } catch (e: Exception) {
            logger.e(e) {
                "Download failed: " +
                        "id=${song.id}, " +
                        "title=${song.title}"
            }

            song.failed(
                error = e.message
                    ?.takeIf { it.isNotBlank() }
                    ?: "Failed to download sound",
            )
        }
    }

    private fun FlashcardFormState.Song.failed(
        error: String,
    ): FlashcardFormState.Song {
        return copy(
            downloadStatus = SoundDownloadStatus.Failed,
            downloadProgress = 0f,
            downloadError = error,
        )
    }

    private companion object {
        const val TAG = "DownloadSound"
    }
}