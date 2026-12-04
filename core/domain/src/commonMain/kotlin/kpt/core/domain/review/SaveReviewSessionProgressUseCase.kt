package kpt.core.domain.review

import kpt.core.data.review.ReviewRepository
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus

class SaveReviewSessionProgressUseCase(
    private val reviewRepository: ReviewRepository,
) {

    suspend operator fun invoke(
        reviewSession: ReviewSession,
    ): ReviewSession {
        validateSession(reviewSession)

        val saved = reviewRepository.updateReviewSession(
            reviewSession,
        )

        check(saved) {
            "Failed to save review session progress."
        }

        return reviewSession
    }

    private fun validateSession(session: ReviewSession) {
        require(session.id > 0L) {
            "Review session must have a valid ID."
        }

        require(
            session.status == ReviewSessionStatus.IN_PROGRESS ||
                    session.status == ReviewSessionStatus.PAUSED,
        ) {
            "Only an active or paused session can save progress."
        }

        require(session.cardIds.isNotEmpty()) {
            "Cannot save progress for an empty review session."
        }

        require(session.currentCardIndex in session.cardIds.indices) {
            "Current card index is outside the session card list."
        }

        require(session.elapsedSeconds >= 0L) {
            "Elapsed time cannot be negative."
        }

        require(
            session.frontDurationMs >= 0L &&
                    session.backDurationMs >= 0L,
        ) {
            "Card durations cannot be negative."
        }
    }
}