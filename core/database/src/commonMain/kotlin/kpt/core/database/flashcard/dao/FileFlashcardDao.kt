package kpt.core.database.flashcard.dao

import androidx.room3.Dao
import androidx.room3.Query
import kpt.core.database.flashcard.entity.FileFlashcardEntity
import kotlinx.coroutines.flow.Flow
import kpt.core.database.base.dao.BaseDao

@Dao
interface FileFlashcardDao: BaseDao<FileFlashcardEntity> {

    @Query("""
        SELECT *
        FROM fileFlashcard
        WHERE id = :fileId
        LIMIT 1
    """)
    suspend fun getById(fileId: Long): FileFlashcardEntity?

    @Query("""
        SELECT *
        FROM fileFlashcard
        WHERE id = :fileId
        LIMIT 1
    """)
    fun observeById(fileId: Long): Flow<FileFlashcardEntity?>

    @Query("""
        SELECT *
        FROM fileFlashcard
        WHERE flashcard_id = :flashcardId
        ORDER BY id ASC
    """)
    suspend fun getByFlashcardId(
        flashcardId: Long,
    ): List<FileFlashcardEntity>

    @Query("""
        SELECT *
        FROM fileFlashcard
        WHERE flashcard_id = :flashcardId
        ORDER BY id ASC
    """)
    fun observeByFlashcardId(
        flashcardId: Long,
    ): Flow<List<FileFlashcardEntity>>

    @Query("""
        DELETE FROM fileFlashcard
        WHERE id = :fileId
    """)
    suspend fun deleteById(fileId: Long):Int

    @Query("""
        DELETE FROM fileFlashcard
        WHERE flashcard_id = :flashcardId
    """)
    suspend fun deleteByFlashcardId(flashcardId: Long): Int

    @Query("""
        UPDATE fileFlashcard
        SET view_count = view_count + 1
        WHERE id = :fileId
    """)
    suspend fun incrementViewCount(fileId: Long): Int

    @Query("""
        SELECT view_count
        FROM fileFlashcard
        WHERE id = :fileId
        LIMIT 1
    """)
    suspend fun getViewCount(fileId: Long): Int?

    @Query("""
        SELECT COUNT(*)
        FROM fileFlashcard
        WHERE flashcard_id = :flashcardId
    """)
    suspend fun countByFlashcardId(flashcardId: Long): Int
}