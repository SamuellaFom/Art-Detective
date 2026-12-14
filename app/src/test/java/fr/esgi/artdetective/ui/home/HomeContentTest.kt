package fr.esgi.artdetective.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.domain.model.PlayerProgress
import fr.esgi.artdetective.ui.theme.ArtDetectiveTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val artwork = runBlocking { FakeArtworkRepository().getArtworks() }.first()

    private fun show(state: HomeUiState, onStartInvestigation: (Int) -> Unit = {}) {
        composeRule.setContent {
            ArtDetectiveTheme {
                HomeContent(
                    state = state,
                    onRetry = {},
                    onStartInvestigation = onStartInvestigation,
                    onSearchClick = {}
                )
            }
        }
    }

    @Test
    fun showsRankAndXp() {
        show(HomeUiState(progress = PlayerProgress(xp = 120)))

        composeRule.onNodeWithText("Niveau 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Apprenti").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("120 / 200 XP").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun startButtonOpensTheDailyInvestigation() {
        var openedId: Int? = null
        show(
            HomeUiState(dailyInvestigation = artwork),
            onStartInvestigation = { openedId = it }
        )

        composeRule.onNodeWithText("Qui a peint ce tableau ?").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Commencer l'enquête").performScrollTo().performClick()

        assertEquals(artwork.id, openedId)
    }

    @Test
    fun showsMessageWhenEverythingIsSolved() {
        show(HomeUiState(dailyInvestigation = null))

        composeRule.onNodeWithText("Toutes les enquêtes sont résolues. Bravo, détective !")
            .performScrollTo().assertIsDisplayed()
    }
}