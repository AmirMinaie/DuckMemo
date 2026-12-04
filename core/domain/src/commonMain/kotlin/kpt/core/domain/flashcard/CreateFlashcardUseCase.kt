package kpt.core.domain.flashcard

import kpt.core.data.flashcard.FlashcardRepository
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.FlashcardFormState

class CreateFlashcardUseCase(
    private val flashcardRepository: FlashcardRepository,
) {

    suspend operator fun invoke(
        flashcard: FlashcardFormState,
    ): Long {

        val duplicate: Flashcard? =
            flashcardRepository.existsByTitle(
                flashcard = flashcard,
            )

        if (duplicate != null) {
            throw FlashcardAlreadyExistsException(
                existingId = duplicate.id,
            )
        }

        val flashcardId = flashcardRepository.create(
            flashcard = flashcard,
        )

        flashcard.songs.forEach { song ->
            flashcardRepository.addSong(
                flashcardId = flashcardId,
                song = song,
            )
        }

        return flashcardId
    }
}