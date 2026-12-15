package fr.esgi.artdetective.ui.artist

import fr.esgi.artdetective.MainDispatcherRule
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.data.repository.InMemoryProgressRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ArtistViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val seuratId = 40810
    private val progress = InMemoryProgressRepository()

    private fun createViewModel(artistId: Int = seuratId) =
        ArtistViewModel(artistId, FakeArtworkRepository(), progress)

    @Test
    fun loadsArtistAndOnlyHisArtworks() {
        val state = createViewModel().uiState.value

        assertEquals("Georges Seurat", state.artist?.fullName)
        assertTrue(state.artworks.isNotEmpty())
        assertTrue(state.artworks.all { it.artistId == seuratId })
    }

    @Test
    fun unknownArtistShowsError() {
        val state = createViewModel(artistId = -1).uiState.value

        assertFalse(state.loading)
        assertTrue(state.error)
    }

    @Test
    fun toggleFavoriteUpdatesFavoriteIds() {
        val viewModel = createViewModel()

        viewModel.toggleFavorite(27992)

        assertTrue(27992 in viewModel.uiState.value.favoriteIds)
    }

    @Test
    fun solvedArtworksAreUnlocked() = runBlocking {
        val viewModel = createViewModel()

        progress.recordAnswer(artworkId = 27992, correct = true, xpEarned = 120)

        assertTrue(27992 in viewModel.uiState.value.unlockedIds)
    }
}