package kpt.feature.flashcard.wizard

import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.SoundDownloadStatus

fun Flashcard.toFormState(): FlashcardFormState {
    return FlashcardFormState(
        id = id,
        title = title,
        definition = definition,
        example = example,
        collocation = collocation,
        pastParticiple = pastParticiple,
        pastTense = pastTense,
        pronunciation = pronunciation,
        pos = pos,
        type = type,
        songs = songs.map { it.toFormSong() },
    )
}

fun FlashcardFormState.toFlashcard(): Flashcard {
    return Flashcard(
        id = id ?: 0L,
        title = title,
        pronunciation = pronunciation,
        definition = definition,
        example = example,
        collocation = collocation,
        pastTense = pastTense,
        pastParticiple = pastParticiple,
        pos = pos,
        type = type,
        createdAtMs = 0L,
        updatedAtMs = 0L,
        reviewCount = 0L,
        lastReview = null,
        fileCount = songs.size.toLong(),
        songs = songs.map { it.toFlashcardSong() },
    )
}

fun FlashcardFormState.Song.toFlashcardSong(): Flashcard.Song {
    return Flashcard.Song(
        id = id ?: 0L,
        fileId = fileId?: 0L,
        fileName = fileName,
        fileSize = fileSize,
        durationMs = durationMs,
        title = title,
        waveform = waveform,
        type = type,
        viewCount = viewCount,
        createdAtMs = 0L,
        updatedAtMs = 0L,
    )
}

fun Flashcard.Song.toFormSong(): FlashcardFormState.Song {
    return FlashcardFormState.Song(
        id = id,
        fileId = fileId,
        fileName = fileName,
        fileSize = fileSize,
        durationMs = durationMs,
        title = title,
        waveform = waveform,
        type = type,
        downloadStatus = SoundDownloadStatus.Downloaded,
        downloadProgress = 1f,
        downloadError = null,
        address = address,
    )
}