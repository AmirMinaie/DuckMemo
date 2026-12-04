package kpt.core.domain.storage

interface FileStorage {

    suspend fun save(
        source: String,
        title: String,
        sourceType: String
    ): StoredFile


    suspend fun delete(
        path: String
    ): Boolean
}


data class StoredFile(
    val filePath: String,
    val fileName: String,
    val fileSize: Long,
    val type: String,
    val sourceType: String
)