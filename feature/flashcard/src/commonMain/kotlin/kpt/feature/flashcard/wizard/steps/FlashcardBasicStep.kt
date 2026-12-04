package kpt.feature.flashcard.wizard.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.platform.clipboard.ClipboardReader
import kpt.core.ui.input.DropdownSelector
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_basic_title
import kpt.feature.flashcard.generated.resources.screens_home_basic_paste_json
import kpt.feature.flashcard.generated.resources.screens_home_basic_paste
import kpt.feature.flashcard.generated.resources.screens_home_basic_title_label
import kpt.feature.flashcard.generated.resources.screens_home_basic_pronunciation_label
import kpt.feature.flashcard.generated.resources.screens_home_basic_past_tense_label
import kpt.feature.flashcard.generated.resources.screens_home_basic_past_participle_label
import kpt.feature.flashcard.generated.resources.screens_home_basic_type_label
import kpt.feature.flashcard.generated.resources.screens_home_basic_type_placeholder
import kpt.feature.flashcard.generated.resources.screens_home_basic_part_of_speech_label
import kpt.feature.flashcard.generated.resources.screens_home_basic_part_of_speech_placeholder
import kpt.feature.flashcard.wizard.FlashcardField
import kpt.feature.flashcard.wizard.FlashcardWizardState
import kpt.feature.flashcard.wizard.FlashcardWizardSteps
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun FlashcardBasicStepRoute(
    modifier: Modifier = Modifier,
    state: FlashcardWizardState,
    partOfSpeeches: List<Constant>,
    type: List<Constant>,
    onTitleChange: (String) -> Unit,
    onPronunciationChange: (String) -> Unit,
    onTypeChange: (Constant) -> Unit,
    onPartOfSpeechChange: (Constant) -> Unit,
    onPastTenseChange: (String) -> Unit,
    onPastParticipleChange: (String) -> Unit,
    onPasteJsonClick: (String) -> Unit,
) {
    val clipboardReader = koinInject<ClipboardReader>()
    val scope = rememberCoroutineScope()

    FlashcardBasicStep(
        modifier = modifier,
        state = state,
        partOfSpeeches = partOfSpeeches,
        type = type,
        onTitleChange = onTitleChange,
        onPronunciationChange = onPronunciationChange,
        onTypeChange = onTypeChange,
        onPartOfSpeechChange = onPartOfSpeechChange,
        onPastTenseChange = onPastTenseChange,
        onPastParticipleChange = onPastParticipleChange,
        onPasteJsonClick = onPasteJsonClick,
        onPaste = {
            scope.launch {
                val json = clipboardReader.readText()

                if (!json.isNullOrBlank()) {
                    onPasteJsonClick(json)
                }
            }
        },
    )
}

