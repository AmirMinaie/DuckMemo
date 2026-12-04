package kpt.core.domain.review

import kpt.core.data.review.ReviewRepository
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus

class FinishReviewSessionUseCase(
    private val reviewRepository: ReviewRepository,
) {
    suspend operator fun invoke(
        endSession: ReviewSession,
    ): ReviewSession {
        require(endSession.id > 0L) {
            "Review session must have a valid ID."
        }
        require(
            endSession.status == ReviewSessionStatus.ENDED_EARLY,
        ) {
            "Session must be marked as ended early."
        }

        val saved = reviewRepository.updateReviewSession(endSession)

        check(saved) {
            "Failed to save the finished review session."
        }

        return endSession
    }
}