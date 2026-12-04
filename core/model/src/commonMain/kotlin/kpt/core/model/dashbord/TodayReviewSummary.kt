package kpt.core.model.dashbord

data class TodayReviewSummary(
    val dueReviews: Int,
    val newCards: Int,
    val completedToday: Int,
    val studyTimeMinutes: Int,
    val dailyGoalMinutes: Int,
    val dailyGoalCard: Int,
)