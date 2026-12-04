package kpt.feature.flashcard.review.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing

@Composable
internal fun ReviewStatusCard(
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val sp = MaterialTheme.spacing

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = sp.none,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(sp.xl),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            if (onBack != null) {
                TextButton(
                    onClick = onBack,
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(
                        horizontal = sp.sm,
                        vertical = sp.xs,
                    ),
                ) {
                    Icon(
                        imageVector = AppIcons.ArrowBack,
                        contentDescription = null,
                    )

                    Spacer(modifier = Modifier.width(sp.xs))

                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(sp.xs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            content()
        }
    }
}

@Preview
@Composable
private fun EmptyContentPreview() {
    ReviewStatusCard(
        title = "No cards to review",
        description = "There are currently no cards to review. " +
                "Add cards or check your review selection, then try again.",
        onBack = {},
    )
}