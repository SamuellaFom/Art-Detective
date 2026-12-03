package fr.esgi.artdetective.ui.investigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import fr.esgi.artdetective.AppContainer
import fr.esgi.artdetective.domain.usecase.RevealHintUseCase
import fr.esgi.artdetective.domain.usecase.StartInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.SubmitAnswerUseCase

@Suppress("UNCHECKED_CAST")
class InvestigationViewModelFactory(
    private val artworkId: Int,
    private val container: AppContainer
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(InvestigationViewModel::class.java))
        return InvestigationViewModel(
            artworkId = artworkId,
            startInvestigationUseCase = StartInvestigationUseCase(container.artworkRepository),
            revealHintUseCase = RevealHintUseCase(),
            submitAnswerUseCase = SubmitAnswerUseCase(container.progressRepository),
        ) as T
    }
}