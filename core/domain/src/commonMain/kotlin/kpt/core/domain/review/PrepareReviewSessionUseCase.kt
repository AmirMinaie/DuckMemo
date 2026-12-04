package kpt.core.domain.review

import kpt.core.data.review.ReviewRepository
import kpt.core.model.review.ReviewSessionPreparation

class PrepareReviewSessionUseCase(
    private val reviewRepository: ReviewRepository,
) {
    suspend operator fun invoke(): ReviewSessionPreparation {
        val cards = reviewRepository.getReviewableFlashcards()
        return ReviewSessionPreparation(
            cards = cards,
            estimatedDurationMs = cards.size * 15_000L,
        )
    }
}