package kpt.core.data.review.impl

import androidx.room3.RoomDatabase
import androidx.room3.withWriteTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kpt.core.base.database.invalidation.daoFlow
import kpt.core.data.review.ReviewRepository
import kpt.core.database.flashcard.dao.ReviewFlashcardDao
import kpt.core.database.review.dao.ReviewSessionDao
import kpt.core.database.reviewSession.projection.DailyReviewCountProjection
import kpt.core.model.review.ReviewCardSide
import kpt.core.model.review.ReviewFalshcard
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus
import kotlin.time.Clock

class ReviewRepositoryImpl(
    private val reviewFlashcardDao: ReviewFlashcardDao,
    private val reviewSessionDao: ReviewSessionDao,
) : ReviewRepository {

    override suspend fun getUnfinishedSession(): ReviewSession? {
        return reviewSessionDao.getUnfinishedSession()?.toModel()
    }

    override suspend fun getReviewableFlashcards(): List<Long> {
        val nowMs = Clock.System.now().toEpochMilliseconds()

        return reviewFlashcardDao.getReviewableFlashcardIds(nowMs)
    }

    override suspend fun createReviewSession(
        cardIds: List<Long>,
    ): ReviewSession {
        require(cardIds.all { it > 0L }) {
            "All flashcard IDs must be valid."
        }

        require(cardIds.distinct().size == cardIds.size) {
            "A review session cannot contain duplicate cards."
        }

        check(reviewSessionDao.getUnfinishedSession() == null) {
            "An unfinished review session already exists."
        }

        val nowMs = Clock.System.now().toEpochMilliseconds()

        val session = ReviewSession(
            id = 0L,
            cardIds = cardIds,
            currentCardIndex = 0,
            status = if (cardIds.isEmpty()) {
                ReviewSessionStatus.EMPTY
            } else {
                ReviewSessionStatus.READY
            },
            cardSide = ReviewCardSide.FRONT,
            reviewedCount = 0,
            skippedCount = 0,
            elapsedSeconds = 0L,
            ratingCounts = emptyMap(),
            frontStartedAtMs = null,
            frontDurationMs = 0L,
            backStartedAtMs = null,
            backDurationMs = 0L,
        )

        val id = reviewSessionDao.insert(
            session.toEntity(nowMs),
        )

        return session.copy(id = id)

    }

    override suspend fun updateReviewSession(
        reviewSession: ReviewSession,
    ): Boolean {
        if (reviewSession.id <= 0L) {
            return false
        }

        val updatedRows = reviewSessionDao.update(
            reviewSession.toEntity(
                updatedAtMs = Clock.System.now().toEpochMilliseconds(),
            ),
        )

        return updatedRows > 0
    }

    override suspend fun processReviewCard(
        review: ReviewFalshcard?,
        session: ReviewSession,
    ): ReviewSession {
        require(session.id > 0L) {
            "Review session must have a valid ID."
        }

        require(session.cardIds.isNotEmpty()) {
            "Cannot process a card in an empty session."
        }

        require(
            session.currentCardIndex in 1..session.cardIds.size,
        ) {
            "The updated card index is invalid."
        }

        val processedCardId = session.cardIds[
            session.currentCardIndex - 1,
        ]

        if (review != null) {
            require(review.sessionId == session.id) {
                "Review session ID does not match."
            }

            require(review.flshcardId == processedCardId) {
                "The submitted flashcard does not match the processed card."
            }

            require(review.quality in 0..5) {
                "Review quality must be between 0 and 5."
            }
        }


        if (review != null) {
            reviewFlashcardDao.insert(
                review.toReviewFlashcardEntity(),
            )
        }

        val updatedRows = reviewSessionDao.update(
            session.toEntity(
                updatedAtMs = Clock.System.now().toEpochMilliseconds(),
            ),
        )

        check(updatedRows > 0) {
            "Failed to save review session progress."
        }

        return session

    }

}