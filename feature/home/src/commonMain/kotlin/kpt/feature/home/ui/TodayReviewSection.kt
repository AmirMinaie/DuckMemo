package kpt.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.hasContent
import kpt.core.designsystem.theme.spacing
import kpt.feature.home.HomeUiState
import kpt.feature.home.generated.resources.Res
import kpt.feature.home.generated.resources.screens_home_review_cta_due_description
import kpt.feature.home.generated.resources.screens_home_review_cta_empty_description
import kpt.feature.home.generated.resources.screens_home_review_cta_ready_title
import kpt.feature.home.generated.resources.screens_home_review_cta_streak_title
import kpt.feature.home.generated.resources.screens_home_start_review
import kpt.feature.home.generated.resources.screens_home_stat_completed_today_description
import kpt.feature.home.generated.resources.screens_home_stat_completed_today_title
import kpt.feature.home.generated.resources.screens_home_stat_due_reviews_description
import kpt.feature.home.generated.resources.screens_home_stat_due_reviews_title
import kpt.feature.home.generated.resources.screens_home_stat_new_cards_description
import kpt.feature.home.generated.resources.screens_home_stat_new_cards_title
import kpt.feature.home.generated.resources.screens_home_stat_study_time_description
import kpt.feature.home.generated.resources.screens_home_stat_study_time_title
import kpt.feature.home.generated.resources.screens_home_study_time_hours_minutes
import kpt.feature.home.generated.resources.screens_home_study_time_minutes
import kpt.feature.home.generated.resources.screens_home_today_review_description
import kpt.feature.home.generated.resources.screens_home_today_review_title
import org.jetbrains.compose.resources.stringResource

data class TodayReviewUiState(
    val dueReviews: Int = 0,
    val newCards: Int = 0,
    val completedToday: Int = 0,
    val studyTimeMinutes: Int = 0,
    val dailyGoalMinutes: Int = 30,
    val dailyGoalCard: Int = 30,
)

@Composable
fun TodayReviewSection(
    state: TodayReviewUiState,
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val sp = MaterialTheme.spacing

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.lg),
    ) {
        ComponentTile(
            title = stringResource(Res.string.screens_home_today_review_title,),
            description = stringResource(Res.string.screens_home_today_review_description,),
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Capture the BoxWithConstraints receiver before entering lambdas.
            val availableWidth = maxWidth
            val columnCount = if (availableWidth >= 760.dp) 4 else 2

            val cardWidth =
                (availableWidth - sp.md * (columnCount - 1)) /
                        columnCount

            val stats = listOf(
                StatItem(
                    title = stringResource(
                        Res.string.screens_home_stat_due_reviews_title,
                    ),
                    value = state.dueReviews.toString(),
                    icon = Icons.Outlined.Schedule,
                    accent = Color(0xFFE65B70),
                    description = stringResource(
                        Res.string.screens_home_stat_due_reviews_description,
                    ),
                ),
                StatItem(
                    title = stringResource(
                        Res.string.screens_home_stat_new_cards_title,
                    ),
                    value = state.newCards.toString(),
                    icon = Icons.Outlined.AddCircleOutline,
                    accent = Color(0xFF3988F7),
                    description = stringResource(
                        Res.string.screens_home_stat_new_cards_description,
                    ),
                ),
                StatItem(
                    title = stringResource(
                        Res.string.screens_home_stat_completed_today_title,
                    ),
                    value = state.completedToday.toString(),
                    icon = Icons.Outlined.CheckCircleOutline,
                    accent = Color(0xFF10A783),
                    description = stringResource(
                        Res.string.screens_home_stat_completed_today_description,
                    ),
                    progress = if (state.dailyGoalCard > 0) {
                        state.completedToday.toFloat() /
                                state.dailyGoalCard
                    } else {
                        null
                    },
                ),
                StatItem(
                    title = stringResource(
                        Res.string.screens_home_stat_study_time_title,
                    ),
                    value = formatStudyTime(state.studyTimeMinutes),
                    icon = Icons.Outlined.Timer,
                    accent = Color(0xFF8965E8),
                    description = stringResource(
                        Res.string.screens_home_stat_study_time_description,
                    ),
                    progress = if (state.dailyGoalMinutes > 0) {
                        state.studyTimeMinutes.toFloat() /
                                state.dailyGoalMinutes
                    } else {
                        null
                    },
                ),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                stats.chunked(columnCount).forEach { rowStats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(sp.md),
                    ) {
                        rowStats.forEach { stat ->
                            DashboardStatCard(
                                statItem = stat,
                                modifier = Modifier.width(cardWidth),
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.primaryContainer,
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(sp.xl),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sp.lg),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary.copy(alpha = 0.10f),
                    modifier = Modifier.size(sp.xxxl),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.padding(sp.md),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(sp.xs),
                ) {
                    Text(
                        text = if (state.dueReviews > 0) {
                            stringResource(
                                Res.string.screens_home_review_cta_ready_title,
                            )
                        } else {
                            stringResource(
                                Res.string.screens_home_review_cta_streak_title,
                            )
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = if (state.dueReviews > 0) {
                            stringResource(
                                Res.string.screens_home_review_cta_due_description,
                                state.dueReviews,
                            )
                        } else {
                            stringResource(
                                Res.string.screens_home_review_cta_empty_description,
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                }

                Button(
                    onClick = onStartReview,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )

                    Spacer(
                        modifier = Modifier.width(sp.xs),
                    )

                    Text(
                        text = stringResource(
                            Res.string.screens_home_start_review,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun formatStudyTime(minutes: Int): String {
    val safeMinutes = minutes.coerceAtLeast(0)
    val hours = safeMinutes / 60
    val remainingMinutes = safeMinutes % 60

    return if (hours > 0) {
        stringResource(
            Res.string.screens_home_study_time_hours_minutes,
            hours,
            remainingMinutes,
        )
    } else {
        stringResource(
            Res.string.screens_home_study_time_minutes,
            safeMinutes,
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun TodayReviewSectionPreview() {

    MaterialTheme {
        val sp = MaterialTheme.spacing

        val todayReview = when (
            val state = HomeUiState.sample().todayReview
        ) {
            is ScreenState.Content -> state.data
            else -> error("Expected sample content")
        }
        TodayReviewSection(
            state = todayReview,
            onStartReview = {},
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
        )
    }
}