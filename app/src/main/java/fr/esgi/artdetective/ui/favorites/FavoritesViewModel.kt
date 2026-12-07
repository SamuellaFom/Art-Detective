package fr.esgi.artdetective.ui.favorites

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.usecase.GetArtworkUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import fr.esgi.artdetective.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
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
    private val getArtworkUseCase: GetArtworkUseCase,
    private val observeProgressUseCase: ObserveProgressUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState(isLoading = true))
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    // Œuvres déjà retrouvées : getArtwork n'est rappelé que pour les ids manquants
    private val loadedArtworks = mutableMapOf<Int, Artwork>()
    private val notFoundIds = mutableSetOf<Int>()
    private var loadJob: Job? = null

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
                        // TODO: éviter de recharger toutes les œuvres à chaque changement (cache)
                        val solved = solvedIds.mapNotNull { getArtworkUseCase(it) }

                        _uiState.update {
                            it.copy(
                                solved = solved,
                                favorites = solved.filter { artwork -> artwork.id in favoriteIds },
                                isLoading = false
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FavoritesViewModel", "Chargement des favoris impossible", e)
                _uiState.update { it.copy(isLoading = false, error = LOAD_ERROR_MESSAGE) }
            }
        }
    }

    fun onToggleFavorite(artworkId: Int) {
        toggleFavoriteUseCase(artworkId)
    }

    private companion object {
        const val LOAD_ERROR_MESSAGE =
            "Impossible de charger les favoris. Vérifie ta connexion et réessaie."
    }
}