package kpt.core.domain.review

import kpt.core.data.review.ReviewRepository
import kpt.core.model.review.ReviewSession

class GetUnfinishedReviewSessionUseCase(
    private val reviewSessionRepository: ReviewRepository,
) {

    suspend operator fun invoke(): ReviewSession? {
        return reviewSessionRepository.getUnfinishedSession()
    }
}