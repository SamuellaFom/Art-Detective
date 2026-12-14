package fr.esgi.artdetective.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.usecase.GetArtworksByIdsUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import fr.esgi.artdetective.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class FavoritesUiState(
    val favorites: List<Artwork> = emptyList(),
    val solved: List<Artwork> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class FavoritesViewModel(
    private val getArtworksByIdsUseCase: GetArtworksByIdsUseCase,
    private val observeProgressUseCase: ObserveProgressUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState(isLoading = true))
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                observeProgressUseCase()
                    .map { it.favoriteArtworkIds to it.unlockedArtworkIds }
                    .distinctUntilChanged()
                    .collect { (favoriteIds, solvedIds) ->
                        val artworks = getArtworksByIdsUseCase(favoriteIds + solvedIds)
                        _uiState.update {
                            it.copy(
                                favorites = artworks.filter { a -> a.id in favoriteIds && a.id in solvedIds },
                                solved = artworks.filter { a -> a.id in solvedIds },
                                isLoading = false,
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false,
                        error = "Impossible de charger les favoris. Vérifie ta connexion et réessaie.") }
            }
        }
    }

    fun onToggleFavorite(artworkId: Int) {
        viewModelScope.launch {
            toggleFavoriteUseCase(artworkId)
        }
    }

}
