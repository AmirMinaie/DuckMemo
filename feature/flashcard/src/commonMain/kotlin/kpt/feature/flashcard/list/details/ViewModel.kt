package kpt.feature.flashcard.list.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kpt.core.domain.flashcard.GetFlashcardUseCase
import kpt.core.model.flashcard.Flashcard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViewModel(
    private val getFlashcardUseCase: GetFlashcardUseCase,
) : ViewModel() {

    private val _flashcard =
        MutableStateFlow<Flashcard?>(null)

    val flashcard: StateFlow<Flashcard?> =
        _flashcard.asStateFlow()

    fun load(flashcardId: Long) {
        viewModelScope.launch {
            _flashcard.value =
                getFlashcardUseCase(flashcardId)
        }
    }
}