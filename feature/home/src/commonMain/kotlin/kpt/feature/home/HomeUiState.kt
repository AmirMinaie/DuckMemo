package kpt.feature.home

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kpt.core.base.store.screen.ScreenState
import kpt.feature.home.ui.FlashcardLibraryUiState
import kpt.feature.home.ui.TodayReviewUiState
import kotlin.time.Clock

internal data class HomeUiState(
    val reviewCounts: ScreenState<Map<LocalDate, Int>> =
        ScreenState.Loading,

    val todayReview: ScreenState<TodayReviewUiState> =
        ScreenState.Loading,

    val flashcardLibrary: ScreenState<FlashcardLibraryUiState> =
        ScreenState.Loading,
) {
    companion object {

        fun sample(): HomeUiState {
            val today = Clock.System.todayIn(
                TimeZone.currentSystemDefault(),
            )

            return HomeUiState(
                reviewCounts = ScreenState.Content(
                    data = createReviewCounts(today),
                ),

                todayReview = ScreenState.Content(
                    data = TodayReviewUiState(
                        dueReviews = 24,
                        newCards = 12,
                        completedToday = 18,
                        studyTimeMinutes = 32,
                        dailyGoalMinutes = 60,
                        dailyGoalCard = 100,
                    ),
                ),

                flashcardLibrary = ScreenState.Content(
                    data = FlashcardLibraryUiState(
                        totalCards = 4000,
                        newCards = 850,
                        learningCards = 320,
                        dueCards = 145,
                        matureCards = 2685,
                        addedToday = 12,
                        addedLast7Days = 76,
                    ),
                ),
            )
        }

        fun createReviewCounts(
            today: LocalDate,
        ): Map<LocalDate, Int> = buildMap {
            repeat(120) { offset ->
                val date = today.minus(
                    DatePeriod(days = offset),
                )

                val reviewCount = when {
                    offset % 13 == 0 -> 0
                    offset % 7 == 0 -> 2
                    else -> (offset * 3) % 11
                }

                put(date, reviewCount)
            }
        }
    }
}