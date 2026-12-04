package kpt.core.common.fileDownloader

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import kpt.core.common.randomUserAgent

class KtorFileDownloader(
    private val client: HttpClient,
) : FileDownloader {

    private companion object {
        const val TAG = "KtorFileDownloader"
        const val DEFAULT_BUFFER_SIZE = 64 * 1024
    }

    private val logger =
        Logger.withTag(TAG)

    override suspend fun download(
        url: String,
        onProgress: (Float) -> Unit,
    ): DownloadedFile {

        logger.d {
            "Starting download: url=$url"
        }

        val response: HttpResponse = client.get(url) {
            header(
                HttpHeaders.UserAgent,
                randomUserAgent(),
            )

            header(
                HttpHeaders.Accept,
                "*/*",
            )
        }

        logger.d {
            "HTTP response received: " +
                    "status=${response.status.value}, " +
                    "description=${response.status.description}"
        }

        if (!response.status.isSuccess()) {
            logger.e {
                "Download failed with HTTP status: " +
                        "${response.status.value} " +
                        response.status.description
            }

            throw IllegalStateException(
                "Download failed: " +
                        "${response.status.value} " +
                        response.status.description,
            )
        }

        val contentLength =
            response.headers[HttpHeaders.ContentLength]
                ?.toLongOrNull()
                ?.takeIf { it > 0L }

        logger.d {
            "Content-Length: $contentLength"
        }

        logger.d {
            "Content-Type: " +
                    "${response.headers[HttpHeaders.ContentType]}"
        }

        if (contentLength == null) {
            logger.w {
                "Content-Length is missing or invalid. " +
                        "Download progress cannot be calculated."
            }
        }

        val channel =
            response.bodyAsChannel()

        val buffer =
            ByteArray(DEFAULT_BUFFER_SIZE)

        val chunks =
            mutableListOf<ByteArray>()

        var totalRead = 0L
        var lastProgressPercent = -1
        var chunkCount = 0

        logger.d {
            "Sending initial progress: 0.0"
        }

        onProgress(0f)

        while (true) {

            val bytesRead = channel.readAvailable(
                buffer,
                0,
                buffer.size,
            )

            if (bytesRead == -1) {
                logger.d {
                    "End of stream reached"
                }
                break
            }

            if (bytesRead == 0) {
                continue
            }

            chunkCount++

            chunks += buffer.copyOf(bytesRead)
            totalRead += bytesRead

            if (contentLength != null) {

                val progress = (
                        totalRead.toDouble() /
                                contentLength.toDouble()
                        )
                    .toFloat()
                    .coerceIn(0f, 1f)

                val progressPercent =
                    (progress * 100f)
                        .toInt()
                        .coerceIn(0, 100)

                if (
                    progressPercent !=
                    lastProgressPercent
                ) {
                    lastProgressPercent =
                        progressPercent

                    logger.d {
                        "Progress update: " +
                                "percent=$progressPercent%, " +
                                "progress=$progress, " +
                                "read=$totalRead, " +
                                "total=$contentLength, " +
                                "chunk=$chunkCount"
                    }

                    onProgress(progress)
                }

            } else {

                logger.d {
                    "Bytes read without progress calculation: " +
                            "read=$totalRead, " +
                            "chunk=$chunkCount"
                }
            }
        }

        logger.d {
            "Download stream completed: " +
                    "totalRead=$totalRead, " +
                    "contentLength=$contentLength, " +
                    "chunks=$chunkCount"
        }

        val bytes =
            ByteArray(totalRead.toInt())

        var offset = 0

        for (chunk in chunks) {
            chunk.copyInto(
                destination = bytes,
                destinationOffset = offset,
            )

            offset += chunk.size
        }

        logger.d {
            "Sending final progress: 1.0"
        }

        onProgress(1f)

        logger.d {
            "Download completed successfully: " +
                    "url=$url, " +
                    "size=$totalRead"
        }

        return DownloadedFile(
            bytes = bytes,
            fileName = null,
            contentType =
                response.headers[HttpHeaders.ContentType],
            size = totalRead,
            sourceUrl = url,
        )
    }
}