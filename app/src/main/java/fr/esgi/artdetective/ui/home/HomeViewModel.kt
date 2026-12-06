package fr.esgi.artdetective.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.model.PlayerProgress
import fr.esgi.artdetective.domain.model.Rank
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.GetDailyInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class HomeUiState(
    val progress: PlayerProgress = PlayerProgress(),
    val dailyInvestigation: Artwork? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {

    val nextRank: Rank?
        get() = progress.rank.next

    val xpToNextRank: Int?
        get() = nextRank?.let { it.minXp - progress.xp }

    val rankProgress: Float
        get() = nextRank?.let { (progress.xp.toFloat() / it.minXp).coerceIn(0f, 1f) } ?: 1f

}

class HomeViewModel(
    private val getAllArtworksUseCase: GetAllArtworksUseCase,
    private val getDailyInvestigationUseCase: GetDailyInvestigationUseCase,
    private val observeProgressUseCase: ObserveProgressUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null
    init {
        load()
    }

    public fun load() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, error = null) }

        loadJob = viewModelScope.launch {
            val artworks: List<Artwork>? = try {
                getAllArtworksUseCase(page = 1, query = "", style = null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Chargement des œuvres impossible", e)
                _uiState.update { it.copy(error = LOAD_ERROR_MESSAGE) }
                null
            }

            observeProgressUseCase().collect { progress ->
                _uiState.update {
                    it.copy(
                        progress = progress,
                        dailyInvestigation = artworks?.let { list ->
                            getDailyInvestigationUseCase(
                                list,
                                progress.unlockedArtworkIds,
                            )
                        },
                        isLoading = false
                    )
                }
            }
        }
    }

    private companion object {
        const val LOAD_ERROR_MESSAGE =
            "Impossible de charger les enquêtes. Vérifie ta connexion et réessaie."
    }
}