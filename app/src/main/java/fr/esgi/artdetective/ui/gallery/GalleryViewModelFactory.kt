package fr.esgi.artdetective.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import fr.esgi.artdetective.AppContainer
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.ObserveUnlockedArtworksUseCase

@Suppress("UNCHECKED_CAST")
class GalleryViewModelFactory(private val container: AppContainer):
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(GalleryViewModel::class.java))
        return GalleryViewModel(
            getAllArtworksUseCase = GetAllArtworksUseCase(container.artworkRepository),
            observeUnlockedArtworksUseCase = ObserveUnlockedArtworksUseCase(container.progressRepository)
        ) as T
    }
}