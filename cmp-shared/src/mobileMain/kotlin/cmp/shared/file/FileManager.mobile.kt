package cmp.shared.file

actual class FileManager {
    actual suspend fun saveFile(
        file: cmp.shared.file.FileInput,
        uuid: String
    ): String {
        //        TODO("Not yet implemented")
         return "null"
    }

    actual fun exists(uuid: String): Boolean {
        //        TODO("Not yet implemented")
         return true
    }

    actual fun getFile(internalPath: String): cmp.shared.file.FileInput? {
        //        TODO("Not yet implemented")
         return null
    }

    actual fun getFileByUuid(uuid: String): cmp.shared.file.FileInput? {
        //        TODO("Not yet implemented")
         return null
    }
}