package kpt.feature.flashcard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kpt.core.common.formatDate
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.SoundDownloadStatus
import kpt.core.model.review.ReviewFalshcard
import kpt.core.platform.audio.AudioPlaybackController
import kpt.core.platform.audio.AudioPlaybackState
import kpt.core.platform.audio.AudioPlaybackStatus
import kpt.core.ui.richtext.RichTextViewer
import kpt.core.ui.soundItem.SoundItem
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_audio_playback_unavailable
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_basic_information
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_card_type
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_collocation
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_definition
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_example
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_last_review
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_next_review
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_no_sounds
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_not_reviewed_yet
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_overall_score
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_part_of_speech
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_past
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_past_participle
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_review_count
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_review_schedule
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_sounds
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun FlashcardContent(
    flashcard: Flashcard,
    audioPlaybackController: AudioPlaybackController?,
    modifier: Modifier = Modifier,
    visibility: FlashcardContentVisibility = FlashcardContentVisibility.DETAILS,
) {
    val sp = MaterialTheme.spacing
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.lg),
    ) {
        // ---------------------------------------------------------
        // Basic Information
        // ---------------------------------------------------------
        if (visibility.showBasicInformation) {
            ReviewSection(
                title = stringResource(
                    Res.string.screens_home_flashcard_basic_information,
                ),
                icon = AppIcons.Book,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(sp.md),
                ) {
                    Text(
                        text = flashcard.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    flashcard.pronunciation
                        ?.takeIf { it.isNotBlank() }
                        ?.let { pronunciation ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = sp.md,
                                        vertical = sp.xs,
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(sp.xs),
                                ) {
                                    Icon(
                                        imageVector = AppIcons.RecordVoiceOver,
                                        contentDescription = null,
                                        modifier = Modifier.width(16.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )

                                    Text(
                                        text = pronunciation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        }

                    val posText = flashcard.pos?.caption
                        ?.takeIf { it.isNotBlank() }

                    val typeText = flashcard.type?.caption
                        ?.takeIf { it.isNotBlank() }

                    if (visibility.showCardType) {
                        if (posText != null || typeText != null) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(sp.xs),
                            ) {
                                typeText?.let {
                                    InfoRow(
                                        label = stringResource(
                                            Res.string.screens_home_flashcard_card_type,
                                        ),
                                        value = it,
                                    )
                                }

                                posText?.let {
                                    InfoRow(
                                        label = stringResource(
                                            Res.string.screens_home_flashcard_part_of_speech,
                                        ),
                                        value = it,
                                    )
                                }
                            }
                        }
                    }

                    if (visibility.showPartOfSpeech) {
                        val pastTense = flashcard.pastTense
                            ?.takeIf { it.isNotBlank() }

                        val pastParticiple = flashcard.pastParticiple
                            ?.takeIf { it.isNotBlank() }

                        if (pastTense != null || pastParticiple != null) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(sp.xs),
                            ) {
                                pastTense?.let {
                                    GrammarRow(
                                        label = stringResource(
                                            Res.string.screens_home_flashcard_past,
                                        ),
                                        value = it,
                                    )
                                }

                                pastParticiple?.let {
                                    GrammarRow(
                                        label = stringResource(
                                            Res.string.screens_home_flashcard_past_participle,
                                        ),
                                        value = it,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---------------------------------------------------------
        // Definition
        // ---------------------------------------------------------
        if (visibility.showDefinition) {
            flashcard.definition
                ?.takeIf { it.isNotBlank() }
                ?.let { definition ->
                    ReviewSection(
                        title = stringResource(
                            Res.string.screens_home_flashcard_definition,
                        ),
                        icon = AppIcons.Translate,
                    ) {
                        RichTextViewer(
                            value = definition,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
        }

        // ---------------------------------------------------------
        // Example
        // ---------------------------------------------------------
        if (visibility.showExample) {
            flashcard.example
                ?.takeIf { it.isNotBlank() }
                ?.let { example ->
                    ReviewSection(
                        title = stringResource(
                            Res.string.screens_home_flashcard_example,
                        ),
                        icon = AppIcons.AutoAwesome,
                    ) {
                        RichTextViewer(
                            value = example,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
        }

        // ---------------------------------------------------------
        // Collocation
        // ---------------------------------------------------------
        if (visibility.showCollocation) {
            flashcard.collocation
                ?.takeIf { it.isNotBlank() }
                ?.let { collocation ->
                    ReviewSection(
                        title = stringResource(
                            Res.string.screens_home_flashcard_collocation,
                        ),
                        icon = AppIcons.CollectionsBookmark,
                    ) {
                        RichTextViewer(
                            value = collocation,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
        }

        // ---------------------------------------------------------
        // Review & Schedule
        // ---------------------------------------------------------
        if (visibility.showReviewSchedule) {
            ReviewSection(
                title = stringResource(
                    Res.string.screens_home_flashcard_review_schedule,
                ),
                icon = AppIcons.EventRepeat,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(sp.xs),
                ) {
                    InfoRow(
                        label = stringResource(
                            Res.string.screens_home_flashcard_review_count,
                        ),
                        value = flashcard.reviewCount.toString(),
                    )

                    flashcard.lastReview?.let { review ->
                        InfoRow(
                            label = stringResource(
                                Res.string.screens_home_flashcard_last_review,
                            ),
                            value = formatDate(review.createdAtMs),
                        )

                        InfoRow(
                            label = stringResource(
                                Res.string.screens_home_flashcard_next_review,
                            ),
                            value = formatDate(review.reviewDate),
                        )

                        InfoRow(
                            label = stringResource(
                                Res.string.screens_home_flashcard_overall_score,
                            ),
                            value = review.easeFactor.toString(),
                        )
                    } ?: run {
                        EmptySectionText(
                            text = stringResource(
                                Res.string.screens_home_flashcard_not_reviewed_yet,
                            ),
                        )
                    }
                }
            }
        }

        // ---------------------------------------------------------
        // Sounds
        // SoundItem already has its own card, so the section
        // content must not be wrapped in another Surface.
        // ---------------------------------------------------------
        if (visibility.showSounds) {
            ReviewSection(
                title = stringResource(
                    Res.string.screens_home_flashcard_sounds,
                ),
                icon = AppIcons.GraphicEq,
                contentContainer = false,
            ) {
                when {
                    flashcard.songs.isEmpty() -> {
                        EmptySectionText(
                            text = stringResource(
                                Res.string.screens_home_flashcard_no_sounds,
                            ),
                        )
                    }

                    else -> {
                        val playbackState by (
                                audioPlaybackController?.state
                                    ?: remember {
                                        MutableStateFlow(AudioPlaybackState())
                                    }
                                ).collectAsState()

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(sp.sm),
                        ) {
                            flashcard.songs.forEach { song ->
                                val fileId = song.fileId

                                val isCurrentAudio =
                                    playbackState.currentAudioId == fileId

                                val durationMs =
                                    if (isCurrentAudio && playbackState.durationMs > 0L) {
                                        playbackState.durationMs
                                    } else {
                                        song.durationMs
                                    }

                                val isPlaying =
                                    isCurrentAudio &&
                                            playbackState.status == AudioPlaybackStatus.Playing

                                val playbackProgress =
                                    if (isCurrentAudio) {
                                        playbackState.progress
                                    } else {
                                        0f
                                    }

                                SoundItem(
                                    song = song,
                                    isPlaying = isPlaying,
                                    playbackProgress = playbackProgress,
                                    duration = durationMs.milliseconds,
                                    downloadProgress = 0f,
                                    onClick = {
                                        val controller =
                                            audioPlaybackController ?: return@SoundItem

                                        scope.launch {
                                            if (
                                                isCurrentAudio &&
                                                playbackState.status == AudioPlaybackStatus.Playing
                                            ) {
                                                controller.pause()
                                            } else {
                                                controller.play(
                                                    durationMs = durationMs,
                                                    audioId = fileId,
                                                    songId = song.id,
                                                )
                                            }
                                        }
                                    },
                                    onSeek = { seekProgress ->
                                        val controller =
                                            audioPlaybackController ?: return@SoundItem

                                        if (
                                            song.downloadStatus !=
                                            SoundDownloadStatus.Downloaded
                                        ) {
                                            return@SoundItem
                                        }

                                        if (durationMs <= 0L) {
                                            return@SoundItem
                                        }

                                        scope.launch {
                                            val positionMs =
                                                (durationMs * seekProgress)
                                                    .toLong()
                                                    .coerceIn(
                                                        0L,
                                                        durationMs,
                                                    )

                                            controller.seek(positionMs)
                                        }
                                    },
                                    onDeleteClick = {},
                                    showDeleteButton = false,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            if (audioPlaybackController == null) {
                                Text(
                                    text = stringResource(
                                        Res.string.screens_home_flashcard_audio_playback_unavailable,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Review Section
// -------------------------------------------------------------------------

@Composable
private fun ReviewSection(
    title: String,
    icon: ImageVector,
    contentContainer: Boolean = true,
    content: @Composable () -> Unit,
) {
    val sp = MaterialTheme.spacing

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(sp.xs)
                        .size(18.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (contentContainer) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(sp.md),
                ) {
                    content()
                }
            }
        } else {
            // Render the content directly without an outer card.
            content()
        }
    }
}

// -------------------------------------------------------------------------
// Info Row
// -------------------------------------------------------------------------

@Composable
private fun InfoRow(
    label: String,
    value: String,
) {
    val sp = MaterialTheme.spacing

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(sp.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.width(130.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

// -------------------------------------------------------------------------
// Grammar
// -------------------------------------------------------------------------

@Composable
private fun GrammarRow(
    label: String,
    value: String,
) {
    val sp = MaterialTheme.spacing

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        Text(
            text = label,
            modifier = Modifier.width(110.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

// -------------------------------------------------------------------------
// Empty
// -------------------------------------------------------------------------

@Composable
private fun EmptySectionText(
    text: String,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// -------------------------------------------------------------------------
// Preview
// -------------------------------------------------------------------------

@Preview(
    name = "Flashcard View",
    showBackground = true,
)
@Composable
private fun FlashcardViewContentPreview() {
    val flashcard = Flashcard(
        id = 1L,
        title = "Improve",
        pronunciation = "/ɪmˈpruːv/",
        definition = """
            <p><b>To become better</b>, or to make something better.</p>
            <p><i>Common uses:</i></p>
            <ul>
                <li>Improve your English skills</li>
                <li>Improve your performance</li>
                <li>Improve the quality of something</li>
            </ul>
        """.trimIndent(),
        example = """
            <p>
                She wants to <b>improve</b> her English
                <i>before starting university.</i>
            </p>
            <p>
                It takes time and regular practice to
                <b>improve your skills.</b>
            </p>
        """.trimIndent(),
        collocation = """
            <p><b>Common collocations:</b></p>
            <ul>
                <li>improve your skills</li>
                <li>improve performance</li>
                <li>improve your knowledge</li>
                <li>improve the situation</li>
            </ul>
        """.trimIndent(),
        pastTense = "improved",
        pastParticiple = "improved",
        pos = Constant(
            id = 1L,
            name = "Verb",
            caption = "Verb",
            type = "POS",
        ),
        type = Constant(
            id = 1L,
            name = "Vocabulary",
            caption = "Vocabulary",
            type = "FlashCardtype",
        ),
        songs = listOf(
            Flashcard.Song(
                id = 1L,
                fileId = 101L,
                title = "English Conversation",
                durationMs = 185_000L,
                waveform = emptyList(),
                fileName = "english_conversation.mp3",
                fileSize = 1_245_632L,
                type = null,
                viewCount = 12,
                createdAtMs = 1759170600000L,
                updatedAtMs = 1759170600000L,
            ),
        ),
        createdAtMs = 1759170600000L,
        updatedAtMs = 1759170600000L,
        reviewCount = 5,
        lastReview = ReviewFalshcard(
            id = 1L,
            quality = 4,
            easeFactor = 2.5,
            interval = 7,
            repetitions = 3,
            reviewDate = 1759775400000L,
            thinkingTime = 1200,
            answerTime = 3500,
            totalTime = 4700,
            createdAtMs = 1759170600000L,
            flshcardId = 1,
            sessionId = null,
        ),
        fileCount = 0,
    )

    MaterialTheme {
        FlashcardContent(
            flashcard = flashcard,
            audioPlaybackController = null,
            visibility = FlashcardContentVisibility.DETAILS,
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.md),
        )
    }
}