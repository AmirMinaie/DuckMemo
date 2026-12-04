package kpt.feature.flashcard.list.details

import kpt.core.domain.file.GetFileUseCase
import kpt.core.domain.flashcard.GetFlashcardUseCase
import kpt.core.domain.flashcard.IncrementSongViewCountUseCase
import kpt.core.platform.audio.AudioPlaybackController
import kpt.core.platform.audio.di.audioModule
import kpt.core.platform.clipboard.di.clipboardModule
import kpt.feature.flashcard.list.ListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val ListViewModel = module {

    includes(audioModule)
    includes(clipboardModule)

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
    viewModelOf(::ViewModel)

}