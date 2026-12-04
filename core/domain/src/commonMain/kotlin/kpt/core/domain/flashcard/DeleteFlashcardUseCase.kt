package kpt.core.domain.flashcard

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kpt.core.data.flashcard.FlashcardRepository
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.FlashcardQuery

class DeleteFlashcardUseCase (
    private val repository: FlashcardRepository,

) {
    suspend operator fun invoke(
        id: Long
    ): Boolean {
         repository.delete(id = id)

        return true
    }
}
