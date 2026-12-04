package kpt.feature.flashcard.wizard.steps.soundStep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import kpt.core.common.fileDownloader.Mp3LinkExtractor
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.flashcard.FlashcardFormState.Song
import kpt.core.model.flashcard.SoundDownloadStatus
import kpt.core.model.flashcard.SoundInput
import kpt.core.platform.audio.AudioPlaybackController
import kpt.core.platform.audio.AudioPlaybackStatus
import kpt.core.ui.dialog.AppAlertDialog
import kpt.core.ui.dialog.DialogMode
import kpt.core.ui.soundItem.SoundItem
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_sound_add_button
import kpt.feature.flashcard.generated.resources.screens_home_sound_add_content_description
import kpt.feature.flashcard.generated.resources.screens_home_sound_cancel_button
import kpt.feature.flashcard.generated.resources.screens_home_sound_delete_button
import kpt.feature.flashcard.generated.resources.screens_home_sound_delete_confirmation
import kpt.feature.flashcard.generated.resources.screens_home_sound_delete_title
import kpt.feature.flashcard.generated.resources.screens_home_sound_empty_message
import kpt.feature.flashcard.generated.resources.screens_home_sound_section_title
import kpt.feature.flashcard.wizard.FlashcardField
import kpt.feature.flashcard.wizard.FlashcardWizardState
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.resources.stringResource

@Composable
fun FlashcardSoundStep(
    state: FlashcardWizardState,
    audioPlaybackController: AudioPlaybackController,
    onAddSounds: (List<SoundInput>) -> Unit,
    onDeleteSound: (Song) -> Unit,
    onDownloadSound: (Song) -> Unit,
    onCancelDownload: (Song) -> Unit,
    onRetryDownload: (Song) -> Unit,
    onExtractFromUrl: suspend (String) -> String,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val playbackState by audioPlaybackController.state.collectAsState()

    FlashcardSoundStepContent(
        songs = state.flashcard.songs,
        error = state.validationErrors[FlashcardField.Songs],
        currentAudioId = playbackState.currentAudioId,
        playbackStatus = playbackState.status,
        progress = playbackState.progress,
        playbackDurationMs = playbackState.durationMs,
        onAddSounds = onAddSounds,
        onDeleteSound = onDeleteSound,
        onDownloadSound = onDownloadSound,
        onCancelDownload = onCancelDownload,
        onRetryDownload = onRetryDownload,
        onPlayPause = { song ->
            val fileId = song.fileId

            val isCurrentAudio =
                playbackState.currentAudioId == fileId

            val durationMs =
                if (isCurrentAudio && playbackState.durationMs > 0L) {
                    playbackState.durationMs
                } else {
                    song.durationMs
                }

            scope.launch {
                val isCurrentAudio =
                    playbackState.currentAudioId == song.fileId

                if (
                    isCurrentAudio &&
                    playbackState.status == AudioPlaybackStatus.Playing
                ) {
                    audioPlaybackController.pause()
                } else {
                    song.fileId?.let { fileId ->
                        audioPlaybackController.play(
                            durationMs = durationMs,
                            audioId = fileId,
                            songId = song.id,
                        )
                    }
                }
            }
        },
        onSeek = { song, seekProgress ->
            scope.launch {
                val positionMs =
                    (song.durationMs * seekProgress)
                        .toLong()
                        .coerceIn(0L, song.durationMs)

                audioPlaybackController.seek(positionMs)
            }
        },
        modifier = modifier,
        onExtractFromUrl = onExtractFromUrl,
    )
}

