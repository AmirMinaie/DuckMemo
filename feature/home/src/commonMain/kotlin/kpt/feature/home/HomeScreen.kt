package kpt.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.base.store.screen.ScreenState
import kpt.core.designsystem.theme.spacing
import kpt.feature.home.generated.resources.Res
import kpt.feature.home.generated.resources.screens_home_app_title
import kpt.feature.home.generated.resources.screens_home_auth_error
import kpt.feature.home.generated.resources.screens_home_empty
import kpt.feature.home.generated.resources.screens_home_flashcard_library_label
import kpt.feature.home.generated.resources.screens_home_loading
import kpt.feature.home.generated.resources.screens_home_offline_error
import kpt.feature.home.generated.resources.screens_home_review_activity_label
import kpt.feature.home.generated.resources.screens_home_retry
import kpt.feature.home.generated.resources.screens_home_section_error
import kpt.feature.home.generated.resources.screens_home_settings_cd
import kpt.feature.home.generated.resources.screens_home_today_review_label
import kpt.feature.home.ui.FlashcardLibrarySection
import kpt.feature.home.ui.ReviewHeatmapSection
import kpt.feature.home.ui.TodayReviewSection
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HomeScreen(
    onSettingsClick: () -> Unit,
    onStartReview: () -> Unit = {},
    onReviewDateClick: (LocalDate) -> Unit = {},
) {
    val viewModel: HomeViewModel = koinViewModel()
    val uiState by viewModel.stateFlow.collectAsState()

    HomeScreenContent(
        state = uiState,
        onSettingsClick = onSettingsClick,
        onStartReview = onStartReview,
        onReviewDateClick = onReviewDateClick,
        onRetryTodayReview = { viewModel.trySendAction(HomeAction.RetryTodayReview) },
        onRetryrReviewCounts = { viewModel.trySendAction(HomeAction.RetryReviewCounts) },
        onRetryFlashcardLibrary = { viewModel.trySendAction(HomeAction.RetryFlashcardLibrary) },

        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
    state: HomeUiState,
    onSettingsClick: () -> Unit,
    onStartReview: () -> Unit,
    onReviewDateClick: (LocalDate) -> Unit,
    onRetryTodayReview: () -> Unit,
    onRetryrReviewCounts: () -> Unit,
    onRetryFlashcardLibrary: () -> Unit,
) {
    val sp = MaterialTheme.spacing

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            Res.string.screens_home_app_title,
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                },
                actions = {
                    IconButton(
                        onClick = onSettingsClick,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(
                                Res.string.screens_home_settings_cd,
                            ),
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = sp.lg,
                    vertical = sp.md,
                ),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            HomeSectionRenderer(
                state = state.reviewCounts,
                title = stringResource(Res.string.screens_home_review_activity_label),
                onRetry = onRetryrReviewCounts,
            ) { reviewCounts ->
                ReviewHeatmapSection(
                    reviewCounts = reviewCounts,
                    onDateClick = onReviewDateClick,
                )
            }

            HomeSectionRenderer(
                state = state.todayReview,
                title = stringResource(
                    Res.string.screens_home_today_review_label,
                ),
                onRetry = onRetryTodayReview,
            ) { todayReview ->
                TodayReviewSection(
                    state = todayReview,
                    onStartReview = onStartReview,
                )
            }

            HomeSectionRenderer(
                state = state.flashcardLibrary,
                title = stringResource(
                    Res.string.screens_home_flashcard_library_label,
                ),
                onRetry = onRetryFlashcardLibrary,
            ) { flashcardLibrary ->
                FlashcardLibrarySection(
                    state = flashcardLibrary,
                )
            }
        }
    }
}

@Composable
private fun <T> HomeSectionRenderer(
    state: ScreenState<T>,
    title: String,
    onRetry: () -> Unit,
    content: @Composable (T) -> Unit,
) {
    when (state) {
        ScreenState.Loading -> {
            HomeSectionStatusCard(
                title = title,
                message = stringResource(
                    Res.string.screens_home_loading,
                ),
                isLoading = true,
            )
        }

        ScreenState.Empty -> {
            HomeSectionStatusCard(
                title = title,
                message = stringResource(
                    Res.string.screens_home_empty,
                ),
            )
        }

        is ScreenState.Content -> {
            content(state.data)
        }

        is ScreenState.Error -> {
            HomeSectionStatusCard(
                title = title,
                message = stringResource(
                    Res.string.screens_home_section_error,
                ),
                isError = true,
                onRetry = onRetry,
            )
        }

        is ScreenState.NoNetwork -> {
            HomeSectionStatusCard(
                title = title,
                message = stringResource(
                    Res.string.screens_home_offline_error,
                ),
                isError = true,
                onRetry = onRetry,
            )
        }

        ScreenState.Unauthenticated -> {
            HomeSectionStatusCard(
                title = title,
                message = stringResource(
                    Res.string.screens_home_auth_error,
                ),
                isError = true,
            )
        }
    }
}

/**
 * Shared status card for loading, empty and error states.
 */
@Composable
private fun HomeSectionStatusCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    isError: Boolean = false,
    onRetry: (() -> Unit)? = null,
) {
    val sp = MaterialTheme.spacing
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(sp.lg),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                }

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) {
                        colorScheme.error
                    } else {
                        colorScheme.onSurfaceVariant
                    },
                )
            }

            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                    )

                    Spacer(
                        modifier = Modifier.width(sp.sm),
                    )

                    Text(
                        text = stringResource(
                            Res.string.screens_home_retry,
                        ),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    HomeScreenContent(
        state = HomeUiState.sample(),
        onSettingsClick = {},
        onStartReview = {},
        onReviewDateClick = {},
        onRetryTodayReview = { },
        onRetryrReviewCounts = {},
        onRetryFlashcardLibrary = {}
    )
}

@Preview
@Composable
private fun HomeScreenLoadingPreview() {
    HomeScreenContent(
        state = HomeUiState(),
        onSettingsClick = {},
        onStartReview = {},
        onReviewDateClick = {},
        onRetryTodayReview = { },
        onRetryrReviewCounts = {},
        onRetryFlashcardLibrary = {}
    )
}

@Preview
@Composable
private fun HomeScreenErrorPreview() {
    HomeScreenContent(
        state = HomeUiState.sample().copy(
            reviewCounts = ScreenState.Error(
                error = IllegalStateException("Preview error"),
            ),
            todayReview = ScreenState.Loading,
        ),
        onSettingsClick = {},
        onStartReview = {},
        onReviewDateClick = {},
        onRetryTodayReview = {},
        onRetryrReviewCounts = {},
        onRetryFlashcardLibrary = { }
    )
}