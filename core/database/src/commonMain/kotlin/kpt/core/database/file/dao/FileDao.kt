package kpt.core.database.file.dao

import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Query
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import kpt.core.database.base.dao.BaseDao
import kpt.core.database.file.entity.FileEntity

@Dao
@DaoReturnTypeConverters(
    PagingSourceDaoReturnTypeConverter::class,
)
interface FileDao : BaseDao<FileEntity> {

    // ---------------------------------------------------------
    // Read - single file
    // ---------------------------------------------------------

    @Query(
        """
        SELECT content
        FROM file
        WHERE id = :id
        LIMIT 1
        """,
    )
    suspend fun getById(id: Long): ByteArray

    // ---------------------------------------------------------
    // Delete - single file
    // ---------------------------------------------------------

    @Query(
        """
        DELETE FROM file
        WHERE id = :id
        """,
    )
    suspend fun deleteById(id: Long): Int
}