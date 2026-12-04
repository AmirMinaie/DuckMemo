package kpt.core.database.converter

import androidx.room3.ColumnTypeConverter

class WaveformConverter {

    @ColumnTypeConverter
    fun fromWaveform(value: List<Float>): String {
        return value.joinToString(",")
    }

    @ColumnTypeConverter
    fun toWaveform(value: String): List<Float> {
        if (value.isBlank()) {
            return emptyList()
        }

        return value
            .split(",")
            .mapNotNull { it.toFloatOrNull() }
    }
}