package fr.esgi.artdetective.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import fr.esgi.artdetective.AppContainer
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.GetDailyInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase

@Suppress("UNCHECKED_CAST")
class HomeViewModelFactory(private val container: AppContainer) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(HomeViewModel::class.java))
        return HomeViewModel(
            getAllArtworksUseCase = GetAllArtworksUseCase(container.artworkRepository),
            getDailyInvestigationUseCase = GetDailyInvestigationUseCase(),
            observeProgressUseCase = ObserveProgressUseCase(container.progressRepository)
        ) as T
    }
}