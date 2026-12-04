package kpt.feature.flashcard.wizard

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kpt.core.model.flashcard.FlashcardFormState
import org.jetbrains.compose.resources.stringResource

class FlashcardWizardStateManager(
    initialFlashcard: FlashcardFormState,
) {

    private val _state = MutableStateFlow(
        FlashcardWizardState(
            flashcard = initialFlashcard,
        ),
    )

    val state: StateFlow<FlashcardWizardState> =
        _state.asStateFlow()

    internal val mutableState: MutableStateFlow<FlashcardWizardState>
        get() = _state

    // ------------------------------------------------------------------------
    // Wizard lifecycle
    // ------------------------------------------------------------------------

    fun startCreate(
        flashcard: FlashcardFormState,
    ) {
        _state.value = FlashcardWizardState(
            mode = FlashcardWizardMode.CREATE,
            currentStep = FlashcardWizardSteps.first,
            flashcard = flashcard,
        )
    }

    fun startEdit(
        flashcard: FlashcardFormState,
    ) {
        _state.value = FlashcardWizardState(
            mode = FlashcardWizardMode.EDIT,
            currentStep = FlashcardWizardSteps.first,
            flashcard = flashcard,
        )
    }

    // ------------------------------------------------------------------------
    // Navigation
    // ------------------------------------------------------------------------

    fun goNext() {
        _state.update { current ->
            val nextStep =
                FlashcardWizardSteps.next(current.currentStep)
                    ?: return@update current

            current.copy(
                currentStep = nextStep,
                validationErrors = emptyMap(),
            )
        }
    }

    fun goBack() {
        _state.update { current ->
            val previousStep =
                FlashcardWizardSteps.previous(current.currentStep)
                    ?: return@update current

            current.copy(
                currentStep = previousStep,
                validationErrors = emptyMap(),
            )
        }
    }

    // ------------------------------------------------------------------------
    // Validation
    // ------------------------------------------------------------------------

    fun validateCurrentStep(): Boolean {
        val current = _state.value

        val errors =
            FlashcardWizardValidator.validateStep(
                step = current.currentStep,
                state = current.flashcard,
            )

        _state.update {
            it.copy(
                validationErrors = errors,
            )
        }

        return errors.isEmpty()
    }

    fun clearValidationErrors() {
        _state.update {
            it.copy(
                validationErrors = emptyMap(),
            )
        }
    }

    fun clearValidationError(
        field: FlashcardField,
    ) {
        _state.update { current ->
            if (field !in current.validationErrors) {
                current
            } else {
                current.copy(
                    validationErrors =
                        current.validationErrors - field,
                )
            }
        }
    }

    // ------------------------------------------------------------------------
    // Flashcard
    // ------------------------------------------------------------------------

    fun updateFlashcard(
        field: FlashcardField? = null,
        update: FlashcardFormState.() -> FlashcardFormState,
    ) {
        _state.update { current ->
            current.copy(
                flashcard = current.flashcard.update(),
                validationErrors = field?.let {
                    current.validationErrors - it
                } ?: current.validationErrors,
            )
        }
    }

    fun setFlashcard(
        flashcardImport: FlashcardFormState,
    ) {
        _state.update { current ->
            val updatedFlashcard =
                if (current.mode == FlashcardWizardMode.EDIT) {
                    flashcardImport.copy(
                        id = current.flashcard.id,
                        songs = current.flashcard.songs + flashcardImport.songs
                    )
                } else {
                    flashcardImport
                }

            current.copy(
                flashcard = updatedFlashcard,
                validationErrors = emptyMap(),
                importError = null,
            )
        }
    }

    fun setImportError(
        message: String?,
    ) {
        _state.update {
            it.copy(
                importError = message,
            )
        }
    }
}