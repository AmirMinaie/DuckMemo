package kpt.core.common.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kpt.core.common.audio.AudioMetadata
import korlibs.audio.format.defaultAudioFormats

class AudioMetadataExtractorImpl(
    private val waveformPointCount: Int = DEFAULT_WAVEFORM_POINT_COUNT,
) : AudioMetadataExtractor {

    init {
        require(waveformPointCount > 0) {
            "waveformPointCount must be greater than zero"
        }
    }

    override suspend fun analyze(
        bytes: ByteArray,
        fileName: String?,
    ): AudioMetadata = withContext(Dispatchers.Default) {

        require(bytes.isNotEmpty()) {
            "Audio bytes are empty"
        }

        val audioData = defaultAudioFormats.decode(bytes)
            ?: throw UnsupportedAudioFormatException(
                fileName = fileName,
            )

        val durationMs = audioData.totalTime.inWholeMilliseconds

        val waveform = AudioWaveformGenerator.generate(
            samples = audioData.samples,
            pointCount = waveformPointCount,
        )

        AudioMetadata(
            durationMs = durationMs,
            waveform = waveform,
        )
    }

    private companion object {
        const val DEFAULT_WAVEFORM_POINT_COUNT = 80
    }
}

class UnsupportedAudioFormatException(
    fileName: String?,
) : IllegalArgumentException(
    buildString {
        append("Unsupported audio format")

        if (!fileName.isNullOrBlank()) {
            append(": ")
            append(fileName)
        }
    }
)