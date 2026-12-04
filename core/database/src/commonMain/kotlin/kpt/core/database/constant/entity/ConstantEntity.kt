package kpt.core.database.constant.entity

import androidx.room3.Entity
import androidx.room3.Index

import kpt.core.database.base.entity.BaseEntity

@Entity(
    tableName = "constant",
    indices = [
        Index(value = ["name"], unique = true),
    ],
)
data class ConstantEntity(
    val name: String,
    val caption: String,
    val type: String,
):BaseEntity()