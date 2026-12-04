package kpt.core.common.audio

import kpt.core.common.audio.AudioMetadata

interface AudioMetadataExtractor {

    suspend fun analyze(
        bytes: ByteArray,
        fileName: String?,
    ): AudioMetadata
}