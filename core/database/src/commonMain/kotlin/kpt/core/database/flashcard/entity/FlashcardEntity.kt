package kpt.core.database.flashcard.entity

import androidx.room3.Relation
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import kpt.core.database.constant.entity.ConstantEntity
import kpt.core.database.base.entity.BaseEntity


@Entity(
    tableName = "flashcard",

    foreignKeys = [
        ForeignKey(
            entity = ConstantEntity::class,
            parentColumns = ["id"],
            childColumns = ["pos_id"],
        ),
        ForeignKey(
            entity = ConstantEntity::class,
            parentColumns = ["id"],
            childColumns = ["type_id"],
        ),
    ],

    indices = [
        Index(value = ["title"], unique = true),
        Index(value = ["pos_id"]),
        Index(value = ["type_id"]),
    ],
)
data class FlashcardEntity(
    val title: String,
    val definition: String,
    val example: String,
    val collocation: String,
    val pastParticiple: String,
    val pastTense: String,
    val pronunciation: String,

    @androidx.room3.ColumnInfo(name = "pos_id")
    val posId: Long?,

    @androidx.room3.ColumnInfo(name = "type_id")
    val typeId: Long?,

    @androidx.room3.ColumnInfo(name = "notion_content")
    val notionContent: String?,
) : BaseEntity()

data class FlashcardView(
    val id: Long,
    val title: String,
    val pronunciation: String,
    val definition: String,
    val example: String,
    val collocation: String,
    val pastTense: String,
    val pastParticiple: String,

    val partOfSpeechId: Long?,
    val typeId: Long?,

    val createdAtMs: Long,
    val updatedAtMs: Long,
    val reviewCount: Long,
    val fileCount: Long,
)

data class FlashcardWithRelations(
    @Embedded
    val flashcard: FlashcardView,

    @Relation(
        parentColumns = ["partOfSpeechId"],
        entityColumns = ["id"],
        entity = ConstantEntity::class,
    )
    val pos: ConstantEntity?,

    @Relation(
        parentColumns = ["typeId"],
        entityColumns = ["id"],
        entity = ConstantEntity::class,
    )
    val type: ConstantEntity?,
)