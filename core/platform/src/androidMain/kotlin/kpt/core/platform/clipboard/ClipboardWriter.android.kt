package kpt.core.platform.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import kpt.core.platform.PlatformContext

actual class ClipboardWriter actual constructor(
    val context: PlatformContext,
) {

    private val clipboardManager: ClipboardManager
        get() = context.context.getSystemService(
            android.content.Context.CLIPBOARD_SERVICE,
        ) as ClipboardManager

    actual fun writeText(text: String) {
        val clip = ClipData.newPlainText(
            "text",
            text,
        )

        clipboardManager.setPrimaryClip(clip)
    }
}