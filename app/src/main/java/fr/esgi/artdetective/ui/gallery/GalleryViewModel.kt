package fr.esgi.artdetective.ui.gallery
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.ObserveUnlockedArtworksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class ArtworkUiState (
    val artworks: List<Artwork> = emptyList(),
    val unlockedArtworkIds: Set<Int> = emptySet(),
    val searchQuery: String = "",
    val selectedStyle: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val styles: List<String>
        get() = artworks.map { it.style }.distinct()

    val visibleArtworks: List<Artwork>
        get() {
            val query = searchQuery.trim()
            return artworks.filter { artwork ->
                val matchesStyle = selectedStyle == null || artwork.style == selectedStyle
                val matchesQuery = query.isEmpty() || (
                        artwork.id in unlockedArtworkIds &&
                                (artwork.title.contains(query, ignoreCase = true) ||
                                        artwork.artistName.contains(query, ignoreCase = true))
                        )
                matchesStyle && matchesQuery
            }
        }
}

class GalleryViewModel(
    private val getAllArtworksUseCase: GetAllArtworksUseCase,
    private val observeUnlockedArtworksUseCase: ObserveUnlockedArtworksUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow(ArtworkUiState())
    val uiState: StateFlow<ArtworkUiState> = _uiState.asStateFlow()

   init {
       getAll()
       viewModelScope.launch {
           observeUnlockedArtworksUseCase().collect { ids ->
               _uiState.update { it.copy(unlockedArtworkIds = ids) }
           }
       }
   }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onStyleSelected(style: String?) {
        _uiState.update { it.copy(selectedStyle = style) }
    }
    fun getAll(page: Int = 1, query: String = "", style: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getAllArtworksUseCase(page = page, query = query, style = style)
                _uiState.update { it.copy(artworks = result, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    if (e is CancellationException) throw e
                    it.copy(
                        isLoading = false,
                        error = "Impossible de charger les oeuvres"
                    )
                }
            }
        }
    }


}