@Composable
fun FlashcardBasicStep(
    modifier: Modifier = Modifier,
    state: FlashcardWizardState,
    partOfSpeeches: List<Constant>,
    type: List<Constant>,
    onTitleChange: (String) -> Unit,
    onPronunciationChange: (String) -> Unit,
    onTypeChange: (Constant) -> Unit,
    onPartOfSpeechChange: (Constant) -> Unit,
    onPastTenseChange: (String) -> Unit,
    onPastParticipleChange: (String) -> Unit,
    onPasteJsonClick: (String) -> Unit,
    onPaste: (() -> Unit)? = null,
) {
    val sp = MaterialTheme.spacing

    val validationErrors = state.validationErrors

    val titleError = validationErrors[FlashcardField.Title]
    val pronunciationError = validationErrors[FlashcardField.Pronunciation]
    val pastTenseError = validationErrors[FlashcardField.PastTense]
    val pastParticipleError = validationErrors[FlashcardField.PastParticiple]
    val typeError = validationErrors[FlashcardField.Type]
    val partOfSpeechError = validationErrors[FlashcardField.PartOfSpeech]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    Res.string.screens_home_basic_title,
                ),
                style = MaterialTheme.typography.titleMedium,
            )

            if (onPaste != null) {
                OutlinedButton(
                    onClick = onPaste,
                    shape = RoundedCornerShape(sp.sm),
                ) {
                    Icon(
                        imageVector = AppIcons.ContentPaste,
                        contentDescription = stringResource(
                            Res.string.screens_home_basic_paste_json,
                        ),
                    )

                    Spacer(
                        modifier = Modifier.width(sp.xs + sp.none),
                    )

                    Text(
                        text = stringResource(
                            Res.string.screens_home_basic_paste,
                        ),
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.flashcard.title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    stringResource(
                        Res.string.screens_home_basic_title_label,
                    ),
                )
            },
            singleLine = true,
            isError = titleError != null,
            supportingText = {
                titleError?.let {
                    Text(stringResource( it))
                }
            },
        )

        OutlinedTextField(
            value = state.flashcard.pronunciation,
            onValueChange = onPronunciationChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    stringResource(
                        Res.string.screens_home_basic_pronunciation_label,
                    ),
                )
            },
            singleLine = true,
            isError = pronunciationError != null,
            supportingText = {
                pronunciationError?.let {
                    Text(stringResource(it))
                }
            },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            OutlinedTextField(
                value = state.flashcard.pastTense,
                onValueChange = onPastTenseChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        stringResource(
                            Res.string.screens_home_basic_past_tense_label,
                        ),
                    )
                },
                singleLine = true,
                isError = pastTenseError != null,
                supportingText = {
                    pastTenseError?.let {
                        Text(stringResource(it))
                    }
                },
            )

            OutlinedTextField(
                value = state.flashcard.pastParticiple,
                onValueChange = onPastParticipleChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        stringResource(
                            Res.string.screens_home_basic_past_participle_label,
                        ),
                    )
                },
                singleLine = true,
                isError = pastParticipleError != null,
                supportingText = {
                    pastParticipleError?.let {
                        Text(stringResource(it))
                    }
                },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            DropdownSelector(
                items = type,
                isError = typeError != null,
                errorMessage = typeError,
                selectedItem = state.flashcard.type,
                onItemSelected = onTypeChange,
                itemLabel = { it.caption },
                modifier = Modifier.weight(1f),
                label = stringResource(
                    Res.string.screens_home_basic_type_label,
                ),
                placeholder = stringResource(
                    Res.string.screens_home_basic_type_placeholder,
                ),
            )

            DropdownSelector(
                items = partOfSpeeches,
                selectedItem = state.flashcard.pos,
                onItemSelected = onPartOfSpeechChange,
                itemLabel = { it.caption },
                isError = partOfSpeechError != null,
                errorMessage = partOfSpeechError,
                modifier = Modifier.weight(1f),
                label = stringResource(
                    Res.string.screens_home_basic_part_of_speech_label,
                ),
                placeholder = stringResource(
                    Res.string.screens_home_basic_part_of_speech_placeholder,
                ),
            )
        }
    }
}

@Preview(
    name = "Flashcard Wizard - Basic",
    showBackground = true,
    widthDp = 420,
    heightDp = 900,
)
@Composable
private fun PreviewFlashcardBasicStep() {
    FlashcardBasicStep(
        modifier = Modifier,
        state = FlashcardWizardState(
            currentStep = FlashcardWizardSteps.first,
            flashcard = FlashcardFormState(
                id = 0,
                title = "",
                definition = "",
                example = "",
                collocation = "",
                pastParticiple = "",
                pastTense = "",
                pronunciation = "",
                pos = null,
                type = null,
                songs = emptyList(),
            ),
        ),
        partOfSpeeches = emptyList(),
        type = emptyList(),
        onTitleChange = {},
        onPronunciationChange = {},
        onPartOfSpeechChange = {},
        onPastTenseChange = {},
        onPastParticipleChange = {},
        onTypeChange = {},
        onPasteJsonClick = {},
        onPaste = {},
    )
}
