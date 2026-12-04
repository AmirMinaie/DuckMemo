package kpt.core.platform.clipboard

import kpt.core.platform.PlatformContext

expect class ClipboardWriter(
    context: PlatformContext,
) {
    fun writeText(text: String)
}