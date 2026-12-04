package kpt.feature.flashcard.review.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.feature.flashcard.review.ReviewAction
import kpt.feature.flashcard.review.ReviewUiState

@Composable
fun PausedContent(
    state: ReviewUiState,
    onAction: (ReviewAction) -> Unit,
    onBack: () -> Unit,
) {
    ReviewStatusCard(
        title = "Review paused",
        description = "Your current card and its Front/Back state are preserved.",
        onBack = onBack,
    ) {
        Text(
            text = "Progress: ${state.processedCount} of ${state.totalCards}",
            style = MaterialTheme.typography.bodyMedium,
        )

        Button(
            onClick = {
                onAction(ReviewAction.ResumeSession)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Resume Review")
        }

        OutlinedButton(
            onClick = {
                onAction(ReviewAction.FinishSession)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("End Session")
        }
    }
}

@Preview
@Composable
private fun PausedContentPreview(){
    PausedContent(
        state = ReviewUiState.sample(),
        onAction = {},
        onBack = {}
    )
}
