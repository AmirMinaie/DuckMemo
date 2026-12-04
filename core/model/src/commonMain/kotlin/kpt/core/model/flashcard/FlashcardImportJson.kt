package kpt.core.model.flashcard

import kotlinx.serialization.Serializable

@Serializable
data class FlashcardImportJson(
    val title: String = "",
    val definition: String = "",
    val example: String = "",
    val collocation: String = "",
    val pastParticiple: String = "",
    val pastTense: String = "",
    val pronunciation: String = "",
    val partOfSpeech: String? = null,
    val type: String? = null,
    val sounds: List<FlashcardSoundImportJson> = emptyList(),
)

@Serializable
data class FlashcardSoundImportJson(
    val url: String,
    val title: String? = null,
)