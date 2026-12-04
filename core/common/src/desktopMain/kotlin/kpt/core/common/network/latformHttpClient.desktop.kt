package kpt.core.common.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun createPlatformHttpClient(): HttpClient {

    val proxySelector = WindowsSystemProxySelector()

    return HttpClient(OkHttp) {

        engine {
            config {
                proxySelector(proxySelector)
            }
        }
    }
}