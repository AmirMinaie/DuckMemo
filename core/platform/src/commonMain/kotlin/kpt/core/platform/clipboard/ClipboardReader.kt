package kpt.core.platform.clipboard

import kpt.core.platform.PlatformContext

expect class ClipboardReader(
    context: PlatformContext,
) {
    suspend fun readText(): String?
}