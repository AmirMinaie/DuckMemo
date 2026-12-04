package kpt.core.model.flashcard

import kpt.core.model.constant.Constant

data class FlashcardFormState(
    override val id: Long? = null,
    override val title: String,
    override val definition: String,
    override val example: String,
    override val collocation: String,
    override val pastParticiple: String,
    override val pastTense: String,
    override val pronunciation: String,
    override val pos: Constant?,
    override val type: Constant?,
    override val songs: List<Song> = emptyList(),
) : FlashcardData<FlashcardFormState.Song> {

    data class Song(
        override val id: Long?,
        override val fileId: Long?,
        override val fileName: String?,
        override val fileSize: Long?,
        override val durationMs: Long,
        override val title: String?,
        override val waveform: List<Float>,
        override val type: Constant?,
        override val downloadStatus: SoundDownloadStatus,
        override val downloadProgress: Float,
        override val downloadError: String?,
        override val address: String?,

    ) : FlashcardData.SongData
}