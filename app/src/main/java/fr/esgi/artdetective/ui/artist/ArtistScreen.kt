package fr.esgi.artdetective.ui.artist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import fr.esgi.artdetective.ArtDetectiveApplication
import fr.esgi.artdetective.domain.model.Artist
import fr.esgi.artdetective.ui.components.ArtworkRow
import fr.esgi.artdetective.ui.components.ErrorContent
import fr.esgi.artdetective.ui.components.LoadingContent

@Composable
fun ArtistScreen(artistId: Int, onBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as ArtDetectiveApplication).container
    val viewModel: ArtistViewModel = viewModel(
        factory = remember(artistId) { ArtistViewModelFactory(artistId, container) },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ArtistContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::load,
        onToggleFavorite = viewModel::toggleFavorite,
    )
}

@Composable
fun ArtistContent(
    state: ArtistUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
) {
    val artist = state.artist
    when {
        state.loading -> LoadingContent()
        state.error || artist == null -> ErrorContent(
            message = "Impossible de charger l'artiste.",
            onRetry = onRetry,
            onBack = onBack,
        )
        else -> ArtistDetails(state, artist, onBack, onToggleFavorite)
    }
}

@Composable
private fun ArtistDetails(
    state: ArtistUiState,
    artist: Artist,
    onBack: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Retour") }

        state.artworks.firstOrNull()?.let { cover ->
            AsyncImage(
                model = cover.imageUrl,
                contentDescription = cover.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.large),
            )
        }

        Text(artist.fullName, style = MaterialTheme.typography.headlineLarge)
        Text(
            "${artist.birthDeathYears} · ${artist.origin}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(artist.shortBio, style = MaterialTheme.typography.bodyLarge)

        if (state.artworks.isNotEmpty()) {
            Text("Ses œ uvres", style = MaterialTheme.typography.titleMedium)
            state.artworks.forEach { artwork ->
                ArtworkRow(
                    artwork = artwork,
                    isFavorite = artwork.id in state.favoriteIds,
                    onToggleFavorite = { onToggleFavorite(artwork.id) },
                )
            }
        }
    }
}
