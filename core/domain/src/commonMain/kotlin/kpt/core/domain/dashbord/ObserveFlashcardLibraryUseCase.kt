package kpt.core.domain.dashbord

import kpt.core.data.dashboard.DashboardRepository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kpt.core.model.dashbord.FlashcardLibrarySummary
import kotlin.time.Clock

class ObserveFlashcardLibraryUseCase(
    private val dashboardRepository: DashboardRepository,
) {

    operator fun invoke(): Flow<FlashcardLibrarySummary> {
        val timeZone = TimeZone.currentSystemDefault()
        val today = Clock.System.todayIn(timeZone)

        val tomorrow = today.plus(
            DatePeriod(days = 1),
        )

        val firstDayOfWeek = today.minus(
            DatePeriod(days = 6),
        )

        val todayStartMs = today
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        val tomorrowStartMs = tomorrow
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        val weekStartMs = firstDayOfWeek
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        return dashboardRepository.observeFlashcardLibraryMetrics(
            todayStartMs = todayStartMs,
            tomorrowStartMs = tomorrowStartMs,
            weekStartMs = weekStartMs,
            reviewThreshold = REVIEW_THRESHOLD,
            matureIntervalDays = MATURE_INTERVAL_DAYS,
        ).map { metrics ->
            FlashcardLibrarySummary(
                totalCards = metrics.totalCards,
                newCards = metrics.newCards,
                learningCards = metrics.learningCards,
                dueCards = metrics.dueCards,
                matureCards = metrics.matureCards,
                addedToday = metrics.addedToday,
                addedLast7Days = metrics.addedLast7Days,
            )
        }
    }

    private companion object {
        const val REVIEW_THRESHOLD = 3
        const val MATURE_INTERVAL_DAYS = 21
    }
}