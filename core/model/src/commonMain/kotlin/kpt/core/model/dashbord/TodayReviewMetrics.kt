package kpt.core.model.dashbord

data class TodayReviewMetrics(
    val dueReviews: Int = 0,
    val newCards: Int = 0,
    val completedToday: Int = 0,
    val studyTimeMinutes: Int = 0,
)