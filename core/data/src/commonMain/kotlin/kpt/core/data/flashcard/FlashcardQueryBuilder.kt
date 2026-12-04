package kpt.core.data.flashcard

import androidx.room3.RoomRawQuery
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.FlashcardFilter
import kpt.core.model.flashcard.FlashcardQuery
import kpt.core.model.flashcard.FlashcardFormState

class FlashcardQueryBuilder {

    private sealed interface QueryArgument {
        data class Text(val value: String) : QueryArgument
        data class LongValue(val value: Long) : QueryArgument
    }

    private fun selectFlashcardView(): String =
        """
    SELECT
        f.id,
        f.title,
        f.pronunciation,
        f.definition,
        f.example,
        f.collocation,
        f.pastTense,
        f.pastParticiple,

        f.pos_id AS partOfSpeechId,
        f.type_id AS typeId,

        f.createdAtMs,
        f.updatedAtMs,

        (
            SELECT COUNT(*)
            FROM reviewFlashcard r
            WHERE r.flashcard_id = f.id
        ) AS reviewCount,

        (
            SELECT COUNT(*)
            FROM fileFlashcard ff
            WHERE ff.flashcard_id = f.id
        ) AS fileCount

    FROM flashcard f
    """.trimIndent()

    fun build(query: FlashcardQuery): RoomRawQuery {

        val conditions = mutableListOf<String>()
        val arguments = mutableListOf<QueryArgument>()

        // ---------------------------------------------------------
        // Search
        // ---------------------------------------------------------

        val searchText = query.searchText.trim()

        if (searchText.isNotEmpty()) {

            val searchCondition =
                if (query.searchAllFields) {
                    """
                    (
                        LOWER(f.title) LIKE '%' || ? || '%'
                        OR LOWER(f.pronunciation) LIKE '%' || ? || '%'
                        OR LOWER(f.definition) LIKE '%' || ? || '%'
                        OR LOWER(f.example) LIKE '%' || ? || '%'
                        OR LOWER(f.collocation) LIKE '%' || ? || '%'
                        OR LOWER(f.pastTense) LIKE '%' || ? || '%'
                        OR LOWER(f.pastParticiple) LIKE '%' || ? || '%'
                    )
                    """.trimIndent()
                } else {
                    """
                    LOWER(f.title) LIKE '%' || ? || '%'
                    """.trimIndent()
                }

            conditions += searchCondition

            val searchValue = searchText.lowercase()

            if (query.searchAllFields) {
                repeat(7) {
                    arguments += QueryArgument.Text(searchValue)
                }
            } else {
                arguments += QueryArgument.Text(searchValue)
            }
        }

        // ---------------------------------------------------------
        // Filters
        // ---------------------------------------------------------

        when (query.filter) {

            FlashcardFilter.All -> Unit

            FlashcardFilter.Words -> {
                conditions += """
                    f.type_id IN (
                        SELECT id
                        FROM constant
                        WHERE name = 'vocabulary'
                    )
                """.trimIndent()
                        }

            FlashcardFilter.Grammar -> {
                conditions += """
                    f.type_id IN (
                        SELECT id
                        FROM constant
                        WHERE name = 'grammar'
                    )
                """.trimIndent()
                        }

            FlashcardFilter.Due -> {
                conditions += """
        EXISTS (
            SELECT 1
            FROM reviewFlashcard r
            WHERE r.flashcard_id = f.id
              AND r.review_date = (
                  SELECT MAX(r2.review_date)
                  FROM reviewFlashcard r2
                  WHERE r2.flashcard_id = f.id
              )
              AND DATE(r.review_date) <= DATE(
                  'now',
                  'localtime'
              )
        )
    """.trimIndent()
            }

            FlashcardFilter.AddedToday -> {
                conditions += """
                    f.createdAtMs >= (
                        strftime(
                            '%s',
                            'now',
                            'localtime',
                            'start of day'
                        ) * 1000
                    )
                    AND f.createdAtMs < (
                        strftime(
                            '%s',
                            'now',
                            'localtime',
                            'start of day',
                            '+1 day'
                        ) * 1000
                    )
                """.trimIndent()
            }

            FlashcardFilter.Tomorrow -> {
                conditions += """
        EXISTS (
            SELECT 1
            FROM reviewFlashcard r
            WHERE r.flashcard_id = f.id
              AND r.review_date = (
                  SELECT MAX(r2.review_date)
                  FROM reviewFlashcard r2
                  WHERE r2.flashcard_id = f.id
              )
              AND DATE(r.review_date) = DATE(
                  'now',
                  'localtime',
                  '+1 day'
              )
        )
    """.trimIndent()
            }
        }

        // ---------------------------------------------------------
        // WHERE
        // ---------------------------------------------------------

        val whereClause =
            if (conditions.isEmpty()) {
                ""
            } else {
                """
                WHERE
                    ${conditions.joinToString("\nAND\n") { "($it)" }}
                """.trimIndent()
            }

        // ---------------------------------------------------------
        // Main Query
        // ---------------------------------------------------------

        val sql = """
            ${selectFlashcardView()}

            $whereClause

            ORDER BY f.id DESC
            """.trimIndent()

        // ---------------------------------------------------------
        // RoomRawQuery
        // ---------------------------------------------------------

        return RoomRawQuery(
            sql = sql,
            onBindStatement = { statement ->

                arguments.forEachIndexed { index, argument ->

                    val position = index + 1

                    when (argument) {

                        is QueryArgument.Text -> {
                            statement.bindText(
                                position,
                                argument.value,
                            )
                        }

                        is QueryArgument.LongValue -> {
                            statement.bindLong(
                                position,
                                argument.value,
                            )
                        }
                    }
                }
            },
        )
    }

    fun buildById(cardId: Long): RoomRawQuery {

        val sql = """
        ${selectFlashcardView()}

        WHERE f.id = ?

        LIMIT 1
    """.trimIndent()

        return RoomRawQuery(
            sql = sql,
            onBindStatement = { statement ->
                statement.bindLong(1, cardId)
            },
        )
    }

    fun buildBySearchText( flashcard: FlashcardFormState): RoomRawQuery {

        val flashcardId = flashcard.id

        val sql = if (flashcardId == null) {
            """
        ${selectFlashcardView()}

        WHERE TRIM(LOWER(f.title)) = TRIM(LOWER(?))

        LIMIT 1
        """.trimIndent()
        } else {
            """
        ${selectFlashcardView()}

        WHERE TRIM(LOWER(f.title)) = TRIM(LOWER(?))
          AND f.id != ?

        LIMIT 1
        """.trimIndent()
        }

        return RoomRawQuery(
            sql = sql,
            onBindStatement = { statement ->

                statement.bindText(
                    1,
                    flashcard.title,
                )

                if (flashcardId != null) {
                    statement.bindLong(
                        2,
                        flashcardId
                    )
                }
            },
        )
    }
}