package kpt.core.model.review

data class ReviewFalshcard(
    val id: Long? = 0,
    val quality: Int?,
    val flshcardId: Long,
    val sessionId: Long?,
    val easeFactor: Double? = null,
    val interval: Int? = null,
    val repetitions: Int? = null,
    val reviewDate: Long? = null,
    val thinkingTime: Int? = null,
    val answerTime: Int? = null,
    val totalTime: Int? = null,
    val createdAtMs: Long? = null,
)