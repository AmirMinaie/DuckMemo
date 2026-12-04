package kpt.feature.flashcard.wizard

enum class FlashcardWizardStep {
    BASIC,
    DEFINITION,
    EXAMPLE,
    COLLOCATION,
    SOUND,
    PREVIEW,
}

object FlashcardWizardSteps {

    val all: List<FlashcardWizardStep> = listOf(
        FlashcardWizardStep.BASIC,
        FlashcardWizardStep.DEFINITION,
        FlashcardWizardStep.EXAMPLE,
        FlashcardWizardStep.COLLOCATION,
        FlashcardWizardStep.SOUND,
        FlashcardWizardStep.PREVIEW,
    )

    val first: FlashcardWizardStep
        get() = all.first()

    val last: FlashcardWizardStep
        get() = all.last()

    val count: Int
        get() = all.size

    fun indexOf(step: FlashcardWizardStep): Int {
        return all.indexOf(step)
    }

    fun positionOf(step: FlashcardWizardStep): Int {
        return indexOf(step) + 1
    }

    fun next(step: FlashcardWizardStep): FlashcardWizardStep? {
        val index = indexOf(step)

        return all.getOrNull(index + 1)
    }

    fun previous(step: FlashcardWizardStep): FlashcardWizardStep? {
        val index = indexOf(step)

        return all.getOrNull(index - 1)
    }

    fun isFirst(step: FlashcardWizardStep): Boolean {
        return step == first
    }

    fun isLast(step: FlashcardWizardStep): Boolean {
        return step == last
    }
}