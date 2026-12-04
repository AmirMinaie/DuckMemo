package kpt.core.domain.constant

import kpt.core.data.constant.ConstantRepository
import kpt.core.model.constant.Constant

class GetConstantUseCase(
    private val repository: ConstantRepository,
) {
    suspend operator fun invoke(type: String): List<Constant>
    {
        return repository.getByType(type)
    }
}