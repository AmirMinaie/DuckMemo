package kpt.core.data.review

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kpt.core.database.reviewSession.projection.DailyReviewCountProjection
import kpt.core.model.review.ReviewFalshcard
import kpt.core.model.review.ReviewSession

interface ReviewRepository {

    suspend fun getUnfinishedSession(): ReviewSession?
    suspend fun getReviewableFlashcards(): List<Long>
    suspend fun createReviewSession(cardIds: List<Long>): ReviewSession
    suspend fun updateReviewSession(reviewSession: ReviewSession): Boolean
    suspend fun processReviewCard(review: ReviewFalshcard?, session: ReviewSession): ReviewSession

}