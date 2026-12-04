package kpt.core.database.initialDatabase

internal data class InitialLookupReference(
    val tableName: String,
    val valueColumn: String = "id",
    val filters: List<Pair<String, Any?>>,
)