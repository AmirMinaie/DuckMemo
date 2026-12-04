package kpt.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.base.store.screen.ScreenState
import kpt.core.designsystem.theme.spacing
import kpt.feature.home.HomeUiState
import kpt.feature.home.generated.resources.Res
import kpt.feature.home.generated.resources.screens_home_due_for_review_description
import kpt.feature.home.generated.resources.screens_home_due_for_review_title
import kpt.feature.home.generated.resources.screens_home_flashcard_library_description
import kpt.feature.home.generated.resources.screens_home_flashcard_library_title
import kpt.feature.home.generated.resources.screens_home_learning_description
import kpt.feature.home.generated.resources.screens_home_learning_title
import kpt.feature.home.generated.resources.screens_home_mature_cards_description
import kpt.feature.home.generated.resources.screens_home_mature_cards_title
import kpt.feature.home.generated.resources.screens_home_new_cards_description
import kpt.feature.home.generated.resources.screens_home_new_cards_title
import kpt.feature.home.generated.resources.screens_home_recently_added_description
import kpt.feature.home.generated.resources.screens_home_recently_added_title
import kpt.feature.home.generated.resources.screens_home_recently_added_value
import kpt.feature.home.generated.resources.screens_home_total_flashcards_description
import kpt.feature.home.generated.resources.screens_home_total_flashcards_title
import org.jetbrains.compose.resources.stringResource

data class FlashcardLibraryUiState(
    val totalCards: Int = 0,
    val newCards: Int = 0,
    val learningCards: Int = 0,
    val dueCards: Int = 0,
    val matureCards: Int = 0,
    val addedToday: Int = 0,
    val addedLast7Days: Int = 0,
)

@Composable
fun FlashcardLibrarySection(
    state: FlashcardLibraryUiState,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    val stats = listOf(
        StatItem(
            title = stringResource(
                Res.string.screens_home_total_flashcards_title,
            ),
            value = state.totalCards.toString(),
            description = stringResource(
                Res.string.screens_home_total_flashcards_description,
            ),
            icon = Icons.Outlined.CollectionsBookmark,
            accent = Color(0xFF6478E8),
        ),
        StatItem(
            title = stringResource(
                Res.string.screens_home_new_cards_title,
            ),
            value = state.newCards.toString(),
            description = stringResource(
                Res.string.screens_home_new_cards_description,
            ),
            icon = Icons.Outlined.AddCircleOutline,
            accent = Color(0xFF3988F7),
        ),
        StatItem(
            title = stringResource(
                Res.string.screens_home_learning_title,
            ),
            value = state.learningCards.toString(),
            description = stringResource(
                Res.string.screens_home_learning_description,
            ),
            icon = Icons.Outlined.School,
            accent = Color(0xFFE5A23B),
        ),
        StatItem(
            title = stringResource(
                Res.string.screens_home_due_for_review_title,
            ),
            value = state.dueCards.toString(),
            description = stringResource(
                Res.string.screens_home_due_for_review_description,
            ),
            icon = Icons.Outlined.EventRepeat,
            accent = Color(0xFFE65B70),
        ),
        StatItem(
            title = stringResource(
                Res.string.screens_home_mature_cards_title,
            ),
            value = state.matureCards.toString(),
            description = stringResource(
                Res.string.screens_home_mature_cards_description,
            ),
            icon = Icons.Outlined.CheckCircleOutline,
            accent = Color(0xFF10A783),
        ),
        StatItem(
            title = stringResource(
                Res.string.screens_home_recently_added_title,
            ),
            value = stringResource(
                Res.string.screens_home_recently_added_value,
                state.addedToday,
                state.addedLast7Days,
            ),
            description = stringResource(
                Res.string.screens_home_recently_added_description,
            ),
            icon = Icons.Outlined.Today,
            accent = Color(0xFF8965E8),
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sp.lg),
    ) {
        ComponentTile(
            title = stringResource(
                Res.string.screens_home_flashcard_library_title,
            ),
            description = stringResource(
                Res.string.screens_home_flashcard_library_description,
            ),
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
        ) {
            val availableWidth = maxWidth

            val columnCount = when {
                availableWidth >= 1100.dp -> 3
                availableWidth >= 600.dp -> 3
                else -> 2
            }

            val spacing = sp.md

            val cardWidth =
                (availableWidth - spacing * (columnCount - 1)) /
                        columnCount

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                stats.chunked(columnCount).forEach { rowStats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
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
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun FlashcardLibrarySectionPreview() {
    MaterialTheme {
        val sp = MaterialTheme.spacing

        val libraryState = when (
            val state = HomeUiState.sample().flashcardLibrary
        ) {
            is ScreenState.Content -> state.data
            else -> error("Expected sample content")
        }

        FlashcardLibrarySection(
            state = libraryState,
            modifier = Modifier.padding(sp.lg),
        )
    }
}