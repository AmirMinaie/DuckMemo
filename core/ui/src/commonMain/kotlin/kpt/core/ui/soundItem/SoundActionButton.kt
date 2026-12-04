package kpt.core.ui.soundItem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.flashcard.SoundDownloadStatus
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun SoundActionButton(
    status: SoundDownloadStatus,
    isPlaying: Boolean,
    progress: Float = 0f,
    onClick: () -> Unit,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    foregroundColor: Color = MaterialTheme.colorScheme.onPrimary,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    val contentDescription = when (status) {
        SoundDownloadStatus.Pending -> "Download sound"
        SoundDownloadStatus.Downloading -> "Cancel download"
        SoundDownloadStatus.Downloaded -> if (isPlaying) "Pause audio" else "Play audio"
        SoundDownloadStatus.Failed -> "Retry download"
    }

    Box(
        modifier = modifier
            .size(sp.xxxl)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .semantics {
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        SoundActionIcon(
            status = status,
            isPlaying = isPlaying,
            progress = progress,
            color = foregroundColor,
        )
    }
}

@Composable
private fun SoundActionIcon(
    status: SoundDownloadStatus,
    isPlaying: Boolean,
    progress: Float,
    color: Color,
) {
    when (status) {

        SoundDownloadStatus.Pending -> {
            Icon(
                imageVector = AppIcons.Download,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp),
            )
        }

        SoundDownloadStatus.Downloading -> {
            DownloadingActionIcon(
                progress = progress,
                color = color,
            )
        }

        SoundDownloadStatus.Downloaded -> {
            PlayPauseIcon(
                isPlaying = isPlaying,
                color = color,
            )
        }

        SoundDownloadStatus.Failed -> {
            Icon(
                imageVector = AppIcons.Refresh,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}


@Composable
private fun PlayPauseIcon(
    isPlaying: Boolean,
    color: Color,
) {
    val sp = MaterialTheme.spacing

    Canvas(
        modifier = Modifier.size(sp.xl),
    ) {
        if (isPlaying) {
            val barWidth = sp.xs.toPx()
            val gap = sp.xs.toPx()
            val top = sp.xs.toPx()
            val bottom = size.height - sp.xs.toPx()

            drawRoundRect(
                color = color,
                topLeft = Offset(
                    (size.width - (barWidth * 2 + gap)) / 2f,
                    top,
                ),
                size = Size(
                    barWidth,
                    bottom - top,
                ),
                cornerRadius = CornerRadius(
                    1.5.dp.toPx(),
                ),
            )

            drawRoundRect(
                color = color,
                topLeft = Offset(
                    (size.width - (barWidth * 2 + gap)) / 2f +
                            barWidth + gap,
                    top,
                ),
                size = Size(
                    barWidth,
                    bottom - top,
                ),
                cornerRadius = CornerRadius(
                    1.5.dp.toPx(),
                ),
            )
        } else {
            val path = Path().apply {
                moveTo(7.dp.toPx(), 4.dp.toPx())
                lineTo(7.dp.toPx(), size.height - 4.dp.toPx())
                lineTo(size.width - 5.dp.toPx(), size.height / 2f)
                close()
            }

            drawPath(
                path = path,
                color = color,
            )
        }
    }
}


@Preview(
    showBackground = true,
    widthDp = 700,
    name = "Sound Action Button - All States",
)
@Composable
private fun SoundActionButtonPreview() {

    data class PreviewState(
        val label: String,
        val status: SoundDownloadStatus,
        val isPlaying: Boolean = false,
        val progress: Float = 0f,
    )

    val states = listOf(
        PreviewState(
            label = "Pending",
            status = SoundDownloadStatus.Pending,
        ),
        PreviewState(
            label = "Downloading - 10%",
            status = SoundDownloadStatus.Downloading,
            progress = 0.10f,
        ),
        PreviewState(
            label = "Downloading - 47%",
            status = SoundDownloadStatus.Downloading,
            progress = 0.47f,
        ),
        PreviewState(
            label = "Downloading - 85%",
            status = SoundDownloadStatus.Downloading,
            progress = 0.85f,
        ),
        PreviewState(
            label = "Downloaded - Play",
            status = SoundDownloadStatus.Downloaded,
            isPlaying = false,
        ),
        PreviewState(
            label = "Downloaded - Pause",
            status = SoundDownloadStatus.Downloaded,
            isPlaying = true,
        ),
        PreviewState(
            label = "Failed",
            status = SoundDownloadStatus.Failed,
        ),
    )

    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        states.forEach { state ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = state.label,
                    style = MaterialTheme.typography.labelLarge,
                )

                SoundActionButton(
                    status = state.status,
                    isPlaying = state.isPlaying,
                    progress = state.progress,
                    onClick = {},
                )
            }
        }
    }
}