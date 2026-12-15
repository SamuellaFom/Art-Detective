package fr.esgi.artdetective.ui.home

import fr.esgi.artdetective.MainDispatcherRule
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.data.repository.InMemoryProgressRepository
import fr.esgi.artdetective.domain.model.Rank
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.GetDailyInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeArtworkRepository()
    private val progress = InMemoryProgressRepository()
    private val artworks = runBlocking { repository.getArtworks() }

    private fun createViewModel() = HomeViewModel(
        getAllArtworksUseCase = GetAllArtworksUseCase(repository),
        getDailyInvestigationUseCase = GetDailyInvestigationUseCase(),
        observeProgressUseCase = ObserveProgressUseCase(progress)
    )

    private fun solve(artworkId: Int, xp: Int = 120) {
        runBlocking { progress.recordAnswer(artworkId, true, xp) }
    }

    @Test
    fun loadsWithoutError() {
        val state = createViewModel().uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun showsProgressAfterASolvedInvestigation() {
        val viewModel = createViewModel()

        solve(artworks.first().id, xp = 120)

        val state = viewModel.uiState.value
        assertEquals(120, state.progress.xp)
        assertEquals(1, state.progress.solvedCount)
    }

    @Test
    fun showsXpMissingToNextRank() {
        solve(artworks.first().id, xp = 120)

        val state = createViewModel().uiState.value

        assertEquals(Rank.INVESTIGATOR, state.nextRank)
        assertEquals(80, state.xpToNextRank)
    }

    @Test
    fun dailyInvestigationIsTheFirstUnsolvedArtwork() {
        val state = createViewModel().uiState.value

        assertEquals(artworks.first().id, state.dailyInvestigation?.id)
    }

    @Test
    fun dailyInvestigationSkipsSolvedArtworks() {
        solve(artworks[0].id)
        solve(artworks[1].id)

        val state = createViewModel().uiState.value

        assertEquals(artworks[2].id, state.dailyInvestigation?.id)
    }

    @Test
    fun noDailyInvestigationWhenEverythingIsSolved() {
        artworks.forEach { solve(it.id) }

        val state = createViewModel().uiState.value

        assertNull(state.dailyInvestigation)
    }
}