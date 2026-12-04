package kpt.core.database.review.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kpt.core.model.review.ReviewCardSide
import kpt.core.model.review.ReviewSession
import kpt.core.model.review.ReviewSessionStatus

@Entity(
    tableName = "review_session",
    indices = [
        Index(value = ["status", "updated_at_ms"]),
    ],
)
data class ReviewSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "card_ids")
    val cardIds: String,

    @ColumnInfo(name = "current_card_index")
    val currentCardIndex: Int,

    val status: String,

    @ColumnInfo(name = "card_side")
    val cardSide: String,

    @ColumnInfo(name = "reviewed_count")
    val reviewedCount: Int,

    @ColumnInfo(name = "skipped_count")
    val skippedCount: Int,

    @ColumnInfo(name = "elapsed_seconds")
    val elapsedSeconds: Long,

    @ColumnInfo(name = "rating_counts")
    val ratingCounts: String,

    @ColumnInfo(name = "front_started_at_ms")
    val frontStartedAtMs: Long?,

    @ColumnInfo(name = "front_duration_ms")
    val frontDurationMs: Long,

    @ColumnInfo(name = "back_started_at_ms")
    val backStartedAtMs: Long?,

    @ColumnInfo(name = "back_duration_ms")
    val backDurationMs: Long,

    @ColumnInfo(name = "updated_at_ms")
    val updatedAtMs: Long,
)
