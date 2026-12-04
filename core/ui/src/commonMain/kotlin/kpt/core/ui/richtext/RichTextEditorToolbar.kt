package kpt.core.ui.richtext

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.model.RichTextState
import kpt.core.designsystem.icon.AppIcons

@Composable
internal fun RichTextEditorToolbar(
    state: RichTextState,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {

        IconButton(
            onClick = {
                state.history.undo()
            },
        ) {
            Icon(
                imageVector = AppIcons.Undo,
                contentDescription = "Undo",
            )
        }

        IconButton(
            onClick = {
                state.history.redo()
            },
        ) {
            Icon(
                imageVector = AppIcons.Redo,
                contentDescription = "Redo",
            )
        }

        IconButton(
            onClick = {
                state.toggleSpanStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatBold,
                contentDescription = "Bold",
            )
        }

        IconButton(
            onClick = {
                state.toggleSpanStyle(
                    SpanStyle(
                        fontStyle = FontStyle.Italic,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatItalic,
                contentDescription = "Italic",
            )
        }

        IconButton(
            onClick = {
                state.toggleSpanStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.Underline,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatUnderlined,
                contentDescription = "Underline",
            )
        }

        IconButton(
            onClick = {
                state.toggleSpanStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.LineThrough,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatStrikethrough,
                contentDescription = "Strikethrough",
            )
        }

        IconButton(
            onClick = {
                state.toggleUnorderedList()
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatListBulleted,
                contentDescription = "Bulleted list",
            )
        }

        IconButton(
            onClick = {
                state.toggleOrderedList()
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatListNumbered,
                contentDescription = "Numbered list",
            )
        }

        IconButton(
            onClick = {
                state.toggleParagraphStyle(
                    ParagraphStyle(
                        textAlign = TextAlign.Left,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatAlignLeft,
                contentDescription = "Align left",
            )
        }

        IconButton(
            onClick = {
                state.toggleParagraphStyle(
                    ParagraphStyle(
                        textAlign = TextAlign.Center,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatAlignCenter,
                contentDescription = "Align center",
            )
        }

        IconButton(
            onClick = {
                state.toggleParagraphStyle(
                    ParagraphStyle(
                        textAlign = TextAlign.Right,
                    ),
                )
            },
        ) {
            Icon(
                imageVector = AppIcons.FormatAlignRight,
                contentDescription = "Align right",
            )
        }
    }
}