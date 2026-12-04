package kpt.core.common.fileDownloader

import io.ktor.client.HttpClient
import kpt.core.common.network.createPlatformHttpClient
import org.koin.dsl.module

val FileDownloaderModule = module {

    single<HttpClient> {
        createPlatformHttpClient()
    }

    single<FileDownloader> {
        KtorFileDownloader(
            client = get()
        )
    }

    single<Mp3LinkExtractor> {
        Mp3LinkExtractor(
            client = get()
        )
    }
}