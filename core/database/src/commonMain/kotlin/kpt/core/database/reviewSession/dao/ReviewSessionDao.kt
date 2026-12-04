package kpt.core.database.review.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.datetime.LocalDate
import kpt.core.database.review.entity.ReviewSessionEntity
import kpt.core.database.reviewSession.projection.DailyReviewCountProjection
import kotlinx.coroutines.flow.Flow


@Dao
interface ReviewSessionDao {

    @Query(
        """
        SELECT *
        FROM review_session
        WHERE status IN ('READY', 'IN_PROGRESS', 'PAUSED')
        ORDER BY updated_at_ms DESC
        LIMIT 1
        """,
    )
    suspend fun getUnfinishedSession(): ReviewSessionEntity?

    @Insert
    suspend fun insert(
        session: ReviewSessionEntity,
    ): Long

    @Update
    suspend fun update(
        session: ReviewSessionEntity,
    ): Int

}