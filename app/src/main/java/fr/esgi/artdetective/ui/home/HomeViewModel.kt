package fr.esgi.artdetective.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.model.PlayerProgress
import fr.esgi.artdetective.domain.model.Rank
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.GetDailyInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

data class HomeUiState(
    val progress: PlayerProgress = PlayerProgress(),
    val dailyInvestigation: Artwork? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val rank: Rank
        get() = Rank.fromXp(progress.xp)

    val nextRank: Rank?
        get() = rank.next

    val xpToNextRank: Int?
        get() = nextRank?.let { it.minXp - progress.xp }

    val rankProgress: Float
        get() = nextRank?.let { (progress.xp.toFloat() / it.minXp).coerceIn(0f, 1f) } ?: 1f

    val successRatePercent: Int
        get() = if (progress.attempts == 0) 0
        else (progress.solvedCount * 100f / progress.attempts).roundToInt()
}

class HomeViewModel(
    private val getAllArtworksUseCase: GetAllArtworksUseCase,
    private val getDailyInvestigationUseCase: GetDailyInvestigationUseCase,
    private val observeProgressUseCase: ObserveProgressUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val artworks = try {
                getAllArtworksUseCase(page = 1, query = "", style = null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.localizedMessage ?: "Impossible de charger les œuvres")
                }
                emptyList()
            }

            observeProgressUseCase().collect { progress ->
                _uiState.update {
                    it.copy(
                        progress = progress,
                        dailyInvestigation = getDailyInvestigationUseCase(
                            artworks,
                            progress.unlockedArtworkIds
                        ),
                        isLoading = false
                    )
                }
            }
        }
    }
}