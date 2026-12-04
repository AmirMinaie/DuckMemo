
package kpt.feature.flashcard.review.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.icon.AppIcons
import kpt.feature.flashcard.review.ReviewRating

@Composable
fun RatingActions(
    onRating: (ReviewRating) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Six rating options share the main action area.
        Row(
            modifier = Modifier.weight(6f),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ReviewRating.entries.forEach { rating ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    IconButton(
                        onClick = { onRating(rating) },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = rating.icon,
                            contentDescription = buildString {
                                append("${rating.label}, score ${rating.score}")
                                append(". ${rating.description}")
                            },
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Text(
                        text = "${rating.score} ${rating.label}",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Visually separate the secondary action.
        VerticalDivider(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .height(32.dp),
            color = colors.outlineVariant,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            IconButton(
                onClick = onSkip,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = AppIcons.ChevronRight,
                    contentDescription = "Skip card",
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "Skip",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun RatingActionsPreview() {
    MaterialTheme {
        RatingActions(
            onRating = {},
            onSkip = {},
        )
    }
}
