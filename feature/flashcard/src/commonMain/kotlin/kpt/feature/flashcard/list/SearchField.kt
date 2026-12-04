package kpt.feature.flashcard.list

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kpt.core.designsystem.theme.spacing
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_menu_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_placeholder
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_scope_all_fields
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_scope_all_fields_description
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_scope_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_scope_title_description
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_search_scope_title_only
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun FlashcardSearchField(
    query: String,
    searchAllFields: Boolean,
    onQueryChange: (String) -> Unit,
    onSearchAllFieldsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
) {
    val sp = MaterialTheme.spacing

    val placeholderText = placeholder ?: stringResource(
        Res.string.screens_home_flashcard_search_placeholder,
    )

    val allFieldsText = stringResource(
        Res.string.screens_home_flashcard_search_scope_all_fields,
    )

    val titleText = stringResource(
        Res.string.screens_home_flashcard_search_scope_title,
    )

    var scopeMenuExpanded by remember {
        mutableStateOf(false)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = sp.sm),
            horizontalArrangement = Arrangement.spacedBy(sp.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchIcon(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                ),
                cursorBrush = SolidColor(
                    MaterialTheme.colorScheme.primary,
                ),
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholderText,
                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        innerTextField()
                    }
                },
            )

            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable {
                            onQueryChange("")
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "×",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 20.sp,
                    )
                }
            }

            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            scopeMenuExpanded = true
                        }
                        .padding(
                            horizontal = sp.xs,
                            vertical = sp.xs,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(sp.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (searchAllFields) {
                            allFieldsText
                        } else {
                            titleText
                        },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )

                    Text(
                        text = "⌄",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp,
                    )
                }

                DropdownMenu(
                    expanded = scopeMenuExpanded,
                    onDismissRequest = {
                        scopeMenuExpanded = false
                    },
                    modifier = Modifier.widthIn(min = 220.dp),
                ) {
                    Text(
                        text = stringResource(
                            Res.string.screens_home_flashcard_search_menu_title,
                        ),
                        modifier = Modifier.padding(
                            start = sp.lg,
                            top = sp.sm,
                            bottom = sp.xs,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    DropdownMenuItem(
                        text = {
                            ScopeOptionText(
                                title = stringResource(
                                    Res.string.screens_home_flashcard_search_scope_title_only,
                                ),
                                description = stringResource(
                                    Res.string.screens_home_flashcard_search_scope_title_description,
                                ),
                            )
                        },
                        onClick = {
                            onSearchAllFieldsChange(false)
                            scopeMenuExpanded = false
                        },
                        trailingIcon = {
                            if (!searchAllFields) {
                                SelectedMark()
                            }
                        },
                        contentPadding = PaddingValues(
                            horizontal = sp.md,
                        ),
                    )

                    DropdownMenuItem(
                        text = {
                            ScopeOptionText(
                                title = allFieldsText,
                                description = stringResource(
                                    Res.string.screens_home_flashcard_search_scope_all_fields_description,
                                ),
                            )
                        },
                        onClick = {
                            onSearchAllFieldsChange(true)
                            scopeMenuExpanded = false
                        },
                        trailingIcon = {
                            if (searchAllFields) {
                                SelectedMark()
                            }
                        },
                        contentPadding = PaddingValues(
                            horizontal = sp.md,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScopeOptionText(
    title: String,
    description: String,
) {
    val sp = MaterialTheme.spacing

    Column(
        verticalArrangement = Arrangement.spacedBy(sp.xs),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SelectedMark() {
    Text(
        text = "✓",
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
    )
}

@Composable
private fun SearchIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.6.dp.toPx()

        drawCircle(
            color = color,
            radius = size.minDimension * 0.29f,
            center = Offset(
                x = size.width * 0.39f,
                y = size.height * 0.39f,
            ),
            style = Stroke(width = strokeWidth),
        )

        drawLine(
            color = color,
            start = Offset(
                x = size.width * 0.59f,
                y = size.height * 0.59f,
            ),
            end = Offset(
                x = size.width * 0.86f,
                y = size.height * 0.86f,
            ),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Preview
@Composable
private fun FlashcardSearchFieldPreview() {
    val sp = MaterialTheme.spacing

    MaterialTheme {
        Surface {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(sp.lg),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                FlashcardSearchField(
                    query = "",
                    searchAllFields = false,
                    onQueryChange = {},
                    onSearchAllFieldsChange = {},
                )

                FlashcardSearchField(
                    query = "improve",
                    searchAllFields = true,
                    onQueryChange = {},
                    onSearchAllFieldsChange = {},
                )
            }
        }
    }
}