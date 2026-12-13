package fr.esgi.artdetective.ui.investigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.domain.model.AnswerResult
import fr.esgi.artdetective.domain.model.Investigation
import fr.esgi.artdetective.domain.usecase.RevealHintUseCase
import fr.esgi.artdetective.domain.usecase.StartInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.SubmitAnswerUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InvestigationUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val investigation: Investigation? = null,
    val selectedAnswer: String? = null,
    val answerResult: AnswerResult? = null,
    val isSubmitting: Boolean = false
)

class InvestigationViewModel(
    private val artworkId: Int,
    private val startInvestigationUseCase: StartInvestigationUseCase,
    private val revealHintUseCase: RevealHintUseCase,
    private val submitAnswerUseCase: SubmitAnswerUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(InvestigationUiState())
    val uiState: StateFlow<InvestigationUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = false) }
            try {
                val investigation = startInvestigationUseCase(artworkId)
                _uiState.update {
                    it.copy(
                        loading = false,
                        investigation = investigation,
                        error = investigation == null
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(loading = false, error = true) }
            }
        }
    }

    fun revealHint() {
        val state = _uiState.value
        val investigation = state.investigation ?: return

        if (state.answerResult != null) return
        _uiState.update { it.copy(investigation = revealHintUseCase(investigation)) }
    }

    fun selectAnswer(answer: String) {
        if (_uiState.value.answerResult != null) return
        _uiState.update { it.copy(selectedAnswer = answer) }
    }

    fun submit() {
        val state = _uiState.value
        val investigation = state.investigation ?: return
        val answer = state.selectedAnswer ?: return
        if (state.answerResult != null || state.isSubmitting) return

        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val result = submitAnswerUseCase(investigation, answer)
            _uiState.update { it.copy(answerResult = result, isSubmitting = false) }
        }
    }
}