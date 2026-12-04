
package kpt.feature.flashcard.review

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.domain.flashcard.GetFlashcardUseCase
import kpt.core.domain.review.CreateReviewSessionUseCase
import kpt.core.domain.review.FinishReviewSessionUseCase
import kpt.core.domain.review.GetUnfinishedReviewSessionUseCase
import kpt.core.domain.review.PrepareReviewSessionUseCase
import kpt.core.domain.review.ProcessReviewCardUseCase
import kpt.core.domain.review.SaveReviewSessionProgressUseCase
import kpt.core.model.review.ReviewCardSide
import kpt.core.model.review.ReviewFalshcard
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus
import kotlin.time.Clock

internal class ReviewViewModel(
    private val prepareReviewSessionUseCase: PrepareReviewSessionUseCase,
    private val getUnfinishedReviewSessionUseCase: GetUnfinishedReviewSessionUseCase,
    private val createReviewSessionUseCase: CreateReviewSessionUseCase,
    private val getFlashcardUseCase: GetFlashcardUseCase,
    private val processReviewCardUseCase: ProcessReviewCardUseCase,
    private val saveReviewSessionProgressUseCase: SaveReviewSessionProgressUseCase,
    private val finishReviewSessionUseCase: FinishReviewSessionUseCase,
) : BaseViewModel<ReviewUiState, Unit, ReviewAction>(
    initialState = ReviewUiState(isLoading = true),
) {

    private var timerJob: Job? = null

    init {
        loadInitialState()
    }

    override fun handleAction(action: ReviewAction)  {
        when (action) {
            ReviewAction.StartSession ->
                execute { startSession() }

            ReviewAction.ShowAnswer ->
                execute { showAnswer() }

            ReviewAction.SkipCard ->
                execute { processCard(rating = null) }

            is ReviewAction.RateCard ->
                execute { processCard(rating = action.rating) }

            ReviewAction.PauseSession ->
                execute { pauseSession() }

            ReviewAction.ResumeSession ->
                execute { resumeSession() }

            ReviewAction.FinishSession ->
                execute { finishSession() }

            ReviewAction.StartNewSession ->
                execute { prepareNewSession() }
        }
    }

    private fun loadInitialState() {
        execute {
            updateState {
                copy(
                    isLoading = true,
                    errorMessage = null,
                )
            }

            val unfinishedSession =
                getUnfinishedReviewSessionUseCase()

            if (unfinishedSession != null) {
                updateState {
                    copy(
                        session = unfinishedSession,
                        currentCard = null,
                        isLoading = true,
                        errorMessage = null,
                    )
                }

                loadCurrentCard(unfinishedSession)
            } else {
                loadReadyState()
            }
        }
    }

    private suspend fun prepareNewSession() {
        val currentSession = stateFlow.value.session

        // از دور ریختن یک جلسه نیمه‌تمام جلوگیری می‌کنیم.
        if (
            currentSession != null &&
            currentSession.status != ReviewSessionStatus.COMPLETED &&
            currentSession.status != ReviewSessionStatus.ENDED_EARLY
        ) {
            return
        }

        stopTimer()
        loadReadyState()
    }

    private suspend fun loadReadyState() {
        updateState {
            copy(
                session = null,
                currentCard = null,
                reviewableFlashcards = emptyList(),
                estimatedDurationMs = 0L,
                readyStatus = ReviewSessionStatus.EMPTY,
                isLoading = true,
                errorMessage = null,
            )
        }

        val preparation = prepareReviewSessionUseCase()
        val cards = preparation.cards

        updateState {
            copy(
                session = null,
                currentCard = null,
                reviewableFlashcards = cards,
                estimatedDurationMs = preparation.estimatedDurationMs,
                readyStatus = if (cards.isEmpty()) {
                    ReviewSessionStatus.EMPTY
                } else {
                    ReviewSessionStatus.READY
                },
                isLoading = false,
                errorMessage = null,
            )
        }
    }

    private suspend fun startSession() {
        val currentState = stateFlow.value

        if (currentState.isLoading) return

        val existingSession = currentState.session

        if (
            existingSession != null &&
            existingSession.status != ReviewSessionStatus.READY
        ) {
            return
        }

        if (
            existingSession == null &&
            currentState.reviewableFlashcards.isEmpty()
        ) {
            updateState {
                copy(
                    readyStatus = ReviewSessionStatus.EMPTY,
                    currentCard = null,
                    isLoading = false,
                )
            }
            return
        }

        updateState {
            copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        val readySession = existingSession
            ?: createReviewSessionUseCase(
                currentState.reviewableFlashcards,
            )

        updateState {
            copy(
                session = readySession,
                currentCard = null,
                isLoading = true,
                errorMessage = null,
            )
        }

        val now = nowMs()

        val startedSession = readySession.copy(
            status = ReviewSessionStatus.IN_PROGRESS,
            cardSide = ReviewCardSide.FRONT,
            frontStartedAtMs = now,
            frontDurationMs = 0L,
            backStartedAtMs = null,
            backDurationMs = 0L,
        )

        val savedSession =
            saveReviewSessionProgressUseCase(startedSession)

        updateState {
            copy(
                session = savedSession,
                currentCard = null,
                isLoading = true,
                errorMessage = null,
            )
        }

        loadCurrentCard(savedSession)
    }
    private suspend fun loadCurrentCard(
        session: ReviewSession,
    ) {
        if (
            session.status == ReviewSessionStatus.COMPLETED ||
            session.status == ReviewSessionStatus.ENDED_EARLY
        ) {
            stopTimer()

            updateState {
                copy(
                    session = session,
                    currentCard = null,
                    isLoading = false,
                    errorMessage = null,
                )
            }
            return
        }

        val cardId = session.cardIds.getOrNull(
            session.currentCardIndex,
        ) ?: error(
            "No card exists at index ${session.currentCardIndex} " +
                    "in review session ${session.id}.",
        )

        val flashcard = requireNotNull(
            getFlashcardUseCase(cardId),
        ) {
            "Flashcard $cardId could not be found."
        }

        val now = nowMs()

        val preparedSession = when {
            session.status != ReviewSessionStatus.IN_PROGRESS ->
                session

            session.cardSide == ReviewCardSide.FRONT &&
                    session.frontStartedAtMs == null ->
                session.copy(frontStartedAtMs = now)

            session.cardSide == ReviewCardSide.BACK &&
                    session.backStartedAtMs == null ->
                session.copy(backStartedAtMs = now)

            else ->
                session
        }

        val savedSession = if (preparedSession != session) {
            saveReviewSessionProgressUseCase(preparedSession)
        } else {
            preparedSession
        }

        updateState {
            copy(
                session = savedSession,
                currentCard = flashcard,
                isLoading = false,
                errorMessage = null,
            )
        }

        if (savedSession.status == ReviewSessionStatus.IN_PROGRESS) {
            startTimer()
        } else {
            stopTimer()
        }
    }

    private suspend fun showAnswer() {
        val currentState = stateFlow.value
        val session = currentState.session ?: return

        if (currentState.isLoading) return
        if (currentState.currentCard == null) return

        if (
            session.status != ReviewSessionStatus.IN_PROGRESS ||
            session.cardSide != ReviewCardSide.FRONT
        ) {
            return
        }

        val now = nowMs()

        val frontDurationMs =
            session.frontDurationMs +
                    elapsedSince(session.frontStartedAtMs, now)

        val updatedSession = session.copy(
            cardSide = ReviewCardSide.BACK,
            frontStartedAtMs = null,
            frontDurationMs = frontDurationMs,
            backStartedAtMs = now,
            backDurationMs = 0L,
        )

        val savedSession =
            saveReviewSessionProgressUseCase(updatedSession)

        updateState {
            copy(
                session = savedSession,
                errorMessage = null,
            )
        }
    }

    private suspend fun pauseSession() {
        val currentState = stateFlow.value
        val session = currentState.session ?: return

        if (currentState.isLoading) return

        if (session.status != ReviewSessionStatus.IN_PROGRESS) {
            return
        }

        val now = nowMs()

        val pausedSession = session.copy(
            status = ReviewSessionStatus.PAUSED,
            frontStartedAtMs = null,
            backStartedAtMs = null,
            frontDurationMs = session.frontDurationMs +
                    if (session.cardSide == ReviewCardSide.FRONT) {
                        elapsedSince(session.frontStartedAtMs, now)
                    } else {
                        0L
                    },
            backDurationMs = session.backDurationMs +
                    if (session.cardSide == ReviewCardSide.BACK) {
                        elapsedSince(session.backStartedAtMs, now)
                    } else {
                        0L
                    },
        )

        val savedSession =
            saveReviewSessionProgressUseCase(pausedSession)

        stopTimer()

        updateState {
            copy(
                session = savedSession,
                errorMessage = null,
            )
        }
    }

    private suspend fun resumeSession() {
        val currentState = stateFlow.value
        val session = currentState.session ?: return

        if (currentState.isLoading) return

        if (session.status != ReviewSessionStatus.PAUSED) {
            return
        }

        val now = nowMs()

        val resumedSession = session.copy(
            status = ReviewSessionStatus.IN_PROGRESS,
            frontStartedAtMs = if (
                session.cardSide == ReviewCardSide.FRONT
            ) {
                now
            } else {
                null
            },
            backStartedAtMs = if (
                session.cardSide == ReviewCardSide.BACK
            ) {
                now
            } else {
                null
            },
        )

        val savedSession =
            saveReviewSessionProgressUseCase(resumedSession)

        updateState {
            copy(
                session = savedSession,
                errorMessage = null,
            )
        }

        startTimer()
    }

    private suspend fun processCard(
        rating: ReviewRating?,
    ) {
        val currentState = stateFlow.value
        val session = currentState.session ?: return
        val card = currentState.currentCard ?: return

        if (currentState.isLoading) return

        if (session.status != ReviewSessionStatus.IN_PROGRESS) {
            return
        }

        // امتیازدهی فقط پس از نمایش پاسخ مجاز است.
        if (
            rating != null &&
            session.cardSide != ReviewCardSide.BACK
        ) {
            return
        }

        val now = nowMs()

        val frontDurationMs = session.frontDurationMs +
                elapsedSince(session.frontStartedAtMs, now)

        val backDurationMs = session.backDurationMs +
                if (session.cardSide == ReviewCardSide.BACK) {
                    elapsedSince(session.backStartedAtMs, now)
                } else {
                    0L
                }

        val thinkingTime = frontDurationMs.toSafeInt()
        val answerTime = backDurationMs.toSafeInt()

        val sessionWithCardDuration = session.copy(
            frontDurationMs = frontDurationMs,
            backDurationMs = backDurationMs,
        )

        updateState {
            copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        stopTimer()

        val nextSession = processReviewCardUseCase(
            reviewFalshcard = ReviewFalshcard(
                quality = rating?.score,
                flshcardId = card.id,
                sessionId = session.id,
                thinkingTime = thinkingTime,
                answerTime = answerTime,
                totalTime = (
                        frontDurationMs + backDurationMs
                        ).toSafeInt(),
            ),
            currentSession = sessionWithCardDuration,
            flashcard = card,
        )

        if (
            nextSession.status == ReviewSessionStatus.COMPLETED ||
            nextSession.status == ReviewSessionStatus.ENDED_EARLY
        ) {
            stopTimer()

            updateState {
                copy(
                    session = nextSession,
                    currentCard = null,
                    isLoading = false,
                    errorMessage = null,
                )
            }
        } else {
            updateState {
                copy(currentCard = null)
            }

            loadCurrentCard(nextSession)
        }
    }

    private suspend fun finishSession() {
        val currentState = stateFlow.value
        val session = currentState.session ?: return

        if (currentState.isLoading) return

        if (
            session.status != ReviewSessionStatus.PAUSED &&
            session.status != ReviewSessionStatus.IN_PROGRESS
        ) {
            return
        }

        val now = nowMs()

        val endedSession = session.copy(
            status = ReviewSessionStatus.ENDED_EARLY,
            frontStartedAtMs = null,
            backStartedAtMs = null,
            frontDurationMs = session.frontDurationMs +
                    if (session.status == ReviewSessionStatus.IN_PROGRESS &&
                        session.cardSide == ReviewCardSide.FRONT
                    ) {
                        elapsedSince(session.frontStartedAtMs, now)
                    } else {
                        0L
                    },
            backDurationMs = session.backDurationMs +
                    if (session.status == ReviewSessionStatus.IN_PROGRESS &&
                        session.cardSide == ReviewCardSide.BACK
                    ) {
                        elapsedSince(session.backStartedAtMs, now)
                    } else {
                        0L
                    },
        )

        updateState {
            copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        val savedSession = finishReviewSessionUseCase(endedSession)

        stopTimer()

        updateState {
            copy(
                session = savedSession,
                currentCard = null,
                isLoading = false,
                errorMessage = null,
            )
        }
    }

    private fun startTimer() {
        stopTimer()

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000)

                val activeSession = stateFlow.value.session
                    ?: break

                if (
                    activeSession.status !=
                    ReviewSessionStatus.IN_PROGRESS
                ) {
                    break
                }

                updateState {
                    val currentSession = session
                        ?: return@updateState this

                    if (
                        currentSession.status !=
                        ReviewSessionStatus.IN_PROGRESS
                    ) {
                        return@updateState this
                    }

                    copy(
                        session = currentSession.copy(
                            elapsedSeconds =
                                currentSession.elapsedSeconds + 1,
                        ),
                    )
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun execute(
        operation: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                operation()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "An unexpected review error occurred.",
                    )
                }
            }
        }
    }

    private fun nowMs(): Long =
        Clock.System.now().toEpochMilliseconds()

    private fun elapsedSince(
        startedAtMs: Long?,
        nowMs: Long,
    ): Long =
        startedAtMs
            ?.let { (nowMs - it).coerceAtLeast(0L) }
            ?: 0L

    private fun Long.toSafeInt(): Int =
        coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
}
