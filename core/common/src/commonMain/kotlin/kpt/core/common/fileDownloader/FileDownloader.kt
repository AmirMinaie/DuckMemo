package kpt.core.common.fileDownloader

interface FileDownloader {

    suspend fun download(
        url: String,
        onProgress: (Float) -> Unit,
    ): DownloadedFile
}