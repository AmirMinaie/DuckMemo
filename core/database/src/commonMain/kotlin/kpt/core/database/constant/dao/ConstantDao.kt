package kpt.core.database.constant.dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import kpt.core.database.constant.entity.ConstantEntity
import kpt.core.database.base.dao.BaseDao

@Dao
interface ConstantDao : BaseDao<ConstantEntity> {

    @Query("SELECT * FROM constant WHERE id = :id")
    fun observeById(id: Long): Flow<ConstantEntity?>

    @Query("SELECT * FROM constant WHERE name = :name")
    fun observeByName(name: String): Flow<ConstantEntity?>

    @Query("SELECT * FROM constant WHERE type = :type ORDER BY name")
    suspend fun observeByType(type: String): List<ConstantEntity>

    @Query("DELETE FROM constant WHERE id = :id")
    suspend fun deleteById(id: Long)
}