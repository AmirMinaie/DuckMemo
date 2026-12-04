/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.home.di
import kpt.core.domain.dashbord.ObserveFlashcardLibraryUseCase
import kpt.feature.home.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kpt.core.domain.dashbord.ObserveReviewCountsUseCase
import kpt.core.domain.dashbord.ObserveTodayReviewUseCase

val HomeModule = module {

    factoryOf(::ObserveFlashcardLibraryUseCase)
    factoryOf(::ObserveTodayReviewUseCase)
    factoryOf(::ObserveReviewCountsUseCase)

    viewModelOf(::HomeViewModel)

}
