package kpt.core.model.dashbord

data class FlashcardLibrarySummary(
    val totalCards: Int,
    val newCards: Int,
    val learningCards: Int,
    val dueCards: Int,
    val matureCards: Int,
    val addedToday: Int,
    val addedLast7Days: Int,
)