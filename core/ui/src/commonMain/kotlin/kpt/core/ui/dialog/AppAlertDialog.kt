package kpt.core.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.theme.KptTheme
import kpt.core.designsystem.theme.spacing

enum class DialogMode {
    Confirmation,
    Warning,
    Destructive,
}

@Composable
fun AppAlertDialog(
    mode: DialogMode = DialogMode.Confirmation,
    title: String,
    message: String,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val confirmColor = when (mode) {
        DialogMode.Confirmation -> MaterialTheme.colorScheme.primary
        DialogMode.Warning -> MaterialTheme.colorScheme.primary
        DialogMode.Destructive -> MaterialTheme.colorScheme.error
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Text(message)
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
            ) {
                Text(dismissText)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
            ) {
                Text(
                    text = confirmText,
                    color = confirmColor,
                )
            }
        },
    )
}

@Preview(
    name = "App Alert Dialogs",
    showBackground = true,
    widthDp = 500,
    heightDp = 900,
)
@Composable
private fun AppAlertDialogPreview() {
    val sp = MaterialTheme.spacing
    KptTheme {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            AppAlertDialog(
                mode = DialogMode.Confirmation,
                title = "Save changes?",
                message = "Do you want to save your changes before leaving this screen?",
                confirmText = "Save",
                dismissText = "Cancel",
                onDismiss = {},
                onConfirm = {},
            )
        }
    }
}