package kpt.core.domain.flashcard

import kpt.core.data.flashcard.FlashcardRepository
import kotlinx.coroutines.CancellationException

class SongViewCountUpdateException(
    val songId: Long,
    cause: Throwable,
) : Exception(
    "Error while incrementing view count for songId=$songId",
    cause,
)

class SongViewCountNotIncrementedException(
    val songId: Long,
) : Exception(
    "Failed to increment view count for songId=$songId",
)

class IncrementSongViewCountUseCase(
    private val flashcardRepository: FlashcardRepository,
) {

    suspend operator fun invoke(songId: Long) {
        val incremented = try {
            flashcardRepository.incrementViewCount(
                songId = songId,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw SongViewCountUpdateException(
                songId = songId,
                cause = e,
            )
        }

        if (!incremented) {
            throw SongViewCountNotIncrementedException(
                songId = songId,
            )
        }
    }
}