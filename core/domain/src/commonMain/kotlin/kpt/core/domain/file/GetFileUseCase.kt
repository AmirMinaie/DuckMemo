package kpt.core.domain.file

import kpt.core.data.file.FileRepository

class GetFileUseCase(
    private val repository: FileRepository,
) {
    suspend operator fun invoke(id: Long): ByteArray
    {
        return repository.getData(id)
    }
}