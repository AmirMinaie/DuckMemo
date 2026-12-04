package kpt.core.database.initialDatabase

import kotlin.time.Clock

internal data class InitialConstant(
    val name: String,
    val caption: String,
    val type: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

internal object InitialConstantData : InitialTableData {

    override val tableName: String = "constant"

    override val columns: List<String> = listOf(
        "name",
        "caption",
        "type",
        "createdAtMs",
        "updatedAtMs",
    )
    private val now: Long = Clock.System.now().toEpochMilliseconds()

    private val constants = listOf(

        InitialConstant("vocabulary", "Vocab", "FlashCardtype",now,now),
        InitialConstant("grammar", "Grammar", "FlashCardtype",now,now),
        InitialConstant("past_tense", "Past Tense", "FlashCardtype",now,now),
      
        InitialConstant("not_started", "Not Started", "BookStatus",now,now),
        InitialConstant("reading", "Reading", "BookStatus",now,now),
        InitialConstant("completed", "Completed", "BookStatus",now,now),
        InitialConstant("paused", "Paused", "BookStatus",now,now),
        InitialConstant("abandoned", "Abandoned", "BookStatus",now,now),
      
        InitialConstant("active", "Active", "StudyScheduleStatus",now,now),
        InitialConstant("paused_1", "Paused", "StudyScheduleStatus",now,now),
        InitialConstant("completed_1", "Completed", "StudyScheduleStatus",now,now),
        InitialConstant("archived", "Archived", "StudyScheduleStatus",now,now),
      
        InitialConstant("monday", "Monday", "Weekday",now,now),
        InitialConstant("tuesday", "Tuesday", "Weekday",now,now),
        InitialConstant("wednesday", "Wednesday", "Weekday",now,now),
        InitialConstant("thursday", "Thursday", "Weekday",now,now),
        InitialConstant("friday", "Friday", "Weekday",now,now),
        InitialConstant("saturday", "Saturday", "Weekday",now,now),
        InitialConstant("sunday", "Sunday", "Weekday",now,now),

        InitialConstant("in_progress", "In Progress", "StudySessionStatus",now,now),
        InitialConstant("completed_2", "Completed", "StudySessionStatus",now,now),
        InitialConstant("cancelled", "Cancelled", "StudySessionStatus",now,now),

        InitialConstant("tutorial", "tutorial", "tutorial",now,now),
        InitialConstant("online", "online", "source_type",now,now),
        InitialConstant("local", "local", "source_type",now,now),

        InitialConstant("noun", "Noun", "POS",now,now),
        InitialConstant("pronoun", "Pronoun", "POS",now,now),
        InitialConstant("verb", "Verb", "POS",now,now),
        InitialConstant("adjective", "Adjective", "POS",now,now),
        InitialConstant("adverb", "Adverb", "POS",now,now),
        InitialConstant("preposition", "Preposition", "POS",now,now),
        InitialConstant("conjunction", "Conjunction", "POS",now,now),
        InitialConstant("interjection", "Interjection", "POS",now,now),
        InitialConstant("determiner", "Determiner", "POS",now,now),
        InitialConstant("article", "Article", "POS",now,now),
        InitialConstant("numeral", "Numeral", "POS",now,now),
        InitialConstant("modalVerb", "Modal Verb", "POS",now,now),
        InitialConstant("auxiliary_verb", "Auxiliary Verb", "POS",now,now),
        InitialConstant("phrasal_verb", "Phrasal Verb", "POS",now,now),
        InitialConstant("gerund", "Gerund", "POS",now,now),
        InitialConstant("infinitive", "Infinitive", "POS",now,now),
        InitialConstant("participle", "Participle", "POS",now,now),
        InitialConstant("idiom", "Idiom", "POS",now,now),
        InitialConstant("expression", "Expression", "POS",now,now),
        InitialConstant("collocation", "Collocation", "POS",now,now),
        InitialConstant("abbreviation", "Abbreviation", "POS",now,now),
        InitialConstant("acronym", "Acronym", "POS",now,now),
        InitialConstant("prefix", "Prefix", "POS",now,now),
        InitialConstant("suffix", "Suffix", "POS",now,now),
        InitialConstant("contraction", "Contraction", "POS",now,now),
        InitialConstant("spoken", "spoken", "POS",now,now),
        InitialConstant("ows", "ows", "POS",now,now),
        InitialConstant("modalverb", "modalverb", "POS",now,now),
        InitialConstant("predeterminer", "predeterminer", "POS",now,now),

        InitialConstant("success", "Successful", "ReviewStatus",now,now),
        InitialConstant("fail", "Failed", "ReviewStatus",now,now),

        InitialConstant("image", "Image File", "Filetype",now,now),
        InitialConstant("audio", "audio", "Filetype",now,now),
        InitialConstant("video", "video", "Filetype",now,now),
    )

    override val rows: List<List<Any?>> =
        constants.map { constant ->
            listOf<Any?>(
                constant.name,
                constant.caption,
                constant.type,
                constant.createdAtMs,
                constant.updatedAtMs
            )
        }

    private fun constantRef(
        name: String,
        type: String,
    ) = InitialLookupReference(
        tableName = "constant",
        valueColumn = "id",
        filters = listOf(
            "name" to name,
            "type" to type,
        ),
    )
}