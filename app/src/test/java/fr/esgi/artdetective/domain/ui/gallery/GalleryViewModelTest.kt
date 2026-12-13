package fr.esgi.artdetective.domain.ui.gallery

import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.data.repository.InMemoryProgressRepository
import fr.esgi.artdetective.domain.usecase.GetAllArtworksUseCase
import fr.esgi.artdetective.domain.usecase.ObserveUnlockedArtworksUseCase
import fr.esgi.artdetective.ui.gallery.GalleryViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Ignore
import org.junit.Test

@Ignore("To-do: test the ViewModel with a fake main thread")
class GalleryViewModelTest {
    private fun createViewModel(
        progressRepository: InMemoryProgressRepository = InMemoryProgressRepository()
    ) = GalleryViewModel(
        getAllArtworksUseCase = GetAllArtworksUseCase(FakeArtworkRepository()),
        observeUnlockedArtworksUseCase = ObserveUnlockedArtworksUseCase(progressRepository)
    )

    @Test
    fun searchFindsUnlockedArtworkByTitle() = runBlocking {
        val progressRepository = InMemoryProgressRepository()
        val viewModel = createViewModel(progressRepository)
        val artwork = viewModel.uiState.value.artworks.first()
        progressRepository.recordAnswer(artworkId = artwork.id, correct = true, xpEarned = 80)

        viewModel.onSearchQueryChange(artwork.title.uppercase())

        val visibleIds = viewModel.uiState.value.visibleArtworks.map { it.id }
        assertEquals(listOf(artwork.id), visibleIds)
    }

    @Test
    fun searchFindsUnlockedArtworkByArtist() = runBlocking {
        val progressRepository = InMemoryProgressRepository()
        val viewModel = createViewModel(progressRepository)
        val artwork = viewModel.uiState.value.artworks.first()
        progressRepository.recordAnswer(artworkId = artwork.id, correct = true, xpEarned = 80)

        viewModel.onSearchQueryChange(artwork.artistName)

        val visibleIds = viewModel.uiState.value.visibleArtworks.map { it.id }
        assertTrue(artwork.id in visibleIds)
    }

    @Test
    fun searchHidesLockedArtworks() {
        val viewModel = createViewModel()
        val artwork = viewModel.uiState.value.artworks.first()

        viewModel.onSearchQueryChange(artwork.title)

        assertTrue(viewModel.uiState.value.visibleArtworks.isEmpty())
    }

    @Test
    fun searchWithNoMatchReturnsEmptyList() {
        val viewModel = createViewModel()

        viewModel.onSearchQueryChange("zzzzzz")

        assertTrue(viewModel.uiState.value.visibleArtworks.isEmpty())
    }

    @Test
    fun emptySearchShowsAllArtworks() {
        val viewModel = createViewModel()
        val artworks = viewModel.uiState.value.artworks

        viewModel.onSearchQueryChange("zzzzzz")
        viewModel.onSearchQueryChange("")

        assertEquals(artworks, viewModel.uiState.value.visibleArtworks)
    }

    @Test
    fun selectStyleKeepsOnlyArtworksOfThatStyle() {
        val viewModel = createViewModel()
        val artworks = viewModel.uiState.value.artworks
        val style = artworks.first().style

        viewModel.onStyleSelected(style)

        val visible = viewModel.uiState.value.visibleArtworks
        assertEquals(artworks.count { it.style == style }, visible.size)
        assertTrue(visible.all { it.style == style })
    }
}