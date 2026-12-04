
package kpt.feature.flashcard.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.icon.AppIcons
import kpt.core.model.flashcard.FlashcardFilter
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_filter_added_today
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_filter_all
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_filter_due
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_filter_grammar
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_filter_tomorrow
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_filter_words
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun <T : Any> FilterTabs(
    tabs: List<FlashcardFilter>,
    selectedKey: T,
    onTabSelected: (FlashcardFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
    ) {
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = 6.dp,
                vertical = 7.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                items = tabs,
                key = { it },
            ) { tab ->
                val selected = tab == selectedKey

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                                    .copy(alpha = 0.12f)
                            } else {
                                Color.Transparent
                            },
                        )
                        .clickable {
                            onTabSelected(tab)
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = tab.icon(selected),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )

                        Text(
                            text = stringResource( tab.title()),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Medium
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private fun FlashcardFilter.icon(
    selected: Boolean,
): ImageVector = when (this) {
    FlashcardFilter.All ->
        if (selected) AppIcons.Flashcard
        else AppIcons.FlashcardOutlined

    FlashcardFilter.Words ->
        if (selected) AppIcons.BookFilled
        else AppIcons.Book

    FlashcardFilter.Grammar ->
        if (selected) AppIcons.SpellcheckFilled
        else AppIcons.SpellcheckOutlined

    FlashcardFilter.Due ->
        if (selected) AppIcons.History
        else AppIcons.HistoryOutlined

    FlashcardFilter.AddedToday ->
        if (selected) AppIcons.CalenderMonth
        else AppIcons.CalendarMonthOutlined

    FlashcardFilter.Tomorrow ->
        if (selected) AppIcons.EventFilled
        else AppIcons.EventOutlined
}

private fun FlashcardFilter.title(): StringResource = when (this){
    FlashcardFilter.All ->
        Res.string.screens_home_flashcard_filter_all

    FlashcardFilter.Words ->
        Res.string.screens_home_flashcard_filter_words

    FlashcardFilter.Grammar ->
        Res.string.screens_home_flashcard_filter_grammar

    FlashcardFilter.Due ->
        Res.string.screens_home_flashcard_filter_due

    FlashcardFilter.AddedToday ->
        Res.string.screens_home_flashcard_filter_added_today

    FlashcardFilter.Tomorrow ->
        Res.string.screens_home_flashcard_filter_tomorrow

}

@Preview
@Composable
private fun FlashcardFilterTabsPreview() {
    MaterialTheme {
        Surface {
            FilterTabs(
                tabs = FlashcardFilter.entries,
                selectedKey = "all",
                onTabSelected = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}