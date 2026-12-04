package kpt.core.domain.review

import kpt.core.data.review.ReviewRepository
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.review.ReviewCardSide
import kpt.core.model.review.ReviewFalshcard
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus
import kotlin.math.roundToInt
import kotlin.time.Clock

class ProcessReviewCardUseCase(
    private val reviewRepository: ReviewRepository,
) {

    suspend operator fun invoke(
        reviewFalshcard: ReviewFalshcard,
        currentSession: ReviewSession,
        flashcard: Flashcard,
    ): ReviewSession {
        validateRequest(reviewFalshcard, currentSession)


        val now = reviewFalshcard.createdAtMs ?: Clock.System.now().toEpochMilliseconds()

        val quality = reviewFalshcard.quality

        val reviewToSave = quality?.let {
            createReviewRecord(
                request = reviewFalshcard,
                previousReview = flashcard?.lastReview,
                quality = it,
                nowMs = now,
            )
        }

        val nextCardIndex = currentSession.currentCardIndex + 1
        val isCompleted = nextCardIndex >= currentSession.cardIds.size

        val updatedRatingCounts = if (quality != null) {
            currentSession.ratingCounts + (quality to ((currentSession.ratingCounts[quality]
                ?: 0) + 1))
        } else {
            currentSession.ratingCounts
        }

        val updatedSession = currentSession.copy(
            currentCardIndex = nextCardIndex,
            status = if (isCompleted) {
                ReviewSessionStatus.COMPLETED
            } else {
                ReviewSessionStatus.IN_PROGRESS
            },
            cardSide = ReviewCardSide.FRONT,
            reviewedCount = currentSession.reviewedCount + if (quality != null) 1 else 0,
            skippedCount = currentSession.skippedCount + if (quality == null) 1 else 0,
            ratingCounts = updatedRatingCounts,

            frontStartedAtMs = null,
            frontDurationMs = 0L,
            backStartedAtMs = null,
            backDurationMs = 0L,
        )

        return reviewRepository.processReviewCard(
            review = reviewToSave,
            session = updatedSession,
        )
    }

    private fun validateRequest(
        review: ReviewFalshcard,
        session: ReviewSession,
    ) {
        require(review.sessionId == session.id) {
            "Review session ID does not match."
        }

        require(session.status == ReviewSessionStatus.IN_PROGRESS) {
            "Only an in-progress session can process a card."
        }

        val currentCardId = session.cardIds.getOrNull(
            session.currentCardIndex,
        )

        require(currentCardId != null) {
            "The session has no current card."
        }

        require(currentCardId == review.flshcardId) {
            "The submitted flashcard is not the current card."
        }

        require(review.quality == null || review.quality in 0..5) {
            "Review quality must be between 0 and 5."
        }

        if (review.quality != null) {
            require(session.cardSide == ReviewCardSide.BACK) {
                "The answer must be shown before rating a card."
            }
        }

        require(session.cardIds.isNotEmpty()) {
            "Cannot process a card in an empty session."
        }

        require(
            (review.thinkingTime ?: 0) >= 0 && (review.answerTime ?: 0) >= 0,
        ) {
            "Review durations cannot be negative."
        }
    }

    private fun createReviewRecord(
        request: ReviewFalshcard,
        previousReview: ReviewFalshcard?,
        quality: Int,
        nowMs: Long,
    ): ReviewFalshcard {
        val previousEaseFactor = previousReview?.easeFactor ?: INITIAL_EASE_FACTOR

        val previousInterval = previousReview?.interval ?: 0

        val previousRepetitions = previousReview?.repetitions ?: 0

        val easeFactor = calculateEaseFactor(
            previousEaseFactor = previousEaseFactor,
            quality = quality,
        )

        val repetitions: Int
        val interval: Int

        if (quality < MIN_SUCCESS_QUALITY) {
            repetitions = 0
            interval = 1
        } else {
            repetitions = previousRepetitions + 1

            interval = when (repetitions) {
                1 -> 1
                2 -> 6
                else -> (previousInterval * easeFactor).roundToInt().coerceAtLeast(1)
            }
        }

        val totalTime = ((request.thinkingTime ?: 0).toLong() + (request.answerTime
            ?: 0).toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

        val nextReviewDate = nowMs + interval.toLong() * MILLIS_PER_DAY

        return request.copy(
            id = null,
            quality = quality,
            easeFactor = easeFactor,
            interval = interval,
            repetitions = repetitions,
            reviewDate = nextReviewDate,
            totalTime = totalTime,
            createdAtMs = nowMs,
        )
    }

    private companion object {
        const val INITIAL_EASE_FACTOR = 2.5
        const val MIN_EASE_FACTOR = 1.3
        const val MAX_EASE_FACTOR = 5.0
        const val MIN_SUCCESS_QUALITY = 3

        const val MILLIS_PER_DAY = 86_400_000L
    }

    private fun calculateEaseFactor(
        previousEaseFactor: Double,
        quality: Int,
    ): Double {
        val difference = 5 - quality

        val adjustment = 0.1 - difference * (0.08 + difference * 0.02)

        return (previousEaseFactor + adjustment).coerceIn(MIN_EASE_FACTOR, MAX_EASE_FACTOR)
    }
}