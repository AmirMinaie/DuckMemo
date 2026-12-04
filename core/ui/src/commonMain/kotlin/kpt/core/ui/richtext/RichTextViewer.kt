package kpt.core.ui.richtext

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichText

@Composable
fun RichTextViewer(
    value: String,
    modifier: Modifier = Modifier,
) {
    val state = rememberRichTextState()

    LaunchedEffect(value) {
        if (state.toHtml() != value) {
            state.setHtml(value)
        }
    }

    RichText(
        state = state,
        modifier = modifier,
    )
}