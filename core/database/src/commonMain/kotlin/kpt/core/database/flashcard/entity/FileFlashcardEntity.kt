package kpt.core.database.flashcard.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import kpt.core.database.base.entity.BaseEntity

@Entity(
    tableName = "fileFlashcard",
    indices = [
        Index(value = ["flashcard_id"]),
        Index(value = ["file_id"]),
        Index(value = ["type_id"]),
        Index(
            value = ["flashcard_id", "file_id"],
            unique = true,
        ),
    ],
)
data class FileFlashcardEntity(

    @ColumnInfo(name = "flashcard_id")
    val flashcardId: Long,

    @ColumnInfo(name = "file_id")
    val fileId: Long,

    @ColumnInfo(name = "file_name")
    val fileName: String?,

    @ColumnInfo(name = "file_size")
    val fileSize: Long?,

    @ColumnInfo(name = "type_id")
    val typeId: Long?,

    val title: String?,

    @ColumnInfo(name = "view_count")
    val viewCount: Int = 0,

    @ColumnInfo(name = "durationMs")
    val durationMs: Long = 0,

    @ColumnInfo(name = "waveform")
    val waveform: List<Float> = emptyList(),

    ) : BaseEntity()