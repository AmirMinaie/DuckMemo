package kpt.core.data.dashboard.Impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kpt.core.base.database.invalidation.daoFlow
import kpt.core.data.dashboard.DashboardRepository
import kpt.core.database.flashcard.dao.FlashcardDao
import kpt.core.database.flashcard.dao.ReviewFlashcardDao
import kpt.core.model.dashbord.FlashcardLibraryMetrics
import kpt.core.model.dashbord.TodayReviewMetrics

class DashboardRepositoryImpl(
    private val flashcardDao: FlashcardDao,
    private val reviewFlashcardDao: ReviewFlashcardDao
) : DashboardRepository {

    private companion object {
        const val REVIEW_FLASHCARD_TABLE = "review_flashcard"
    }

    override fun observeTodayReviewMetrics(
        todayStartMs: Long,
        tomorrowStartMs: Long,
    ): Flow<TodayReviewMetrics> {
        return flashcardDao.observeTodayReviewMetrics(
            todayStartMs = todayStartMs,
            tomorrowStartMs = tomorrowStartMs,
        )
    }

    override fun observeFlashcardLibraryMetrics(
        todayStartMs: Long,
        tomorrowStartMs: Long,
        weekStartMs: Long,
        reviewThreshold: Int,
        matureIntervalDays: Int,
    ): Flow<FlashcardLibraryMetrics> {
        return flashcardDao.observeFlashcardLibraryMetrics(
            todayStartMs = todayStartMs,
            tomorrowStartMs = tomorrowStartMs,
            weekStartMs = weekStartMs,
            reviewThreshold = reviewThreshold,
            matureIntervalDays = matureIntervalDays,
        )
    }

    override fun observeReviewCounts(
        fromDate: LocalDate,
        toDateInclusive: LocalDate,
    ): Flow<Map<LocalDate, Int>> {
        val timeZone = TimeZone.currentSystemDefault()

        val fromDateMs = fromDate
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        val toDateExclusiveMs = toDateInclusive
            .plus(DatePeriod(days = 1))
            .atStartOfDayIn(timeZone)
            .toEpochMilliseconds()

        return daoFlow(REVIEW_FLASHCARD_TABLE) {
            reviewFlashcardDao.observeDailyReviewCounts(
                fromDateMs = fromDateMs,
                toDateExclusiveMs = toDateExclusiveMs,
            )
        }.map { rows ->
            rows.associate { row ->
                LocalDate.parse(row.day) to row.count
            }
        }
    }
}