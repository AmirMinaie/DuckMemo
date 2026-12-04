package kpt.feature.flashcard.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.theme.spacing
import kpt.core.model.review.ReviewSessionStatus
import kpt.core.platform.audio.AudioPlaybackController
import kpt.feature.flashcard.review.components.CompletedContent
import kpt.feature.flashcard.review.components.EmptyContent
import kpt.feature.flashcard.review.components.PausedContent
import kpt.feature.flashcard.review.components.ReadyContent
import kpt.feature.flashcard.review.components.SessionContent
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel


@Composable
internal fun ReviewScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val audioPlaybackController: AudioPlaybackController = getKoin().get()
    val state by viewModel.stateFlow.collectAsState()

    ReviewScreenContant(
        state = state,
        onAction = viewModel::trySendAction,
        onBack = onBack,
        audioPlaybackController = audioPlaybackController,
        modifier = modifier,
    )
}

@Composable
fun ReviewScreenContant(
    state: ReviewUiState,
    onAction: (ReviewAction) -> Unit,
    onBack: () -> Unit,
    audioPlaybackController: AudioPlaybackController?,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (state.sessionStatus == ReviewSessionStatus.IN_PROGRESS) {
            SessionContent(
                state = state,
                audioPlaybackController = audioPlaybackController,
                onAction = onAction,
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(sp.sm),
            )
        } else {

            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(sp.sm),
                verticalArrangement = Arrangement.spacedBy(sp.xs),
            ) {

                when (state.sessionStatus) {
                    ReviewSessionStatus.READY -> {
                        ReadyContent(
                            state = state,
                            onAction = onAction,
                            onBack = onBack,

                            )
                    }

                    ReviewSessionStatus.PAUSED -> {
                        PausedContent(
                            state = state,
                            onAction = onAction,
                            onBack = onBack,
                        )
                    }

                    ReviewSessionStatus.COMPLETED -> {
                        CompletedContent(
                            state = state,
                            onAction = onAction,
                            onBack = onBack,
                        )
                    }

                    ReviewSessionStatus.EMPTY -> {
                        EmptyContent(onBack = onBack)
                    }

                    ReviewSessionStatus.IN_PROGRESS -> Unit

                    ReviewSessionStatus.ENDED_EARLY -> {
                        CompletedContent(
                            state = state,
                            onAction = onAction,
                            onBack = onBack,
                        )
                    }
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun PreviewRivewScreen() {
    ReviewScreenContant(
        state = ReviewUiState.sample(),
        onAction = {},
        audioPlaybackController = null,
        modifier = Modifier,
        onBack = {},
    )
}