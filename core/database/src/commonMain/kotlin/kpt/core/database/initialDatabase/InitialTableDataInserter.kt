package kpt.core.database.initialDatabase

import androidx.sqlite.SQLiteStatement
import androidx.sqlite.async.step

internal object InitialTableDataInserter {

    suspend fun insert(
        table: InitialTableData,
        prepareStatement: suspend (String) -> SQLiteStatement,
    ) {
        require(table.columns.isNotEmpty()) {
            "Table '${table.tableName}' has no columns."
        }

        table.rows.forEachIndexed { rowIndex, row ->
            require(row.size == table.columns.size) {
                "Table '${table.tableName}', row ${rowIndex + 1}: " +
                        "${table.columns.size} columns but ${row.size} values."
            }

            val parameters = mutableListOf<Any?>()

            val valueExpressions = row.map { value ->
                when (value) {
                    is InitialLookupReference -> {
                        require(value.filters.isNotEmpty()) {
                            "Lookup reference for '${value.tableName}' has no filters."
                        }

                        val conditions = value.filters.joinToString(" AND ") {
                                (column, filterValue) ->
                            parameters.add(filterValue)
                            "${quoteIdentifier(column)} = ?"
                        }

                        """
                        (
                            SELECT ${quoteIdentifier(value.valueColumn)}
                            FROM ${quoteIdentifier(value.tableName)}
                            WHERE $conditions
                            LIMIT 1
                        )
                        """.trimIndent()
                    }

                    else -> {
                        parameters.add(value)
                        "?"
                    }
                }
            }

            val sql = """
                INSERT INTO ${quoteIdentifier(table.tableName)}
                (
                    ${table.columns.joinToString(", ") {
                quoteIdentifier(it)
            }}
                )
                VALUES (${valueExpressions.joinToString(", ")})
            """.trimIndent()

            val statement = prepareStatement(sql)

            try {
                parameters.forEachIndexed { index, value ->
                    bindValue(
                        statement = statement,
                        index = index + 1,
                        value = value,
                    )
                }

                statement.step()
            } catch (error: Throwable) {
                throw IllegalStateException(
                    "Failed to seed table '${table.tableName}', " +
                            "row ${rowIndex + 1}.",
                    error,
                )
            } finally {
                statement.close()
            }
        }
    }

    private fun bindValue(
        statement: SQLiteStatement,
        index: Int,
        value: Any?,
    ) {
        when (value) {
            null -> statement.bindNull(index)

            is String -> statement.bindText(index, value)

            is Boolean ->
                statement.bindLong(index, if (value) 1L else 0L)

            is Byte -> statement.bindLong(index, value.toLong())
            is Short -> statement.bindLong(index, value.toLong())
            is Int -> statement.bindLong(index, value.toLong())
            is Long -> statement.bindLong(index, value)

            is Float -> statement.bindDouble(index, value.toDouble())
            is Double -> statement.bindDouble(index, value)

            is ByteArray -> statement.bindBlob(index, value)

            else -> throw IllegalArgumentException(
                "Unsupported seed value type: ${value::class.simpleName}"
            )
        }
    }

    private fun quoteIdentifier(identifier: String): String {
        require(
            identifier.matches(
                Regex("[A-Za-z_][A-Za-z0-9_]*")
            )
        ) {
            "Invalid SQL identifier: $identifier"
        }

        return "`$identifier`"
    }
}