package kpt.core.database.file.entity

import androidx.room3.Entity
import kpt.core.database.base.entity.BaseEntity

@Entity(tableName = "file")
data class FileEntity(

    val content: ByteArray
): BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as FileEntity

        if (id != other.id) return false
        if (!content.contentEquals(other.content)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + content.contentHashCode()
        return result
    }
}