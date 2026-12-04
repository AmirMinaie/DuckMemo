package kpt.core.common.audio

import kotlin.math.abs
import kpt.core.common.audio.AudioMetadata
import korlibs.audio.sound.AudioSamples

internal object AudioWaveformGenerator {

    fun generate(
        samples: AudioSamples,
        pointCount: Int,
    ): List<Float> {
        require(pointCount > 0) {
            "pointCount must be greater than zero"
        }

        val totalSamples = samples.totalSamples

        if (totalSamples == 0) {
            return emptyList()
        }

        val actualPointCount = minOf(
            pointCount,
            totalSamples,
        )

        val result = FloatArray(actualPointCount)

        for (pointIndex in 0 until actualPointCount) {
            val start = pointIndex * totalSamples / actualPointCount
            val end = maxOf(
                start + 1,
                (pointIndex + 1) * totalSamples / actualPointCount,
            )

            var peak = 0f

            for (sampleIndex in start until end) {
                for (channel in 0 until samples.channels) {
                    val amplitude = abs(
                        samples[channel][sampleIndex].toFloat()
                    )

                    if (amplitude > peak) {
                        peak = amplitude
                    }
                }
            }

            result[pointIndex] = peak.coerceIn(0f, 1f)
        }

        return result.toList()
    }
}