package kpt.feature.flashcard.review.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.review.ReviewCardSide
import kpt.core.platform.audio.AudioPlaybackController
import kpt.feature.flashcard.components.FlashcardContent
import kpt.feature.flashcard.components.FlashcardContentVisibility
import kpt.feature.flashcard.review.ReviewAction
import kpt.feature.flashcard.review.ReviewUiState

@Composable
fun SessionContent(
    state: ReviewUiState,
    audioPlaybackController: AudioPlaybackController?,
    onAction: (ReviewAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    val card = state.currentCard

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        // Compact header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Review session",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(sp.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.elapsedTimeText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )

                IconButton(
                    onClick = {
                        onAction(ReviewAction.PauseSession)
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Pause,
                        contentDescription = "Pause session",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Progress
        LinearProgressIndicator(
            progress = { state.progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )

        // Compact session information
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Card ${state.currentCardNumber} of ${state.totalCards}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = "${state.reviewedCount} reviewed · " +
                        "${state.skippedCount} skipped",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (card != null) {
            // Main content: visually quiet, with subtle separation.
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(sp.md),
                    verticalArrangement = Arrangement.spacedBy(sp.md),
                ) {
                    Text(
                        text = when (state.cardSide) {
                            ReviewCardSide.FRONT -> "WORD"
                            ReviewCardSide.BACK -> "ANSWER"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )

                    FlashcardContent(
                        flashcard = card,
                        audioPlaybackController = audioPlaybackController,
                        modifier = Modifier.fillMaxWidth(),
                        visibility = when (state.cardSide) {
                            ReviewCardSide.FRONT ->
                                FlashcardContentVisibility.REVIEW_FRONT

                            ReviewCardSide.BACK ->
                                FlashcardContentVisibility.REVIEW_BACK
                        },
                    )
                }
            }

            // Actions remain fixed beneath the scrollable content.
            when (state.cardSide) {
                ReviewCardSide.FRONT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(sp.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = {
                                onAction(ReviewAction.SkipCard)
                            },
                            modifier = Modifier
                                .weight(0.8f)
                                .height(52.dp),
                        ) {
                            Text("Skip")
                        }

                        Button(
                            onClick = {
                                onAction(ReviewAction.ShowAnswer)
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(52.dp),
                        ) {
                            Text("Show answer")
                        }
                    }
                }

                ReviewCardSide.BACK -> {
                    RatingActions(
                        onRating = { rating ->
                            onAction(ReviewAction.RateCard(rating))
                        },
                        onSkip = {
                            onAction(ReviewAction.SkipCard)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No flashcard available.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun SessionContentPreview() {
    MaterialTheme {
        SessionContent(
            state = ReviewUiState.sample(),
            audioPlaybackController = null,
            onAction = {},
        )
    }
}