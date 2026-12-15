package fr.esgi.artdetective.ui.investigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import fr.esgi.artdetective.data.repository.FakeArtworkRepository
import fr.esgi.artdetective.domain.model.AnswerResult
import fr.esgi.artdetective.domain.usecase.StartInvestigationUseCase
import fr.esgi.artdetective.ui.theme.ArtDetectiveTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class InvestigationContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val investigation = runBlocking {
        StartInvestigationUseCase(FakeArtworkRepository())(27992)!!
    }

    private fun show(state: InvestigationUiState, onSubmit: () -> Unit = {}) {
        composeRule.setContent {
            ArtDetectiveTheme {
                InvestigationContent(
                    state = state, onBack = {}, onRetry = {}, onRevealHint = {},
                    onSelectAnswer = {}, onSubmit = onSubmit, onOpenArtist = {},
                )
            }
        }
    }

    @Test
    fun showsQuestionAndChoices() {
        show(InvestigationUiState(loading = false, investigation = investigation))

        composeRule.onNodeWithText("Qui a peint ce tableau ?").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Georges Seurat").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun submitButtonIsDisabledWithoutAnswer() {
        show(InvestigationUiState(loading = false, investigation = investigation))

        composeRule.onNodeWithText("Valider ma réponse").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun showsErrorWhenLoadingFails() {
        show(InvestigationUiState(loading = false, error = true))

        composeRule.onNodeWithText("Impossible de charger l'enquête.").assertIsDisplayed()
    }

    @Test
    fun clickingSubmitCallsOnSubmit() {
        var clicked = false
        show(
            InvestigationUiState(
                loading = false,
                investigation = investigation,
                selectedAnswer = "Georges Seurat",
            ),
            onSubmit = { clicked = true },
        )

        composeRule.onNodeWithText("Valider ma réponse").performScrollTo().performClick()

        assertTrue(clicked)
    }

    @Test
    fun showsXpAfterCorrectAnswer() {
        show(
            InvestigationUiState(
                loading = false,
                investigation = investigation,
                answerResult = AnswerResult(correct = true, xpEarned = 120),
            )
        )

        composeRule.onNodeWithText("Bravo ! +120 XP").performScrollTo().assertIsDisplayed()
    }
}