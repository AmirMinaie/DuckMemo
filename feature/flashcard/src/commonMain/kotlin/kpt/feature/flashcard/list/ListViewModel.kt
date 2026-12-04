package kpt.feature.flashcard.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import co.touchlab.kermit.Logger
import kpt.core.domain.flashcard.DeleteFlashcardUseCase
import kpt.core.domain.flashcard.GetFlashcardsUseCase
import kpt.core.model.flashcard.Flashcard
import kpt.core.model.flashcard.FlashcardFilter
import kpt.core.model.flashcard.FlashcardQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ListViewModel(
    private val getFlashcardsUseCase: GetFlashcardsUseCase,
    private val deleteFlashcardUseCase: DeleteFlashcardUseCase,
) : ViewModel() {
    private val logger = Logger.withTag("ListViewModel")
    private val query = MutableStateFlow(FlashcardQuery())

    val flashcardQuery: StateFlow<FlashcardQuery> =
        query.asStateFlow()

    val flashcards: Flow<PagingData<Flashcard>> =
        query
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { flashcardQuery ->
                getFlashcardsUseCase(flashcardQuery)
            }
            .cachedIn(viewModelScope)

    fun updateSearchText(text: String) {
        query.update {
            it.copy(searchText = text)
        }
    }

    fun updateSearchAllFields(value: Boolean) {
        query.update {
            it.copy(searchAllFields = value)
        }
    }

    fun updateFilter(filter: FlashcardFilter) {
        query.update {
            it.copy(filter = filter)
        }
    }

    fun onDeleteFlashcardClick(id: Long) {
        viewModelScope.launch {
            logger.d {
                "Deleting flashcard: id=$id"
            }

            try {
                val deleted = deleteFlashcardUseCase(id)

                if (deleted) {
                    logger.i {
                        "Flashcard deleted successfully: id=$id"
                    }
                } else {
                    logger.w {
                        "Flashcard deletion failed: id=$id"
                    }
                }
            } catch (e: Exception) {
                logger.e(e) {
                    "Error deleting flashcard: id=$id"
                }
            }
        }
    }
}