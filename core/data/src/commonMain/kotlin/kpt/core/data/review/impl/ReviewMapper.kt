package kpt.core.data.review.impl

import kpt.core.database.flashcard.entity.ReviewFlashcardEntity
import kpt.core.database.review.entity.ReviewSessionEntity
import kpt.core.model.review.ReviewCardSide
import kpt.core.model.review.ReviewFalshcard
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus


internal fun ReviewFalshcard.toEntity(): ReviewFlashcardEntity =
    ReviewFlashcardEntity(
        quality = quality,
        flashcardId = flshcardId,
        sessionId = sessionId,
        easeFactor = easeFactor,
        interval = interval,
        repetitions = repetitions,
        reviewDate = id?.takeIf { it > 0L } ?: 0L,
        thinkingTime = thinkingTime,
        answerTime = answerTime,
        totalTime = totalTime,
    )

internal fun ReviewFlashcardEntity.toModel(): ReviewFalshcard =
    ReviewFalshcard(
        id = id,
        quality = quality,
        flshcardId = flashcardId,
        sessionId = sessionId,
        easeFactor = easeFactor,
        interval = interval,
        repetitions = repetitions,
        reviewDate = reviewDate,
        thinkingTime = thinkingTime,
        answerTime = answerTime,
        totalTime = totalTime,
        createdAtMs = createdAtMs,
    )

internal fun String.toLongList(): List<Long> =
    if (isBlank()) {
        emptyList()
    } else {
        split(",").map(String::toLong)
    }

internal fun String.toRatingCounts(): Map<Int, Int> =
    if (isBlank()) {
        emptyMap()
    } else {
        split(",").mapNotNull { entry ->
            val parts = entry.split(":", limit = 2)
            if (parts.size != 2) return@mapNotNull null

            val rating = parts[0].toIntOrNull()
            val count = parts[1].toIntOrNull()

            if (rating != null && count != null) {
                rating to count
            } else {
                null
            }
        }.toMap()
    }


internal fun ReviewSession.toEntity(
    updatedAtMs: Long,
) = ReviewSessionEntity(
    id = id,
    cardIds = cardIds.joinToString(","),
    currentCardIndex = currentCardIndex,
    status = status.name,
    cardSide = cardSide.name,
    reviewedCount = reviewedCount,
    skippedCount = skippedCount,
    elapsedSeconds = elapsedSeconds,
    ratingCounts = ratingCounts.entries
        .sortedBy { it.key }
        .joinToString(",") { "${it.key}:${it.value}" },
    frontStartedAtMs = frontStartedAtMs,
    frontDurationMs = frontDurationMs,
    backStartedAtMs = backStartedAtMs,
    backDurationMs = backDurationMs,
    updatedAtMs = updatedAtMs,
)

internal fun ReviewSessionEntity.toModel() = ReviewSession(
    id = id,
    cardIds = cardIds
        .split(",")
        .mapNotNull { it.toLongOrNull() },
    currentCardIndex = currentCardIndex,
    status = ReviewSessionStatus.valueOf(status),
    cardSide = ReviewCardSide.valueOf(cardSide),
    reviewedCount = reviewedCount,
    skippedCount = skippedCount,
    elapsedSeconds = elapsedSeconds,
    ratingCounts = ratingCounts
        .split(",")
        .mapNotNull { entry ->
            val parts = entry.split(":", limit = 2)
            if (parts.size != 2) {
                return@mapNotNull null
            }

            val key = parts[0].toIntOrNull()
            val value = parts[1].toIntOrNull()

            if (key != null && value != null) {
                key to value
            } else {
                null
            }
        }
        .toMap(),
    frontStartedAtMs = frontStartedAtMs,
    frontDurationMs = frontDurationMs,
    backStartedAtMs = backStartedAtMs,
    backDurationMs = backDurationMs,
)


internal fun ReviewFalshcard.toReviewFlashcardEntity(): ReviewFlashcardEntity =
    ReviewFlashcardEntity(
        flashcardId = flshcardId,
        sessionId = sessionId,
        quality = quality,
        easeFactor = easeFactor,
        interval = interval,
        repetitions = repetitions,
        reviewDate = reviewDate!!,
        thinkingTime = thinkingTime,
        answerTime = answerTime,
        totalTime = totalTime,
    )