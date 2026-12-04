package kpt.core.data.dashboard

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kpt.core.model.dashbord.FlashcardLibraryMetrics
import kpt.core.model.dashbord.TodayReviewMetrics

interface DashboardRepository {

    fun observeTodayReviewMetrics(
        todayStartMs: Long,
        tomorrowStartMs: Long,
    ): Flow<TodayReviewMetrics>

    fun observeFlashcardLibraryMetrics(
        todayStartMs: Long,
        tomorrowStartMs: Long,
        weekStartMs: Long,
        reviewThreshold: Int,
        matureIntervalDays: Int,
    ): Flow<FlashcardLibraryMetrics>

    fun observeReviewCounts(
        fromDate: LocalDate,
        toDateInclusive: LocalDate,
    ): Flow<Map<LocalDate, Int>>
}