package kpt.core.common.fileDownloader

import com.fleeksoft.ksoup.Ksoup
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kpt.core.common.randomUserAgent
import kotlinx.serialization.Serializable

@Serializable
data class Mp3Link(
    val url: String,
    val title: String? = null,
)

class Mp3LinkExtractor(
    private val client: HttpClient,
) {

    suspend fun extract(pageUrl: String): List<Mp3Link> {
        val response = client.get(pageUrl) {
            header(
                HttpHeaders.UserAgent,
                randomUserAgent(),
            )
            header(HttpHeaders.Accept, "*/*")
        }

        check(response.status.isSuccess()) {
            "Dictionary request failed: HTTP ${response.status.value} ${response.status.description}"
        }

        val html = response.bodyAsText()
        val document = Ksoup.parse(html, pageUrl)

        val links = linkedMapOf<String, Mp3Link>()

        // Extract audio links and their associated example text.
        for (element in document.select("[data-src-mp3]")) {
            val rawUrl = element.attr("data-src-mp3")
                .trim()
                .takeIf { it.isNotBlank() }
                ?: continue

            val url = element.absUrl("data-src-mp3")
                .ifBlank { rawUrl }

            if (!links.containsKey(url)) {
                // The parent EXAMPLE element contains the sentence.
                val exampleText = element.parent()
                    ?.text()
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }

                val title = exampleText
                    ?: element.attr("title")
                        .trim()
                        .takeIf { it.isNotBlank() }

                links[url] = Mp3Link(
                    url = url,
                    title = title,
                )
            }
        }

        // Extract direct MP3 links from anchors and audio elements.
        for (element in document.select("a[href], audio[src], source[src]")) {
            val attribute = if (element.tagName() == "a") {
                "href"
            } else {
                "src"
            }

            val rawUrl = element.attr(attribute)
                .trim()

            if (!rawUrl.contains(".mp3", ignoreCase = true)) {
                continue
            }

            val absoluteUrl = element.absUrl(attribute)
                .ifBlank { rawUrl }

            if (!links.containsKey(absoluteUrl)) {
                links[absoluteUrl] = Mp3Link(
                    url = absoluteUrl,
                    title = element.attr("title")
                        .trim()
                        .takeIf { it.isNotBlank() },
                )
            }
        }

        return links.values.toList()
    }
}