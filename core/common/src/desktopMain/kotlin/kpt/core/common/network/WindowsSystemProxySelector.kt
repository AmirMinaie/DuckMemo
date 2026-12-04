package kpt.core.common.network

import com.sun.jna.platform.win32.Advapi32Util
import com.sun.jna.platform.win32.WinReg
import java.net.Proxy
import java.net.ProxySelector
import java.net.SocketAddress
import java.net.URI

internal class WindowsSystemProxySelector(
    private val fallback: ProxySelector? = ProxySelector.getDefault(),
) : ProxySelector() {

    private companion object {
        const val INTERNET_SETTINGS =
            "Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings"

        const val PROXY_ENABLE = "ProxyEnable"
        const val PROXY_SERVER = "ProxyServer"
        const val PROXY_OVERRIDE = "ProxyOverride"
    }

    override fun select(uri: URI): List<Proxy> {
        val host = uri.host ?: return fallback?.select(uri) ?: listOf(Proxy.NO_PROXY)

        val proxyConfig = readProxyConfig()
            ?: return fallback?.select(uri) ?: listOf(Proxy.NO_PROXY)

        if (proxyConfig.isBypassed(host)) {
            return listOf(Proxy.NO_PROXY)
        }

        val proxy = proxyConfig.proxyFor(uri)
            ?: return fallback?.select(uri) ?: listOf(Proxy.NO_PROXY)

        return listOf(proxy)
    }

    override fun connectFailed(
        uri: URI,
        sa: SocketAddress,
        ioe: java.io.IOException,
    ) {
        fallback?.connectFailed(uri, sa, ioe)
    }

    private fun readProxyConfig(): ProxyConfig? {
        return try {
            val root = WinReg.HKEY_CURRENT_USER

            val enabled = Advapi32Util.registryGetIntValue(
                root,
                INTERNET_SETTINGS,
                PROXY_ENABLE,
            ) != 0

            if (!enabled) {
                return null
            }

            val proxyServer = Advapi32Util.registryGetStringValue(
                root,
                INTERNET_SETTINGS,
                PROXY_SERVER,
            )

            val proxyOverride =
                runCatching {
                    Advapi32Util.registryGetStringValue(
                        root,
                        INTERNET_SETTINGS,
                        PROXY_OVERRIDE,
                    )
                }.getOrNull()

            ProxyConfig(
                proxyServer = proxyServer,
                proxyOverride = proxyOverride,
            )
        } catch (_: Exception) {
            null
        }
    }

    private data class ProxyConfig(
        val proxyServer: String,
        val proxyOverride: String?,
    ) {

        fun proxyFor(uri: URI): Proxy? {
            val proxySpec = resolveProxySpec(uri) ?: return null

            val normalized =
                if (proxySpec.contains("://")) {
                    proxySpec
                } else {
                    "http://$proxySpec"
                }

            val proxyUri = runCatching {
                URI(normalized)
            }.getOrNull() ?: return null

            val host = proxyUri.host ?: return null
            val port = proxyUri.port.takeIf { it > 0 } ?: 80

            return Proxy(
                Proxy.Type.HTTP,
                java.net.InetSocketAddress(host, port),
            )
        }

        private fun resolveProxySpec(uri: URI): String? {
            val entries = proxyServer
                .split(';')
                .mapNotNull { entry ->
                    val parts = entry.split('=', limit = 2)
                    when {
                        parts.size == 2 -> parts[0].trim().lowercase() to parts[1].trim()
                        else -> null
                    }
                }

            val protocolProxy = entries
                .firstOrNull { it.first == uri.scheme.lowercase() }
                ?.second

            if (protocolProxy != null) {
                return protocolProxy
            }

            return proxyServer
                .takeIf { !it.contains('=') }
                ?.trim()
        }

        fun isBypassed(host: String): Boolean {
            val override = proxyOverride ?: return false

            return override
                .split(';')
                .map(String::trim)
                .filter(String::isNotEmpty)
                .any { pattern ->
                    when {
                        pattern.equals("<local>", ignoreCase = true) ->
                            !host.contains('.')

                        pattern.startsWith("*.") ->
                            host.endsWith(pattern.removePrefix("*"))

                        else ->
                            wildcardMatch(host, pattern)
                    }
                }
        }

        private fun wildcardMatch(
            value: String,
            pattern: String,
        ): Boolean {
            val regex = buildString {
                append("^")
                for (char in pattern) {
                    when (char) {
                        '*' -> append(".*")
                        '?' -> append(".")
                        '.', '-', '+', '(', ')', '[', ']', '{', '}', '^', '$', '\\' ->
                            append("\\").append(char)

                        else -> append(char)
                    }
                }
                append("$")
            }

            return Regex(regex, RegexOption.IGNORE_CASE).matches(value)
        }
    }
}