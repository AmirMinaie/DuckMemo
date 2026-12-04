package kpt.feature.flashcard.review.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kpt.feature.flashcard.review.ReviewRoute
import kpt.feature.flashcard.review.ReviewScreen

fun NavGraphBuilder.reviewDestination(
    onBack: () -> Unit
) {
    composable<ReviewRoute> {
        ReviewScreen(
            onBack = onBack
        )
    }
}

fun NavController.navigateToReview(
    navOptions: NavOptions? = null,
) {
    navigate(
        route = ReviewRoute,
        navOptions = navOptions,
    )
}
