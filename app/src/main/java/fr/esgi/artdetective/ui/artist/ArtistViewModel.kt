package fr.esgi.artdetective.ui.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.data.repository.ArtworkRepository
import fr.esgi.artdetective.data.repository.ProgressRepository
import fr.esgi.artdetective.domain.model.Artist
import fr.esgi.artdetective.domain.model.Artwork
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArtistUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val artist: Artist? = null,
    val artworks: List<Artwork> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val unlockedIds: Set<Int> = emptySet(),
)

class ArtistViewModel(
    private val artistId: Int,
    private val artworkRepository: ArtworkRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ArtistUiState())
    val uiState: StateFlow<ArtistUiState> = _uiState.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                _uiState.update {
                    it.copy(
                        favoriteIds = progress.favoriteArtworkIds,
                        unlockedIds = progress.unlockedArtworkIds,
                    )
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = false) }
            try {
                val artist = artworkRepository.getArtist(artistId)
                val artworks = artworkRepository.getArtworks().filter { it.artistId == artistId }
                _uiState.update {
                    it.copy(
                        loading = false,
                        artist = artist,
                        artworks = artworks,
                        error = artist == null
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(loading = false, error = true) }
            }
        }
    }

    fun toggleFavorite(artworkId: Int) {
        viewModelScope.launch {
            progressRepository.toggleFavorite(artworkId)
        }
    }
}