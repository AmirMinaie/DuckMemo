package kpt.feature.flashcard.wizard

import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.SoundDownloadStatus
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_collocation_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_definition_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_example_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_part_of_speech_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_past_participle_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_past_tense_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_pronunciation_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_sounds_download_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_title_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_validation_type_required
import org.jetbrains.compose.resources.StringResource

class FlashcardWizardValidator {

    companion object {

        fun validateStep(
            step: FlashcardWizardStep,
            state: FlashcardFormState,
        ): Map<FlashcardField, StringResource> {
            return buildMap {
                when (step) {

                    FlashcardWizardStep.BASIC -> {
                        validateRequired(
                            field = FlashcardField.Title,
                            value = state.title,
                            errorMessage =Res.string
                                .screens_home_flashcard_validation_title_required,
                        )

                        validateRequired(
                            field = FlashcardField.Pronunciation,
                            value = state.pronunciation,
                            errorMessage = Res.string
                                .screens_home_flashcard_validation_pronunciation_required,
                        )

                        validateRequired(
                            field = FlashcardField.PastTense,
                            value = state.pastTense,
                            errorMessage = Res.string
                                .screens_home_flashcard_validation_past_tense_required,
                        )

                        validateRequired(
                            field = FlashcardField.PastParticiple,
                            value = state.pastParticiple,
                            errorMessage = Res.string
                                .screens_home_flashcard_validation_past_participle_required,
                        )

                        if (state.pos == null) {
                            put(
                                FlashcardField.PartOfSpeech,
                                Res.string
                                    .screens_home_flashcard_validation_part_of_speech_required,
                            )
                        }

                        if (state.type == null) {
                            put(
                                FlashcardField.Type,
                                Res.string
                                    .screens_home_flashcard_validation_type_required,
                            )
                        }
                    }

                    FlashcardWizardStep.DEFINITION -> {
                        validateRequired(
                            field = FlashcardField.Definition,
                            value = state.definition,
                            errorMessage =  Res.string
                                .screens_home_flashcard_validation_definition_required,
                        )
                    }

                    FlashcardWizardStep.EXAMPLE -> {
                        validateRequired(
                            field = FlashcardField.Example,
                            value = state.example,
                            errorMessage = Res.string
                                .screens_home_flashcard_validation_example_required,
                        )
                    }

                    FlashcardWizardStep.COLLOCATION -> {
                        validateRequired(
                            field = FlashcardField.Collocation,
                            value = state.collocation,
                            errorMessage = Res.string
                                .screens_home_flashcard_validation_collocation_required,
                        )
                    }

                    FlashcardWizardStep.SOUND -> {
                        val allSongsDownloaded = state.songs.all {
                            it.downloadStatus == SoundDownloadStatus.Downloaded
                        }

                        if (!allSongsDownloaded) {
                            put(
                                FlashcardField.Songs, Res.string
                                    .screens_home_flashcard_validation_sounds_download_required,
                            )
                        }
                    }

                    FlashcardWizardStep.PREVIEW -> Unit
                }
            }
        }

        private fun MutableMap<FlashcardField, StringResource>.validateRequired(
            field: FlashcardField,
            value: String?,
            errorMessage: StringResource,
        ) {
            if (value.isNullOrBlank()) {
                put(field, errorMessage)
            }
        }
    }
}