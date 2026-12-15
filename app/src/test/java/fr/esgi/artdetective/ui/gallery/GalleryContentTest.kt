package fr.esgi.artdetective.ui.gallery

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
class GalleryContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val artwork = runBlocking { FakeArtworkRepository().getArtworks() }.first()

    private fun show(
        state: ArtworkUiState,
        onStyleSelected: (String?) -> Unit = {},
    ) {
        composeRule.setContent {
            ArtDetectiveTheme {
                GalleryContent(
                    state = state,
                    onSearchQueryChange = {},
                    onStyleSelected = onStyleSelected,
                    onOpenInvestigation = {}
                )
            }
        }
    }

    @Test
    fun showsTheTitleOfAnUnlockedArtwork() {
        show(ArtworkUiState(artworks = listOf(artwork), unlockedArtworkIds = setOf(artwork.id)))

        composeRule.onNodeWithText(artwork.title).assertIsDisplayed()
    }

    @Test
    fun hidesTheTitleOfALockedArtwork() {
        show(ArtworkUiState(artworks = listOf(artwork), unlockedArtworkIds = emptySet()))

        composeRule.onNodeWithText("Œuvre verrouillée").assertIsDisplayed()
        composeRule.onNodeWithText(artwork.title).assertDoesNotExist()
    }

    @Test
    fun clickingAStyleFilterSelectsIt() {
        var selected: String? = null
        show(
            ArtworkUiState(artworks = listOf(artwork)),
            onStyleSelected = { selected = it }
        )

        composeRule.onNodeWithText(artwork.style).performClick()

        assertEquals(artwork.style, selected)
    }
}