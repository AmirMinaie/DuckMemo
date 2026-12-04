package kpt.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.HeatMapCalendar
import com.kizitonwose.calendar.compose.heatmapcalendar.rememberHeatMapCalendarState
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kotlinx.datetime.yearMonth
import kpt.core.designsystem.theme.spacing
import kpt.feature.home.generated.resources.Res
import kpt.feature.home.generated.resources.screens_home_activity_stats
import kpt.feature.home.generated.resources.screens_home_activity_title
import kpt.feature.home.generated.resources.screens_home_less
import kpt.feature.home.generated.resources.screens_home_more
import kpt.feature.home.generated.resources.screens_home_month_apr
import kpt.feature.home.generated.resources.screens_home_month_aug
import kpt.feature.home.generated.resources.screens_home_month_dec
import kpt.feature.home.generated.resources.screens_home_month_feb
import kpt.feature.home.generated.resources.screens_home_month_jan
import kpt.feature.home.generated.resources.screens_home_month_jul
import kpt.feature.home.generated.resources.screens_home_month_jun
import kpt.feature.home.generated.resources.screens_home_month_mar
import kpt.feature.home.generated.resources.screens_home_month_may
import kpt.feature.home.generated.resources.screens_home_month_nov
import kpt.feature.home.generated.resources.screens_home_month_oct
import kpt.feature.home.generated.resources.screens_home_month_sep
import kpt.feature.home.generated.resources.screens_home_weekday_fri
import kpt.feature.home.generated.resources.screens_home_weekday_mon
import kpt.feature.home.generated.resources.screens_home_weekday_sat
import kpt.feature.home.generated.resources.screens_home_weekday_sun
import kpt.feature.home.generated.resources.screens_home_weekday_thu
import kpt.feature.home.generated.resources.screens_home_weekday_tue
import kpt.feature.home.generated.resources.screens_home_weekday_wed
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock


private val BAD_UPPER_BOUND = 10
private val GOOD_LOWER_BOUND = 20
private val countEachRange = 4

private val base = Color(0xFFF2F0F7)
private val badTarget = Color(0xFFCBC9E2)
private val neutralTarget = Color(0xFF756BB1)
private val goodTarget = Color(0xFF54278F)



