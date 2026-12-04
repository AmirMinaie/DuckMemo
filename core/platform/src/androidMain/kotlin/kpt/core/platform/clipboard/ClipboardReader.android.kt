package kpt.core.platform.clipboard

import android.content.ClipboardManager
import kpt.core.platform.PlatformContext

actual class ClipboardReader actual constructor(
    val context: PlatformContext,
) {

    private val clipboardManager: ClipboardManager
        get() = context.context.getSystemService(
            android.content.Context.CLIPBOARD_SERVICE,
        ) as ClipboardManager

    actual suspend fun readText(): String? {
        val clip = clipboardManager.primaryClip
            ?: return null

        if (clip.itemCount == 0) {
            return null
        }

        return clip
            .getItemAt(0)
            .coerceToText(context.context)
            .toString()
    }
}