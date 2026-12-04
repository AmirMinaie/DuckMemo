package kpt.core.data.flashcard.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kpt.core.data.flashcard.FlashcardRepository
import kpt.core.database.flashcard.dao.FileFlashcardDao
import kpt.core.database.flashcard.dao.FlashcardDao
import kpt.core.model.flashcard.FlashcardQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kpt.core.data.file.FileRepository
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.data.flashcard.FlashcardQueryBuilder
import kpt.core.database.flashcard.entity.FileFlashcardEntity
import kpt.core.database.flashcard.entity.FlashcardWithRelations
import kpt.core.model.flashcard.Flashcard


class FlashcardRepositoryImpl(
    private val flashcardDao: FlashcardDao,
    private val fileFlashcardDao: FileFlashcardDao,
    private val queryBuilder: FlashcardQueryBuilder,
    private val fileRepository: FileRepository,
) : FlashcardRepository {

    // ---------------------------------------------------------
    // Read - single flashcard
    // ---------------------------------------------------------
    override suspend fun existsByTitle(flashcard: FlashcardFormState): Flashcard? {
        return flashcardDao.existsByTitle(
            queryBuilder.buildBySearchText(flashcard),
        )?.toDomain()
    }

    override suspend fun getById(id: Long): Flashcard? {
        val flashcard = flashcardDao.getById(
            queryBuilder.buildById(id),
        ) ?: return null

        val songs = getFileByCardId(id)

        val lastReview = flashcardDao.getLastReview(id)

        return flashcard.toDomain(
            lastReview = lastReview?.toDomain(),
            songs = songs,
        )
    }

    // ---------------------------------------------------------
    // Read - paged flashcards
    // ---------------------------------------------------------

    override fun observePaged(
        query: FlashcardQuery,
    ): Flow<PagingData<Flashcard>> {

        return Pager<Int, FlashcardWithRelations>(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                initialLoadSize = PAGE_SIZE,
                prefetchDistance = PREFETCH_DISTANCE,
                enablePlaceholders = false,
                maxSize = MAX_SIZE,
            ),
            pagingSourceFactory = {
                flashcardDao.pagingDetails(
                    queryBuilder.build(query),
                )
            },
        ).flow.map { pagingData ->
            pagingData.map { entry ->
                val lastReview = flashcardDao.getLastReview(entry.flashcard.id)
                entry.toDomain(
                    lastReview = lastReview?.toDomain()
                )
            }
        }
    }

    override suspend fun count(
        query: FlashcardQuery,
    ): Int = if (query.searchText.isBlank()) {
        flashcardDao.count()
    } else {
        flashcardDao.countSearch(
            query.searchText.trim(),
        )
    }

    // ---------------------------------------------------------
    // Flashcard CRUD
    // ---------------------------------------------------------

    override suspend fun create(
        flashcard: FlashcardFormState,
    ): Long = flashcardDao.insert(
        flashcard.toEntity(),
    )

    override suspend fun delete(
        id: Long,
    ): Boolean = flashcardDao.deleteById(id) > 0

    // ---------------------------------------------------------
    // Files
    // ---------------------------------------------------------

    override suspend fun getFileByCardId(
        flashcardId: Long,
    ): List<Flashcard.Song> {
        val entities: List<FileFlashcardEntity> = fileFlashcardDao.getByFlashcardId(flashcardId)

        return entities.map { entity ->
            entity.toDomain()
        }
    }

    override suspend fun update(flashcard: FlashcardFormState): Int {
        return flashcardDao.update(flashcard.toEntity())
    }

    override suspend fun addSong(
        flashcardId: Long,
        song: FlashcardFormState.Song,
    ) {
        fileFlashcardDao.insert(song.toEntity(flashcardId))
    }

    override suspend fun removeSong(
        song: Flashcard.Song,
    ): Boolean {


        val fileDeleted = fileRepository.delete(song.fileId)
        val relationDeleted = fileFlashcardDao.deleteById(song.id) > 0

        return relationDeleted && fileDeleted
    }

    override suspend fun incrementViewCount(songId: Long): Boolean {
        return fileFlashcardDao.incrementViewCount(fileId= songId) >0
    }


    private companion object {
        const val PAGE_SIZE = 30
        const val PREFETCH_DISTANCE = 10
        const val MAX_SIZE = 150
    }
}
