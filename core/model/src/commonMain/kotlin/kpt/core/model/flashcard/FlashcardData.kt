package kpt.core.model.flashcard

import kpt.core.model.constant.Constant

interface FlashcardData<Song : FlashcardData.SongData> {
    val id: Long?
    val title: String
    val pronunciation: String
    val definition: String
    val example: String
    val collocation: String
    val pastTense: String
    val pastParticiple: String

    val pos: Constant?
    val type: Constant?

    val songs: List<SongData>

    interface SongData {
        val id: Long?
        val fileId: Long?
        val fileName: String?
        val fileSize: Long?
        val durationMs: Long
        val title: String?
        val type: Constant?
        val waveform: List<Float>
        val viewCount: Int
            get() = 0

        val address: String?
            get() = ""
        val downloadStatus: SoundDownloadStatus
            get() = SoundDownloadStatus.Downloaded

        val downloadProgress: Float
            get() = 1f

        val downloadError: String? get() = null
    }
}