package fr.esgi.artdetective.ui.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import fr.esgi.artdetective.AppContainer

@Suppress("UNCHECKED_CAST")
class ArtistViewModelFactory(
    private val artistId: Int,
    private val container: AppContainer
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ArtistViewModel::class.java))
        return ArtistViewModel(
            artistId = artistId,
            artworkRepository = container.artworkRepository,
            progressRepository = container.progressRepository,
        ) as T
    }
}