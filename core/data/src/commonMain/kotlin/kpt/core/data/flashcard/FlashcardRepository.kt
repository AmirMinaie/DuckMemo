package kpt.core.data.flashcard

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kpt.core.model.flashcard.FlashcardQuery
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.Flashcard

interface FlashcardRepository {

    // ---------------------------------------------------------
    // Read - single flashcard
    // ---------------------------------------------------------
    suspend fun existsByTitle(flashcard: FlashcardFormState): Flashcard?
    suspend fun getById(id: Long): Flashcard?

    // ---------------------------------------------------------
    // Read - paged flashcards
    // ---------------------------------------------------------
    fun observePaged(query: FlashcardQuery = FlashcardQuery()): Flow<PagingData<Flashcard>>

    suspend fun count(query: FlashcardQuery = FlashcardQuery()): Int
    // ---------------------------------------------------------
    // Flashcard CRUD
    // ---------------------------------------------------------

    suspend fun create(flashcard: FlashcardFormState): Long

    suspend fun delete(id: Long): Boolean

    // ---------------------------------------------------------
    // Files
    // ---------------------------------------------------------

    suspend fun getFileByCardId(flashcardId: Long): List<Flashcard.Song>?

    suspend fun update(flashcard: FlashcardFormState): Int

    suspend fun addSong(flashcardId: Long, song: FlashcardFormState.Song)

    suspend fun removeSong(song: Flashcard.Song): Boolean

    suspend fun incrementViewCount(songId: Long): Boolean
}