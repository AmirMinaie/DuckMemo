package kpt.core.domain.flashcard

class FlashcardAlreadyExistsException(
    val existingId: Long,
) : Exception(
    "Flashcard already exists. Existing id: $existingId",
)