package kpt.feature.flashcard.list.details

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.platform.audio.AudioPlaybackController
import kpt.core.ui.scaffold.KptScaffold
import kpt.feature.flashcard.components.FlashcardContent
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_title
import kpt.feature.flashcard.generated.resources.screens_home_navigation_back
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FlashcardViewScreen(
    flashcardId: Long,
    onCloseClick: () -> Unit,
    viewModel: ViewModel = koinViewModel(),
) {
    val flashcard by viewModel.flashcard.collectAsStateWithLifecycle()

    val audioPlaybackController: AudioPlaybackController =
        getKoin().get()

    val sp = MaterialTheme.spacing

    LaunchedEffect(flashcardId) {
        viewModel.load(flashcardId)
    }

    KptScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            Res.string.screens_home_flashcard_title,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onCloseClick,
                    ) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = stringResource(
                                Res.string.screens_home_navigation_back,
                            ),
                        )
                    }
                },
            )
        },
    ) {
        flashcard?.let { card ->
            FlashcardContent(
                flashcard = card,
                audioPlaybackController = audioPlaybackController,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState(),
                    )
                    .padding(
                        horizontal = sp.lg,
                        vertical = sp.md,
                    ),
            )
        }
    }
}