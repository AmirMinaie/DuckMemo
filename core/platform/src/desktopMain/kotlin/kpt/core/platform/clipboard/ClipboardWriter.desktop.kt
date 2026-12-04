package kpt.core.platform.clipboard

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import kpt.core.platform.PlatformContext

actual class ClipboardWriter actual constructor(
    @Suppress("UNUSED_PARAMETER")
    context: PlatformContext,
) {

    actual fun writeText(text: String) {
        val clipboard = Toolkit
            .getDefaultToolkit()
            .systemClipboard

        clipboard.setContents(
            StringSelection(text),
            null,
        )
    }
}