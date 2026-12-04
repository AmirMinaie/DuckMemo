package kpt.feature.flashcard.review

import androidx.compose.ui.graphics.vector.ImageVector
import kpt.core.common.formatSoundDuration
import kpt.core.designsystem.icon.AppIcons
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.review.ReviewCardSide
import kpt.core.model.review.ReviewFalshcard
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus


enum class ReviewRating(
    val score: Int,
    val label: String,
    val icon: ImageVector,

    val description: String,
) {
    DID_NOT_RECALL(
        score = 0,
        label = "Forgot",
        description = "I could not recall the answer.",
        icon = AppIcons.RatingForgot,
    ),
    VERY_HARD(
        score = 1,
        label = "V. hard",
        description = "I recalled it with great difficulty.",
        icon = AppIcons.RatingVeryHard,
    ),
    HARD(
        score = 2,
        label = "Hard",
        description = "The answer felt only partly familiar.",
        icon = AppIcons.RatingHard,
    ),
    WITH_EFFORT(
        score = 3,
        label = "Effort",
        description = "I recalled it, but it took effort.",
        icon = AppIcons.RatingEffort,
    ),
    GOOD(
        score = 4,
        label = "Good",
        description = "I recalled it after a short pause.",
        icon = AppIcons.RatingGood,
    ),
    EASY(
        score = 5,
        label = "Easy",
        description = "I recalled it confidently.",
        icon = AppIcons.RatingEasy,
    ),
}

data class ReviewUiState(
    // کارت جاری که برای نمایش بارگذاری شده است.
    val currentCard: Flashcard? = null,

    // شناسه کارت‌هایی که برای شروع جلسه آماده شده‌اند.
    val reviewableFlashcards: List<Long> = emptyList(),

    // زمان تخمینی کل مرور
    val estimatedDurationMs: Long = 0L,

    // جلسه جاری، در صورت وجود
    val session: ReviewSession? = null,

    // وضعیت صفحه در زمانی که جلسه‌ای وجود ندارد.
    val readyStatus: ReviewSessionStatus = ReviewSessionStatus.READY,

    val isLoading: Boolean = true,
    val errorMessage: String? = null,
) {
    // وضعیت جلسه در اولویت است.
    val sessionStatus: ReviewSessionStatus
        get() = session?.status ?: readyStatus

    val currentCardIndex: Int
        get() = session?.currentCardIndex ?: 0

    val cardSide: ReviewCardSide
        get() = session?.cardSide ?: ReviewCardSide.FRONT

    val reviewedCount: Int
        get() = session?.reviewedCount ?: 0

    val skippedCount: Int
        get() = session?.skippedCount ?: 0

    val elapsedSeconds: Long
        get() = session?.elapsedSeconds ?: 0L

    val ratingCounts: Map<Int, Int>
        get() = session?.ratingCounts ?: emptyMap()

    val availableCardCount: Int
        get() = session?.cardIds?.size ?: reviewableFlashcards.size

    val totalCards: Int
        get() = availableCardCount

    val processedCount: Int
        get() = (reviewedCount + skippedCount)
            .coerceAtMost(totalCards)

    val remainingCount: Int
        get() = (totalCards - processedCount)
            .coerceAtLeast(0)

    val progress: Float
        get() = if (totalCards == 0) {
            0f
        } else {
            processedCount.toFloat() / totalCards
        }

    val currentCardNumber: Int
        get() = if (currentCard == null) {
            0
        } else {
            (currentCardIndex + 1).coerceAtMost(totalCards)
        }

    val elapsedTimeText: String
        get() = formatSoundDuration(elapsedSeconds * 1_000L)


    companion object {
        fun sample(): ReviewUiState = ReviewUiState(
            currentCard = Flashcard(

                id = 1L,
                title = "Improve",
                pronunciation = "/ɪmˈpruːv/",

                definition = """
            <p><b>To become better</b>, or to make something better.</p>
            <p><i>Common uses:</i></p>
            <ul>
                <li>Improve your English skills</li>
                <li>Improve your performance</li>
                <li>Improve the quality of something</li>
            </ul>
        """.trimIndent(),

                example = """
            <p>
                She wants to <b>improve</b> her English
                <i>before starting university.</i>
            </p>
            <p>
                It takes time and regular practice to
                <b>improve your skills.</b>
            </p>
        """.trimIndent(),

                collocation = """
            <p><b>Common collocations:</b></p>
            <ul>
                <li>improve your skills</li>
                <li>improve performance</li>
                <li>improve your knowledge</li>
                <li>improve the situation</li>
            </ul>
        """.trimIndent(),

                pastTense = "improved",
                pastParticiple = "improved",

                pos = Constant(
                    id = 1L,
                    name = "Verb",
                    caption = "Verb",
                    type = "POS",
                ),

                type = Constant(
                    id = 1L,
                    name = "Vocabulary",
                    caption = "Vocabulary",
                    type = "FlashCardtype",
                ),

                songs = listOf(
                    Flashcard.Song(
                        id = 1L,
                        fileId = 101L,
                        title = "English Conversation",
                        durationMs = 185_000L,
                        waveform = emptyList(),
                        fileName = "english_conversation.mp3",
                        fileSize = 1_245_632L,
                        type = null,
                        viewCount = 12,
                        createdAtMs = 1759170600000L,
                        updatedAtMs = 1759170600000L,
                    ),
                ),

                createdAtMs = 1759170600000L,
                updatedAtMs = 1759170600000L,

                reviewCount = 5,

                lastReview = ReviewFalshcard(
                    id = 1L,
                    quality = 4,
                    easeFactor = 2.5,
                    interval = 7,
                    repetitions = 3,
                    reviewDate = 1759775400000L,
                    thinkingTime = 1200,
                    answerTime = 3500,
                    totalTime = 4700,
                    createdAtMs = 1759170600000L,
                    flshcardId = 1L,
                    sessionId = 1L,
                ),

                fileCount = 0,
            ),
            reviewableFlashcards = listOf(
                1,2,3
            ),
            session = ReviewSession(
                id = 1,
                cardIds = emptyList(),
                currentCardIndex = 1,
                cardSide = ReviewCardSide.BACK,
                status = ReviewSessionStatus.READY,
                reviewedCount = 3,
                skippedCount = 4,
                elapsedSeconds = 100,
            )
        )

        fun empty(): ReviewUiState = ReviewUiState()
    }
}

sealed interface ReviewAction {
    data object StartSession : ReviewAction
    data object ShowAnswer : ReviewAction
    data object SkipCard : ReviewAction
    data object PauseSession : ReviewAction
    data object ResumeSession : ReviewAction
    data object FinishSession : ReviewAction
    data object StartNewSession : ReviewAction

    data class RateCard(
        val rating: ReviewRating,
    ) : ReviewAction
}
