package kpt.core.model.review

data class ReviewSessionPreparation(
    val cards: List<Long>,
    val estimatedDurationMs: Long,
){
    val count: Int
        get() = cards.size
}