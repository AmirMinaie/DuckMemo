package kpt.feature.flashcard.wizard

import kpt.core.model.flashcard.FlashcardFormState
import org.jetbrains.compose.resources.StringResource

enum class FlashcardWizardMode {
    CREATE, EDIT,
}

enum class FlashcardField {
    Title, Definition, Example, Pronunciation, PartOfSpeech, Collocation, PastParticiple, Type, PastTense, Songs,
}

typealias FlashcardWizardValidationErrors = Map<FlashcardField, StringResource>

data class FlashcardWizardState(
    val mode: FlashcardWizardMode = FlashcardWizardMode.CREATE,
    val currentStep: FlashcardWizardStep = FlashcardWizardSteps.first,
    val flashcard: FlashcardFormState,
    val validationErrors: FlashcardWizardValidationErrors = emptyMap(),
    val importError: String? = null,
)