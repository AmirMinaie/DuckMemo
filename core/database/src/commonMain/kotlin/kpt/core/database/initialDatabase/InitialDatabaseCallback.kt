package kpt.core.database.initialDatabase

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.prepare

internal object InitialDatabaseCallback :
    RoomDatabase.Callback() {

    private val initialTables: List<InitialTableData> =
        listOf(
            InitialConstantData,

            // Add other initial table data here.
        )

    override suspend fun onCreate(connection: SQLiteConnection) {
        println("Database onCreate started")
        println(
            "Initial tables: ${initialTables.joinToString { it.tableName }}",
        )

        try {
            initialTables.forEach { table ->

                println("Seed started: ${table.tableName}")

                InitialTableDataInserter.insert(
                    table = table,
                    prepareStatement = { sql ->
                        connection.prepare(sql)
                    },
                )

                println("Seed completed: ${table.tableName}")
            }

            println("Database onCreate completed")
        } catch (error: Throwable) {
            println(
                "Database seed failed: " +
                        "${error::class.simpleName}: ${error.message}",
            )
            error.printStackTrace()
            throw error
        }
    }
}