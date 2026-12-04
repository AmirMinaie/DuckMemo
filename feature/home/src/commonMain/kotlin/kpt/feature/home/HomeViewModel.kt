package kpt.feature.home

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.domain.dashbord.ObserveReviewCountsUseCase
import kpt.core.domain.dashbord.ObserveTodayReviewUseCase
import kpt.core.domain.dashbord.ObserveFlashcardLibraryUseCase
import kpt.core.model.dashbord.FlashcardLibrarySummary
import kpt.core.model.dashbord.TodayReviewSummary
import kpt.feature.home.ui.TodayReviewUiState
import kpt.feature.home.ui.FlashcardLibraryUiState

internal class HomeViewModel(
    private val observeReviewCountsUseCase: ObserveReviewCountsUseCase,
    private val observeTodayReviewUseCase: ObserveTodayReviewUseCase,
    private val observeFlashcardLibraryUseCase: ObserveFlashcardLibraryUseCase,
) : BaseViewModel<HomeUiState, Unit, HomeAction>(
    initialState = HomeUiState(),
) {

    private var reviewCountsJob: Job? = null
    private var todayReviewJob: Job? = null
    private var flashcardLibraryJob: Job? = null

    init {
        observeReviewCounts()
        observeTodayReview()
        observeFlashcardLibrary()
    }

    override fun handleAction(action: HomeAction) {
        when (action) {
            HomeAction.RetryReviewCounts -> retryReviewCounts()
            HomeAction.RetryTodayReview -> retryTodayReview()
            HomeAction.RetryFlashcardLibrary -> retryFlashcardLibrary()
        }
    }

    private fun observeReviewCounts() {
        reviewCountsJob?.cancel()

        reviewCountsJob = viewModelScope.launch {
            observeReviewCountsUseCase()
                .map<
                        Map<LocalDate, Int>,
                        ScreenState<Map<LocalDate, Int>>,
                        > { counts ->
                    ScreenState.Content(
                        data = counts,
                    )
                }
                .onStart {
                    emit(ScreenState.Loading)
                }
                .catch { cause ->
                    emit(
                        ScreenState.Error(
                            error = cause,
                        ),
                    )
                }
                .collect { result ->
                    updateState {
                        copy(
                            reviewCounts = result,
                        )
                    }
                }
        }
    }

    private fun observeTodayReview() {
        todayReviewJob?.cancel()

        todayReviewJob = viewModelScope.launch {
            observeTodayReviewUseCase()
                .map<
                        TodayReviewSummary,
                        ScreenState<TodayReviewUiState>,
                        > { summary ->
                    ScreenState.Content(
                        data = summary.toUiState(),
                    )
                }
                .onStart {
                    emit(ScreenState.Loading)
                }
                .catch { cause ->
                    emit(
                        ScreenState.Error(
                            error = cause,
                        ),
                    )
                }
                .collect { result ->
                    updateState {
                        copy(
                            todayReview = result,
                        )
                    }
                }
        }
    }

    private fun observeFlashcardLibrary() {
        flashcardLibraryJob?.cancel()

        flashcardLibraryJob = viewModelScope.launch {
            observeFlashcardLibraryUseCase()
                .map<
                        FlashcardLibrarySummary,
                        ScreenState<FlashcardLibraryUiState>,
                        > { summary ->
                    ScreenState.Content(
                        data = summary.toUiState(),
                    )
                }
                .onStart {
                    emit(ScreenState.Loading)
                }
                .catch { cause ->
                    emit(
                        ScreenState.Error(
                            error = cause,
                        ),
                    )
                }
                .collect { result ->
                    updateState {
                        copy(
                            flashcardLibrary = result,
                        )
                    }
                }
        }
    }

    private fun retryReviewCounts() {
        observeReviewCounts()
    }

    private fun retryTodayReview() {
        observeTodayReview()
    }

    private fun retryFlashcardLibrary() {
        observeFlashcardLibrary()
    }
}

private fun TodayReviewSummary.toUiState() =
    TodayReviewUiState(
        dueReviews = dueReviews,
        newCards = newCards,
        completedToday = completedToday,
        studyTimeMinutes = studyTimeMinutes,
        dailyGoalMinutes = dailyGoalMinutes,
        dailyGoalCard = dailyGoalCard,
    )

private fun FlashcardLibrarySummary.toUiState() =
    FlashcardLibraryUiState(
        totalCards = totalCards,
        newCards = newCards,
        learningCards = learningCards,
        dueCards = dueCards,
        matureCards = matureCards,
        addedToday = addedToday,
        addedLast7Days = addedLast7Days,
    )

internal sealed interface HomeAction {
    data object RetryTodayReview : HomeAction
    data object RetryReviewCounts : HomeAction
    data object RetryFlashcardLibrary : HomeAction
}