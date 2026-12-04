package kpt.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.theme.spacing
import kpt.feature.profile.generated.resources.Res
import kpt.feature.profile.generated.resources.screens_home_about_developer_paragraph_development_focus
import kpt.feature.profile.generated.resources.screens_home_about_developer_paragraph_introduction
import kpt.feature.profile.generated.resources.screens_home_about_developer_paragraph_project_motivation
import kpt.feature.profile.generated.resources.screens_home_about_developer_paragraph_vision
import kpt.feature.profile.generated.resources.screens_home_about_developer_title
import kpt.feature.profile.generated.resources.screens_home_about_duckmemo_paragraph_flashcards
import kpt.feature.profile.generated.resources.screens_home_about_duckmemo_paragraph_goal
import kpt.feature.profile.generated.resources.screens_home_about_duckmemo_paragraph_learning_philosophy
import kpt.feature.profile.generated.resources.screens_home_about_duckmemo_paragraph_welcome
import kpt.feature.profile.generated.resources.screens_home_about_duckmemo_paragraph_work_in_progress
import kpt.feature.profile.generated.resources.screens_home_about_duckmemo_title
import kpt.feature.profile.generated.resources.screens_home_contact_description
import kpt.feature.profile.generated.resources.screens_home_contact_email
import kpt.feature.profile.generated.resources.screens_home_contact_title
import kpt.feature.profile.generated.resources.screens_home_footer_thank_you
import kpt.feature.profile.generated.resources.screens_home_header_app_name
import kpt.feature.profile.generated.resources.screens_home_header_tagline
import kpt.feature.profile.generated.resources.screens_home_journey_paragraph_feedback
import kpt.feature.profile.generated.resources.screens_home_journey_paragraph_invitation
import kpt.feature.profile.generated.resources.screens_home_journey_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileScreen(
    modifier: Modifier = Modifier,
) {
    AboutDuckMemoScreen(
        modifier = modifier.fillMaxSize(),
    )
}

private data class AboutSection(
    val title: String,
    val description: String,
)

@Composable
fun AboutDuckMemoScreen(
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val sp = MaterialTheme.spacing

    val sections = listOf(
        AboutSection(
            title = stringResource(
                Res.string.screens_home_about_duckmemo_title,
            ),
            description = listOf(
                stringResource(
                    Res.string.screens_home_about_duckmemo_paragraph_welcome,
                ),
                stringResource(
                    Res.string.screens_home_about_duckmemo_paragraph_learning_philosophy,
                ),
                stringResource(
                    Res.string.screens_home_about_duckmemo_paragraph_goal,
                ),
                stringResource(
                    Res.string.screens_home_about_duckmemo_paragraph_flashcards,
                ),
                stringResource(
                    Res.string.screens_home_about_duckmemo_paragraph_work_in_progress,
                ),
            ).joinToString(separator = "\n\n"),
        ),
        AboutSection(
            title = stringResource(
                Res.string.screens_home_about_developer_title,
            ),
            description = listOf(
                stringResource(
                    Res.string.screens_home_about_developer_paragraph_introduction,
                ),
                stringResource(
                    Res.string.screens_home_about_developer_paragraph_project_motivation,
                ),
                stringResource(
                    Res.string.screens_home_about_developer_paragraph_development_focus,
                ),
                stringResource(
                    Res.string.screens_home_about_developer_paragraph_vision,
                ),
            ).joinToString(separator = "\n\n"),
        ),
        AboutSection(
            title = stringResource(
                Res.string.screens_home_journey_title,
            ),
            description = listOf(
                stringResource(
                    Res.string.screens_home_journey_paragraph_invitation,
                ),
                stringResource(
                    Res.string.screens_home_journey_paragraph_feedback,
                ),
            ).joinToString(separator = "\n\n"),
        ),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(sp.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(sp.lg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(sp.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(sp.sm),
                ) {
                    Text(
                        text = stringResource(
                            Res.string.screens_home_header_app_name,
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )

                    Text(
                        text = stringResource(
                            Res.string.screens_home_header_tagline,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // About sections
            sections.forEach { section ->
                AboutSectionCard(
                    section = section,
                )
            }

            // Contact section
            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(sp.lg),
                    verticalArrangement = Arrangement.spacedBy(sp.md),
                ) {
                    Text(
                        text = stringResource(
                            Res.string.screens_home_contact_title,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Text(
                        text = stringResource(
                            Res.string.screens_home_contact_description,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )

                    Button(
                        onClick = {
                            uriHandler.openUri(
                                "mailto:AmirMinaie1994@gmail.com",
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.screens_home_contact_email,
                            ),
                        )
                    }
                }
            }

            // Footer
            Text(
                text = stringResource(
                    Res.string.screens_home_footer_thank_you,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = sp.sm),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

}

@Composable
private fun AboutSectionCard(
    section: AboutSection,
) {
    val sp = MaterialTheme.spacing

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(sp.lg),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = section.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Justify,

                )
        }
    }
}

/**
 * A no-op URI handler for Preview.
 * It prevents Preview from depending on the actual platform URI handler.
 */
private object PreviewUriHandler : UriHandler {
    override fun openUri(uri: String) = Unit
}

@Composable
private fun AboutDuckMemoScreenPreviewContent() {
    MaterialTheme {
        CompositionLocalProvider(
            LocalUriHandler provides PreviewUriHandler,
        ) {
            AboutDuckMemoScreen(
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(
    name = "About DuckMemo - Phone",
    widthDp = 393,
    heightDp = 1500,
    showBackground = true,
)
@Composable
fun AboutDuckMemoScreenPhonePreview() {
    AboutDuckMemoScreenPreviewContent()
}

@Preview(
    name = "About DuckMemo - Wide Screen",
    widthDp = 900,
    heightDp = 900,
    showBackground = true,
)
@Composable
fun AboutDuckMemoScreenWidePreview() {
    AboutDuckMemoScreenPreviewContent()
}