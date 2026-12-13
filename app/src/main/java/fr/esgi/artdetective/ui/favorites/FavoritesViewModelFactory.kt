package fr.esgi.artdetective.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import fr.esgi.artdetective.AppContainer
import fr.esgi.artdetective.domain.usecase.GetArtworksByIdsUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import fr.esgi.artdetective.domain.usecase.ToggleFavoriteUseCase

@Suppress("UNCHECKED_CAST")
class FavoritesViewModelFactory(private val container: AppContainer) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(FavoritesViewModel::class.java))
        return FavoritesViewModel(
            getArtworksByIdsUseCase = GetArtworksByIdsUseCase(container.artworkRepository),
            observeProgressUseCase = ObserveProgressUseCase(container.progressRepository),
            toggleFavoriteUseCase = ToggleFavoriteUseCase(container.progressRepository)
        ) as T
    }
}