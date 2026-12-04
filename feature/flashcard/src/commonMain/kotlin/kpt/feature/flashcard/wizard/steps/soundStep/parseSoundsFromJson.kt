package kpt.feature.flashcard.wizard.steps.soundStep

import kotlinx.serialization.json.Json
import kpt.core.model.flashcard.SoundInput

private val soundJson = Json {
    ignoreUnknownKeys = true
}

fun parseSoundsFromJson(
    json: String,
): Result<List<SoundInput>> {
    return runCatching {
        soundJson.decodeFromString<List<SoundInput>>(json)
    }
}