package kpt.core.database.reviewSession.projection

data class DailyReviewCountProjection(
    val day: String,
    val count: Int,
)