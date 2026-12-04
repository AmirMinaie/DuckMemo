package kpt.core.database.flashcard.dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import kpt.core.database.base.dao.BaseDao
import kpt.core.database.flashcard.entity.ReviewFlashcardEntity
import kpt.core.database.reviewSession.projection.DailyReviewCountProjection

@Dao
interface ReviewFlashcardDao : BaseDao<ReviewFlashcardEntity> {

    @Query(
        """
        SELECT *
        FROM reviewFlashcard
        WHERE flashcard_id = :flashcardId
        ORDER BY id DESC
        LIMIT 1
        """,
    )
    suspend fun getLastReview(
        flashcardId: Long,
    ): ReviewFlashcardEntity?

    @Query(
        """
        SELECT f.id
        FROM flashcard AS f
        LEFT JOIN reviewFlashcard AS r
            ON r.id = (
                SELECT MAX(r2.id)
                FROM reviewFlashcard AS r2
                WHERE r2.flashcard_id = f.id
            )
        WHERE
            r.id IS NULL
            OR r.review_date IS NULL
            OR r.review_date <= :nowMs
        ORDER BY RANDOM()
        """,
    )
    suspend fun getReviewableFlashcardIds(
        nowMs: Long,
    ): List<Long>


    @Query(
        """
    SELECT
        date(createdAtMs / 1000, 'unixepoch', 'localtime') AS day,
        COUNT(*) AS count
    FROM reviewflashcard
    WHERE createdAtMs >= :fromDateMs
      AND createdAtMs < :toDateExclusiveMs
    GROUP BY date(createdAtMs / 1000, 'unixepoch', 'localtime')
    ORDER BY day ASC
    """,
    )
    fun observeDailyReviewCounts(
        fromDateMs: Long,
        toDateExclusiveMs: Long,
    ): Flow<List<DailyReviewCountProjection>>
}