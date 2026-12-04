package kpt.core.domain.review

import kpt.core.data.review.ReviewRepository
import kpt.core.model.review.ReviewSession

class CreateReviewSessionUseCase(
    private val reviewSessionRepository: ReviewRepository,
) {

    suspend operator fun invoke(
        cardIds: List<Long>,
    ): ReviewSession {
        require(cardIds.isNotEmpty()) {
            "Cannot create a review session without cards."
        }

        require(cardIds.all { it > 0L }) {
            "All flashcard IDs must be valid."
        }

        require(cardIds.distinct().size == cardIds.size) {
            "A review session cannot contain duplicate cards."
        }

        return reviewSessionRepository.createReviewSession(cardIds)
    }
}