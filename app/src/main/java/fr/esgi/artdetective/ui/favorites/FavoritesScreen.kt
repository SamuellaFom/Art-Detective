package fr.esgi.artdetective.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import fr.esgi.artdetective.domain.model.Artwork
import fr.esgi.artdetective.ui.components.ErrorContent
import fr.esgi.artdetective.ui.components.LoadingContent

@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val error = state.error

    when {
        state.isLoading -> LoadingContent(modifier = Modifier.fillMaxSize())
        error != null -> ErrorContent(
            message = error,
            onRetry = viewModel::load,
            modifier = Modifier.fillMaxSize()
        )
        else -> FavoritesContent(state, viewModel::onToggleFavorite)
    }
}

private val TAB_TITLES = listOf("Œuvres", "Enquêtes")

@Composable
private fun FavoritesContent(
    state: FavoritesUiState,
    onToggleFavorite: (Int) -> Unit
) {
    var selectedTab = rememberSaveable { mutableStateOf(0) }.value
    val showFavorites = selectedTab == 0
    val artworks = if (showFavorites) state.favorites else state.solved

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FavoritesHeader(countText = countText(artworks.size, showFavorites))

        TabRow(selectedTabIndex = selectedTab) {
            TAB_TITLES.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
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
                    ArtworkRow(artwork) {
                        if (showFavorites) {
                            IconButton(onClick = { onToggleFavorite(artwork.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Retirer des favoris",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Enquête résolue",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabRow(selectedTabIndex: ERROR, content: @Composable () -> Unit) {
    TODO("Not yet implemented")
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

@Composable
private fun ArtworkRow(
    artwork: Artwork,
    trailing: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = artwork.imageUrl,
                contentDescription = artwork.title,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = artwork.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${artwork.artistName} · ${artwork.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            trailing()
        }
    }
}