@Composable
private fun FlashcardSoundStepContent(
    songs: List<Song>,
    error: StringResource?,
    currentAudioId: Long?,
    playbackStatus: AudioPlaybackStatus,
    progress: Float,
    playbackDurationMs: Long,
    onAddSounds: (List<SoundInput>) -> Unit,
    onDeleteSound: (Song) -> Unit,
    onDownloadSound: (Song) -> Unit,
    onCancelDownload: (Song) -> Unit,
    onRetryDownload: (Song) -> Unit,
    onPlayPause: (Song) -> Unit,
    onSeek: (Song, Float) -> Unit,
    modifier: Modifier = Modifier,
    onExtractFromUrl: suspend (String) -> String,
) {
    val sp = MaterialTheme.spacing

    var showAddSoundDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var songPendingDelete by remember {
        mutableStateOf<Song?>(null)
    }

    Column(
        modifier = modifier.padding(horizontal = sp.md),
        verticalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(
                    Res.string.screens_home_sound_section_title,
                ),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedButton(
                onClick = {
                    showAddSoundDialog = true
                },
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = stringResource(
                        Res.string.screens_home_sound_add_content_description,
                    ),
                )

                Text(
                    text = stringResource(
                        Res.string.screens_home_sound_add_button,
                    ),
                    modifier = Modifier.padding(start = sp.sm),
                )
            }
        }

        if (songs.isEmpty()) {
            Text(
                text = stringResource(
                    Res.string.screens_home_sound_empty_message,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (error != null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                songs.forEach { song ->
                    val isCurrentAudio =
                        currentAudioId == song.fileId

                    val durationMs =
                        if (
                            isCurrentAudio &&
                            playbackDurationMs > 0L
                        ) {
                            playbackDurationMs
                        } else {
                            song.durationMs
                        }

                    SoundItem(
                        song = song,
                        isPlaying =
                            isCurrentAudio &&
                                    playbackStatus == AudioPlaybackStatus.Playing,
                        playbackProgress =
                            if (isCurrentAudio) {
                                progress
                            } else {
                                0f
                            },
                        downloadProgress = song.downloadProgress,
                        duration = durationMs.milliseconds,
                        onClick = {
                            when (song.downloadStatus) {
                                SoundDownloadStatus.Pending -> {
                                    onDownloadSound(song)
                                }

                                SoundDownloadStatus.Downloading -> {
                                    onCancelDownload(song)
                                }

                                SoundDownloadStatus.Downloaded -> {
                                    onPlayPause(song)
                                }

                                SoundDownloadStatus.Failed -> {
                                    onRetryDownload(song)
                                }
                            }
                        },
                        onSeek = { seekProgress ->
                            if (
                                song.downloadStatus ==
                                SoundDownloadStatus.Downloaded
                            ) {
                                onSeek(
                                    song,
                                    seekProgress,
                                )
                            }
                        },
                        onDeleteClick = {
                            songPendingDelete = song
                        },
                        showDeleteButton = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        error?.let {errorResource ->
            Text(
                text = stringResource(errorResource),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    songPendingDelete?.let { song ->
        AppAlertDialog(
            mode = DialogMode.Destructive,
            title = stringResource(
                Res.string.screens_home_sound_delete_title,
            ),
            message = stringResource(
                Res.string.screens_home_sound_delete_confirmation,
                song.title.orEmpty(),
                ),
            confirmText = stringResource(
                Res.string.screens_home_sound_delete_button,
            ),
            dismissText = stringResource(
                Res.string.screens_home_sound_cancel_button,
            ),
            onDismiss = {
                songPendingDelete = null
            },
            onConfirm = {
                onDeleteSound(song)
                songPendingDelete = null
            },
        )
    }

    if (showAddSoundDialog) {
        AddSoundDialogRoute(
            onDismiss = {
                showAddSoundDialog = false
            },
            onAddSounds = { soundInput ->
                onAddSounds(soundInput)
                showAddSoundDialog = false
            },
            onExtractFromUrl = onExtractFromUrl,
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 700,
)
@Composable
private fun FlashcardSoundStepPreview() {
    val songs = listOf(
        Song(
            id = 1L,
            fileId = 101L,
            title = "English Conversation",
            durationMs = 185_000L,
            waveform = emptyList(),
            fileName = "english_conversation.mp3",
            fileSize = 1_245_632L,
            type = null,
            downloadStatus = SoundDownloadStatus.Downloaded,
            downloadProgress = 1f,
            downloadError = null,
            address = "",
        ),
    )

    FlashcardSoundStepContent(
        songs = songs,
        error = null,
        currentAudioId = 101L,
        playbackStatus = AudioPlaybackStatus.Playing,
        progress = 0.42f,
        playbackDurationMs = 185_000L,
        onDeleteSound = {},
        onDownloadSound = {},
        onCancelDownload = {},
        onRetryDownload = {},
        onPlayPause = {},
        onSeek = { _, _ -> },
        onAddSounds = {},
        modifier = Modifier.fillMaxSize(),
        onExtractFromUrl = { "" },
    )
}
