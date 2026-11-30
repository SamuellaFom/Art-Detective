package fr.esgi.artdetective.ui.investigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import fr.esgi.artdetective.ArtDetectiveApplication
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.domain.model.Investigation
import fr.esgi.artdetective.domain.usecase.SubmitAnswerUseCase
import fr.esgi.artdetective.ui.theme.ArtDetectiveTheme

@Composable
fun InvestigationScreen(artworkId: Int, onSolved: (Int) -> Unit, onBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as ArtDetectiveApplication).container
    val viewModel: InvestigationViewModel = viewModel(
        factory = remember(artworkId) { InvestigationViewModelFactory(artworkId, container) },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    InvestigationContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::load,
        onRevealHint = viewModel::revealHint,
        onSelectAnswer = viewModel::selectAnswer,
        onSubmit = viewModel::submit,
        onOpenArtist = onSolved,
    )
}

@Composable
fun InvestigationContent(
    state: InvestigationUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRevealHint: () -> Unit,
    onSelectAnswer: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenArtist: (Int) -> Unit,
) {
    val investigation = state.investigation
    when {
        state.loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        state.error || investigation == null -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Impossible de charger l'enquête.")
            Button(onClick = onRetry) {
                Text("Réessayer")
            }
            OutlinedButton(onClick = onBack) {
                Text("Retour")
            }
        }

        else -> InvestigationGame(
            state,
            investigation,
            onBack,
            onRevealHint,
            onSelectAnswer,
            onSubmit,
            onOpenArtist
        )

    }
}

@Composable
private fun InvestigationGame(
    state: InvestigationUiState,
    investigation: Investigation,
    onBack: () -> Unit,
    onRevealHint: () -> Unit,
    onSelectAnswer: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenArtist: (Int) -> Unit,
) {
    val result = state.answerResult
    val blur = if (result != null) 0.dp else (24 - 6 * investigation.revealedHints).dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Retour") }

        AsyncImage(
            model = investigation.artwork.imageUrl,
            contentDescription = "Tableau mystère",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(230.dp)
                .clip(MaterialTheme.shapes.large).blur(blur),
        )

        Text("Indices", style = MaterialTheme.typography.titleMedium)
        investigation.hints.forEachIndexed { index, hint ->
            if (index < investigation.revealedHints) {
                Text("${hint.type.label} : ${hint.value}")
            }
        }
        if (investigation.revealedHints < investigation.hints.size && result == null) {
            OutlinedButton(onClick = onRevealHint) {
                Text("Révéler un indice (−${SubmitAnswerUseCase.HINT_COST} XP)")
            }
        }

        Text("Qui a peint ce tableau ?", style = MaterialTheme.typography.titleLarge)
        investigation.choices.forEach { choice ->
            val selected = choice == state.selectedAnswer
            OutlinedButton(
                onClick = { onSelectAnswer(choice) },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
            ) { Text(choice) }
        }

        when {
            result == null -> Button(
                onClick = onSubmit,
                enabled = state.selectedAnswer != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Valider ma réponse") }

            result.correct -> {
                Text("Bravo ! +${result.xpEarned} XP", color = MaterialTheme.colorScheme.primary)
                Button(
                    onClick = { onOpenArtist(investigation.artwork.artistId) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Découvrir l'artiste") }
            }

            else -> {
                Text(
                    "Raté ! C'était ${investigation.artwork.artistName}.",
                    color = MaterialTheme.colorScheme.error
                )
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Retour") }
            }
        }
    }
}

@Preview
@Composable
private fun InvestigationPreview() {
    val artwork = Artwork(
        27992,
        "La Grande Jatte",
        40810,
        "Georges Seurat",
        "1884–86",
        "Pointillisme",
        "France",
        ""
    )
    ArtDetectiveTheme {
        Surface {
            InvestigationContent(
                state = InvestigationUiState(
                    loading = false,
                    investigation = Investigation(artwork, listOf("Georges Seurat", "Claude Monet", "Paul Signac", "Camille Pissarro"), revealedHints = 2),
                    selectedAnswer = "Georges Seurat",
                ),
                onBack = {}, onRetry = {}, onRevealHint = {}, onSelectAnswer = {}, onSubmit = {}, onOpenArtist = {},
            )
        }
    }
}