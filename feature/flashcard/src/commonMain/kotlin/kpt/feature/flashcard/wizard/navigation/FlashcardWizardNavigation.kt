package kpt.feature.flashcard.wizard.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.composableWithStayTransitions
import kpt.feature.flashcard.wizard.FlashcardWizardScreen
import androidx.navigation.toRoute

@Serializable
data class FlashcardWizardRoute(
    val flashcardId: Long? = null,
)




fun NavController.navigateToFlashcardWizard(
    flashcardId: Long? = null,
    navOptions: NavOptions? = null,
) {
    navigate(
        route = FlashcardWizardRoute(
            flashcardId = flashcardId,
        ),
        navOptions = navOptions,
    )
}

fun NavGraphBuilder.flashcardWizardDestination(
    onBackClick: () -> Unit,
) {
    composableWithStayTransitions<FlashcardWizardRoute> { backStack ->
        val route = backStack.toRoute<FlashcardWizardRoute>()

        FlashcardWizardScreen(
            flashcardId = route.flashcardId,
            onBackClick = onBackClick,
        )
    }
}