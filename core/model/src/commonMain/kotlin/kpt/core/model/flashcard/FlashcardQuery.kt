package kpt.core.model.flashcard

data class FlashcardQuery(
    val searchText: String = "",
    val searchAllFields: Boolean = false,
    val filter: FlashcardFilter = FlashcardFilter.All,
)

enum class FlashcardFilter {
    All,
    Words,
    Grammar,
    Due,
    AddedToday,
    Tomorrow,
}