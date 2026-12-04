package kpt.feature.flashcard.wizard.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kpt.core.designsystem.theme.spacing
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.ui.richtext.RichTextEditor
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_collocation_label
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_collocation_required
import kpt.feature.flashcard.wizard.FlashcardField
import kpt.feature.flashcard.wizard.FlashcardWizardState
import kpt.feature.flashcard.wizard.FlashcardWizardSteps
import org.jetbrains.compose.resources.stringResource

@Composable
fun FlashcardCollocationStep(
    state: FlashcardWizardState,
    onCollocationChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    val error = state.validationErrors[FlashcardField.Collocation]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.xs),
    ) {
        RichTextEditor(
            value = state.flashcard.collocation,
            onValueChange = onCollocationChange,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(
                Res.string.screens_home_flashcard_collocation_label,
            ),
            showToolbar = true,
        )

        error?.let { errorResource ->
            Text(
                text = stringResource(errorResource),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
@Preview(
    name = "Flashcard Wizard - Collocation",
    showBackground = true,
    widthDp = 420,
    heightDp = 900,
)
private fun PreviewFlashcardCollocationStep() {
    FlashcardCollocationStep(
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
            validationErrors = mapOf(
                FlashcardField.Collocation to
                        Res.string.screens_home_flashcard_collocation_required,
            ),
        ),
        onCollocationChange = {},
        modifier = Modifier,
    )
}