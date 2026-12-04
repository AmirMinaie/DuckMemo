package kpt.feature.flashcard.list

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.composableWithStayTransitions
import androidx.compose.ui.Modifier

@Serializable
data object FlashcardRoute

fun NavController.navigateToflashcard(
    navOptions: NavOptions? = null,
) = navigate(
    FlashcardRoute,
    navOptions,
)

fun NavGraphBuilder.flashcardDestination(
    onAddFlashcardClick: () -> Unit,
    onEditFlashcardClick: (Long) -> Unit,
    onViewFlashcardClick: (Long) -> Unit,
) {
    composableWithStayTransitions<FlashcardRoute> {
        FlashcardScreen(
            onAddFlashcardClick = onAddFlashcardClick,
            onEditFlashcardClick = onEditFlashcardClick,
            onViewFlashcardClick = onViewFlashcardClick,
            modifier = Modifier,
        )
    }
}