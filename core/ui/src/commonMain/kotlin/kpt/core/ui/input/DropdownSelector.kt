package kpt.core.ui.input

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelector(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T) -> Unit,
    itemLabel: (T) -> String,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: StringResource? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        DropdownSelectorTextField(
            selectedItem = selectedItem,
            itemLabel = itemLabel,
            label = label,
            placeholder = placeholder,
            enabled = enabled,
            expanded = expanded,
            isError = isError,
            errorMessage = errorMessage,
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(text = itemLabel(item))
                    },
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    },
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ExposedDropdownMenuBoxScope.DropdownSelectorTextField(
    selectedItem: T?,
    itemLabel: (T) -> String,
    label: String?,
    placeholder: String?,
    enabled: Boolean,
    expanded: Boolean,
    isError: Boolean,
    errorMessage: StringResource?,
) {
    OutlinedTextField(
        value = selectedItem?.let(itemLabel).orEmpty(),
        onValueChange = {},
        readOnly = true,
        enabled = enabled,
        singleLine = true,
        isError = isError,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        supportingText = if (isError && errorMessage != null) {
            {
                Text(
                    text = stringResource( errorMessage)
                )
            }
        } else {
            null
        },
        trailingIcon = {
            ExposedDropdownMenuDefaults.TrailingIcon(
                expanded = expanded,
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .menuAnchor(
                type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                enabled = enabled,
            ),
    )
}

@Preview(
    name = "Dropdown - Normal",
    showBackground = true,
    widthDp = 500,
)
@Composable
private fun DropdownSelectorNormalPreview() {
    MaterialTheme {
        var selectedItem by remember {
            mutableStateOf(
                FlashcardType(
                    caption = "Word",
                ),
            )
        }

        DropdownSelector(
            items = listOf(
                FlashcardType("Word"),
                FlashcardType("Grammar"),
                FlashcardType("Phrase"),
            ),
            selectedItem = selectedItem,
            onItemSelected = { selectedItem = it },
            itemLabel = { it.caption },
            modifier = Modifier.fillMaxWidth(),
            label = "Type",
            placeholder = "Select type",
        )
    }
}

@Preview(
    name = "Dropdown - Error",
    showBackground = true,
    widthDp = 500,
)
@Composable
private fun DropdownSelectorErrorPreview() {
    MaterialTheme {
        DropdownSelector(
            items = listOf(
                FlashcardType("Word"),
                FlashcardType("Grammar"),
                FlashcardType("Phrase"),
            ),
            selectedItem = null,
            onItemSelected = {},
            itemLabel = { it.caption },
            modifier = Modifier.fillMaxWidth(),
            label = "Type",
            placeholder = "Select type",
            isError = true,
            errorMessage = null,
        )
    }
}

private data class FlashcardType(
    val caption: String,
)