package kpt.feature.flashcard.wizard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.KptSnackbarHost
import kpt.core.base.designsystem.component.SnackbarConfiguration
import kpt.core.base.designsystem.component.showKptSnackbar
import kpt.core.base.store.submit.SubmitState
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.SoundInput
import kpt.core.platform.audio.AudioPlaybackController
import kpt.core.platform.clipboard.ClipboardWriter
import kpt.feature.flashcard.components.FlashcardContent
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_add_another
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_add_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_back
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_copy_example
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_create
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_created_successfully
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_done
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_edit_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_next
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_save_failed
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_step_basic
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_step_collocation
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_step_definition
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_step_example
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_step_preview
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_step_sound
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_update
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_wizard_updated_successfully
import kpt.feature.flashcard.generated.resources.screens_home_navigation_back
import kpt.feature.flashcard.wizard.steps.FlashcardBasicStepRoute
import kpt.feature.flashcard.wizard.steps.FlashcardCollocationStep
import kpt.feature.flashcard.wizard.steps.FlashcardDefinitionStep
import kpt.feature.flashcard.wizard.steps.FlashcardExampleStep
import kpt.feature.flashcard.wizard.steps.soundStep.FlashcardSoundStep
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardWizardScreen(
    flashcardId: Long? = null,
    onBackClick: () -> Unit = {},
    viewModel: FlashcardWizardViewModel = koinViewModel(),
) {
    LaunchedEffect(flashcardId) {
        if (flashcardId != null) {
            viewModel.startEdit(flashcardId)
        } else {
            viewModel.startAdd()
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()
    val partOfSpeeches by viewModel.partOfSpeeches.collectAsStateWithLifecycle()
    val type by viewModel.type.collectAsStateWithLifecycle()

    val clipboardWriter = koinInject<ClipboardWriter>()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val createdSuccessfullyMessage = stringResource(
        Res.string.screens_home_flashcard_wizard_created_successfully,
    )

    val updatedSuccessfullyMessage = stringResource(
        Res.string.screens_home_flashcard_wizard_updated_successfully,
    )

    val saveFailedMessage = stringResource(
        Res.string.screens_home_flashcard_wizard_save_failed,
    )

    val copyExampleActionLabel = stringResource(
        Res.string.screens_home_flashcard_wizard_copy_example,
    )

    LaunchedEffect(submitState) {
        when (submitState) {
            is SubmitState.Submitted -> {
                snackbarHostState.showKptSnackbar(
                    SnackbarConfiguration(
                        message = when (state.mode) {
                            FlashcardWizardMode.CREATE ->
                                createdSuccessfullyMessage

                            FlashcardWizardMode.EDIT ->
                                updatedSuccessfullyMessage
                        },
                    ),
                )
            }

            is SubmitState.Failed -> {
                snackbarHostState.showKptSnackbar(
                    SnackbarConfiguration(
                        message = saveFailedMessage,
                    ),
                )
            }

            else -> Unit
        }
    }

    LaunchedEffect(state.importError) {
        val error = state.importError ?: return@LaunchedEffect

        snackbarHostState.showKptSnackbar(
            SnackbarConfiguration(
                message = error,
                actionLabel = copyExampleActionLabel,
                duration = SnackbarDuration.Long,
                onActionClick = {
                    val jsonExample = viewModel.getJsonExample()
                    clipboardWriter.writeText(jsonExample)
                },
            ),
        )

        viewModel.onImportErrorShown()
    }

    val audioPlaybackController: AudioPlaybackController =
        getKoin().get()

    FlashcardWizardContent(
        state = state,
        isSubmitting = submitState is SubmitState.Submitting,
        isSubmitted = submitState is SubmitState.Submitted,
        partOfSpeeches = partOfSpeeches,
        type = type,
        audioPlaybackController = audioPlaybackController,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onPreviousStep = viewModel::goBack,
        onNext = viewModel::goNext,
        onSubmit = viewModel::submit,
        onDone = onBackClick,
        onAddNewFlashcard = viewModel::startAdd,
        onTitleChange = viewModel::onTitleChange,
        onPronunciationChange = viewModel::onPronunciationChange,
        onPartOfSpeechChange = viewModel::onPartOfSpeechChange,
        onPastTenseChange = viewModel::onPastTenseChange,
        onPastParticipleChange = viewModel::onPastParticipleChange,
        onTypeChange = viewModel::onTypeChange,
        onDefinitionChange = viewModel::onDefinitionChange,
        onExampleChange = viewModel::onExampleChange,
        onCollocationChange = viewModel::onCollocationChange,
        onAddSounds = viewModel.soundController::addSounds,
        onDeleteSound = viewModel.soundController::delete,
        onDownloadSound = viewModel.soundController::download,
        onCancelDownload = viewModel.soundController::cancel,
        onRetryDownload = viewModel.soundController::retry,
        onExtractFromUrl = viewModel.soundController::onExtractFromUrl,
        onPasteJsonClick = viewModel::onPasteJsonClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashcardWizardContent(
    state: FlashcardWizardState,
    isSubmitting: Boolean,
    isSubmitted: Boolean,
    partOfSpeeches: List<Constant>,
    type: List<Constant>,
    audioPlaybackController: AudioPlaybackController?,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onPreviousStep: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onDone: () -> Unit,
    onAddNewFlashcard: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPronunciationChange: (String) -> Unit,
    onPartOfSpeechChange: (Constant) -> Unit,
    onPastTenseChange: (String) -> Unit,
    onPastParticipleChange: (String) -> Unit,
    onTypeChange: (Constant) -> Unit,
    onPasteJsonClick: (String) -> Unit,
    onDefinitionChange: (String) -> Unit,
    onExampleChange: (String) -> Unit,
    onCollocationChange: (String) -> Unit,
    onAddSounds: (List<SoundInput>) -> Unit,
    onDeleteSound: (FlashcardFormState.Song) -> Unit,
    onDownloadSound: (FlashcardFormState.Song) -> Unit,
    onCancelDownload: (FlashcardFormState.Song) -> Unit,
    onRetryDownload: (FlashcardFormState.Song) -> Unit,
    onExtractFromUrl: suspend (String) -> String,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    val scrollState = rememberScrollState()

    val currentStep = state.currentStep
    val isLastStep = FlashcardWizardSteps.isLast(currentStep)

    val addFlashcardTitle = stringResource(
        Res.string.screens_home_flashcard_wizard_add_title,
    )

    val editFlashcardTitle = stringResource(
        Res.string.screens_home_flashcard_wizard_edit_title,
    )

    val currentStepLabel = when (currentStep) {
        FlashcardWizardStep.BASIC -> stringResource(
            Res.string.screens_home_flashcard_wizard_step_basic,
        )

        FlashcardWizardStep.DEFINITION -> stringResource(
            Res.string.screens_home_flashcard_wizard_step_definition,
        )

        FlashcardWizardStep.EXAMPLE -> stringResource(
            Res.string.screens_home_flashcard_wizard_step_example,
        )

        FlashcardWizardStep.COLLOCATION -> stringResource(
            Res.string.screens_home_flashcard_wizard_step_collocation,
        )

        FlashcardWizardStep.SOUND -> stringResource(
            Res.string.screens_home_flashcard_wizard_step_sound,
        )

        FlashcardWizardStep.PREVIEW -> stringResource(
            Res.string.screens_home_flashcard_wizard_step_preview,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            Box(
                modifier = Modifier.fillMaxWidth(),
            ) {
                KptSnackbarHost(
                    hostState = snackbarHostState,
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            Res.string.screens_home_flashcard_wizard_title,
                            when (state.mode) {
                                FlashcardWizardMode.CREATE -> addFlashcardTitle
                                FlashcardWizardMode.EDIT -> editFlashcardTitle
                            },
                            currentStepLabel,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        enabled = !isSubmitting,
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(sp.md),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            LinearProgressIndicator(
                progress = {
                    FlashcardWizardSteps.positionOf(currentStep) /
                            FlashcardWizardSteps.count.toFloat()
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
            ) {
                when (currentStep) {
                    FlashcardWizardStep.BASIC -> {
                        FlashcardBasicStepRoute(
                            state = state,
                            modifier = Modifier.fillMaxWidth(),
                            onTitleChange = onTitleChange,
                            onPronunciationChange = onPronunciationChange,
                            onPartOfSpeechChange = onPartOfSpeechChange,
                            onPastTenseChange = onPastTenseChange,
                            onPastParticipleChange = onPastParticipleChange,
                            partOfSpeeches = partOfSpeeches,
                            type = type,
                            onTypeChange = onTypeChange,
                            onPasteJsonClick = onPasteJsonClick,
                        )
                    }

                    FlashcardWizardStep.DEFINITION -> {
                        FlashcardDefinitionStep(
                            state = state,
                            onDefinitionChange = onDefinitionChange,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    FlashcardWizardStep.EXAMPLE -> {
                        FlashcardExampleStep(
                            state = state,
                            onExampleChange = onExampleChange,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    FlashcardWizardStep.COLLOCATION -> {
                        FlashcardCollocationStep(
                            state = state,
                            onCollocationChange = onCollocationChange,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    FlashcardWizardStep.SOUND -> {
                        FlashcardSoundStep(
                            state = state,
                            audioPlaybackController = requireNotNull(
                                audioPlaybackController,
                            ) {
                                "AudioPlaybackController is required for SOUND step"
                            },
                            onAddSounds = onAddSounds,
                            onDeleteSound = onDeleteSound,
                            onDownloadSound = onDownloadSound,
                            onCancelDownload = onCancelDownload,
                            onRetryDownload = onRetryDownload,
                            onExtractFromUrl = onExtractFromUrl,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    FlashcardWizardStep.PREVIEW -> {
                        FlashcardContent(
                            flashcard = state.flashcard.toFlashcard(),
                            audioPlaybackController = audioPlaybackController,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            FlashcardWizardActions(
                currentStep = currentStep,
                mode = state.mode,
                isLastStep = isLastStep,
                isSubmitting = isSubmitting,
                isSubmitted = isSubmitted,
                onPreviousStep = onPreviousStep,
                onNext = onNext,
                onSubmit = onSubmit,
                onDone = onDone,
                onAddNewFlashcard = onAddNewFlashcard,
            )
        }
    }
}

@Composable
private fun FlashcardWizardActions(
    currentStep: FlashcardWizardStep,
    mode: FlashcardWizardMode,
    isLastStep: Boolean,
    isSubmitting: Boolean,
    isSubmitted: Boolean,
    onPreviousStep: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onDone: () -> Unit,
    onAddNewFlashcard: () -> Unit,
) {
    val isFirstStep = FlashcardWizardSteps.isFirst(currentStep)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSubmitted) {
            TextButton(
                onClick = onAddNewFlashcard,
            ) {
                Text(
                    stringResource(
                        Res.string.screens_home_flashcard_wizard_add_another,
                    ),
                )
            }

            Button(
                onClick = onDone,
            ) {
                Text(
                    stringResource(
                        Res.string.screens_home_flashcard_wizard_done,
                    ),
                )
            }
        } else {
            TextButton(
                onClick = onPreviousStep,
                enabled = !isFirstStep && !isSubmitting,
            ) {
                Text(
                    stringResource(
                        Res.string.screens_home_flashcard_wizard_back,
                    ),
                )
            }

            if (isLastStep) {
                Button(
                    onClick = onSubmit,
                    enabled = !isSubmitting,
                ) {
                    Text(
                        text = when (mode) {
                            FlashcardWizardMode.CREATE -> stringResource(
                                Res.string.screens_home_flashcard_wizard_create,
                            )

                            FlashcardWizardMode.EDIT -> stringResource(
                                Res.string.screens_home_flashcard_wizard_update,
                            )
                        },
                    )
                }
            } else {
                FilledTonalButton(
                    onClick = onNext,
                    enabled = !isSubmitting,
                ) {
                    Text(
                        stringResource(
                            Res.string.screens_home_flashcard_wizard_next,
                        ),
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Preview                                                                     */
/* -------------------------------------------------------------------------- */

private data class FlashcardWizardPreviewCase(
    val name: String,
    val state: FlashcardWizardState,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
)

private class FlashcardWizardPreviewProvider :
    PreviewParameterProvider<FlashcardWizardPreviewCase> {

    private val previews = listOf(
        FlashcardWizardPreviewCase(
            name = "Create • Preview",
            state = FlashcardWizardState(
                mode = FlashcardWizardMode.CREATE,
                currentStep = FlashcardWizardStep.BASIC,
                flashcard = previewFlashcard(),
            ),
        ),
    )

    override val values: Sequence<FlashcardWizardPreviewCase>
        get() = previews.asSequence()

    override fun getDisplayName(index: Int): String {
        return previews[index].name
    }
}

@Preview(
    name = "Flashcard Wizard",
    showBackground = true,
    widthDp = 700,
    heightDp = 900,
)
@Composable
private fun FlashcardWizardContentPreview(
    @PreviewParameter(FlashcardWizardPreviewProvider::class)
    preview: FlashcardWizardPreviewCase,
) {
    MaterialTheme {
        FlashcardWizardContent(
            state = preview.state,
            isSubmitting = preview.isSubmitting,
            isSubmitted = preview.isSubmitted,
            partOfSpeeches = emptyList(),
            type = emptyList(),
            audioPlaybackController = null,
            snackbarHostState = remember {
                SnackbarHostState()
            },
            onBackClick = {},
            onPreviousStep = {},
            onNext = {},
            onSubmit = {},
            onDone = {},
            onAddNewFlashcard = {},
            onTitleChange = {},
            onPronunciationChange = {},
            onPartOfSpeechChange = {},
            onPastTenseChange = {},
            onPastParticipleChange = {},
            onTypeChange = {},
            onDefinitionChange = {},
            onExampleChange = {},
            onCollocationChange = {},
            onAddSounds = {},
            onDeleteSound = {},
            onDownloadSound = {},
            onCancelDownload = {},
            onRetryDownload = {},
            onPasteJsonClick = {},
            onExtractFromUrl = { _ -> "" },
        )
    }
}

/* -------------------------------------------------------------------------- */
/* Preview data                                                                */
/* -------------------------------------------------------------------------- */

private fun previewFlashcard(
    id: Long? = null,
): FlashcardFormState {
    return FlashcardFormState(
        id = id,
        title = "Abandon",
        definition = "To leave someone or something completely",
        example = "He abandoned the project after a few weeks.",
        collocation = "abandon a plan",
        pastParticiple = "abandoned",
        pastTense = "abandoned",
        pronunciation = "/əˈbændən/",
        pos = null,
        type = null,
        songs = emptyList(),
    )
}