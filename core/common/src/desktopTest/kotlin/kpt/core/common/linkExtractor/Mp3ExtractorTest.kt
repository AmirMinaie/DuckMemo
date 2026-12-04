
package kpt.core.common.linkExtractor

import kpt.core.common.network.createPlatformHttpClient
import kotlinx.coroutines.test.runTest
import kpt.core.common.fileDownloader.Mp3LinkExtractor
import kotlin.test.Test
import kotlin.test.assertTrue

class Mp3LinkExtractorTeste {

    @Test
    fun extractsMp3LinksFromCambridgeDictionary() = runTest {
        val client = createPlatformHttpClient()

        try {
            val extractor = Mp3LinkExtractor(client)

            val links = extractor.extract(
                "https://dictionary.cambridge.org/dictionary/english/improve",
            )

            links.forEach { link ->
                println("${link.title ?: "MP3"}: ${link.url}")
            }

            assertTrue(
                links.isNotEmpty(),
                "No MP3 links found on the Cambridge Dictionary page.",
            )
        } finally {
            client.close()
        }
    }
}
