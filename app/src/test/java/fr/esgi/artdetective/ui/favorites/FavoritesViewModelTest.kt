package fr.esgi.artdetective.ui.favorites

import fr.esgi.artdetective.MainDispatcherRule
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.data.repository.InMemoryProgressRepository
import fr.esgi.artdetective.domain.usecase.GetArtworksByIdsUseCase
import fr.esgi.artdetective.domain.usecase.ObserveProgressUseCase
import fr.esgi.artdetective.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FavoritesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeArtworkRepository()
    private val progress = InMemoryProgressRepository()
    private val artworks = runBlocking { repository.getArtworks() }

    private fun createViewModel() = FavoritesViewModel(
        getArtworksByIdsUseCase = GetArtworksByIdsUseCase(repository),
        observeProgressUseCase = ObserveProgressUseCase(progress),
        toggleFavoriteUseCase = ToggleFavoriteUseCase(progress)
    )

    private fun solve(artworkId: Int) {
        runBlocking { progress.recordAnswer(artworkId, true, 80) }
    }

    private fun favorite(artworkId: Int) {
        runBlocking { progress.toggleFavorite(artworkId) }
    }

    private fun FavoritesViewModel.favoriteIds() = uiState.value.favorites.map { it.id }

    private fun FavoritesViewModel.solvedIds() = uiState.value.solved.map { it.id }

    @Test
    fun startsEmptyWithoutError() {
        val state = createViewModel().uiState.value

        assertTrue(state.favorites.isEmpty())
        assertTrue(state.solved.isEmpty())
        assertNull(state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun solvedFavoriteAppearsInFavorites() {
        val viewModel = createViewModel()
        val artwork = artworks.first()

        solve(artwork.id)
        favorite(artwork.id)

        assertEquals(listOf(artwork.id), viewModel.favoriteIds())
    }

    @Test
    fun solvedArtworkAppearsInSolvedTabButNotInFavorites() {
        val viewModel = createViewModel()
        val artwork = artworks.first()

        solve(artwork.id)

        assertEquals(listOf(artwork.id), viewModel.solvedIds())
        assertTrue(viewModel.favoriteIds().isEmpty())
    }

    @Test
    fun unsolvedFavoriteIsNotShown() {
        val viewModel = createViewModel()

        favorite(artworks.first().id)

        assertTrue(viewModel.favoriteIds().isEmpty())
    }

    @Test
    fun removingFavoriteMakesItDisappear() {
        val viewModel = createViewModel()
        val first = artworks[0]
        val second = artworks[1]
        solve(first.id)
        solve(second.id)
        favorite(first.id)
        favorite(second.id)
        assertEquals(listOf(first.id, second.id), viewModel.favoriteIds())

        viewModel.onToggleFavorite(first.id)

        assertEquals(listOf(second.id), viewModel.favoriteIds())
        assertTrue(first.id in viewModel.solvedIds())
    }
}