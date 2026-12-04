package kpt.core.database.flashcard.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Query
import androidx.room3.RawQuery
import androidx.room3.RoomRawQuery
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import kpt.core.database.base.dao.BaseDao
import kpt.core.database.flashcard.entity.FlashcardEntity
import kpt.core.database.flashcard.entity.ReviewFlashcardEntity

import kotlinx.coroutines.flow.Flow
import kpt.core.database.flashcard.entity.FlashcardWithRelations
import kpt.core.model.dashbord.FlashcardLibraryMetrics
import kpt.core.model.dashbord.TodayReviewMetrics

@Dao
@DaoReturnTypeConverters(
    PagingSourceDaoReturnTypeConverter::class,
)
interface FlashcardDao : BaseDao<FlashcardEntity> {

    // ---------------------------------------------------------
    // Read - single flashcard
    // ---------------------------------------------------------

    @RawQuery(
        observedEntities = [
            FlashcardEntity::class,
        ],
    )
    suspend fun getById(query: RoomRawQuery): FlashcardWithRelations?

    @Query(
        """
        SELECT *
        FROM flashcard
        WHERE id = :cardId
        LIMIT 1
        """,
    )
    fun observeById(cardId: Long, ): Flow<FlashcardEntity?>


    // ---------------------------------------------------------
    // Read - paged flashcards
    // ---------------------------------------------------------

    @RawQuery(
        observedEntities = [
            FlashcardEntity::class,
        ],
    )
    fun pagingDetails(
        query: RoomRawQuery,
    ): PagingSource<Int, FlashcardWithRelations>

    // ---------------------------------------------------------
    // Count
    // ---------------------------------------------------------

    @Query(
        """
        SELECT COUNT(*)
        FROM flashcard
        """,
    )
    suspend fun count(): Int

    @Query(
        """
        SELECT COUNT(*)
        FROM flashcard
        WHERE
            title LIKE '%' || :searchText || '%'
            OR definition LIKE '%' || :searchText || '%'
            OR example LIKE '%' || :searchText || '%'
            OR collocation LIKE '%' || :searchText || '%'
        """,
    )
    suspend fun countSearch(searchText: String, ): Int

    // ---------------------------------------------------------
    // Validation
    // ---------------------------------------------------------

    @RawQuery(
        observedEntities = [
            FlashcardEntity::class,
        ],
    )
    suspend fun existsByTitle(query: RoomRawQuery): FlashcardWithRelations?

    // ---------------------------------------------------------
    // Delete
    // ---------------------------------------------------------

    @Query(
        """
        DELETE FROM flashcard
        WHERE id = :cardId
        """,
    )
    suspend fun deleteById(cardId: Long, ): Int

    @Query(
        """
    SELECT *
    FROM reviewFlashcard
    WHERE flashcard_id = :flashcardId
    ORDER BY id DESC
    LIMIT 1
    """
    )
    suspend fun getLastReview(
        flashcardId: Long,
    ): ReviewFlashcardEntity?


    @Query(
        """
    WITH latest_review AS (
        SELECT
            r.flashcard_id,
            r.quality,
            r.interval,
            r.repetitions,
            r.review_date
        FROM reviewFlashcard AS r
        INNER JOIN (
            SELECT
                flashcard_id,
                MAX(id) AS latest_id
            FROM reviewFlashcard
            GROUP BY flashcard_id
        ) AS latest
            ON latest.latest_id = r.id
    )
    SELECT
        COALESCE(
            SUM(
                CASE
                    WHEN lr.flashcard_id IS NOT NULL
                     AND lr.quality IS NOT NULL
                     AND lr.review_date < :tomorrowStartMs
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS dueReviews,

        COALESCE(
            SUM(
                CASE
                    WHEN lr.flashcard_id IS NULL
                      OR lr.quality IS NULL
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS newCards,

        (
            SELECT COUNT(*)
            FROM reviewFlashcard AS r
            WHERE r.quality IS NOT NULL
              AND r.createdAtMs >= :todayStartMs
              AND r.createdAtMs < :tomorrowStartMs
        ) AS completedToday,

        CAST(
            COALESCE(
                (
                    SELECT SUM(COALESCE(r.total_time, 0))
                    FROM reviewFlashcard AS r
                    WHERE r.quality IS NOT NULL
                      AND r.createdAtMs >= :todayStartMs
                      AND r.createdAtMs < :tomorrowStartMs
                ),
                0
            ) / 60000
            AS INTEGER
        ) AS studyTimeMinutes

    FROM flashcard AS f
    LEFT JOIN latest_review AS lr
        ON lr.flashcard_id = f.id
    """
    )
    fun observeTodayReviewMetrics(
        todayStartMs: Long,
        tomorrowStartMs: Long,
    ): Flow<TodayReviewMetrics>


    @Query(
        """
    WITH latest_review AS (
        SELECT
            r.flashcard_id,
            r.quality,
            COALESCE(r.interval, 0) AS review_interval,
            COALESCE(r.repetitions, 0) AS review_repetitions
        FROM reviewFlashcard AS r
        INNER JOIN (
            SELECT
                flashcard_id,
                MAX(id) AS latest_id
            FROM reviewFlashcard
            GROUP BY flashcard_id
        ) AS latest
            ON latest.latest_id = r.id
    )
    SELECT
        COUNT(f.id) AS totalCards,

        COALESCE(
            SUM(
                CASE
                    WHEN lr.flashcard_id IS NULL
                      OR lr.quality IS NULL
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS newCards,

        COALESCE(
            SUM(
                CASE
                    WHEN lr.quality IS NOT NULL
                     AND lr.review_repetitions < :reviewThreshold
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS learningCards,

        COALESCE(
            SUM(
                CASE
                    WHEN lr.quality IS NOT NULL
                     AND lr.review_repetitions >= :reviewThreshold
                     AND lr.review_interval < :matureIntervalDays
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS dueCards,

        COALESCE(
            SUM(
                CASE
                    WHEN lr.quality IS NOT NULL
                     AND lr.review_repetitions >= :reviewThreshold
                     AND lr.review_interval >= :matureIntervalDays
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS matureCards,

        COALESCE(
            SUM(
                CASE
                    WHEN f.createdAtMs >= :todayStartMs
                     AND f.createdAtMs < :tomorrowStartMs
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS addedToday,

        COALESCE(
            SUM(
                CASE
                    WHEN f.createdAtMs >= :weekStartMs
                     AND f.createdAtMs < :tomorrowStartMs
                    THEN 1
                    ELSE 0
                END
            ),
            0
        ) AS addedLast7Days

    FROM flashcard AS f
    LEFT JOIN latest_review AS lr
        ON lr.flashcard_id = f.id
    """
    )
    fun observeFlashcardLibraryMetrics(
        todayStartMs: Long,
        tomorrowStartMs: Long,
        weekStartMs: Long,
        reviewThreshold: Int,
        matureIntervalDays: Int,
    ): Flow<FlashcardLibraryMetrics>

}