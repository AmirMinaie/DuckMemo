package kpt.feature.flashcard.wizard.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kpt.core.designsystem.theme.spacing
import kpt.core.ui.richtext.RichTextEditor
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_definition
import kpt.feature.flashcard.wizard.FlashcardField
import kpt.feature.flashcard.wizard.FlashcardWizardState
import org.jetbrains.compose.resources.stringResource

@Composable
fun FlashcardDefinitionStep(
    state: FlashcardWizardState,
    onDefinitionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    val error = state.validationErrors[FlashcardField.Definition]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.xs),
    ) {
        RichTextEditor(
            value = state.flashcard.definition,
            onValueChange = onDefinitionChange,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(
                Res.string.screens_home_flashcard_definition,
            ),
            showToolbar = true,
        )

        error?.let {errorResource->
            Text(
                text = stringResource(errorResource),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}