package kpt.core.ui.soundItem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.theme.spacing
import kotlin.math.max
import kotlin.math.min

@Composable
fun AudioWaveform(
    waveform: List<Float>,
    progress: Float,
    playedColor: Color,
    unplayedColor: Color,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    Canvas(
        modifier = modifier.pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeek(
                        (offset.x / size.width).coerceIn(0f, 1f),
                    )
                }
            }.pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        onSeek(
                            (offset.x / size.width).coerceIn(0f, 1f),
                        )
                    },
                    onDrag = { change, _ ->
                        change.consume()

                        onSeek(
                            (change.position.x / size.width).coerceIn(0f, 1f),
                        )
                    },
                )
            },
    ) {
        val barPitch = sp.xs.toPx()
        val barWidth = 2.dp.toPx()
        val maxHalfHeight = sp.sm.toPx()
        val minHalfHeight = 1.dp.toPx()

        val availableBars = max(
            1,
            (size.width / barPitch).toInt(),
        )

        val samples = resampleWaveform(
            waveform,
            availableBars,
        )

        val totalWidth = min(
            size.width,
            availableBars * barPitch,
        )

        fun drawWave(color: Color) {
            samples.forEachIndexed { index, sample ->
                val normalized = sample.coerceIn(0f, 1f)

                val halfHeight = minHalfHeight + (maxHalfHeight - minHalfHeight) * normalized

                val x = index * barPitch + (barPitch - barWidth) / 2f

                val centerY = size.height / 2f

                drawRoundRect(
                    color = color,
                    topLeft = Offset(
                        x,
                        centerY - halfHeight,
                    ),
                    size = Size(
                        barWidth,
                        halfHeight * 2f,
                    ),
                    cornerRadius = CornerRadius(
                        barWidth / 2f,
                    ),
                )
            }
        }

        drawWave(unplayedColor)

        clipRect(
            left = 0f,
            top = 0f,
            right = totalWidth * progress.coerceIn(0f, 1f),
            bottom = size.height,
        ) {
            drawWave(playedColor)
        }
    }
}

private fun resampleWaveform(
    source: List<Float>,
    targetCount: Int,
): List<Float> {
    if (source.isEmpty() || targetCount <= 0) {
        return List(targetCount.coerceAtLeast(0)) { 0.25f }
    }

    if (source.size == targetCount) {
        return source
    }

    return List(targetCount) { index ->
        val start = index * source.size / targetCount

        val endExclusive = ((index + 1) * source.size / targetCount).coerceAtLeast(start + 1)
            .coerceAtMost(source.size)

        var sum = 0f
        var count = 0

        for (i in start until endExclusive) {
            sum += source[i].coerceIn(0f, 1f)
            count++
        }

        if (count == 0) {
            0.25f
        } else {
            sum / count
        }
    }
}

private val previewWaveform = listOf(
    0.18f, 0.32f, 0.52f, 0.28f,
    0.72f, 0.44f, 0.86f, 0.62f,
    0.38f, 0.58f, 0.24f, 0.76f,
    0.48f, 0.68f, 0.34f, 0.82f,
    0.56f, 0.26f, 0.64f, 0.42f,
    0.74f, 0.30f, 0.50f, 0.88f,
    0.46f, 0.22f, 0.58f, 0.78f,
    0.36f, 0.66f, 0.48f, 0.84f,
)

@Composable
private fun AudioWaveformPreviewContent(
    waveform: List<Float>,
    progress: Float,
) {
    val colors = MaterialTheme.colorScheme

    AudioWaveform(
        waveform = waveform,
        progress = progress,
        playedColor = colors.primary,
        unplayedColor = colors.outlineVariant,
        onSeek = {},
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 70,
)
@Composable
private fun AudioWaveformPreviewEmpty() {
    AudioWaveformPreviewContent(
        waveform = emptyList(),
        progress = 0f,
    )
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 70,
)
@Composable
private fun AudioWaveformPreviewStart() {
    AudioWaveformPreviewContent(
        waveform = previewWaveform,
        progress = 0f,
    )
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 70,
)
@Composable
private fun AudioWaveformPreviewQuarter() {
    AudioWaveformPreviewContent(
        waveform = previewWaveform,
        progress = 0.25f,
    )
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 70,
)
@Composable
private fun AudioWaveformPreviewMiddle() {
    AudioWaveformPreviewContent(
        waveform = previewWaveform,
        progress = 0.5f,
    )
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 70,
)
@Composable
private fun AudioWaveformPreviewNearEnd() {
    AudioWaveformPreviewContent(
        waveform = previewWaveform,
        progress = 0.8f,
    )
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 70,
)
@Composable
private fun AudioWaveformPreviewCompleted() {
    AudioWaveformPreviewContent(
        waveform = previewWaveform,
        progress = 1f,
    )
}