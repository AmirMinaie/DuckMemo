package kpt.core.platform.audio.di

import kpt.core.platform.audio.AudioEngine
import org.koin.core.module.Module
import org.koin.dsl.module

actual val audioModule: Module = module {
    single<AudioEngine> {
        AudioEngine()
    }
}