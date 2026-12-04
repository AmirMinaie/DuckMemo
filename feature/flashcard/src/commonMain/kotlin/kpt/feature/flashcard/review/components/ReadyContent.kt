package kpt.feature.flashcard.review.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import kpt.core.designsystem.theme.spacing
import kpt.feature.flashcard.review.ReviewAction
import kpt.feature.flashcard.review.ReviewUiState


@Composable
fun ReadyContent(
    state: ReviewUiState,
    onAction: (ReviewAction) -> Unit,
    onBack: () -> Unit
) {
    val sp = MaterialTheme.spacing

    ReviewStatusCard(
        title = "Ready to review?",
        description = "Strengthen your memory by recalling each card " +
                "before revealing its answer.",
        onBack = onBack,
    ) {
        Text(
            text = "Your session contains ${state.totalCards} cards.",
            style = MaterialTheme.typography.bodyLarge,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            Metric(
                label = "Total cards",
                value = state.totalCards.toString(),
                modifier = Modifier.weight(1f),
            )

            Metric(
                label = "Session time",
                value = "00:00",
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "How it works",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(sp.xs),
        ) {
            Text("1. Recall the word and read its example.")
            Text("2. Select Show Answer to reveal the definition.")
            Text("3. Rate how well you remembered the answer.")
        }

        Button(
            onClick = {
                onAction(ReviewAction.StartSession)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Start Review")
        }
    }
}

@Preview
@Composable
private fun ReadyContentPreview(){
    ReadyContent(
        state = ReviewUiState.sample(),
        onAction = {},
        onBack = {}
    )
}