package kpt.core.domain.dashbord

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kpt.core.data.dashboard.DashboardRepository
import kotlin.time.Clock

class ObserveReviewCountsUseCase(
    private val dashboardRepository: DashboardRepository,
) {

    operator fun invoke(
        days: Int = DEFAULT_DAYS,
    ): Flow<Map<LocalDate, Int>> {
        require(days > 0) {
            "The number of days must be greater than zero."
        }


        val clock: Clock = Clock.System
        val timeZone: TimeZone = TimeZone.currentSystemDefault()

        val today = clock.todayIn(timeZone)

        // Generate dates chronologically, including today.
        val dates = List(days) { index ->
            today.minus(
                DatePeriod(days = days - 1 - index),
            )
        }

        val fromDate = dates.first()

        return dashboardRepository.observeReviewCounts(
                fromDate = fromDate,
                toDateInclusive = today,
            ).map { countsByDate ->
                dates.associateWith { date ->
                    countsByDate[date] ?: 0
                }
            }
    }

    private companion object {
        const val DEFAULT_DAYS = 120
    }
}