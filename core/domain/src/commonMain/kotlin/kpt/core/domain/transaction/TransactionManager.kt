package kpt.core.domain.transaction

interface TransactionManager {

    suspend fun <T> transaction(
        block: suspend () -> T
    ): T
}