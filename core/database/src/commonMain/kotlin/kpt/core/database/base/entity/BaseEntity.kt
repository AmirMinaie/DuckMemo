package kpt.core.database.base.entity

import androidx.room3.PrimaryKey

abstract class BaseEntity {

    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L

    var createdAtMs: Long = 0L

    var updatedAtMs: Long = 0L
}