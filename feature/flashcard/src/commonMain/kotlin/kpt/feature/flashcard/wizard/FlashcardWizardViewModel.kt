package kpt.feature.flashcard.wizard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecodingException
import kpt.core.base.store.submit.submitHandler
import kpt.core.common.fileDownloader.Mp3LinkExtractor
import kpt.core.data.flashcard.impl.toFormState
import kpt.core.domain.constant.GetConstantUseCase
import kpt.core.domain.flashcard.CreateFlashcardUseCase
import kpt.core.domain.flashcard.DownloadSoundUseCase
import kpt.core.domain.flashcard.GetFlashcardUseCase
import kpt.core.domain.flashcard.UpdateFlashcardUseCase
import kpt.core.model.constant.Constant
import kpt.core.model.flashcard.FlashcardFormState
import kpt.core.model.flashcard.FlashcardImportJson
import kpt.core.model.flashcard.FlashcardSoundImportJson
import kotlin.coroutines.cancellation.CancellationException

class FlashcardWizardViewModel(
    private val createFlashcardUseCase: CreateFlashcardUseCase,
    private val updateFlashcardUseCase: UpdateFlashcardUseCase,
    private val getFlashcardUseCase: GetFlashcardUseCase,
    private val getConstantUseCase: GetConstantUseCase,
    private val downloadSoundUseCase: DownloadSoundUseCase,
    private val mp3LinkExtractor: Mp3LinkExtractor,

    ) : ViewModel() {

    private companion object {
        const val TAG = "FlashcardWizard"
    }

    private val logger = Logger.withTag(TAG)
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // ------------------------------------------------------------------------
    // Constants
    // ------------------------------------------------------------------------

    private val _partOfSpeeches = MutableStateFlow<List<Constant>>(emptyList())

    val partOfSpeeches: StateFlow<List<Constant>> = _partOfSpeeches.asStateFlow()

    private val _type = MutableStateFlow<List<Constant>>(emptyList())

    val type: StateFlow<List<Constant>> = _type.asStateFlow()

    // ------------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------------

    private val stateManager = FlashcardWizardStateManager(
        initialFlashcard = createEmptyFlashcard(),
    )

    val state: StateFlow<FlashcardWizardState> = stateManager.state

    fun onImportErrorShown() {
        stateManager.setImportError(null)
    }

    // ------------------------------------------------------------------------
    // Sound
    // ------------------------------------------------------------------------

    val soundController = FlashcardSoundController(
        scope = viewModelScope,
        state = stateManager.mutableState,
        downloadSoundUseCase = downloadSoundUseCase,
        mp3LinkExtractor = mp3LinkExtractor,
    )

    // ------------------------------------------------------------------------
    // Submit
    // ------------------------------------------------------------------------

    private val submit = viewModelScope.submitHandler<Long>()

    val submitState = submit.state



    // ------------------------------------------------------------------------
    // Initialization
    // ------------------------------------------------------------------------

    init {
        loadConstants()
    }

    private fun loadConstants() {
        viewModelScope.launch {
            val partOfSpeechesDeferred = async {
                getConstantUseCase(
                    type = "POS",
                )
            }

            val typesDeferred = async {
                getConstantUseCase(
                    type = "FlashCardtype",
                )
            }

            _partOfSpeeches.value = partOfSpeechesDeferred.await()

            _type.value = typesDeferred.await()
        }
    }

    // ------------------------------------------------------------------------
    // Wizard
    // ------------------------------------------------------------------------

    fun startAdd() {
        logger.d {
            "Starting add flashcard"
        }

        submit.reset()
        soundController.cancelAll()

        stateManager.startCreate(
            flashcard = createEmptyFlashcard(),
        )
    }

    fun startEdit(flashcardId: Long) {
        logger.d {
            "Starting edit flashcard: id=$flashcardId"
        }

        submit.reset()
        soundController.cancelAll()

        viewModelScope.launch {
            val flashcard = getFlashcardUseCase(
                flashcardId,
            ) ?: run {
                logger.d {
                    "Flashcard not found: id=$flashcardId"
                }
                return@launch
            }

            stateManager.startEdit(
                flashcard = flashcard.toFormState(),
            )

            logger.d {
                "Flashcard loaded successfully: id=$flashcardId"
            }
        }
    }

    fun goNext() {
        if (!stateManager.validateCurrentStep()) {
            return
        }

        stateManager.goNext()
    }

    fun goBack() {
        stateManager.goBack()
    }

    fun onPasteJsonClick(value: String) {
        logger.d {
            "Importing flashcard JSON"
        }

        stateManager.setImportError(null)

        viewModelScope.launch {
            try {
                val imported = json.decodeFromString<FlashcardImportJson>(value)

                val flashcard = imported.toFormState(
                    partOfSpeeches = _partOfSpeeches.value,
                    types = _type.value,
                )

                soundController.cancelAll()

                stateManager.setFlashcard(
                    flashcardImport = flashcard,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logger.e(
                    throwable = e,
                ) { "Failed to import flashcard JSON" }

                stateManager.setImportError(
                    message = e.toImportErrorMessage(),
                )
            }
        }
    }

    fun getJsonExample(): String {
        val example = FlashcardImportJson(
            title = "Improve",
            definition = "<p>To become better or to make something better.</p>",
            example = "<p>I want to improve my English.</p>",
            collocation = "improve your English",
            pastTense = "improved",
            pastParticiple = "improved",
            pronunciation = "/ɪmˈpruːv/",
            partOfSpeech = "verb",
            type = "Vocab",
            sounds = listOf(
                FlashcardSoundImportJson(
                    title = "improve (British)",
                    url = "https://www.ldoceonline.com/media/english/breProns/improve0205.mp3?version=1.2.93",
                ),
                FlashcardSoundImportJson(
                    title = "a course for students wishing to improve their English",
                    url = "https://www.ldoceonline.com/media/english/exaProns/p008-001408971.mp3?version=1.2.9",
                ),
            ),
        )

        return json.encodeToString(example)
    }


    @OptIn(ExperimentalSerializationApi::class)
    private fun Throwable.toImportErrorMessage(): String {
        return when (this) {
            is JsonDecodingException -> {
                val path = this.path?.takeUnless { it == "<debug info disabled>" }

                buildString {
                    append(this@toImportErrorMessage.shortMessage)

                    if (!path.isNullOrBlank()) {
                        append(" at ")
                        append(path)
                    }
                }
            }

            else -> {
                message?.lineSequence()?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Invalid flashcard JSON."
            }
        }
    }
// ------------------------------------------------------------------------
// Flashcard fields
// ------------------------------------------------------------------------

    fun onTitleChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.Title,
        ) {
            copy(
                title = value,
            )
        }
    }

    fun onDefinitionChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.Definition,
        ) {
            copy(
                definition = value,
            )
        }
    }

    fun onExampleChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.Example,
        ) {
            copy(
                example = value,
            )
        }
    }

    fun onPronunciationChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.Pronunciation,
        ) {
            copy(
                pronunciation = value,
            )
        }
    }

    fun onPartOfSpeechChange(value: Constant) {
        stateManager.updateFlashcard(
            field = FlashcardField.PartOfSpeech,
        ) {
            copy(
                pos = value,
            )
        }
    }

    fun onCollocationChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.Collocation,
        ) {
            copy(
                collocation = value,
            )
        }
    }

    fun onPastParticipleChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.PastParticiple,
        ) {
            copy(
                pastParticiple = value,
            )
        }
    }

    fun onTypeChange(value: Constant) {
        stateManager.updateFlashcard(
            field = FlashcardField.Type,
        ) {
            copy(
                type = value,
            )
        }
    }

    fun onPastTenseChange(value: String) {
        stateManager.updateFlashcard(
            field = FlashcardField.PastTense,
        ) {
            copy(
                pastTense = value,
            )
        }
    }


