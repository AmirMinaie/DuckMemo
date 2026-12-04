package kpt.core.model.flashcard
import kotlinx.serialization.Serializable

@Serializable
data class SoundInput(
    val title: String,
    val url: String,
)