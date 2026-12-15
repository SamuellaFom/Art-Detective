package fr.esgi.artdetective.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.esgi.artdetective.ui.components.ArtworkRow
import fr.esgi.artdetective.ui.components.ErrorContent
import fr.esgi.artdetective.ui.components.LoadingContent

@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    FavoritesContent(
        state = state,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRetry = viewModel::load
    )
}

private val TAB_TITLES = listOf("Œuvres", "Enquêtes")

@Composable
internal fun FavoritesContent(
    state: FavoritesUiState,
    onToggleFavorite: (Int) -> Unit,
    onRetry: () -> Unit
) {
    val error = state.error

    when {
        state.isLoading -> LoadingContent(modifier = Modifier.fillMaxSize())
        error != null -> ErrorContent(
            message = error,
            onRetry = onRetry,
            modifier = Modifier.fillMaxSize()
        )
        else -> FavoritesTabs(state, onToggleFavorite)
    }
}

@Composable
private fun FavoritesTabs(
    state: FavoritesUiState,
    onToggleFavorite: (Int) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val showFavorites = selectedTab == 0
    val artworks = if (showFavorites) state.favorites else state.solved
    val favoriteIds = state.favorites.map { it.id }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FavoritesHeader(countText = countText(artworks.size, showFavorites))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TAB_TITLES.forEachIndexed { index, title ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = { Text(title) }
                )
            }
        }

        if (artworks.isEmpty()) {
            EmptyList(
                message = if (showFavorites) {
                    "Aucun favori pour l'instant.\nLes œuvres que tu ajoutes en favori apparaîtront ici."
                } else {
                    "Aucune enquête résolue pour l'instant."
                }
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items = artworks, key = { it.id }) { artwork ->
                    ArtworkRow(
                        artwork = artwork,
                        isFavorite = artwork.id in favoriteIds,
                        onToggleFavorite = { onToggleFavorite(artwork.id) },
                        isSolved = !showFavorites
                    )
                }
            }
        }
    }
}

private fun countText(count: Int, showFavorites: Boolean): String {
    val word = if (showFavorites) "enregistré" else "résolue"
    return if (count > 1) "$count ${word}s" else "$count $word"
}

@Composable
private fun FavoritesHeader(countText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = "Favoris",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = countText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyList(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
