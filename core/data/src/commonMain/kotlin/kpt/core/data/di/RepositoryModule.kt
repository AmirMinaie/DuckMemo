/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.di

import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkMonitorProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kpt.core.base.common.di.CommonModule
import kpt.core.base.store.infra.FetchedAtRepository
import kpt.core.data.infra.NetworkMonitor
import kpt.core.data.infra.impl.RoomFetchedAtRepository
import kpt.core.data.user.UserDataRepository
import kpt.core.data.user.UserLogoutManager
import kpt.core.data.user.impl.UserDataRepositoryImpl
import kpt.core.data.user.impl.UserLogoutManagerImpl
import kpt.core.database.AppDatabase
import kpt.core.database.di.DatabaseModule
import kpt.core.datastore.di.DatastoreModule
import kpt.core.network.di.NetworkModule
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

import kpt.core.data.flashcard.FlashcardRepository
import kpt.core.data.flashcard.impl.FlashcardRepositoryImpl
import kpt.core.data.flashcard.FlashcardQueryBuilder

import kpt.core.data.file.FileRepository
import kpt.core.data.file.impl.FileRepositoryImpl

import kpt.core.data.constant.ConstantRepository
import kpt.core.data.constant.impl.ConstantRepositoryImpl
import kpt.core.data.dashboard.DashboardRepository
import kpt.core.data.dashboard.Impl.DashboardRepositoryImpl
import kpt.core.data.review.ReviewRepository
import kpt.core.data.review.impl.ReviewRepositoryImpl

val DataModule = module {
    includes(platformModule, CommonModule, DatabaseModule, DatastoreModule, NetworkModule)

    single<NetworkMonitor> { NetworkMonitorProvider.install() }
    singleOf(::UserDataRepositoryImpl) bind UserDataRepository::class

    singleOf(::FlashcardQueryBuilder)
    singleOf(::FlashcardRepositoryImpl) bind FlashcardRepository::class

    singleOf(::FileRepositoryImpl) bind FileRepository::class
    singleOf(::ConstantRepositoryImpl) bind ConstantRepository::class

    singleOf(::ReviewRepositoryImpl) bind ReviewRepository::class

    singleOf(::DashboardRepositoryImpl) bind DashboardRepository::class
    // Framework FetchedAtRepository — durable lastFetchedAt persistence backing
    // DataFreshnessIndicator timestamps. Room-only by design (no in-memory fallback).
    single<FetchedAtRepository> { RoomFetchedAtRepository(get<AppDatabase>().fetchedAtDao) }

    // Framework DraftDao — backing store for SubmitOutbox / DraftSubmitHandler
    single { get<AppDatabase>().draftDao }


    // App-scoped CoroutineScope for cross-VM long-running coroutines (framework infra).
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }


    single<UserLogoutManager> { UserLogoutManagerImpl(get(), get(), get()) }

}

expect val platformModule: Module

