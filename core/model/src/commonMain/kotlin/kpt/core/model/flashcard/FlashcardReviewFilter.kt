package kpt.core.model.flashcard

import kotlinx.datetime.LocalDate

sealed interface FlashcardReviewFilter {

    /**
     * All flashcards.
     */
    data object All : FlashcardReviewFilter

    /**
     * Flashcards that are due today or earlier.
     *
     * Includes overdue cards.
     */
    data object Due : FlashcardReviewFilter

    /**
     * Flashcards whose review date has already passed.
     */
    data object Overdue : FlashcardReviewFilter

    /**
     * Flashcards scheduled for exactly the given date.
     *
     * Example:
     * DueOn(LocalDate(2026, 9, 19))
     */
    data class DueOn(
        val date: LocalDate,
    ) : FlashcardReviewFilter

    /**
     * Flashcards that have never been reviewed.
     */
    data object New : FlashcardReviewFilter

    /**
     * Flashcards reviewed on exactly the given date.
     */
    data class ReviewedOn(
        val date: LocalDate,
    ) : FlashcardReviewFilter
}