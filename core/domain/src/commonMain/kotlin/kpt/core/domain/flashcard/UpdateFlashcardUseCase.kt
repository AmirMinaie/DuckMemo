package kpt.core.domain.flashcard

import kpt.core.data.flashcard.FlashcardRepository
import kpt.core.model.flashcard.FlashcardFormState

class UpdateFlashcardUseCase(
    private val flashcardRepository: FlashcardRepository,
) {

    suspend operator fun invoke(
        flashcard: FlashcardFormState,
    ): Long {

        val flashcardId = requireNotNull(flashcard.id) {
            "Flashcard id is required for update."
        }

        val duplicate = flashcardRepository.existsByTitle(
            flashcard = flashcard,)

        if (duplicate != null) {
            throw FlashcardAlreadyExistsException(
                existingId = duplicate.id,
            )
        }

        val existingSongs =
            flashcardRepository.getFileByCardId(
                flashcardId = flashcardId,
            )

        val addedSongs = flashcard.songs.filter { song ->
            song.id == null
        }

        val currentSongIds = flashcard.songs
            .mapNotNull { it.id }
            .toSet()

        val removedSongs = existingSongs
            ?.filter { song ->
                song.id !in currentSongIds
            }


        flashcardRepository.update(flashcard = flashcard,)

        addedSongs.forEach { song ->
            flashcardRepository.addSong(
                flashcardId = flashcardId,
                song = song,
            )
        }

        removedSongs?.forEach { song ->
            flashcardRepository.removeSong(
                song = song
            )
        }

        return flashcardId
    }
}