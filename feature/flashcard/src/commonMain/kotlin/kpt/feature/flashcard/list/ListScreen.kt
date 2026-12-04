package kpt.feature.flashcard.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.KptTheme
import kpt.core.designsystem.theme.spacing
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.FlashcardFilter
import kpt.core.model.flashcard.FlashcardQuery
import kpt.core.model.review.ReviewFalshcard
import kpt.core.ui.dialog.AppAlertDialog
import kpt.core.ui.dialog.DialogMode
import kpt.core.ui.scaffold.KptScaffold
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_list_add_content_description
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_list_delete_confirm
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_list_delete_message
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_list_delete_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_cancel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun FlashcardScreen(
    modifier: Modifier = Modifier,
    onAddFlashcardClick: () -> Unit,
    onEditFlashcardClick: (Long) -> Unit,
    onViewFlashcardClick: (Long) -> Unit,
    viewModel: ListViewModel = koinViewModel(),
) {
    val flashcards = viewModel.flashcards.collectAsLazyPagingItems()
    val query by viewModel.flashcardQuery.collectAsState()

    FlashcardScreenContent(
        flashcards = flashcards,
        query = query,
        onSearchTextChange = viewModel::updateSearchText,
        onSearchAllFieldsChange = viewModel::updateSearchAllFields,
        onFilterSelected = viewModel::updateFilter,
        onAddFlashcardClick = onAddFlashcardClick,
        onEditFlashcardClick = onEditFlashcardClick,
        onViewFlashcardClick = onViewFlashcardClick,
        onDeleteFlashcardClick = viewModel::onDeleteFlashcardClick,
        modifier = modifier.fillMaxSize(),
    )
}

