package kpt.core.ui.soundItem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kpt.core.common.formatTime
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.flashcard.FlashcardData
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.SoundDownloadStatus
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SoundItem(
    song: FlashcardData.SongData,
    isPlaying: Boolean,
    playbackProgress: Float,
    downloadProgress: Float,
    duration: Duration,
    onClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onDeleteClick: () -> Unit,
    showDeleteButton: Boolean = true,
    modifier: Modifier = Modifier,
) {

    val sp = MaterialTheme.spacing

    val playButtonColor =
        MaterialTheme.colorScheme.primary

    val playIconColor =
        MaterialTheme.colorScheme.onPrimary

    val playedWaveformColor =
        MaterialTheme.colorScheme.primary

    val unplayedWaveformColor =
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)

    val durationColor =
        MaterialTheme.colorScheme.onSurfaceVariant

    val downloadErrorColor =
        MaterialTheme.colorScheme.error

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = sp.xs,
                vertical = sp.xs,
            ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(sp.md),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(sp.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        song.title?.let { title ->
                            Text(
                                text = title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Text(
                            text = "${song.viewCount} plays",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (
                        song.downloadStatus ==
                        SoundDownloadStatus.Failed &&
                        !song.downloadError.isNullOrBlank()
                    ) {
                        Text(
                            text = song.downloadError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = downloadErrorColor,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SoundActionButton(
                        status = song.downloadStatus,
                        isPlaying = isPlaying,
                        progress = downloadProgress,
                        onClick = onClick,
                        backgroundColor = playButtonColor,
                        foregroundColor = playIconColor,
                    )

                    Spacer(
                        modifier = Modifier.width(sp.md),
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(sp.xs),
                    ) {
                        AudioWaveform(
                            waveform = song.waveform,
                            progress = playbackProgress,
                            playedColor = playedWaveformColor,
                            unplayedColor = unplayedWaveformColor,
                            onSeek = onSeek,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(sp.xxl),
                        )

                        Text(
                            text = formatTime(
                                duration *
                                        (1.0 - playbackProgress.toDouble()),
                            ),
                            color = durationColor,
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                        )
                    }
                }
            }

            if (showDeleteButton) {
                IconButton(
                    onClick = onDeleteClick,
                ) {
                    Icon(
                        imageVector = AppIcons.Delete,
                        contentDescription = "Delete sound",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 700,
)
@Composable
private fun SoundItemPreview() {

    val waveform = listOf(
        0.18f, 0.32f, 0.52f, 0.28f, 0.72f, 0.44f,
        0.86f, 0.62f, 0.38f, 0.58f, 0.24f, 0.76f,
        0.48f, 0.68f, 0.34f, 0.82f, 0.56f, 0.26f,
        0.64f, 0.42f, 0.74f, 0.30f, 0.50f, 0.88f,
        0.46f, 0.22f, 0.58f, 0.78f, 0.36f, 0.66f,
        0.48f, 0.84f, 0f, 0f, 0f, 0f,
    )

    data class PreviewState(
        val title: String,
        val fileId: Long?,
        val isPlaying: Boolean,
        val playbackProgress: Float,
        val durationMs: Long,
        val showDeleteButton: Boolean,
        val downloadStatus: SoundDownloadStatus,
        val downloadProgress: Float,
        val downloadError: String?,
    )

    val states = listOf(
        PreviewState(
            title = "English Conversation",
            fileId = 101L,
            isPlaying = false,
            playbackProgress = 0f,
            durationMs = 185_000L,
            showDeleteButton = true,
            downloadStatus = SoundDownloadStatus.Downloaded,
            downloadProgress = 1f,
            downloadError = null,
        ),

        PreviewState(
            title = "English Conversation",
            fileId = 102L,
            isPlaying = true,
            playbackProgress = 0.25f,
            durationMs = 185_000L,
            showDeleteButton = true,
            downloadStatus = SoundDownloadStatus.Downloaded,
            downloadProgress = 1f,
            downloadError = null,
        ),

        PreviewState(
            title = "Daily English Practice",
            fileId = null,
            isPlaying = false,
            playbackProgress = 0f,
            durationMs = 0L,
            showDeleteButton = true,
            downloadStatus = SoundDownloadStatus.Downloading,
            downloadProgress = 0.47f,
            downloadError = null,
        ),

        PreviewState(
            title = "American English Listening",
            fileId = null,
            isPlaying = false,
            playbackProgress = 0f,
            durationMs = 0L,
            showDeleteButton = true,
            downloadStatus = SoundDownloadStatus.Pending,
            downloadProgress = 0f,
            downloadError = null,
        ),

        PreviewState(
            title = "Grammar Audio",
            fileId = null,
            isPlaying = false,
            playbackProgress = 0f,
            durationMs = 0L,
            showDeleteButton = true,
            downloadStatus = SoundDownloadStatus.Failed,
            downloadProgress = 0.34f,
            downloadError = "Unable to download file",
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        states.forEachIndexed { index, state ->

            val song = FlashcardFormState.Song(
                id = (index + 1).toLong(),
                fileId = state.fileId,
                title = state.title,
                durationMs = state.durationMs,
                waveform = waveform,
                fileName =
                    if (
                        state.downloadStatus ==
                        SoundDownloadStatus.Downloaded
                    ) {
                        "english_conversation.mp3"
                    } else {
                        null
                    },
                fileSize =
                    if (
                        state.downloadStatus ==
                        SoundDownloadStatus.Downloaded
                    ) {
                        1_245_632L
                    } else {
                        null
                    },
                type = null,
                downloadStatus = state.downloadStatus,
                downloadProgress = state.downloadProgress,
                downloadError = state.downloadError,
                address = "",
            )

            SoundItem(
                song = song,
                isPlaying = state.isPlaying,
                playbackProgress = state.playbackProgress,
                downloadProgress = state.downloadProgress,
                duration = state.durationMs.milliseconds,
                onClick = {},
                onSeek = {},
                onDeleteClick = {},
                showDeleteButton = state.showDeleteButton,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}