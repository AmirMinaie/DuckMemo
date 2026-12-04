
package kpt.feature.flashcard.components

data class FlashcardContentVisibility(
    val showBasicInformation: Boolean = true,
    val showCardType: Boolean = true,
    val showPartOfSpeech: Boolean = true,
    val showDefinition: Boolean = true,
    val showExample: Boolean = true,
    val showCollocation: Boolean = true,
    val showReviewSchedule: Boolean = true,
    val showSounds: Boolean = true,
) {
    companion object {

        /**
         * Full flashcard content for the details screen.
         */
        val DETAILS = FlashcardContentVisibility()

        /**
         * Information shown before revealing the answer.
         */
        val REVIEW_FRONT = FlashcardContentVisibility(
            showBasicInformation = true,
            showCardType = false,
            showPartOfSpeech = false,
            showDefinition = false,
            showExample = true,
            showCollocation = false,
            showReviewSchedule = false,
            showSounds = true,
        )

        /**
         * Information shown after revealing the answer.
         */
        val REVIEW_BACK = FlashcardContentVisibility(
            showBasicInformation = true,
            showCardType = false,
            showPartOfSpeech = false,
            showDefinition = true,
            showExample = false,
            showCollocation = true,
            showReviewSchedule = true,
            showSounds = false,
        )
    }
}