@Composable
internal fun FlashcardScreenContent(
    flashcards: LazyPagingItems<Flashcard>,
    query: FlashcardQuery,
    onSearchTextChange: (String) -> Unit,
    onSearchAllFieldsChange: (Boolean) -> Unit,
    onFilterSelected: (FlashcardFilter) -> Unit,
    onAddFlashcardClick: () -> Unit,
    onEditFlashcardClick: (Long) -> Unit,
    onDeleteFlashcardClick: (Long) -> Unit,
    onViewFlashcardClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing

    var flashcardPendingDelete by remember {
        mutableStateOf<Flashcard?>(null)
    }

    KptScaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddFlashcardClick,
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = stringResource(
                        Res.string.screens_home_flashcard_list_add_content_description,
                    ),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            FlashcardSearchField(
                query = query.searchText,
                searchAllFields = query.searchAllFields,
                onQueryChange = onSearchTextChange,
                onSearchAllFieldsChange = onSearchAllFieldsChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = sp.lg,
                        vertical = sp.sm,
                    ),
            )

            FilterTabs(
                tabs = FlashcardFilter.entries,
                selectedKey = query.filter,
                onTabSelected = onFilterSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = sp.lg,
                        end = sp.lg,
                        bottom = sp.sm,
                    ),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    horizontal = sp.lg,
                    vertical = sp.sm,
                ),
                verticalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                items(
                    count = flashcards.itemCount,
                    key = { index ->
                        flashcards.peek(index)?.id ?: index
                    },
                    contentType = {
                        "flashcard"
                    },
                ) { index ->
                    flashcards[index]?.let { flashcard ->
                        FlashcardListItem(
                            flashcard = flashcard,
                            onClick = {
                                onViewFlashcardClick(flashcard.id)
                            },
                            onEditClick = {
                                onEditFlashcardClick(flashcard.id)
                            },
                            onDeleteClick = {
                                flashcardPendingDelete = flashcard
                            },
                        )
                    }
                }
            }
        }

        flashcardPendingDelete?.let { flashcard ->
            AppAlertDialog(
                mode = DialogMode.Destructive,
                title = stringResource(
                    Res.string.screens_home_flashcard_list_delete_title,
                ),
                message = stringResource(
                    Res.string.screens_home_flashcard_list_delete_message,
                    flashcard.title,
                ),
                confirmText = stringResource(
                    Res.string.screens_home_flashcard_list_delete_confirm,
                ),
                dismissText = stringResource(
                    Res.string.screens_home_flashcard_cancel,
                ),
                onDismiss = {
                    flashcardPendingDelete = null
                },
                onConfirm = {
                    onDeleteFlashcardClick(flashcard.id)
                    flashcardPendingDelete = null
                },
            )
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 700,
    heightDp = 900,
)
@Composable
private fun FlashcardScreenContentPreview() {
    val flashcards = flowOf(
        PagingData.from(
            listOf(
                Flashcard(
                    id = 1L,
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
                        id = 101,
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
                        sessionId = null,
                    ),
                    fileCount = 2,
                    songs = emptyList(),
                ),
                Flashcard(
                    id = 2L,
                    title = "Look after",
                    pronunciation = "/lʊk ˈæftər/",
                    definition = "To take care of someone or something.",
                    example = "Can you look after my dog while I'm away?",
                    collocation = "look after someone",
                    pastTense = "looked after",
                    pastParticiple = "looked after",
                    pos = Constant(
                        id = 1,
                        name = "Verb",
                        caption = "Verb",
                        type = "part_of_speech",
                    ),
                    type = Constant(
                        id = 2,
                        name = "Phrasal Verb",
                        caption = "Phrasal Verb",
                        type = "flashcard_type",
                    ),
                    createdAtMs = 1759200000000L,
                    updatedAtMs = 1759250000000L,
                    reviewCount = 2,
                    lastReview = ReviewFalshcard(
                        id = 102,
                        quality = 4,
                        easeFactor = 2.3,
                        interval = 3,
                        repetitions = 2,
                        reviewDate = 1759280000000L,
                        thinkingTime = 2800,
                        answerTime = 4100,
                        totalTime = 6900,
                        createdAtMs = 1759290000000L,
                        flshcardId = 2L,
                        sessionId = null,
                    ),
                    fileCount = 1,
                    songs = emptyList(),
                ),
                Flashcard(
                    id = 3L,
                    title = "Make up",
                    pronunciation = "/meɪk ʌp/",
                    definition =
                        "To invent something or become friends again after an argument.",
                    example = "They made up after the argument.",
                    collocation = "make up an excuse",
                    pastTense = "made up",
                    pastParticiple = "made up",
                    pos = Constant(
                        id = 1,
                        name = "Verb",
                        caption = "Verb",
                        type = "part_of_speech",
                    ),
                    type = Constant(
                        id = 2,
                        name = "Phrasal Verb",
                        caption = "Phrasal Verb",
                        type = "flashcard_type",
                    ),
                    createdAtMs = 1759100000000L,
                    updatedAtMs = 1759180000000L,
                    reviewCount = 6,
                    lastReview = ReviewFalshcard(
                        id = 103,
                        quality = 5,
                        easeFactor = 2.7,
                        interval = 14,
                        repetitions = 5,
                        reviewDate = 1759270000000L,
                        thinkingTime = 2100,
                        answerTime = 3800,
                        totalTime = 5900,
                        createdAtMs = 1759290000000L,
                        flshcardId = 3L,
                        sessionId = null,
                    ),
                    fileCount = 0,
                    songs = emptyList(),
                ),
                Flashcard(
                    id = 4L,
                    title = "Reliable",
                    pronunciation = "/rɪˈlaɪəbəl/",
                    definition = "Able to be trusted or depended on.",
                    example =
                        "She is one of the most reliable people on the team.",
                    collocation = "highly reliable",
                    pastTense = "",
                    pastParticiple = "",
                    pos = Constant(
                        id = 3,
                        name = "Adjective",
                        caption = "Adjective",
                        type = "part_of_speech",
                    ),
                    type = Constant(
                        id = 1,
                        name = "Word",
                        caption = "Word",
                        type = "flashcard_type",
                    ),
                    createdAtMs = 1759000000000L,
                    updatedAtMs = 1759050000000L,
                    reviewCount = 0,
                    lastReview = null,
                    fileCount = 0,
                    songs = emptyList(),
                ),
            ),
        ),
    ).collectAsLazyPagingItems()

    KptTheme {
        FlashcardScreenContent(
            flashcards = flashcards,
            query = FlashcardQuery(),
            onSearchTextChange = {},
            onSearchAllFieldsChange = {},
            onFilterSelected = {},
            onAddFlashcardClick = {},
            onEditFlashcardClick = {},
            onViewFlashcardClick = {},
            onDeleteFlashcardClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}