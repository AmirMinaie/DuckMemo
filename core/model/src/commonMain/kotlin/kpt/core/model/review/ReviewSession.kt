package kpt.core.model.review

data class ReviewSession(
    val id: Long,
    val cardIds: List<Long>,
    val currentCardIndex: Int = 0,
    val status: ReviewSessionStatus = ReviewSessionStatus.IN_PROGRESS,
    val cardSide: ReviewCardSide = ReviewCardSide.FRONT,
    val reviewedCount: Int = 0,
    val skippedCount: Int = 0,
    val elapsedSeconds: Long = 0,
    val ratingCounts: Map<Int, Int> = emptyMap(),
    val frontStartedAtMs: Long? = null,
    val frontDurationMs: Long = 0,
    val backStartedAtMs: Long? = null,
    val backDurationMs: Long = 0,
)

