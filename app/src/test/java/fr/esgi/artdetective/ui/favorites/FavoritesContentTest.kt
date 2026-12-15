package fr.esgi.artdetective.ui.favorites

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.ui.theme.ArtDetectiveTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FavoritesContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val artwork = runBlocking { FakeArtworkRepository().getArtworks() }.first()

    private fun show(state: FavoritesUiState, onToggleFavorite: (Int) -> Unit = {}) {
        composeRule.setContent {
            ArtDetectiveTheme {
                FavoritesContent(
                    state = state,
                    onToggleFavorite = onToggleFavorite,
                    onRetry = {}
                )
            }
        }
    }

    @Test
    fun emptyListShowsAMessage() {
        show(FavoritesUiState())

        composeRule.onNodeWithText("Aucun favori pour l'instant.", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun aFavoriteShowsItsTitle() {
        show(FavoritesUiState(favorites = listOf(artwork), solved = listOf(artwork)))

        composeRule.onNodeWithText(artwork.title).assertIsDisplayed()
    }

    @Test
    fun heartButtonRemovesTheFavorite() {
        var toggledId: Int? = null
        show(
            FavoritesUiState(favorites = listOf(artwork), solved = listOf(artwork)),
            onToggleFavorite = { toggledId = it }
        )

        composeRule.onNodeWithContentDescription("Retirer des favoris").performClick()

        assertEquals(artwork.id, toggledId)
    }
}