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
import kpt.core.model.dashbord.TodayReviewSummary
import kotlin.time.Clock

class ObserveTodayReviewUseCase(
    private val dashboardRepository: DashboardRepository,
) {

    operator fun invoke(): Flow<TodayReviewSummary> {
        val timeZone = TimeZone.currentSystemDefault()
        val today = Clock.System.todayIn(timeZone)
        val tomorrow = today.plus(DatePeriod(days = 1))

        val todayStartMs = today
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        val tomorrowStartMs = tomorrow
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        return dashboardRepository.observeTodayReviewMetrics(
            todayStartMs = todayStartMs,
            tomorrowStartMs = tomorrowStartMs,
        ).map { metrics ->
            TodayReviewSummary(
                dueReviews = metrics.dueReviews,
                newCards = metrics.newCards,
                completedToday = metrics.completedToday,
                studyTimeMinutes = metrics.studyTimeMinutes,
                dailyGoalMinutes = DEFAULT_DAILY_GOAL_MINUTES,
                dailyGoalCard = DEFAULT_DAILY_GOAL_CARDS,
            )
        }
    }

    private companion object {
        const val DEFAULT_DAILY_GOAL_MINUTES = 60
        const val DEFAULT_DAILY_GOAL_CARDS = 100
    }
}