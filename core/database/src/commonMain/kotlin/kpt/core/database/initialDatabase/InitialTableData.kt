package kpt.core.database.initialDatabase

internal interface InitialTableData {

    val tableName: String

    val columns: List<String>

    val rows: List<List<Any?>>
}