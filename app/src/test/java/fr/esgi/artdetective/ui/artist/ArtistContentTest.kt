package fr.esgi.artdetective.ui.artist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.ui.theme.ArtDetectiveTheme
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ArtistContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val seuratId = 40810
    private val repository = FakeArtworkRepository()
    private val seurat = runBlocking { repository.getArtist(seuratId) }
    private val seuratArtworks = runBlocking {
        repository.getArtworks().filter { it.artistId == seuratId }
    }

    private fun show(state: ArtistUiState) {
        composeRule.setContent {
            ArtDetectiveTheme {
                ArtistContent(state = state, onBack = {}, onRetry = {}, onToggleFavorite = {})
            }
        }
    }

    @Test
    fun showsArtistAndHisArtworks() {
        show(ArtistUiState(loading = false, artist = seurat, artworks = seuratArtworks))

        composeRule.onNodeWithText("Georges Seurat").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ses œuvres").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun showsErrorWhenArtistIsMissing() {
        show(ArtistUiState(loading = false, error = true))

        composeRule.onNodeWithText("Impossible de charger l'artiste.").assertIsDisplayed()
    }

    @Test
    fun unsolvedArtworkHidesItsTitle() {
        val artwork = seuratArtworks.first()
        show(ArtistUiState(loading = false, artist = seurat, artworks = seuratArtworks))

        composeRule.onNodeWithText(artwork.title).assertDoesNotExist()
        composeRule.onAllNodesWithText("Œuvre à découvrir").onFirst().performScrollTo().assertIsDisplayed()
    }

    @Test
    fun solvedArtworkShowsItsTitle() {
        val artwork = seuratArtworks.first()
        show(
            ArtistUiState(
                loading = false, artist = seurat, artworks = seuratArtworks,
                unlockedIds = setOf(artwork.id),
            )
        )

        composeRule.onNodeWithText(artwork.title).performScrollTo().assertIsDisplayed()
    }
}