package kpt.core.data.file.impl

import kpt.core.data.file.FileRepository
import kpt.core.database.file.dao.FileDao
import kpt.core.database.file.entity.FileEntity

class FileRepositoryImpl(
    private val fileDao: FileDao
) : FileRepository {

    override suspend fun getData(id: Long, ): ByteArray {
        return fileDao.getById(id)
    }

    override suspend fun create(content: ByteArray): Long {
        return fileDao.insert(entity = FileEntity(content= content))
    }

    override suspend fun delete(id: Long): Boolean {
        return fileDao.deleteById(id) > 0
    }
}



