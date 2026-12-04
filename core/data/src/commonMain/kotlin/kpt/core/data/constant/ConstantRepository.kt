package kpt.core.data.constant

import kotlinx.coroutines.flow.Flow
import kpt.core.model.constant.Constant

interface ConstantRepository {

    suspend fun getByType(type: String): List<Constant>

}