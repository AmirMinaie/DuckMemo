package kpt.core.platform.clipboard.di
import kpt.core.platform.PlatformContext
import kpt.core.platform.clipboard.ClipboardReader
import kpt.core.platform.clipboard.ClipboardWriter
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module


actual val clipboardModule = module {

    single<PlatformContext> {
        PlatformContext(
            context = androidContext(),
        )
    }

    single<ClipboardReader> {
        ClipboardReader(
            context = get(),
        )
    }
    single<ClipboardWriter> {
        ClipboardWriter(
            context = get()
        )
    }
}