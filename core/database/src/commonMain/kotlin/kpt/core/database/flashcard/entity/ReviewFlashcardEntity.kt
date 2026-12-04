package kpt.core.database.flashcard.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index

import kpt.core.database.base.entity.BaseEntity

@Entity(
    tableName = "reviewFlashcard",
    indices = [
        Index(value = ["flashcard_id"]),
        Index(value = ["review_date"]),
    ],
)
data class ReviewFlashcardEntity(

    @ColumnInfo(name = "flashcard_id")
    val flashcardId: Long,

    @ColumnInfo(name = "session_id")
    val sessionId: Long?,

    val quality: Int?,

    @ColumnInfo(name = "ease_factor")
    val easeFactor: Double?,

    val interval: Int?,

    val repetitions: Int?,

    @ColumnInfo(name = "review_date")
    val reviewDate: Long,

    @ColumnInfo(name = "thinking_time")
    val thinkingTime: Int?,

    @ColumnInfo(name = "answer_time")
    val answerTime: Int?,

    @ColumnInfo(name = "total_time")
    val totalTime: Int?,
):BaseEntity()