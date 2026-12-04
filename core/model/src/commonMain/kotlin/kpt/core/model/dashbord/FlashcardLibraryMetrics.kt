package kpt.core.model.dashbord

data class FlashcardLibraryMetrics(
    val totalCards: Int = 0,
    val newCards: Int = 0,
    val learningCards: Int = 0,
    val dueCards: Int = 0,
    val matureCards: Int = 0,
    val addedToday: Int = 0,
    val addedLast7Days: Int = 0,
)