package kpt.core.platform.clipboard

import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import kpt.core.platform.PlatformContext

actual class ClipboardReader actual constructor(
    @Suppress("UNUSED_PARAMETER")
    context: PlatformContext,
) {

    actual suspend fun readText(): String? {
        val clipboard = Toolkit
            .getDefaultToolkit()
            .systemClipboard

        val contents = clipboard.getContents(null)
            ?: return null

        if (!contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            return null
        }

        return contents
            .getTransferData(DataFlavor.stringFlavor)
            ?.toString()
    }
}