package kpt.core.ui.richtext

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.OutlinedRichTextEditor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RichTextEditor(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    showToolbar: Boolean = true,
) {
    val state = rememberRichTextState()

    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    /*
     * Parent -> Editor
     *
     * Whenever the value owned by the parent changes, update the editor state.
     */
    LaunchedEffect(value) {
        if (state.toHtml() != value) {
            state.setHtml(value)
        }
    }

    /*
     * Editor -> Parent
     *
     * IMPORTANT:
     * Observe annotatedString, not state.toHtml() directly.
     * Compose Rich Editor documents annotatedString as the observable
     * state for content changes.
     */
    LaunchedEffect(state) {
        snapshotFlow {
            state.annotatedString
        }
            .map {
                state.toHtml()
            }
            .distinctUntilChanged()
            .collect { html ->
                if (html != currentValue) {
                    currentOnValueChange(html)
                }
            }
    }

    Column(
        modifier = modifier,
    ) {
        if (showToolbar) {
            RichTextEditorToolbar(
                state = state,
            )
        }

        OutlinedRichTextEditor(
            state = state,
            modifier = Modifier.fillMaxWidth(),
            label = label?.let {
                {
                    Text(it)
                }
            },
        )
    }
}