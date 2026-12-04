package kpt.core.database.flashcard.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import kpt.core.database.constant.entity.ConstantEntity
import kpt.core.database.flashcard.entity.FileFlashcardEntity
import kpt.core.database.flashcard.entity.FlashcardEntity
import kpt.core.database.flashcard.entity.ReviewFlashcardEntity

data class FlashcardWithDetails(

    @Embedded
    val flashcard: FlashcardEntity,

    @Relation(
        parentColumns = ["pos_id"],
        entityColumns = ["id"],
    )
    val pos: ConstantEntity?,

    @Relation(
        parentColumns = ["type_id"],
        entityColumns = ["id"],
    )
    val type: ConstantEntity?,

    @Relation(
        parentColumns = ["id"],
        entityColumns = ["flashcard_id"],
    )
    val files: List<FileFlashcardEntity>,

    @Relation(
        parentColumns = ["id"],
        entityColumns = ["flashcard_id"],
    )
    val reviews: List<ReviewFlashcardEntity>,
)