@Composable
internal fun ReviewHeatmapSection(
    reviewCounts: Map<LocalDate, Int>,
    onDateClick: ((LocalDate) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    val today = remember {
        Clock.System.todayIn(TimeZone.currentSystemDefault())
    }

    val startDate = remember(today) {
        today.minus(DatePeriod(months = 12))
    }

    val firstDayOfWeek = remember {
        firstDayOfWeekFromLocale()
    }

    val calendarState = rememberHeatMapCalendarState(
        startMonth = startDate.yearMonth,
        endMonth = today.yearMonth,
        firstVisibleMonth = today.yearMonth,
        firstDayOfWeek = firstDayOfWeek,
    )

    val totalReviews = remember(reviewCounts, startDate, today) {
        reviewCounts.entries
            .filter { (date, _) -> date in startDate..today }
            .sumOf { (_, count) -> count.coerceAtLeast(0) }
    }

    val activeDays = remember(reviewCounts, startDate, today) {
        reviewCounts.count { (date, count) ->
            date in startDate..today && count > 0
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(sp.lg),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            ComponentTile(
                title = stringResource(
                    Res.string.screens_home_activity_title,
                ),
                description = stringResource(
                    Res.string.screens_home_activity_stats,
                    totalReviews,
                    activeDays,
                ),
            )

            HeatMapCalendar(
                modifier = Modifier.fillMaxWidth(),
                state = calendarState,
                contentPadding = PaddingValues(end = sp.xs),
                dayContent = { day, week ->
                    val count = reviewCounts[day.date] ?: 0

                    if (day.date in startDate..today) {
                        HeatmapCell(
                            count = count,
                            onClick = onDateClick?.let { callback ->
                                { callback(day.date) }
                            },
                        )
                    } else if (week.days.any { it.date == startDate }) {
                        HeatmapCell(
                            count = 0
                        )
                    }
                },
                weekHeader = { dayOfWeek ->
                    WeekdayHeader(dayOfWeek)
                },
                monthHeader = { month ->
                    val monthResource = when (month.yearMonth.month) {
                        Month.JANUARY ->
                            Res.string.screens_home_month_jan

                        Month.FEBRUARY ->
                            Res.string.screens_home_month_feb

                        Month.MARCH ->
                            Res.string.screens_home_month_mar

                        Month.APRIL ->
                            Res.string.screens_home_month_apr

                        Month.MAY ->
                            Res.string.screens_home_month_may

                        Month.JUNE ->
                            Res.string.screens_home_month_jun

                        Month.JULY ->
                            Res.string.screens_home_month_jul

                        Month.AUGUST ->
                            Res.string.screens_home_month_aug

                        Month.SEPTEMBER ->
                            Res.string.screens_home_month_sep

                        Month.OCTOBER ->
                            Res.string.screens_home_month_oct

                        Month.NOVEMBER ->
                            Res.string.screens_home_month_nov

                        Month.DECEMBER ->
                            Res.string.screens_home_month_dec
                    }

                    Text(
                        text = stringResource(monthResource),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )

            HeatmapLegend()
        }
    }
}

@Composable
private fun HeatmapCell(
    count: Int,
    onClick: (() -> Unit)? = null,
) {
    val sp = MaterialTheme.spacing
    val color = HeatmapColor(count)
    Box(
        modifier = Modifier
            .size(sp.xl)
            .padding(sp.xs)
            .clip(RoundedCornerShape(sp.xs))
            .background(color)
            .clickable(enabled = onClick != null) {
                onClick?.invoke()
            },
    )
}

@Composable
private fun WeekdayHeader(
    dayOfWeek: DayOfWeek,
) {
    val sp = MaterialTheme.spacing

    val weekdayResource = when (dayOfWeek) {
        DayOfWeek.MONDAY ->
            Res.string.screens_home_weekday_mon

        DayOfWeek.TUESDAY ->
            Res.string.screens_home_weekday_tue

        DayOfWeek.WEDNESDAY ->
            Res.string.screens_home_weekday_wed

        DayOfWeek.THURSDAY ->
            Res.string.screens_home_weekday_thu

        DayOfWeek.FRIDAY ->
            Res.string.screens_home_weekday_fri

        DayOfWeek.SATURDAY ->
            Res.string.screens_home_weekday_sat

        DayOfWeek.SUNDAY ->
            Res.string.screens_home_weekday_sun
    }

    Box(
        modifier = Modifier.height(sp.xl),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(weekdayResource),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
@ReadOnlyComposable
private fun HeatmapColor(count: Int): Color {
    fun shadeInRange(target: Color, step: Int, total: Int): Color {
        val safeTotal = total.coerceAtLeast(1)
        val t = (step.toFloat() / safeTotal).coerceIn(0f, 1f)
        return lerp(base, target, t)
    }

    return when {
        count <= 0 -> base

        count <= BAD_UPPER_BOUND -> {
            val step = ((count - 1) * countEachRange / BAD_UPPER_BOUND) + 1
            shadeInRange(badTarget, step, countEachRange)
        }

        count < GOOD_LOWER_BOUND -> {
            val span = (GOOD_LOWER_BOUND - 1) - (BAD_UPPER_BOUND + 1) + 1 // = 8
            val offset = count - (BAD_UPPER_BOUND + 1)                    // 0..span-1
            val step = (offset * countEachRange / span.coerceAtLeast(1)) + 1
            shadeInRange(neutralTarget, step, countEachRange)
        }

        else -> {
            val maxForScaling = GOOD_LOWER_BOUND * 2
            val span = maxForScaling - GOOD_LOWER_BOUND // = 20
            val offset = (count - GOOD_LOWER_BOUND).coerceAtMost(span)
            val step = (offset * countEachRange / span.coerceAtLeast(1)) + 1
            shadeInRange(goodTarget, step, countEachRange)
        }
    }
}

@Composable
private fun HeatmapLegend() {
    val sp = MaterialTheme.spacing

    val total = (GOOD_LOWER_BOUND * 1.5).toFloat()
    val badStop = BAD_UPPER_BOUND / total
    val goodStop = GOOD_LOWER_BOUND / total

    val brush = Brush.horizontalGradient(
        0f to base,
        badStop to lerp(base, badTarget, 1f),
        (badStop + goodStop) / 2f to lerp(base, neutralTarget, 1f),
        goodStop to lerp(base, goodTarget, 1f),
        1f to lerp(base, goodTarget, 1f),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.size(sp.xs))

        Box(
            modifier = Modifier
                .width(120.dp)
                .height(sp.md)
                .clip(RoundedCornerShape(sp.xs))
                .background(brush),
        )

        Spacer(Modifier.size(sp.xs))
    }
}

@Preview(
    name = "Flashcard List Item",
    showBackground = true,
)
@Composable
private fun ReviewHeatmapSectionPreview() {
    val sp = MaterialTheme.spacing
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

    val sample = buildMap {
        repeat(120) { offset ->
            val date = today.minus(DatePeriod(days = offset))
            put(date, offset % 50)
        }
    }

    MaterialTheme {
        ReviewHeatmapSection(
            reviewCounts = sample,
            onDateClick = {},
            modifier = Modifier.padding(sp.lg),
        )
    }
}

private fun sampleCountsForEachRange(): List<Int> {
    fun reps(start: Int, endInclusive: Int): List<Int> {
        val span = endInclusive - start + 1
        return List(countEachRange) { i ->
            // i از 0..countEachRange-1 → نگاشت به بازهٔ [start..endInclusive]
            start + (i * span / countEachRange.coerceAtLeast(1))
        }
    }

    val badReps = reps(1, BAD_UPPER_BOUND)

    val neutralStart = BAD_UPPER_BOUND + 1
    val neutralEnd = GOOD_LOWER_BOUND - 1
    val neutralReps = if (neutralStart <= neutralEnd) {
        reps(neutralStart, neutralEnd)
    } else {
        emptyList()
    }

    // بازهٔ عالی: از GOOD_LOWER_BOUND تا 2*GOOD_LOWER_BOUND (مثل heatmapColor)
    val goodStart = GOOD_LOWER_BOUND
    val goodEnd = GOOD_LOWER_BOUND * 2
    val goodReps = reps(goodStart, goodEnd)

    return buildList {
        add(0)          // خالی
        addAll(badReps)
        addAll(neutralReps)
        addAll(goodReps)
    }
}

@Preview(showBackground = true)
@Composable
private fun HeatmapComponentsPreview() {
    val sp = MaterialTheme.spacing
    val samples = remember { sampleCountsForEachRange() }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(sp.lg),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(sp.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                samples.forEach { count ->
                    HeatmapCell(count = count)
                }
            }

            // Weekday headers
            Row(
                horizontalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                DayOfWeek.entries.take(7).forEach { day ->
                    WeekdayHeader(dayOfWeek = day)
                }
            }

            HeatmapLegend()
        }
    }
}