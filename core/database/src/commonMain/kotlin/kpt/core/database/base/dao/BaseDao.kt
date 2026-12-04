package kpt.core.database.base.dao

import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import kpt.core.database.base.entity.BaseEntity
import kotlin.time.Clock

interface BaseDao<T : BaseEntity> {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInternal(entity: T): Long

    @Update
    suspend fun updateInternal(entity: T): Int

    @Delete
    suspend fun deleteInternal(entity: T): Int

    @Upsert
    suspend fun upsertInternal(entities: List<T>): List<Long>

    suspend fun insert(entity: T): Long {
        val now = Clock.System.now().toEpochMilliseconds()

        entity.createdAtMs = now
        entity.updatedAtMs = now

        return insertInternal(entity)
    }

    @Transaction
    suspend fun insertAll(entities: List<T>): List<Long> {
        val now = Clock.System.now().toEpochMilliseconds()

        entities.forEach {
            it.createdAtMs = now
            it.updatedAtMs = now
        }

        return entities.map {
            insertInternal(it)
        }
    }

    suspend fun update(entity: T): Int {
        entity.updatedAtMs = Clock.System.now().toEpochMilliseconds()

        return updateInternal(entity)
    }

    suspend fun delete(entity: T): Int {
        return deleteInternal(entity)
    }

    @Transaction
    suspend fun upsertAll(entities: List<T>): List<Long> {
        val now = Clock.System.now().toEpochMilliseconds()

        entities.forEach { entity ->
            if (entity.id == 0L) {
                entity.createdAtMs = now
            }

            entity.updatedAtMs = now
        }

        return upsertInternal(entities)
    }
}