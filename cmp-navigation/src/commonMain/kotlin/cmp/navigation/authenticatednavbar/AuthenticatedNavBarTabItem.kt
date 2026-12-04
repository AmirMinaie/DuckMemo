/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package cmp.navigation.authenticatednavbar

import androidx.compose.ui.graphics.vector.ImageVector
import cmp.navigation.generated.resources.Res
import cmp.navigation.generated.resources.home
import cmp.navigation.generated.resources.profile
import cmp.navigation.generated.resources.review
import cmp.navigation.utils.toObjectNavigationRoute
import kpt.core.designsystem.icon.AppIcons
import kpt.core.ui.NavigationItem
import kpt.feature.home.HomeDestination
import kpt.feature.home.HomeRoute
import kpt.feature.profile.ProfileRoute
import org.jetbrains.compose.resources.StringResource
import cmp.navigation.generated.resources.flashcards
import kpt.feature.flashcard.list.FlashcardRoute
import kpt.feature.flashcard.review.ReviewRoute

sealed class AuthenticatedNavBarTabItem : NavigationItem {

    data object HomeTab : AuthenticatedNavBarTabItem() {
        override val selectedIcon: ImageVector
            get() = AppIcons.HomeBoarder
        override val icon: ImageVector
            get() = AppIcons.Home
        override val labelRes: StringResource
            get() = Res.string.home
        override val contentDescriptionRes: StringResource
            get() = Res.string.home
        override val graphRoute: String
            get() = HomeDestination.toObjectNavigationRoute()
        override val startDestinationRoute: String
            get() = HomeRoute.toObjectNavigationRoute()
        override val testTag: String
            get() = "HomeTab"
    }

    data object FlashcardsTab : AuthenticatedNavBarTabItem() {

        override val selectedIcon: ImageVector
            get() = AppIcons.FlashcardsSelected

        override val icon: ImageVector
            get() = AppIcons.Flashcards

        override val labelRes: StringResource
            get() = Res.string.flashcards

        override val contentDescriptionRes: StringResource
            get() = Res.string.flashcards

        override val graphRoute: String
            get() = FlashcardRoute.toObjectNavigationRoute()

        override val startDestinationRoute: String
            get() = FlashcardRoute.toObjectNavigationRoute()

        override val testTag: String
            get() = "FlashcardsTab"
    }

    data object ProfileTab : AuthenticatedNavBarTabItem() {
        override val selectedIcon: ImageVector
            get() = AppIcons.ProfileBoarder
        override val icon: ImageVector
            get() = AppIcons.Profile
        override val labelRes: StringResource
            get() = Res.string.profile
        override val contentDescriptionRes: StringResource
            get() = Res.string.profile
        override val graphRoute: String
            get() = ProfileRoute.toObjectNavigationRoute()
        override val startDestinationRoute: String
            get() = ProfileRoute.toObjectNavigationRoute()
        override val testTag: String
            get() = "ProfileTab"
    }

    data object ReviewTab : AuthenticatedNavBarTabItem() {

        override val selectedIcon: ImageVector
            get() = AppIcons.CheckCircle

        override val icon: ImageVector
            get() = AppIcons.OutlinedDoneAll

        override val labelRes: StringResource
            get() = Res.string.review

        override val contentDescriptionRes: StringResource
            get() = Res.string.review

        override val graphRoute: String
            get() = ReviewRoute.toObjectNavigationRoute()

        override val startDestinationRoute: String
            get() = ReviewRoute.toObjectNavigationRoute()

        override val testTag: String
            get() = "ReviewTab"
    }
}
