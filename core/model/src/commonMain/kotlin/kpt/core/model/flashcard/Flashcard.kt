package kpt.core.model.flashcard

import kpt.core.model.constant.Constant
import kpt.core.model.review.ReviewFalshcard

data class Flashcard(

    override val id: Long,
    override val title: String,
    override val pronunciation: String,
    override val definition: String,
    override val example: String,
    override val collocation: String,
    override val pastTense: String,
    override val pastParticiple: String,
    override val pos: Constant? = null,
    override val type: Constant? = null,

    val createdAtMs: Long = 0,
    val updatedAtMs: Long = 0,

    val reviewCount: Long = 0,
    val lastReview: ReviewFalshcard? = null,
    val fileCount: Long = 0,

    override val songs: List<Song> = emptyList(),
) : FlashcardData<Flashcard.Song> {

    data class Song(
        override val id: Long,
        override val fileId: Long,
        override val fileName: String?,
        override val fileSize: Long?,
        override val title: String?,
        override val durationMs: Long,
        override val waveform: List<Float>,

        override val viewCount: Int,
        val createdAtMs: Long,
        val updatedAtMs: Long,
        override val type: Constant?,
    ) : FlashcardData.SongData

}