package kpt.core.data.file

import kpt.core.model.flashcard.FlashcardFormState

interface FileRepository {

    suspend fun getData(id: Long, ): ByteArray

    suspend fun create(content: ByteArray ): Long

    suspend fun delete(id: Long): Boolean
}