package kpt.core.database.flashcard.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import kpt.core.database.constant.entity.ConstantEntity
import kpt.core.database.flashcard.entity.FileFlashcardEntity

data class FileFlashcardWithDetails(

    @Embedded
    val file: FileFlashcardEntity,

    @Relation(
        parentColumns = ["type_id"],
        entityColumns = ["id"],
    )
    val type: ConstantEntity?,

    @Relation(
        parentColumns = ["sourceType_id"],
        entityColumns = ["id"],
    )
    val sourceType: ConstantEntity?,
)