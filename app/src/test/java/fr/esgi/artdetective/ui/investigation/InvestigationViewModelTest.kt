package fr.esgi.artdetective.ui.investigation

import fr.esgi.artdetective.MainDispatcherRule
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.data.repository.InMemoryProgressRepository
import fr.esgi.artdetective.domain.usecase.RevealHintUseCase
import fr.esgi.artdetective.domain.usecase.StartInvestigationUseCase
import fr.esgi.artdetective.domain.usecase.SubmitAnswerUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InvestigationViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val seuratArtworkId = 27992
    private val progress = InMemoryProgressRepository()
    private val artworks = FakeArtworkRepository()

    private fun createViewModel(artworkId: Int = seuratArtworkId) = InvestigationViewModel(
        artworkId = artworkId,
        startInvestigationUseCase = StartInvestigationUseCase(artworks),
        revealHintUseCase = RevealHintUseCase(),
        submitAnswerUseCase = SubmitAnswerUseCase(progress),
    )

    @Test
    fun loadsInvestigationOnStart() {
        val state = createViewModel().uiState.value

        assertFalse(state.loading)
        assertEquals(seuratArtworkId, state.investigation?.artwork?.id)
    }

    @Test
    fun unknownArtworkShowsError() {
        val state = createViewModel(artworkId = -1).uiState.value

        assertFalse(state.loading)
        assertTrue(state.error)
    }

    @Test
    fun revealHintIncreasesRevealedHints() {
        val viewModel = createViewModel()

        viewModel.revealHint()

        assertEquals(1, viewModel.uiState.value.investigation?.revealedHints)
    }

    @Test
    fun doubleSubmitRecordsOnlyOnce() {
        val viewModel = createViewModel()
        viewModel.selectAnswer("Georges Seurat")

        viewModel.submit()
        viewModel.submit()

        assertEquals(true, viewModel.uiState.value.answerResult?.correct)
        assertEquals(1, progress.progress.value.attempts)
    }
}