// ------------------------------------------------------------------------
// Validation
// ------------------------------------------------------------------------

    fun clearValidationError(
        field: FlashcardField,
    ) {
        stateManager.clearValidationError(field)
    }

    fun clearValidationErrors() {
        stateManager.clearValidationErrors()
    }

// ------------------------------------------------------------------------
// Save / Update
// ------------------------------------------------------------------------

    fun submit() {
        val currentState = state.value

        if (!stateManager.validateCurrentStep()) {
            return
        }

        val flashcard = currentState.flashcard
        val mode = currentState.mode

        logger.d {
            "Submitting flashcard: " + "mode=$mode, " + "id=${flashcard.id}, " + "title=${flashcard.title}, " + "songs=${flashcard.songs.size}"
        }

        submit.submit {
            when (mode) {
                FlashcardWizardMode.CREATE -> createFlashcardUseCase(
                    flashcard = flashcard,
                )

                FlashcardWizardMode.EDIT -> updateFlashcardUseCase(
                    flashcard = flashcard,
                )
            }
        }
    }

    private fun createEmptyFlashcard(): FlashcardFormState {
        return FlashcardFormState(
            title = "",
            definition = "",
            example = "",
            collocation = "",
            pastParticiple = "",
            pastTense = "",
            pronunciation = "",
            pos = null,
            type = null,
            songs = emptyList(),
        )
    }
}