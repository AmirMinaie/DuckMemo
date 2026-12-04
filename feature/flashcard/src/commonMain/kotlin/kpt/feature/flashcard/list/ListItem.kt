package kpt.feature.flashcard.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import kpt.core.common.formatDate
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.KptTheme
import kpt.core.designsystem.theme.elevation
import kpt.core.designsystem.theme.spacing
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.review.ReviewFalshcard
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.flashcard_delete
import kpt.feature.flashcard.generated.resources.flashcard_edit
import org.jetbrains.compose.resources.stringResource

@Composable
fun FlashcardListItem(
    flashcard: Flashcard,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    actionsMenuInitiallyExpanded: Boolean = false,
) {
    val sp = MaterialTheme.spacing
    val elevation = MaterialTheme.elevation

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = elevation.low,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ListItem(
                modifier = Modifier.weight(1f),
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                ),
                overlineContent = {
                    Text(
                        text = flashcard.pos?.name + " • " + flashcard.type?.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                headlineContent = {
                    Text(
                        text = flashcard.title,
                        modifier = Modifier.padding(top = sp.xs),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                supportingContent = {
                    Column(
                        modifier = Modifier.padding(top = sp.xs),
                        verticalArrangement = Arrangement.spacedBy(sp.xs),
                    ) {
                        if (flashcard.pronunciation.isNotBlank()) {
                            Text(
                                text = flashcard.pronunciation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(sp.md),
                        ) {
                            FlashcardMetadataItem(
                                title = flashcard.lastReview?.easeFactor.toString(),
                                icon = AppIcons.Star,
                            )

                            flashcard.lastReview?.reviewDate?.let { millis ->
                                FlashcardMetadataItem(
                                    title = formatDate(millis),
                                    icon = AppIcons.History,
                                )
                            }
                        }
                    }
                },
            )

            FlashcardActionsMenu(
                initiallyExpanded = actionsMenuInitiallyExpanded,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}


@Composable
private fun FlashcardActionsMenu(
    initiallyExpanded: Boolean = false,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var expanded by remember {
        mutableStateOf(initiallyExpanded)
    }
    val sp = MaterialTheme.spacing

    Box(
        contentAlignment = Alignment.Center,
    ) {
        IconButton(
            onClick = {
                expanded = true
            },
        ) {
            Icon(
                imageVector = AppIcons.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(
                            Res.string.flashcard_edit,
                        ),
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.Edit,
                        contentDescription = null,
                    )
                },
                onClick = {
                    expanded = false
                    onEditClick()
                },
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(
                            Res.string.flashcard_delete,
                        ),
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    expanded = false
                    onDeleteClick()
                },
            )
        }
    }
}

@Composable
private fun FlashcardMetadataItem(
    title: String,
    icon: ImageVector,
) {
    val sp = MaterialTheme.spacing

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sp.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(sp.md),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(
    name = "Flashcard List Item",
    showBackground = true,
)
@Composable
private fun FlashcardListItemPreview() {
    KptTheme {
        FlashcardListItem(
            flashcard = Flashcard(
                id = 10,
                title = "Get along",
                pronunciation = "/ɡet əˈlɔːŋ/",
                definition = "To have a good relationship with someone.",
                example = "I get along very well with my coworkers.",
                collocation = "get along well",
                pastTense = "got along",
                pastParticiple = "gotten along",
                pos = Constant(
                    id = 1,
                    name = "Verb",
                    caption = "Verb",
                    type = "part_of_speech",
                ),
                type = Constant(
                    id = 2,
                    name = "Expression",
                    caption = "Expression",
                    type = "flashcard_type",
                ),
                createdAtMs = 1759300000000L,
                updatedAtMs = 1759305000000L,
                reviewCount = 4,
                lastReview = ReviewFalshcard(
                    id = 100,
                    quality = 5,
                    easeFactor = 2.5,
                    interval = 7,
                    repetitions = 3,
                    reviewDate = 1759290000000L,
                    thinkingTime = 3200,
                    answerTime = 4500,
                    totalTime = 7700,
                    createdAtMs = 1759290000000L,
                    flshcardId = 1L,
                    sessionId = 1L
                ),
                fileCount = 2,
                songs = emptyList(),
            ),
            onClick = {},
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}
