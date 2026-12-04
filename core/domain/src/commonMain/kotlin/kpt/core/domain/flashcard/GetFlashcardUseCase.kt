package kpt.core.domain.flashcard

import androidx.paging.PagingData
import kpt.core.data.flashcard.FlashcardRepository
import kotlinx.coroutines.flow.Flow
import kpt.core.model.flashcard.FlashcardQuery
import kpt.core.model.flashcard.Flashcard

class GetFlashcardsUseCase(
    private val repository: FlashcardRepository,
) {
    operator fun invoke(
        query: FlashcardQuery
    ): Flow<PagingData<Flashcard>> {
        return repository.observePaged(query)
    }
}


class GetFlashcardUseCase(
    private val repository: FlashcardRepository,
) {
    suspend operator fun invoke(
        id: Long
    ): Flashcard? {
        return repository.getById(id)
    }
}
