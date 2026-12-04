package kpt.core.common.fileDownloader

sealed class FileDownloadException(
    message: String
) : Exception(message) {

    class InvalidUrl :
        FileDownloadException("Invalid url")

    class NetworkError :
        FileDownloadException("Network error")

    class EmptyResponse :
        FileDownloadException("Empty response")
}