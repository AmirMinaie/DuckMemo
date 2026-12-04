package kpt.core.common.audio

import org.koin.dsl.module

val AudioModule = module {


    single<AudioMetadataExtractor> {
        AudioMetadataExtractorImpl()
    }
}