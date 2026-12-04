package kpt.feature.flashcard.list.details

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.composableWithStayTransitions

@Serializable
data class FlashcardViewRoute(
    val flashcardId: Long? = null,
)

fun NavController.navigateToFlashcardView(
    flashcardId: Long,
    navOptions: NavOptions? = null,
) {
    navigate(
        route = FlashcardViewRoute(
            flashcardId = flashcardId,
        ),
        navOptions = navOptions,
    )
}

fun NavGraphBuilder.flashcardViewDestination(
    onBackClick: () -> Unit,
) {
    composableWithStayTransitions<FlashcardViewRoute> { backStack ->
        val route = backStack.toRoute<FlashcardViewRoute>()

        FlashcardViewScreen(
            flashcardId = requireNotNull(route.flashcardId),
            onCloseClick = onBackClick
        )
    }
}