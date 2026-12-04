package kpt.feature.flashcard.di

import kpt.core.domain.constant.GetConstantUseCase
import kpt.core.domain.file.GetFileUseCase
import kpt.core.domain.flashcard.CreateFlashcardUseCase
import kpt.core.domain.flashcard.DownloadSoundUseCase
import kpt.core.domain.flashcard.GetFlashcardUseCase
import kpt.core.domain.flashcard.GetFlashcardsUseCase
import kpt.core.domain.flashcard.UpdateFlashcardUseCase
import kpt.core.domain.flashcard.DeleteFlashcardUseCase
import kpt.core.domain.flashcard.IncrementSongViewCountUseCase
import kpt.core.domain.review.CreateReviewSessionUseCase
import kpt.core.domain.review.FinishReviewSessionUseCase
import kpt.core.domain.review.GetUnfinishedReviewSessionUseCase
import kpt.core.domain.review.PrepareReviewSessionUseCase
import kpt.core.domain.review.ProcessReviewCardUseCase
import kpt.core.domain.review.SaveReviewSessionProgressUseCase
import kpt.core.platform.audio.AudioPlaybackController
import kpt.core.platform.audio.di.audioModule
import kpt.core.platform.clipboard.di.clipboardModule
import kpt.feature.flashcard.list.ListViewModel
import kpt.feature.flashcard.review.ReviewViewModel
import kpt.feature.flashcard.wizard.FlashcardWizardViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val FlashcardModule = module {

    includes(audioModule)
    includes(clipboardModule)
    factoryOf(::DeleteFlashcardUseCase)
    factoryOf(::GetFlashcardsUseCase)
    factoryOf(::GetFileUseCase)
    factoryOf(::GetConstantUseCase)
    factoryOf(::GetFlashcardUseCase)
    factoryOf(::IncrementSongViewCountUseCase)

    single<AudioPlaybackController> {
        AudioPlaybackController(
            audioEngine = get(),
            audioDataProvider = get<GetFileUseCase>()::invoke,
            onPlaybackCompleted = get<IncrementSongViewCountUseCase>()::invoke

        )
    }

    viewModelOf(::ListViewModel)
}

val FlashcardWizardModule = module {

    factoryOf(::GetFlashcardsUseCase)
    factoryOf(::CreateFlashcardUseCase)
    factoryOf(::GetFileUseCase)
    factoryOf(::GetConstantUseCase)
    factoryOf(::GetFlashcardUseCase)
    factoryOf(::UpdateFlashcardUseCase)
    factoryOf(::DownloadSoundUseCase)

    viewModelOf(::FlashcardWizardViewModel)
}

val ReviewFlashCardModule = module {

    factoryOf(::PrepareReviewSessionUseCase)
    factoryOf(::GetUnfinishedReviewSessionUseCase)
    factoryOf(::CreateReviewSessionUseCase)
    factoryOf(::GetFlashcardUseCase)
    factoryOf(::ProcessReviewCardUseCase)
    factoryOf(::SaveReviewSessionProgressUseCase)
    factoryOf(::FinishReviewSessionUseCase)

    viewModelOf(::ReviewViewModel)
}