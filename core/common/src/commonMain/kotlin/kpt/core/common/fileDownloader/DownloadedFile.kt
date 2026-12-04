package kpt.core.common.fileDownloader

data class DownloadedFile(
    val bytes: ByteArray,
    val fileName: String?,
    val contentType: String?,
    val size: Long,
    val sourceUrl: String
)