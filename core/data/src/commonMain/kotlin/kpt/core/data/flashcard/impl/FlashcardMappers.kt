package kpt.core.data.flashcard.impl

import kpt.core.database.flashcard.entity.FileFlashcardEntity
import kpt.core.database.flashcard.entity.FlashcardEntity
import kpt.core.database.flashcard.entity.ReviewFlashcardEntity
import kpt.core.database.flashcard.entity.FlashcardWithRelations
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.Flashcard.Song
import kpt.core.model.flashcard.FlashcardFormState

import kpt.core.data.constant.impl.toDomain
import kpt.core.model.flashcard.FlashcardImportJson
import kpt.core.model.flashcard.FlashcardSoundImportJson
import kpt.core.model.flashcard.SoundDownloadStatus
import kpt.core.model.review.ReviewFalshcard

fun FlashcardWithRelations.toDomain(
    lastReview: ReviewFalshcard? = null,
    songs: List<Song> = emptyList(),
): Flashcard {
    val view = flashcard

    return Flashcard(
        id = view.id,
        title = view.title,
        pronunciation = view.pronunciation,
        definition = view.definition,
        example = view.example,
        collocation = view.collocation,
        pastTense = view.pastTense,
        pastParticiple = view.pastParticiple,

        pos = pos?.toDomain(),
        type = type?.toDomain(),

        createdAtMs = view.createdAtMs,
        updatedAtMs = view.updatedAtMs,

        reviewCount = view.reviewCount,
        lastReview = lastReview,
        fileCount = view.fileCount,
        songs = songs,
    )
}

fun ReviewFlashcardEntity.toDomain(): ReviewFalshcard {
    return ReviewFalshcard(
        id = id,
        quality = quality,
        easeFactor = easeFactor,
        interval = interval,
        repetitions = repetitions,
        reviewDate = reviewDate,
        thinkingTime = thinkingTime,
        answerTime = answerTime,
        totalTime = totalTime,
        createdAtMs = createdAtMs,
        flshcardId = flashcardId,
        sessionId = sessionId,
    )
}

fun FlashcardFormState.toEntity(): FlashcardEntity =
    FlashcardEntity(
        title = title,
        definition = definition,
        example = example,
        collocation = collocation,
        pastParticiple = pastParticiple,
        pastTense = pastTense,
        pronunciation = pronunciation,
        posId = pos?.id,
        typeId = type?.id,
        notionContent = null,
    ).apply {
        id = this@toEntity.id ?: 0L
    }

fun FlashcardFormState.Song.toEntity(
    flashcardId: Long,
): FileFlashcardEntity =
    FileFlashcardEntity(
        flashcardId = flashcardId,
        fileId = fileId ?: 0,
        fileName = fileName,
        fileSize = fileSize,
        typeId = type?.id,
        title = title,
        durationMs = durationMs,
        waveform = waveform,
        viewCount = viewCount,


        )

fun FileFlashcardEntity.toDomain(
    type: Constant? = null,
): Song =
    Song(
        id = id,
        fileId = fileId,
        fileName = fileName,
        fileSize = fileSize,
        title = title,
        viewCount = viewCount,
        durationMs = durationMs,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs,
        waveform = waveform,
        type = type,
    )


fun Song.toEntity(
    flashcardId: Long,
): FileFlashcardEntity =
    FileFlashcardEntity(
        flashcardId = flashcardId,
        fileId = fileId,
        fileName = fileName,
        fileSize = fileSize,
        typeId = type?.id,
        title = title,
        viewCount = viewCount,
        durationMs = durationMs,
        waveform = waveform,
    )


fun FlashcardImportJson.toFormState(
    partOfSpeeches: List<Constant>,
    types: List<Constant>,
): FlashcardFormState {
    val selectedPartOfSpeech = partOfSpeeches.firstOrNull {
        it.caption.equals(
            other = partOfSpeech,
            ignoreCase = true,
        )
    }

    val selectedType = types.firstOrNull {
        it.caption.equals(
            other = this.type,
            ignoreCase = true,
        )
    }

    val songs = sounds.map { song ->
        song.toFormState()
    }
    return FlashcardFormState(
        title = title,
        definition = definition,
        example = example,
        collocation = collocation,
        pastParticiple = pastParticiple,
        pastTense = pastTense,
        pronunciation = pronunciation,
        pos = selectedPartOfSpeech,
        type = selectedType,
        songs = songs,
    )
}

fun FlashcardSoundImportJson.toFormState(): FlashcardFormState.Song {
    return FlashcardFormState.Song(
        id = null,
        fileId = null,
        fileName = null,
        fileSize = null,
        durationMs = 0L,
        title = title,
        waveform = emptyList(),
        type = null,
        downloadStatus = SoundDownloadStatus.Pending,
        downloadProgress = 0f,
        downloadError = null,
        address = url,
    )

}
