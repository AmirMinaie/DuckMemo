package cmp.navigation.authenticatednavbar

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navOptions
import cmp.navigation.ui.KptRootScaffold
import cmp.navigation.ui.ScaffoldNavigationData
import cmp.navigation.ui.logDestinationChanged
import cmp.navigation.ui.rememberKptNavController
import kpt.core.base.analytics.rememberAnalyticsHelper
import kpt.core.base.designsystem.theme.motion
import kpt.core.base.ui.effects.EventsEffect
import kpt.core.base.ui.util.RootTransitionProviders
import kpt.core.ui.NavigationItem
import kpt.feature.flashcard.list.details.flashcardViewDestination
import kpt.feature.flashcard.list.details.navigateToFlashcardView
import kpt.feature.flashcard.list.flashcardDestination
import kpt.feature.flashcard.list.navigateToflashcard
import kpt.feature.flashcard.wizard.navigation.flashcardWizardDestination
import kpt.feature.flashcard.wizard.navigation.navigateToFlashcardWizard
import kpt.feature.flashcard.review.navigation.navigateToReview
import kpt.feature.flashcard.review.navigation.reviewDestination
import kpt.feature.home.HomeDestination
import kpt.feature.home.homeGraph
import kpt.feature.home.navigateToHome
import kpt.feature.profile.navigateToProfile
import kpt.feature.profile.profileDestination
import kotlinx.collections.immutable.persistentListOf
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AuthenticatedNavbarNavigationScreen(
    navigateToSettingsScreen: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberKptNavController(
        name = "AuthenticatedNavbarScreen",
    ),
    viewModel: AuthenticatedNavbarNavigationViewModel = koinViewModel(),
) {
    val analyticsHelper = rememberAnalyticsHelper()

    EventsEffect(eventFlow = viewModel.eventFlow) { event ->
        navController.apply {
            when (event) {
                AuthenticatedNavBarEvent.NavigateToHomeScreen -> {
                    analyticsHelper.logDestinationChanged(
                        event.tab.startDestinationRoute,
                    )

                    navigateToTabOrRoot(
                        tabToNavigateTo = event.tab,
                    ) {
                        navigateToHome(navOptions = it)
                    }
                }

                AuthenticatedNavBarEvent.NavigateToProfileScreen -> {
                    analyticsHelper.logDestinationChanged(
                        event.tab.startDestinationRoute,
                    )

                    navigateToTabOrRoot(
                        tabToNavigateTo = event.tab,
                    ) {
                        navigateToProfile(navOptions = it)
                    }
                }
            }
        }
    }

    AuthenticatedNavbarNavigationScreenContent(
        navController = navController,
        modifier = modifier,
        navigateToSettingsScreen = navigateToSettingsScreen,
        onAction = remember(viewModel) {
            { viewModel.trySendAction(it) }
        },
    )
}

@Composable
internal fun AuthenticatedNavbarNavigationScreenContent(
    navController: NavHostController,
    navigateToSettingsScreen: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember {
        SnackbarHostState()
    },
    onAction: (AuthenticatedNavBarAction) -> Unit,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    // Shared navigation for the Review tab and Home's Start Review action.
    val navigateToReviewTab: () -> Unit = {
        navController.navigateToTabOrRoot(
            tabToNavigateTo = AuthenticatedNavBarTabItem.ReviewTab,
        ) { options ->
            navController.navigateToReview(
                navOptions = options,
            )
        }
    }

    val navigationItems = persistentListOf<NavigationItem>(
        AuthenticatedNavBarTabItem.HomeTab,
        AuthenticatedNavBarTabItem.FlashcardsTab,
        AuthenticatedNavBarTabItem.ProfileTab,
    )

    KptRootScaffold(
        contentWindowInsets = WindowInsets(0.dp),
        navigationData = ScaffoldNavigationData(
            navigationItems = navigationItems,

            selectedNavigationItem = navigationItems.find {
                navBackStackEntry.isCurrentRoute(
                    route = it.graphRoute,
                )
            },

            onNavigationClick = { navigationItem ->
                when (navigationItem) {
                    is AuthenticatedNavBarTabItem.HomeTab -> {
                        onAction(
                            AuthenticatedNavBarAction.HomeTabClick,
                        )
                    }

                    is AuthenticatedNavBarTabItem.FlashcardsTab -> {
                        navController.apply {
                            navigateToTabOrRoot(
                                tabToNavigateTo = navigationItem,
                            ) {
                                navigateToflashcard(
                                    navOptions = it,
                                )
                            }
                        }
                    }

                    is AuthenticatedNavBarTabItem.ProfileTab -> {
                        onAction(
                            AuthenticatedNavBarAction.SettingsTabClick,
                        )
                    }
                }
            },

            shouldShowNavigation = navigationItems.any {
                navBackStackEntry.isCurrentRoute(
                    route = it.startDestinationRoute,
                )
            },
        ),

        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
            )
        },

        modifier = modifier,
    ) {
        // The Scaffold handles the bottom navigation and IME insets.
        // Resolve motion tokens from the current theme.
        val motion = MaterialTheme.motion

        NavHost(
            navController = navController,
            startDestination = HomeDestination,

            // Bottom-tab navigation uses the Material 3 fade-through pattern.
            enterTransition = RootTransitionProviders.Kpt.Enter.fadeThrough(motion),
            exitTransition = RootTransitionProviders.Kpt.Exit.fadeThrough(motion),
            popEnterTransition = RootTransitionProviders.Kpt.Enter.fadeThrough(motion),
            popExitTransition = RootTransitionProviders.Kpt.Exit.fadeThrough(motion),
        ) {
            // Home
            homeGraph(
                onSettingsClick = navigateToSettingsScreen,
                onStartReview = navigateToReviewTab,
            )

            // Flashcard list
            flashcardDestination(
                onAddFlashcardClick = {
                    navController.navigateToFlashcardWizard()
                },

                onEditFlashcardClick = { flashcardId ->
                    navController.navigateToFlashcardWizard(
                        flashcardId,
                    )
                },

                onViewFlashcardClick = { flashcardId ->
                    navController.navigateToFlashcardView(
                        flashcardId,
                    )
                },
            )

            // Flashcard creation and editing
            flashcardWizardDestination(
                onBackClick = {
                    navController.popBackStack()
                },
            )

            // Flashcard details
            flashcardViewDestination(
                onBackClick = {
                    navController.popBackStack()
                },
            )

            // Review
            reviewDestination(
                onBack = {
                    navController.popBackStack()
                },
            )

            // Profile
            profileDestination()
        }
    }
}

private fun NavController.navigateToTabOrRoot(
    tabToNavigateTo: AuthenticatedNavBarTabItem,
    navigate: (NavOptions) -> Unit,
) {
    if (tabToNavigateTo.startDestinationRoute == currentDestination?.route) {
        return
    } else if (currentDestination?.parent?.route == tabToNavigateTo.graphRoute) {
        popBackStack(
            route = tabToNavigateTo.startDestinationRoute,
            inclusive = false,
        )
    } else {
        navigate(
            navOptions {
                popUpTo(
                    graph.findStartDestination().id,
                ) {
                    saveState = true
                }

                launchSingleTop = true
                restoreState = true
            },
        )
    }
}

private fun NavBackStackEntry?.isCurrentRoute(
    route: String,
): Boolean = this?.destination?.hierarchy?.any {
    it.route == route
} == true