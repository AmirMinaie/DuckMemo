package kpt.feature.flashcard.review.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.feature.flashcard.review.ReviewAction
import kpt.feature.flashcard.review.ReviewRating
import kpt.feature.flashcard.review.ReviewUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompletedContent(
    state: ReviewUiState,
    onAction: (ReviewAction) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val completedAllCards =
        state.totalCards > 0 && state.processedCount == state.totalCards

    ReviewStatusCard(
        title = if (completedAllCards) {
            "Session complete"
        } else {
            "Session summary"
        },
        description = if (completedAllCards) {
            "You have processed every card in this session."
        } else {
            "This session ended before all cards were processed."
        },
        onBack = onBack,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Metric(
                        label = "Total cards",
                        value = state.totalCards.toString(),
                        modifier = Modifier.weight(1f),
                    )

                    Metric(
                        label = "Reviewed",
                        value = state.reviewedCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Metric(
                        label = "Skipped",
                        value = state.skippedCount.toString(),
                        modifier = Modifier.weight(1f),
                    )

                    Metric(
                        label = "Remaining",
                        value = state.remainingCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }

                Metric(
                    label = "Active time",
                    value = state.elapsedTimeText,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (state.ratingCounts.isNotEmpty()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    Text(
                        text = "Ratings",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReviewRating.entries.forEach { rating ->
                            val count =
                                state.ratingCounts[rating.score] ?: 0

                            if (count > 0) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = "${rating.score} · ${rating.label}: $count",
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 6.dp,
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onAction(ReviewAction.StartNewSession)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Start New Session")
        }
    }
}

@Preview
@Composable
private fun CompletedContentPreview() {
    MaterialTheme {
        CompletedContent(
            state = ReviewUiState.sample(),
            onAction = {},
            onBack = {},
        )
    }
}