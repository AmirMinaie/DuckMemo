package kpt.core.data.constant.impl

import kpt.core.data.constant.ConstantRepository
import kpt.core.model.constant.Constant
import kpt.core.database.constant.dao.ConstantDao
import kotlinx.coroutines.flow.Flow


class ConstantRepositoryImpl(
    private val constantDao: ConstantDao
) : ConstantRepository {

    override suspend fun getByType(type: String): List<Constant> {
        return constantDao
            .observeByType(type)
            .map { it.toDomain() }
    }
}